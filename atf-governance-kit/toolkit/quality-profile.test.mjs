import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
import {qualityProfile, checkQualityProfile} from './bundle/tools/quality/rulesets.mjs';

const cli = fileURLToPath(new URL('./bundle/tools/quality/rulesets.mjs', import.meta.url));
function fixture(t) {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), 'atf-rulesets-'));
  t.after(() => fs.rmSync(directory, {force: true, recursive: true}));
  return directory;
}

test('the rule sets retain their discovery scope when only the project package changes', () => {
  const first = qualityProfile('sample.quality');
  const second = qualityProfile('org.registered');
  assert.equal(first['checkstyle.xml'], second['checkstyle.xml']);
  const names = [...first['checkstyle.xml'].matchAll(/<module name="([^"]+)"/g)].map(match => match[1]);
  assert.deepEqual(names, ['Checker', 'TreeWalker', 'AvoidStarImport', 'RedundantImport', 'UnusedImports',
    'OneStatementPerLine', 'NeedBraces', 'EmptyStatement', 'FallThrough', 'EqualsHashCode']);
  const categories = [...first['pmd.xml'].matchAll(/<rule ref="([^"]+)"/g)].map(match => match[1]);
  assert.deepEqual(categories, ['category/java/bestpractices.xml', 'category/java/design.xml',
    'category/java/design.xml/LoosePackageCoupling', 'category/java/errorprone.xml',
    'category/java/multithreading.xml', 'category/java/performance.xml']);
  assert.match(first['pmd.xml'], /<exclude name="LoosePackageCoupling"\/>/);
  assert.match(first['pmd.xml'], /name="packages" value="sample\.quality"/);
  assert.equal(first['pmd.xml'].replace('sample.quality', 'org.registered'), second['pmd.xml']);
  for (const invalid of ['', 'a..b', 'x.<rule>', 'x.class', ' x', 'x.', '9a']) {
    assert.throws(() => qualityProfile(invalid), /QUALITY-PACKAGE/);
  }
  assert.match(qualityProfile('org.règles')['pmd.xml'], /org\.règles/);
});

test('missing files, a lost check and a changed package each identify the file through repair', t => {
  const directory = fixture(t);
  const scope = 'org.quality';
  const files = qualityProfile(scope);
  assert.deepEqual(checkQualityProfile(directory, scope).map(f => [f.file,f.reason]),
    [['checkstyle.xml','missing'],['pmd.xml','missing']]);
  for (const [name,text] of Object.entries(files)) fs.writeFileSync(path.join(directory,name), text.replaceAll('\n','\r\n'));
  assert.deepEqual(checkQualityProfile(directory, scope), []);
  const name = 'checkstyle.xml';
  const line = files[name].split('\n').findIndex(s => s.includes('NeedBraces')) + 1;
  fs.writeFileSync(path.join(directory,name), files[name].replace('NeedBraces', 'OtherRule'));
  assert.deepEqual(checkQualityProfile(directory,scope), [{file:name, reason:'different', line}]);
  fs.writeFileSync(path.join(directory,name), files[name]);
  assert.deepEqual(checkQualityProfile(directory,'org.other').map(f => f.file), ['pmd.xml']);
  assert.deepEqual(checkQualityProfile(directory, scope), []);
});

test('the maintainer CLI emits into a new directory and checks the resulting files', t => {
  const directory = path.join(fixture(t), 'project configuration');
  const run = (action, pkg) => spawnSync(process.execPath,[cli,action,directory,pkg],{encoding:'utf8',windowsHide:true});
  assert.equal(run('emit','org.example').status, 0);
  assert.equal(run('check','org.example').status, 0);
  const rejected = run('check','org.different');
  assert.equal(rejected.status, 1);
  assert.match(rejected.stderr, /QUALITY-PROFILE: pmd\.xml:\d+ is different/);
  assert.notEqual(run('emit','other.project').status, 0);
  assert.equal(run('check','org.example').status, 0);
});
