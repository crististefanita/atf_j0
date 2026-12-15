import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { copyFileSync, mkdirSync, mkdtempSync, readFileSync, realpathSync, renameSync, rmSync, symlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { isLibraryAsset, libraryPathAllowed } from './bundle/tools/governance/library-layout-paths.mjs';
import { inspectLibraryLayout, producerSelectionFindings } from './bundle/tools/governance/library-layout.mjs';

const stem = 'lib/atf-example-1.0.0-x1';
const coordinate = 'atf.api:atf-example:1.0.0-x1';
const pom = '<project><groupId>atf.api</groupId><artifactId>atf-example</artifactId><version>1.0.0-x1</version></project>';
const properties = 'groupId=atf.api\nartifactId=atf-example\nversion=1.0.0-x1\n';

function fixture(t) {
  const parent = realpathSync(tmpdir());
  const root = mkdtempSync(path.join(parent, 'atf-lib-layout-'));
  t.after(() => {
    assert.equal(path.dirname(realpathSync(root)), parent);
    rmSync(root, { force: true, recursive: true });
  });
  const git = (...args) => execFileSync('git', args, { cwd: root, windowsHide: true, stdio: 'pipe' });
  git('init', '--quiet');
  const write = (name, value) => {
    const file = path.join(root, name);
    mkdirSync(path.dirname(file), { recursive: true });
    writeFileSync(file, value);
  };
  write('lib/README.md', '# Library catalog\n');
  git('add', '--', 'lib');
  const inspect = archiveCache => inspectLibraryLayout(root, archiveCache);
  function packageJar(embeddedPom = pom, embeddedProperties = properties) {
    const archiveRoot = path.join(root, 'fixture');
    const archive = path.join(root, stem + '.jar');
    const descriptor = 'fixture/META-INF/maven/atf.api/atf-example';
    write(descriptor + '/pom.xml', embeddedPom);
    write(descriptor + '/pom.properties', embeddedProperties);
    if (process.platform === 'win32') {
      execFileSync('tar.exe', ['-a', '-cf', archive.replace(/\.jar$/, '.zip'), '-C', archiveRoot, 'META-INF']);
      renameSync(archive.replace(/\.jar$/, '.zip'), archive);
    } else {
      execFileSync('zip', ['-q', '-r', archive, 'META-INF'], { cwd: archiveRoot });
    }
  }
  return { git, inspect, packageJar, root, write };
}

test('verifies runtime bytes and distinguishes classifier and toolkit artifacts', t => {
  const { git, inspect, packageJar, write } = fixture(t);
  packageJar();
  write(stem + '.pom', pom);
  write(stem + '-sources.jar', 'source classifier');
  write('config/atf-governance-tools/governance-tools.zip', 'distribution archive');
  write('config/atf-governance-tools/governance-tools-loader.mjs', 'distribution loader');
  write('lib/ignored.jar', 'a local file is not distribution');
  git('add', '--', stem + '.jar', stem + '.pom', stem + '-sources.jar', 'config');
  const verdict = inspect();
  assert.deepEqual(verdict.findings, []);
  assert.equal(verdict.pairs[0].coordinate, coordinate);
  assert.match(verdict.pairs[0].jarSha256, /^[0-9a-f]{64}$/);
  assert.deepEqual(verdict.classifiers, [{ path: stem + '-sources.jar', kind: 'sources', runtimeJar: stem + '.jar' }]);
  assert.deepEqual(verdict.toolkits, [{ archive: 'config/atf-governance-tools/governance-tools.zip',
    loader: 'config/atf-governance-tools/governance-tools-loader.mjs' }]);
});

test('rejects a missing pair member independently of the other files', t => {
  const { git, inspect, write } = fixture(t);
  write(stem + '.pom', pom);
  write('lib/atf-other-1.0.0-x2.jar', 'no POM');
  git('add', '--', 'lib');
  assert.deepEqual(inspect().findings.map(({ path, code }) => [path, code]), [
    [stem + '.pom', 'MISSING_JAR'], ['lib/atf-other-1.0.0-x2.jar', 'MISSING_POM']
  ]);
});

test('rejects a substituted adjacent POM with the correct filename', t => {
  const { git, inspect, packageJar, write } = fixture(t);
  const archiveCache = new Map();
  packageJar();
  write(stem + '.pom', pom);
  git('add', '--', 'lib');
  assert.deepEqual(inspect(archiveCache).findings, []);
  write(stem + '.pom', pom + '\n<!-- different file -->');
  assert.deepEqual(inspect(archiveCache).findings.map(finding => finding.code), ['EMBEDDED_POM']);
});

test('rejects a matching POM when the embedded coordinates use another version', t => {
  const { git, inspect, packageJar, write } = fixture(t);
  packageJar(pom, properties.replace('version=1.0.0-x1', 'version=1.0.0-x2'));
  write(stem + '.pom', pom);
  git('add', '--', 'lib');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['EMBEDDED_COORDINATE']);
});

