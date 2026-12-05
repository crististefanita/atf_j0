import fs from 'node:fs';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {execFileSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';

const ATF_OWNER = 'atf_j0';
const REPOSITORY_ALIASES = new Map([['whist', 'atf_j4'], ['rentz', 'atf_j5'], ['chess', 'atf_j7']]);
const LIBRARY_GUIDES = new Map([
    ['atf-core', 'Core'], ['atf-reporting', 'Reporting'], ['atf-console', 'Console'],
    ['atf-mock', 'Mock'], ['atf-test-kit', 'TestKit'], ['atf-debug-ui', 'DebugUi'],
    ['atf-governance-kit', 'Governance']
]);
const HASH = /^[a-f0-9]{64}$/i;
const COORDINATE = /^([a-z0-9._-]+):([a-z0-9._-]+):([a-z0-9][a-z0-9._-]*)$/i;

function repository(value = '') {
    const name = (typeof value === 'string' ? value : '').toLowerCase().replace(/^atf[- ]j(\d+)$/, 'atf_j$1');
    return REPOSITORY_ALIASES.get(name) ?? name;
}

function sourceLink(value, githubOwner) {
    const match = /^https:\/\/github\.com\/([a-z0-9-]+)\/([a-z0-9_-]+)(?:\/(blob|tree)\/([a-z0-9_.-]+)\/([^?#]+))?(?:#[^?]*)?$/i.exec(value ?? '');
    if (!match || match[1].toLowerCase() !== githubOwner.toLowerCase()) return null;
    let target;
    try {
        target = match[5] ? decodeURIComponent(match[5]) : '';
    } catch {
        return null;
    }
    if (target && !safeRelative(target)) return null;
    return {owner: repository(match[2]), type: match[3], ref: match[4], target};
}

function safeRelative(value) {
    return typeof value === 'string' && value.length > 0 && !/[:\\\x00]/.test(value)
        && value.split('/').every(part => part && part !== '.' && part !== '..');
}

function localFile(directory, relative) {
    if (!safeRelative(relative)) return null;
    try {
        const file = fs.realpathSync(path.resolve(directory, relative));
        const prefix = directory.endsWith(path.sep) ? directory : directory + path.sep;
        return file.startsWith(prefix) && fs.statSync(file).isFile() ? file : null;
    } catch (error) {
        if (error.code === 'ENOENT' || error.code === 'ENOTDIR') return null;
        throw error;
    }
}

function verifyFile(root, ref, expectedName, tracked) {
    if (!ref || !HASH.test(ref.sha256 ?? '') || path.posix.basename(ref.path ?? '') !== expectedName) return false;
    const file = localFile(root, ref.path);
    if (!file || !tracked(file)) return false;
    const sha256 = createHash('sha256').update(fs.readFileSync(file)).digest('hex');
    return sha256 === ref.sha256.toLowerCase();
}

function flatRecords(data) {
    return [data, data.coreLibrary, data.governanceLibrary, data.governance, ...Object.values(data.platformLibraries ?? {}),
        ...Array.isArray(data.libraries) ? data.libraries : []].filter(Boolean);
}

function flatPair(record, filename) {
    return {
        binary: record.files?.jar ?? {path: record.jar ?? 'lib/' + filename + '.jar', sha256: record.jarSha256 ?? record.binarySha256},
        pom: record.files?.pom ?? {path: record.pom ?? 'lib/' + filename + '.pom', sha256: record.pomSha256 ?? record.publishedPomSha256}
    };
}

function flatOwners(root, data, manifest, githubOwner, tracked) {
    const checked = [];
    for (const record of flatRecords(data)) {
        const candidate = record.coordinate ?? record.artifact;
        const declared = typeof candidate === 'string' ? candidate : '';
        const coordinate = COORDINATE.exec(declared) ?? COORDINATE.exec(record.release?.coordinate ?? '');
        if (!coordinate || declared.includes(':') && declared !== coordinate[0]) continue;
        const [, group, artifact, version] = coordinate;
        const canonical = group === 'atf.api' && LIBRARY_GUIDES.has(artifact) ? ATF_OWNER : '';
        const source = sourceLink(record.producerSource, githubOwner);
        const folder = record.producerDirectory?.replaceAll('\\', '/').split('/').filter(Boolean).at(-1);
        const owner = repository(record.upstreamProducer ?? record.producer ?? source?.owner ?? folder ?? canonical);
        if (!owner || canonical && owner !== canonical || source && source.owner !== owner) continue;
        const filename = artifact + '-' + version;
        const release = record.release?.coordinate === coordinate[0] ? record.release : {};
        const pair = flatPair({...release, ...record}, filename);
        if (!verifyFile(root, pair.binary, filename + '.jar', tracked) || !verifyFile(root, pair.pom, filename + '.pom', tracked)) continue;
        checked.push({owner, coordinate: coordinate[0], artifact, manifest, files: [pair.binary.path, pair.pom.path]});
    }
    return checked;
}

function qualifiesSource(root, name, entries, binary, sourceProof, qualification, tracked) {
    if (sourceProof?.commit !== qualification.ref || !Number.isInteger(sourceProof.javaFiles) || sourceProof.javaFiles < 1) return false;
    const module = entries.find(item => item.path === name + '.module');
    const sources = entries.find(item => item.path === name + '-sources.jar');
    const base = path.posix.basename(name);
    if (!verifyFile(root, module, base + '.module', tracked) || !verifyFile(root, sources, base + '-sources.jar', tracked)) return false;
    const variants = JSON.parse(fs.readFileSync(localFile(root, module.path), 'utf8')).variants ?? [];
    const published = Object.fromEntries(variants.flatMap(variant => (variant.files ?? []).map(file => [file.name, file.sha256])));
    return [binary, sources].every(file => published[path.posix.basename(file.path)] === file.sha256.toLowerCase());
}

function mavenOwners(root, data, manifest, githubOwner, flat, tracked) {
    if (!Array.isArray(data.files) || !data.producer) return [];
    const owner = repository(data.producer);
    const artifactRoot = flat ? path.join(root, 'lib') : path.dirname(path.join(root, manifest));
    if (!fs.existsSync(artifactRoot) || fs.realpathSync(artifactRoot) !== artifactRoot) return [];
    const entries = data.files.map(item => ({path: item.path ?? item.file, sha256: item.sha256}))
        .filter(item => safeRelative(item.path));
    const qualification = sourceLink(data.qualification, githubOwner);
    const pinned = qualification?.owner === owner && /^[a-f0-9]{40}$/i.test(qualification.ref ?? '')
        && qualification.target;
    const selected = flat ? [] : [data.coordinate, data.coreCoordinate, data.namesCoordinate].filter(Boolean);
    const candidates = flat ? entries.filter(item => item.path.endsWith('.pom')).map(item => item.path.slice(0, -4))
        : selected.flatMap(value => {
            const match = COORDINATE.exec(value);
            if (!match) return [];
            const [, group, artifact, version] = match;
            return [group.replaceAll('.', '/') + '/' + artifact + '/' + version + '/' + artifact + '-' + version];
        });
    const checked = [];
    for (const name of candidates) {
        const pom = entries.find(item => item.path === name + '.pom');
        const binary = entries.find(item => item.path === name + '.jar' || item.path === name + '.aar');
        const base = path.posix.basename(name);
        if (!verifyFile(artifactRoot, pom, base + '.pom', tracked) || !binary
            || !verifyFile(artifactRoot, binary, path.posix.basename(binary.path), tracked)) continue;
        const coordinate = selected.find(value => value.split(':').slice(1).join('-') === base);
        const artifact = coordinate?.split(':')[1] ?? [...LIBRARY_GUIDES.keys()].find(id => base.startsWith(id + '-'));
        if (!artifact) continue;
        checked.push({owner, coordinate: coordinate ?? 'atf.api:' + artifact + ':' + base.slice(artifact.length + 1),
            artifact, manifest, files: [binary.path, pom.path], qualification: pinned && coordinate === data.coordinate && (qualification.ref === data.producerCommit
                || qualifiesSource(artifactRoot, name, entries, binary, data.sourceQualification, qualification, tracked)) ? qualification : null});
    }
    return checked;
}

function manifests(root) {
    const staticPaths = ['lib/library-provenance.json', 'library-provenance.json', 'config/library-provenance.json', 'lib/governance-provenance.json'];
    const modules = fs.readdirSync(root, {withFileTypes: true}).filter(entry => entry.isDirectory() && !entry.name.startsWith('.'));
    const candidates = [...staticPaths, ...modules.map(entry => entry.name + '/ui-library/provenance.json')];
    return candidates.filter(candidate => localFile(root, candidate));
}

export function projectDependencies(project, {githubOwner, catalogs} = {}) {
    if (!githubOwner) throw new Error('Declare the GitHub organization or account for project attribution');
    const root = fs.realpathSync(project);
    const files = fs.existsSync(path.join(root, '.git'))
        ? new Set(execFileSync('git', ['-C', root, 'ls-files', '--cached', '-z'], {encoding: 'utf8', windowsHide: true}).split('\0'))
        : null;
    const tracked = file => !files || files.has(path.relative(root, file).split(path.sep).join('/'));
    const sources = (catalogs ?? manifests(root)).filter(name => catalogs || tracked(path.resolve(root, name)));
    const verified = new Map();
    for (const manifest of sources) {
        const file = localFile(root, manifest);
        if (!file || !tracked(file)) throw new Error('Local provenance file is missing or untracked: ' + manifest);
        const data = JSON.parse(fs.readFileSync(file, 'utf8'));
        const hits = manifest.endsWith('/ui-library/provenance.json')
            ? mavenOwners(root, data, manifest, githubOwner, false, tracked)
            : [...flatOwners(root, data, manifest, githubOwner, tracked), ...mavenOwners(root, data, manifest, githubOwner, true, tracked)];
        for (const item of hits) {
            const key = item.owner + ':' + item.coordinate;
            if (!verified.has(key)) verified.set(key, item);
        }
    }
    return [...verified.values()];
}

function j0LibraryTarget(item, target) {
    const guide = LIBRARY_GUIDES.get(item.artifact);
    if (!guide || !target) return false;
    if (['lib/README.md', 'docs/feedback/README.md', 'docs/governance/ATF_Test_Changes_Baseline.md'].includes(target)) return true;
    if (guide === 'Governance' && ['docs/governance/ATF_Governance_Library.md', 'docs/governance/Shared_Governance_Reuse_Map.md',
        'docs/feedback/ATF_Governance_Library_Feedback.md'].includes(target)) return true;
    if (['Core', 'Reporting'].includes(guide) && target === 'docs/feedback/ATF_' + guide + '_Feedback.md') return true;
    return target === 'lib/README.' + guide + '.md' || target.startsWith(item.artifact + '/');
}

export function unqualifiedLibraryPairs(project, dependencies) {
    const root = fs.realpathSync(project);
    const lib = path.join(root, 'lib');
    if (!fs.existsSync(lib)) return [];
    const files = fs.readdirSync(lib);
    const admitted = new Set(dependencies.flatMap(item => item.files.map(file => path.posix.basename(file))));
    return files.filter(file => file.endsWith('.jar') && files.includes(file.slice(0, -4) + '.pom') && !admitted.has(file))
        .map(file => ({file: 'lib/' + file, reason: 'No matching current producer and binary/POM hashes in local provenance'}));
}

export function decideProjectReference(destination, {self, githubOwner, dependencies}) {
    if (!self || !githubOwner) throw new Error('Declare the local repository and GitHub organization');
    const local = /^https:\/\/github\.com\/([a-z0-9-]+)\/([a-z0-9_-]+)(?:\/[^\s]+)?$/i.exec(destination);
    if (local?.[1].toLowerCase() === githubOwner.toLowerCase() && repository(local[2]) === repository(self)) {
        return {allowed: true, reason: 'Local project'};
    }
    const target = sourceLink(destination, githubOwner);
    if (!target) return {allowed: false, reason: 'Use a portable GitHub route for a project reference'};
    if (target.owner === repository(self)) return {allowed: true, reason: 'Local project'};
    const evidence = dependencies.find(item => item.owner === target.owner && (target.owner === ATF_OWNER
        ? j0LibraryTarget(item, target.target)
        : item.qualification?.target === target.target && item.qualification.ref === target.ref && item.qualification.type === target.type));
    return evidence ? {allowed: true, reason: 'Verified local dependency', evidence}
        : {allowed: false, reason: 'No verified local dependency covers this producer route'};
}

export function checkProjectDocumentation(project, {self, githubOwner}, documents = []) {
    const root = fs.realpathSync(project);
    const dependencies = projectDependencies(root, {githubOwner});
    const scoped = documents.length ? documents : execFileSync('git', ['-C', root, 'ls-files', '-z', '--cached', '--others',
        '--exclude-standard', '--', '*.md'], {encoding: 'utf8', windowsHide: true}).split('\0').filter(activeDocumentation);
    const findings = [...new Set(scoped)].flatMap(document => {
        const file = localFile(root, document);
        if (!file && documents.length) throw new Error('Missing local document: ' + document);
        return file ? checkProjectReferences(fs.readFileSync(file, 'utf8'), {self, githubOwner, dependencies})
            .map(finding => ({document, ...finding})) : [];
    });
    if (!scoped.length) throw new Error('No active project documentation in ' + root);
    return {dependencies, unqualified: unqualifiedLibraryPairs(root, dependencies), findings};
}

function activeDocumentation(document) {
    return document && !/^(?:release|artifacts|archive|docs\/(?:history|archive))\//i.test(document)
        && (!document.includes('/') || /(?:^|\/)README\.md$/i.test(document) || /^docs\//.test(document));
}

export function checkProjectReferences(markdown, policy) {
    const origin = 'https://github.com/' + policy.githubOwner.toLowerCase() + '/';
    return markdown.split(/\r?\n/).flatMap((text, index) => {
        const matches = text.match(/https:\/\/github\.com\/[^\s<>\"')\]\x60]+/gi) ?? [];
        const failures = matches.filter(link => link.toLowerCase().startsWith(origin)).flatMap(link => {
            const owner = repository(link.slice(origin.length).split(/[/?#]/, 1)[0]);
            if (!/^(?:atf_j\d+|atf_cs\d*|atf_ai)$/.test(owner)) return [];
            const verdict = decideProjectReference(link, policy);
            return verdict.allowed ? [] : [{line: index + 1, destination: link, reason: verdict.reason}];
        });
        if (/(?:\.\.[/\\])+atf[_-](?:j\d+|cs\d*|ai)[/\\]/i.test(text)) {
            failures.push({line: index + 1, reason: 'A project reference cannot require a sibling checkout'});
        }
        return failures;
    });
}

if (typeof process !== 'undefined' && process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
    const [project, self, githubOwner, ...documents] = process.argv.slice(2);
    if (!project || !self || !githubOwner) throw new Error('Usage: project-references.mjs <project-root> <repository> <github-owner> [documents...]');
    const result = checkProjectDocumentation(project, {self, githubOwner}, documents);
    console.log(JSON.stringify(result, null, 2));
    if (result.findings.length) process.exitCode = 1;
}
