import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {execFileSync} from 'node:child_process';
import {checkProjectDocumentation, checkProjectReferences, decideProjectReference, projectDependencies, unqualifiedLibraryPairs} from './bundle/tools/governance/project-references.mjs';
import {checkTestLevelMatrix, qualifyNativeMatrix, renderTestLevelMatrix} from './bundle/tools/governance/test-level-matrix.mjs';

const origin = 'https://github.com/example';
const commit = 'a'.repeat(40);
const cardRoute = origin + '/whist/blob/' + commit + '/app/card-table/README.md';

function fixture(t) {
    const root = fs.mkdtempSync(path.join(os.tmpdir(), 'atf-reference-policy-'));
    t.after(() => fs.rmSync(root, {recursive: true, force: true}));
    return {
        root,
        write(relative, data) {
            const file = path.join(root, relative);
            fs.mkdirSync(path.dirname(file), {recursive: true});
            fs.writeFileSync(file, typeof data === 'string' ? data : JSON.stringify(data));
            return createHash('sha256').update(fs.readFileSync(file)).digest('hex');
        }
    };
}

function core(result) {
    const stem = 'lib/atf-core-1.0-c6';
    const entry = {
        producer: 'atf_j0', coordinate: 'atf.api:atf-core:1.0-c6',
        binarySha256: result.write(stem + '.jar', 'core binary'),
        publishedPomSha256: result.write(stem + '.pom', 'core pom')
    };
    result.write('lib/library-provenance.json', {coreLibrary: entry, donor: 'whist', history: [{producer: 'atf_j7'}]});
    return stem;
}

function cards(result, qualification) {
    const prefix = 'application/ui-library/';
    const group = 'ro/cardtable/card-table-ui/0.3/card-table-ui-0.3';
    const files = ['.aar', '.pom'].map(ext => ({path: group + ext, sha256: result.write(prefix + group + ext, ext)}));
    result.write(prefix + 'provenance.json', {
        coordinate: 'ro.cardtable:card-table-ui:0.3', producer: 'whist', producerCommit: commit, qualification, files
    });
    return prefix + group + '.aar';
}

const dependencies = root => projectDependencies(root, {githubOwner: 'example'});
const policy = root => ({self: 'rentz', githubOwner: 'example', dependencies: dependencies(root)});

test('allows only the installed J0 library and ignores donors and archived records', t => {
    const result = fixture(t);
    const stem = core(result);
    const before = policy(result.root);
    assert.deepEqual(before.dependencies.map(item => item.owner), ['atf_j0']);
    assert.equal(decideProjectReference(origin + '/atf_j0/blob/main/atf-core/README.md', before).allowed, true);
    assert.equal(decideProjectReference(origin + '/atf_j0/blob/main/atf-reporting/README.md', before).allowed, false);
    assert.equal(decideProjectReference(origin + '/atf_j0/blob/main/README.md', before).allowed, false);
    assert.equal(decideProjectReference(cardRoute, before).allowed, false);
    assert.equal(decideProjectReference(origin + '/chess/blob/main/README.md', before).allowed, false);
    assert.equal(decideProjectReference(origin + '/rentz/blob/main/README.md', before).allowed, true);
    assert.equal(decideProjectReference(origin + '/rentz/releases/download/v1/Rentz.apk', before).allowed, true);
    assert.equal(decideProjectReference(origin + '/whist/releases/tag/v1', before).allowed, false);
    result.write(stem + '.jar', 'different byte sequence');
    assert.equal(dependencies(result.root).length, 0);
    assert.deepEqual(unqualifiedLibraryPairs(result.root, []), [{
        file: stem + '.jar', reason: 'No matching current producer and binary/POM hashes in local provenance'
    }]);
});

test('derives the exact immutable Card Table route and revokes it on a missing package', t => {
    const result = fixture(t);
    const binary = cards(result, cardRoute);
    const before = policy(result.root);
    assert.equal(before.dependencies[0].owner, 'atf_j4');
    assert.equal(decideProjectReference(cardRoute, before).allowed, true);
    assert.equal(decideProjectReference(cardRoute.replace(commit, 'main'), before).allowed, false);
    assert.equal(decideProjectReference(cardRoute.replace('app/card-table', 'docs'), before).allowed, false);
    fs.unlinkSync(path.join(result.root, binary));
    assert.equal(decideProjectReference(cardRoute, policy(result.root)).allowed, false);
});

