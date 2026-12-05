import fs from 'node:fs';
import path from 'node:path';
import {execFileSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';

const LEVELS = ['unit', 'component', 'integration', 'e2e'];
const HEADINGS = {
    en: ['Maven module', 'Unit', 'Component', 'Integration', 'E2E', 'Main verification boundary'],
    ro: ['Modul Maven', 'Unitar', 'Componentă', 'Integrare', 'E2E', 'Limită principală de verificare']
};
const ANCHOR = '<a id="detailed-module--test-level-matrix"></a>';
const YES = '✅';
const NO = '—';

function tableBody(markdown) {
    const source = markdown.replace(/<!--[^]*?-->/g, '').split(/\r?\n/);
    const visible = [];
    let fence;
    for (const line of source) {
        const marker = /^\s*(\x60{3,}|~{3,})/.exec(line)?.[1];
        if (marker && !fence) fence = marker;
        else if (marker && fence && marker[0] === fence[0] && marker.length >= fence.length) fence = undefined;
        else if (!fence) visible.push(line);
    }
    const index = visible.indexOf(ANCHOR);
    if (index < 0 || index !== visible.lastIndexOf(ANCHOR)) throw new Error('Declare the visible test matrix anchor exactly once');
    const section = visible.slice(index + 1);
    const heading = section.findIndex(line => line.trim() && !/^<a id="[^"]+"><\/a>$/.test(line));
    if (!section[heading]?.startsWith('## ')) throw new Error('The testing matrix needs a visible heading');
    const content = section.slice(heading + 1);
    const start = content.findIndex(line => line.startsWith('|'));
    if (start < 0 || content.slice(0, start).some(line => /^## /.test(line))) throw new Error('Missing test matrix table');
    const end = content.slice(start).findIndex(line => !line.startsWith('|'));
    return content.slice(start, end < 0 ? undefined : start + end).map(line => line.split('|').slice(1, -1).map(cell => cell.trim()));
}

function title(cell) {
    const plain = /^\x60([\w./-]+)\x60$/.exec(cell);
    if (plain) return {id: plain[1]};
    const link = /^\[\x60([\w./-]+)\x60\]\(([^)]+)\)$/.exec(cell);
    if (!link) throw new Error('Use an explicit module identifier: ' + cell);
    return {id: link[1], route: link[2]};
}

/** The local native inventory is the oracle for these cells. */
export function checkTestLevelMatrix(markdown, inventory, language = 'en', headings = HEADINGS[language]) {
    const expected = new Map(Object.entries(inventory));
    if (!expected.size || !headings || headings.length !== 6) throw new Error('Declare a local module inventory and six table headings');
    const [header, separator, ...rows] = tableBody(markdown);
    if (header?.join('\t') !== headings.join('\t')) throw new Error('The test matrix must retain its six labeled columns');
    if (separator?.length !== headings.length || separator.some(cell => !/^:?-{3,}:?$/.test(cell))) throw new Error('Invalid test matrix separator');
    const seen = new Set();
    const findings = [];
    for (const row of rows) {
        if (row.length !== headings.length || !row[5]) throw new Error('Each module needs four levels and its verification boundary');
        const {id, route} = title(row[0]);
        if (seen.has(id)) findings.push('Duplicate module: ' + id);
        seen.add(id);
        const facts = expected.get(id);
        if (!facts) {
            findings.push('Module is not in the native inventory: ' + id);
            continue;
        }
        if (facts.route && route !== facts.route) findings.push('Module documentation route differs: ' + id);
        const actual = LEVELS.filter((level, index) => {
            const marker = row[index + 1];
            if (marker !== YES && marker !== NO) findings.push('Invalid marker: ' + id + ' / ' + level);
            return marker === YES;
        });
        if (LEVELS.filter(level => facts.levels.includes(level)).join(',') !== actual.join(',')) {
            findings.push('Levels differ: ' + id + ' / expected ' + facts.levels.join(', ') + ' / documented ' + actual.join(', '));
        }
    }
    for (const id of expected.keys()) if (!seen.has(id)) findings.push('Missing module: ' + id);
    return findings;
}

function escape(text) {
    return text.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#39;');
}

function renderBoundary(text) {
    const labels = text.replace(/\[([^\]\n]+)\]\([^)\s]+\)/g, '$1');
    return escape(labels).replace(/\x60([^\x60\n]+)\x60/g, '<code>$1</code>');
}

