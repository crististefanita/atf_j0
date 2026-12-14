import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, readFileSync, realpathSync, rmSync, symlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { retainReportArtifacts, verifyReportArtifacts } from './bundle/tools/governance/report-artifacts.mjs';

const profile = {
  schemaVersion: 1,
  outputs: [{ source: 'config/atf.properties', key: 'reports.directory' }],
  nativeSources: [{ directory: 'module/target/surefire-reports', kind: 'test-results' }]
};

function fixture(t) {
  const parent = realpathSync(tmpdir());
  const root = mkdtempSync(path.join(parent, 'atf-report-artifacts-'));
  t.after(() => {
    assert.equal(path.dirname(realpathSync(root)), parent);
    rmSync(root, { force: true, recursive: true });
  });
  const write = (name, value) => {
    const destination = path.join(root, name);
    mkdirSync(path.dirname(destination), { recursive: true });
    writeFileSync(destination, value);
  };
  const git = (...args) => execFileSync('git', args, { cwd: root, stdio: 'pipe' });
  git('init', '--quiet');
  git('-c', 'user.name=ATF test', '-c', 'user.email=atf@example.test', 'commit', '--quiet', '--allow-empty', '-m', 'Fixture');
  write('.gitignore', '/artifacts/runs/\n/artifacts/reports/*\n!/artifacts/reports/README.md\n');
  write('artifacts/README.md', '# Report ownership\n');
  write('config/atf-report-artifacts.json', JSON.stringify(profile));
  write('config/atf.properties', 'reports.directory=artifacts/reports\n');
  return { root, write };
}

test('checks the actual defaults and requires a visible catalog and ignored runs', t => {
  const { root, write } = fixture(t);
  assert.deepEqual(verifyReportArtifacts(root).outputs, ['artifacts/runs', 'artifacts/reports']);
  write('config/atf.properties', 'reports.directory=target/reports\n');
  assert.throws(() => verifyReportArtifacts(root), /must write under artifacts/);
  write('config/atf.properties', 'reports.directory=artifacts/../reports\n');
  assert.throws(() => verifyReportArtifacts(root), /project-relative path/);
  write('config/atf.properties', 'reports.directory=artifacts/reports\nreports.directory=artifacts/runs\n');
  assert.throws(() => verifyReportArtifacts(root), /exactly one reports.directory/);
  write('config/atf.properties', 'reports.directory=artifacts/runs\n');
  write('.gitignore', '/artifacts/\n');
  assert.throws(() => verifyReportArtifacts(root), /visible ownership guide/);
  write('.gitignore', '');
  assert.throws(() => verifyReportArtifacts(root), /Ignore generated reports/);
});

test('requires a project base for configuration-relative reporting settings', t => {
  const { root, write } = fixture(t);
  const config = { ...profile, outputs: [{ source: 'config/atf.yaml', key: 'outputDirectory', baseKey: 'outputDirectoryBase' }] };
  write('config/atf-report-artifacts.json', JSON.stringify(config));
  write('config/atf.yaml', 'outputDirectory: artifacts/reports\noutputDirectoryBase: config\n');
  assert.throws(() => verifyReportArtifacts(root), /must select the project root/);
  write('config/atf.yaml', 'outputDirectory: artifacts/reports\noutputDirectoryBase: project\n');
  assert.deepEqual(verifyReportArtifacts(root).outputs, ['artifacts/runs', 'artifacts/reports']);
});

test('refuses a linked report destination', t => {
  const { root } = fixture(t);
  mkdirSync(path.join(root, 'target'));
  symlinkSync(path.join(root, 'target'), path.join(root, 'artifacts/reports'), 'junction');
  assert.throws(() => verifyReportArtifacts(root), /ordinary project entry/);
});

test('retains the declared originals with provenance and rejects missing and repeated runs', t => {
  const { root, write } = fixture(t);
  assert.throws(() => retainReportArtifacts(root, 'run-one'), /No original reports/);
  const original = '<testsuite tests="1" failures="0"><testcase name="sample"/></testsuite>\n';
  write('module/target/surefire-reports/TEST-example.xml', original);
  write('module/target/unrelated.apk', 'excluded package');
  const { destination, manifest } = retainReportArtifacts(root, 'run-one');
  assert.equal(destination, path.join(root, 'artifacts/runs/run-one'));
  assert.equal(manifest.executionVerdict, 'NOT_INFERRED');
  assert.match(manifest.sourceRevision, /^[a-f0-9]{40}$/);
  assert.equal(manifest.files.length, 1);
  assert.equal(manifest.files[0].kind, 'test-results');
  assert.equal(readFileSync(path.join(destination, manifest.files[0].path), 'utf8'), original);
  assert.throws(() => retainReportArtifacts(root, 'run-one'), { code: 'EEXIST' });
});

test('collects only the report directory of a declared native run', t => {
  const { root, write } = fixture(t);
  write('config/atf-report-artifacts.json', JSON.stringify({ ...profile, nativeSources: [
    ...profile.nativeSources, { base: 'run', directory: 'reports', kind: 'test-results' }
  ] }));
  write('native-stage/reports/TEST-example.xml', '<testsuite/>');
  write('native-stage/delivery.apk', 'outside report scope');
  assert.throws(() => retainReportArtifacts(root, 'native'), /No original reports/);
  write('module/target/surefire-reports/TEST-other-run.xml', '<testsuite/>');
  const { manifest } = retainReportArtifacts(root, 'native', path.join(root, 'native-stage'));
  assert.deepEqual(manifest.files.map(item => path.basename(item.path)), ['TEST-example.xml']);
});