test('an untracked catalog or package cannot grant a route in a Git checkout', t => {
    const result = fixture(t);
    const git = (...args) => execFileSync('git', ['-C', result.root, ...args], {windowsHide: true, stdio: 'ignore'});
    git('init', '--quiet');
    const stem = core(result);
    assert.deepEqual(dependencies(result.root), []);
    git('add', '--', 'lib/library-provenance.json', stem + '.pom');
    assert.deepEqual(dependencies(result.root), []);
    git('add', '--', stem + '.jar');
    assert.equal(dependencies(result.root).length, 1);
});

test('an installed archive with a local-only qualification grants no public destination', t => {
    const result = fixture(t);
    cards(result, 'C:/work/whist/app/card-table/README.md');
    assert.equal(policy(result.root).dependencies[0].owner, 'atf_j4');
    assert.equal(decideProjectReference(cardRoute, policy(result.root)).allowed, false);
});

test('reports peer links, malformed managed routes and checkout-specific commands', t => {
    const result = fixture(t);
    core(result);
    const foreign = origin + '/atf_j2/blob/master/docs/Testing.md';
    const badEncoding = origin + '/atf_j0/blob/main/atf-core/%ab/README.md';
    const input = '[Local](docs/testing.md)\n[Foreign](' + foreign + ')\n'
        + '<a href="' + badEncoding + '">unusable</a>\n~~~text\ncd ../atf_j4/whist-lab-app\n~~~';
    assert.deepEqual(checkProjectReferences(input, policy(result.root)).map(item => item.line), [2, 3, 5]);
});

const tick = String.fromCharCode(96);
const coreLink = '[' + tick + 'atf-core' + tick + '](../../atf-core/README.md)';
const matrix = '<a id="detailed-module--test-level-matrix"></a>\n\n## Detailed module × test level matrix\n\n'
    + '| Maven module | Unit | Component | Integration | E2E | Main verification boundary |\n|---|---|---|---|---|---|\n'
    + '| ' + coreLink + ' | ✅ | ✅ | — | — | Native contract & <evidence> |\n';
const facts = {'atf-core': {levels: ['unit', 'component'], route: '../../atf-core/README.md'}};

test('rejects changed declarations, duplicate entries and hidden sample matrices', () => {
    assert.deepEqual(checkTestLevelMatrix(matrix, facts), []);
    const alias = matrix.replace("</a>", "</a>\n<a id=\"matrice-locala\"></a>");
    assert.deepEqual(checkTestLevelMatrix(alias, facts), []);
    assert.ok(checkTestLevelMatrix(matrix.replace('✅', '—'), facts).some(item => item.startsWith('Levels differ')));
    assert.ok(checkTestLevelMatrix(matrix + matrix.trimEnd().split('\n').at(-1), facts).includes('Duplicate module: atf-core'));
    assert.ok(checkTestLevelMatrix(matrix.replace('../../atf-core/README.md', 'elsewhere.md'), facts).includes('Module documentation route differs: atf-core'));
    assert.throws(() => checkTestLevelMatrix('~~~markdown\n' + matrix + '\n~~~\n', facts), /visible test matrix anchor/);
    assert.throws(() => checkTestLevelMatrix('<!--\n' + matrix + '\n-->\n', facts), /visible test matrix anchor/);
});

test('renders a semantic standalone table with accessible levels and literal evidence', () => {
    const html = renderTestLevelMatrix(matrix, facts);
    assert.match(html, /<caption>Detailed module × test level matrix<\/caption>/);
    assert.match(html, /<th scope="row"><code>atf-core<\/code><\/th>/);
    assert.match(html, /aria-label="Declared"/);
    assert.match(html, /aria-label="Absent"/);
    assert.match(html, /Native contract &amp; &lt;evidence&gt;/);
    assert.doesNotMatch(html, /<script|<iframe|\bhttps?:/);
    assert.throws(() => renderTestLevelMatrix(matrix.replace('✅', '—'), facts), /Levels differ/);
});