test('rejects nested pairs even when they have valid matching names', t => {
  const { git, inspect, write } = fixture(t);
  write('lib/core/atf-example-1.0.0-x1.pom', pom);
  write('lib/core/atf-example-1.0.0-x1.jar', 'nested JAR');
  git('add', '--', 'lib');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['LIBRARY_PATH', 'LIBRARY_PATH']);
});

test('rejects an orphan sources archive and a toolkit with no loader', t => {
  const { git, inspect, write } = fixture(t);
  write(stem + '-sources.jar', 'no runtime pair');
  write('lib/atf-governance-tools.zip', 'no loader');
  git('add', '--', 'lib');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['ORPHAN_CLASSIFIER', 'TOOLKIT_PAIR']);
});

test('rejects an untracked or empty owner guide', t => {
  const { git, inspect, write } = fixture(t);
  git('rm', '--cached', '--', 'lib/README.md');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['LIBRARY_CATALOG']);
  write('lib/README.md', '');
  git('add', '--', 'lib/README.md');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['LIBRARY_CATALOG']);
});

test('rejects linked or missing checkout entries', t => {
  const { git, inspect, root, write } = fixture(t);
  write(stem + '.jar', 'required physical file');
  write(stem + '.pom', pom);
  git('add', '--', 'lib');
  rmSync(path.join(root, stem + '.jar'));
  mkdirSync(path.join(root, 'other'));
  symlinkSync(path.join(root, 'other'), path.join(root, stem + '.jar'), 'junction');
  assert.deepEqual(inspect().findings.map(finding => finding.code), ['LIBRARY_FILE', 'MISSING_JAR']);
});

test('producer layout admits the active pairs and toolkit and rejects copies kept only in history', () => {
  const current = { jar: stem + '.jar', pom: stem + '.pom' };
  const toolkit = { archive: 'lib/current-tools.zip', loader: 'lib/current-tools-loader.mjs' };
  const old = { jar: 'lib/atf-example-1.0.0-x0.jar', pom: 'lib/atf-example-1.0.0-x0.pom' };
  const oldToolkit = { archive: 'lib/old-tools.zip', loader: 'lib/old-tools-loader.mjs' };
  const active = { governanceLibrary: { ...current, dependencies: [], tools: toolkit },
    governanceLibraryHistory: [{ ...old, tools: oldToolkit }] };
  const inventory = { pairs: [current], toolkits: [toolkit], classifiers: [] };
  assert.deepEqual(producerSelectionFindings(active, inventory), []);
  assert.deepEqual(producerSelectionFindings(active, {
    ...inventory, pairs: [current, old], toolkits: [toolkit, oldToolkit]
  }).map(({ code, path }) => [code, path]), [
    ['UNSELECTED_ASSET', old.jar], ['UNSELECTED_ASSET', old.pom],
    ['UNSELECTED_ASSET', oldToolkit.archive], ['UNSELECTED_ASSET', oldToolkit.loader]
  ]);
});

test('producer layout requires the selected dependency and a valid active descriptor', () => {
  const current = { jar: stem + '.jar', pom: stem + '.pom' };
  const dependency = { jar: 'lib/atf-core-1.0.0-c6.jar', pom: 'lib/atf-core-1.0.0-c6.pom' };
  const toolkit = { archive: 'lib/current-tools.zip', loader: 'lib/current-tools-loader.mjs' };
  const inventory = { pairs: [current], toolkits: [toolkit], classifiers: [] };
  const active = { governanceLibrary: { ...current, dependencies: [dependency], tools: toolkit } };
  assert.deepEqual(producerSelectionFindings(active, inventory).map(({ code, path }) => [code, path]), [
    ['SELECTED_ASSET_MISSING', dependency.jar], ['SELECTED_ASSET_MISSING', dependency.pom]
  ]);
  assert.deepEqual(producerSelectionFindings(null, inventory).map(finding => finding.code), ['PRODUCER_SELECTION']);
});