/** Produces a standalone, readable projection without JavaScript or remote assets. */
export function renderTestLevelMatrix(markdown, inventory, language = 'en', headings = HEADINGS[language]) {
    const findings = checkTestLevelMatrix(markdown, inventory, language, headings);
    if (findings.length) throw new Error(findings.join('\n'));
    const [, , ...rows] = tableBody(markdown);
    const caption = language === 'ro' ? 'Matrice detaliată modul × nivel de testare' : 'Detailed module × test level matrix';
    const labels = language === 'ro' ? ['Declarat', 'Absent'] : ['Declared', 'Absent'];
    const headers = headings.map(cell => '<th scope="col">' + escape(cell) + '</th>').join('');
    const body = rows.map(([module, ...cells]) => {
        const id = title(module).id;
        const values = cells.slice(0, 4).map(cell => '<td><span aria-label="' + labels[cell === YES ? 0 : 1] + '">' + cell + '</span></td>');
        return '<tr><th scope="row"><code>' + escape(id) + '</code></th>' + values.join('') + '<td>' + renderBoundary(cells[4]) + '</td></tr>';
    }).join('\n');
    return '<!doctype html>\n<html lang="' + escape(language) + '"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">'
        + '<title>' + caption + '</title><style>body{margin:2rem;font:1rem/1.5 system-ui;color:#17233a;background:#f8fafc}'
        + 'main{max-width:76rem;margin:auto;overflow:auto}table{border-collapse:collapse;width:100%;background:white}'
        + 'caption{text-align:left;font-size:1.55rem;font-weight:650;margin-bottom:1rem}th,td{text-align:left;padding:.65rem .8rem;border-bottom:1px solid #d5dfec}'
        + 'thead{background:#e8eff9}td:nth-child(n+2):nth-child(-n+5){text-align:center}</style></head><body><main><table><caption>'
        + caption + '</caption><thead><tr>' + headers + '</tr></thead><tbody>\n' + body + '\n</tbody></table></main></body></html>\n';
}

function localMatrixFile(root, relative) {
    if (typeof relative !== 'string' || relative.split('/').some(part => part === '..' || part === '' || !/^[\w.-]+$/.test(part))) {
        throw new Error('Declare a relative matrix path: ' + relative);
    }
    const file = fs.realpathSync(path.join(root, relative));
    if (!file.startsWith(root + path.sep) || !fs.statSync(file).isFile()) throw new Error('Invalid matrix file: ' + relative);
    return file;
}

/** Maps documented levels to executable witnesses owned by the native reactor. */
export function qualifyNativeMatrix(projectRoot) {
    const root = fs.realpathSync(projectRoot);
    const profile = JSON.parse(fs.readFileSync(localMatrixFile(root, 'config/atf-native-test-matrix.json'), 'utf8'));
    const guide = localMatrixFile(root, profile.guide);
    const modules = Object.keys(profile.modules ?? {});
    if (!modules.length || modules.some(name => !/^[\w.-]+$/.test(name))) throw new Error('Declare actual Maven module identifiers');
    if (!['en', 'ro'].includes(profile.language)) throw new Error('Declare the matrix language');
    const requests = [['reactor', modules.join(','), '', '', '']];
    for (const [module, source] of Object.entries(profile.sharedSources ?? {})) {
        if (!modules.includes(module)) throw new Error('Shared source without a module: ' + module);
        if (typeof source !== 'string' || !/^[\w.-]+(?:\/[\w.-]+)*$/.test(source)) throw new Error('Declare a relative shared source root');
        if (source.split('/').includes('..')) throw new Error('Shared source must stay inside the project');
        requests.push(['shared', module, source, '', '']);
    }
    const inventory = Object.fromEntries(modules.map(module => {
        const proof = profile.modules[module];
        const levels = Object.keys(proof);
        if (new Set(Object.values(proof)).size !== levels.length) throw new Error('Each level needs its own native witness: ' + module);
        for (const level of levels) {
            if (!LEVELS.includes(level)) throw new Error('Unknown matrix level: ' + level);
            const selection = proof[level];
            if (typeof selection !== 'string' || /[\t\r\n]/.test(selection)) throw new Error('Invalid witness for ' + module);
            const [typeAndMethod, suite = '', extra] = selection.split('@');
            const [type, method = '', extraMethod] = typeAndMethod.split('#');
            if (extra !== undefined || extraMethod !== undefined) throw new Error('Invalid native selection: ' + selection);
            requests.push([suite ? 'testng' : 'junit', module, type, method, suite]);
        }
        const target = localMatrixFile(root, module + '/pom.xml');
        return [module, {levels, route: path.relative(path.dirname(guide), target).split(path.sep).join('/')}];
    }));
    const witness = fileURLToPath(new URL('./NativeMatrixWitness.java', import.meta.url));
    try {
        execFileSync('java', ['--source', '21', witness, root], {
            input: requests.map(fields => fields.join('\t')).join('\n') + '\n',
            cwd: root, encoding: 'utf8', windowsHide: true, timeout: 45000
        });
    } catch (error) {
        throw new Error('Native matrix witness failed: ' + (error.stderr?.trim() || error.message));
    }
    const source = fs.readFileSync(guide, 'utf8');
    const html = renderTestLevelMatrix(source, inventory, profile.language);
    return {modules: inventory, html};
}