test('qualifies an older source publication only with the indexed Gradle metadata and archive', t => {
    const result = fixture(t);
    const prefix = 'application/ui-library/';
    const stem = 'ro/cardtable/card-table-ui/0.1.7/card-table-ui-0.1.7';
    const files = ['.aar', '.pom', '-sources.jar'].map(ext => ({
        path: stem + ext, sha256: result.write(prefix + stem + ext, ext)
    }));
    const published = [files[0], files[2]].map(file => ({name: path.posix.basename(file.path), sha256: file.sha256}));
    const module = stem + '.module';
    files.push({path: module, sha256: result.write(prefix + module, {variants: [{files: published}]})});
    result.write(prefix + 'provenance.json', {
        coordinate: 'ro.cardtable:card-table-ui:0.1.7', producer: 'atf_j4', qualification: cardRoute,
        sourceQualification: {commit, javaFiles: 33}, files
    });
    assert.equal(decideProjectReference(cardRoute, policy(result.root)).allowed, true);
    result.write(prefix + stem + '-sources.jar', 'tampered sources');
    assert.equal(decideProjectReference(cardRoute, policy(result.root)).allowed, false);
});

test('native scope checks a new active page and leaves immutable historical catalogs intact', t => {
    const result = fixture(t);
    execFileSync('git', ['-C', result.root, 'init', '--quiet'], {windowsHide: true});
    result.write('docs/history/old.md', cardRoute);
    result.write('docs/active.md', cardRoute);
    result.write('README.md', origin + '/rentz/actions/runs/42');
    const outcome = checkProjectDocumentation(result.root, {self: 'rentz', githubOwner: 'example'});
    assert.deepEqual(outcome.findings.map(item => item.document), ['docs/active.md']);
});

test('standalone matrix preserves link labels and code without raw Markdown or markup', () => {
    const input = matrix.replace('Native contract', '[Independent](../../guide.md) ' + tick + 'source' + tick + ' <script>');
    const html = renderTestLevelMatrix(input, facts);
    assert.ok(html.includes('Independent <code>source</code> &lt;script&gt;'));
    assert.ok(!html.includes('../../guide.md'));
});

test('native matrix refuses a missing reactor member, disabled JUnit and an unselected TestNG class', t => {
    const example = fixture(t);
    const profile = {language: 'en', guide: 'docs/Testing.md', modules: {'atf-core': {unit: 'example.NativeTest#proof'}}};
    const state = () => example.write('config/atf-native-test-matrix.json', profile);
    const reactor = extra => example.write('pom.xml', '<project><modules><module>atf-core</module>' + extra + '</modules></project>');
    const file = 'atf-core/src/test/java/example/NativeTest.java';
    const jupiter = annotation => example.write(file, 'package example; import org.junit.jupiter.api.*; class NativeTest { '
        + annotation + ' @Test void proof() {} }');
    state();
    reactor('');
    example.write('atf-core/pom.xml', '<project/>');
    example.write('docs/Testing.md', matrix.replace('../../atf-core/README.md', '../atf-core/pom.xml').replace('✅ | ✅', '✅ | —'));
    jupiter('');
    assert.deepEqual(qualifyNativeMatrix(example.root).modules['atf-core'].levels, ['unit']);
    reactor('<module>extra</module>');
    assert.throws(() => qualifyNativeMatrix(example.root), /Native matrix modules/);
    reactor('');
    jupiter('@Disabled');
    assert.throws(() => qualifyNativeMatrix(example.root), /No executable junit/);

    profile.modules['atf-core'].unit = 'example.NativeTest#proof@local.xml';
    state();
    example.write(file, 'package example; import org.testng.annotations.Test; class NativeTest { @Test public void proof() {} }');
    const suite = 'atf-core/src/test/resources/suites/local.xml';
    example.write(suite, '<suite><test><classes><class name="example.OtherTest"/></classes></test></suite>');
    assert.throws(() => qualifyNativeMatrix(example.root), /is not selected/);
    example.write(suite, '<suite><test><classes><class name="example.NativeTest"/></classes></test></suite>');
    assert.deepEqual(qualifyNativeMatrix(example.root).modules['atf-core'].levels, ['unit']);
});