test('admits a named family and rejects a second copy of the same coordinate or toolkit', t => {
  const { git, inspect, packageJar, root, write } = fixture(t);
  const family = 'lib/atf-example/';
  const grouped = family + path.posix.basename(stem);
  const kit = 'atf-governance-kit-1.0.0-g2-t5-tools';
  const toolkit = 'lib/atf-governance-kit/' + kit;
  packageJar();
  write(grouped + '.pom', pom);
  renameSync(path.join(root, stem + '.jar'), path.join(root, grouped + '.jar'));
  write(toolkit + '.zip', 'published toolkit');
  write(toolkit + '-loader.mjs', 'published loader');
  git('add', '--', 'lib');
  const organized = inspect();
  assert.deepEqual(organized.findings, []);
  assert.equal(organized.pairs[0].jar, grouped + '.jar');
  assert.equal(organized.toolkits[0].archive, toolkit + '.zip');

  copyFileSync(path.join(root, grouped + '.jar'), path.join(root, stem + '.jar'));
  write(stem + '.pom', pom);
  write('lib/' + kit + '.zip', 'published toolkit');
  write('lib/' + kit + '-loader.mjs', 'published loader');
  git('add', '--', 'lib');
  const repeated = inspect().findings;
  assert.equal(repeated.length, 2);
  assert.ok(repeated.every(finding => finding.code === 'DUPLICATE_PACKAGE'));
  assert.ok(repeated.some(finding => finding.path.endsWith('.jar')));
  assert.ok(repeated.some(finding => finding.path.endsWith('.zip')));
});

test('rejects split pairs and toolkit files in another package family', t => {
  const { git, inspect, packageJar, write } = fixture(t);
  packageJar();
  write('lib/atf-example/' + path.posix.basename(stem) + '.pom', pom);
  write('lib/atf-core/atf-governance-kit-1.0.0-g2-t5-tools.zip', 'wrong family');
  git('add', '--', 'lib');
  assert.deepEqual(inspect().findings.map(finding => finding.code).sort(),
    ['LIBRARY_PATH', 'MISSING_JAR', 'MISSING_POM']);
});

test('the configured governance bridge admits and validates only its own Maven family', () => {
  const directory = 'config/atf-governance-tools/';
  for (const suffix of ['.jar', '.pom']) {
    const bridge = directory + 'atf-governance-kit-1.0.0-g19' + suffix;
    assert.ok(isLibraryAsset(bridge));
    assert.ok(libraryPathAllowed(bridge));
  }
  assert.equal(libraryPathAllowed(directory + 'atf-core-1.0.0-c6.jar'), false);
});

test('a checkout with automatic CRLF preserves selected POM and loader bytes', t => {
  const { git, root, write } = fixture(t);
  const bytes = new Map([
    ['lib/atf-core-1.0.0-c6.pom', Buffer.from('<project>\r\n</project>\r\n')],
    ['lib/atf-governance-kit/atf-governance-kit-1.0.0-g20.pom', Buffer.from('<project>\n</project>\n')],
    ['lib/atf-governance-kit/atf-governance-kit-1.0.0-g2-t5-tools-loader.mjs', Buffer.from('export const loaded = true;\n')]
  ]);
  write('.gitattributes', readFileSync(new URL('../../.gitattributes', import.meta.url)));
  for (const [file, contents] of bytes) write(file, contents);
  git('-c', 'core.autocrlf=false', 'add', '--', '.gitattributes', 'lib');
  const checkout = path.join(root, 'checkout');
  mkdirSync(checkout);
  git('-c', 'core.autocrlf=true', 'checkout-index', '--prefix=' + checkout.replaceAll('\\', '/') + '/', '--', ...bytes.keys());
  for (const [file, expected] of bytes) {
    assert.deepEqual(readFileSync(path.join(checkout, file)), expected, file);
  }
});
