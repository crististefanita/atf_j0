import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';

const names = Object.freeze(['checkstyle.xml', 'pmd.xml']);
const packageSlot = '{{couplingPackage}}';
const javaKeywords = new Set(('abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null _').split(' '));
const identifier = /^[$_\p{ID_Start}][$\u200C\u200D\p{ID_Continue}]*$/u;
const lineEndings = text => text.replaceAll('\r\n', '\n');

/** Render the two reviewed advisory rule sets with an explicit project-owned PMD package. */
export function qualityProfile(couplingPackage) {
  if (typeof couplingPackage !== 'string' || !couplingPackage.split('.').every(
      part => identifier.test(part) && !javaKeywords.has(part))) {
    throw new Error('QUALITY-PACKAGE: supply the Java package reviewed by the project.');
  }
  const read = name => lineEndings(fs.readFileSync(new URL('./profiles/' + name, import.meta.url), 'utf8'));
  const pmd = read('pmd.xml.template').split(packageSlot);
  if (pmd.length !== 2) throw new Error('QUALITY-PROFILE: restore the single PMD package slot in the released template.');
  return Object.freeze({'checkstyle.xml': read('checkstyle.xml'), 'pmd.xml': pmd.join(couplingPackage)});
}

/** Compare materialized files while accepting either LF or CRLF checkout line endings. */
export function checkQualityProfile(directory, couplingPackage) {
  const expected = qualityProfile(couplingPackage);
  const findings = [];
  for (const name of names) {
    const file = path.join(directory, name);
    let actual;
    try {
      actual = lineEndings(fs.readFileSync(file, 'utf8'));
    } catch (error) {
      if (error.code !== 'ENOENT') throw error;
      findings.push({file: name, reason: 'missing', line: 1});
      continue;
    }
    if (actual === expected[name]) continue;
    const observed = actual.split('\n');
    const wanted = expected[name].split('\n');
    let index = 0;
    while (index < observed.length && index < wanted.length && observed[index] === wanted[index]) index++;
    findings.push({file: name, reason: 'different', line: index + 1});
  }
  return findings;
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const [action, directory, couplingPackage, ...extra] = process.argv.slice(2);
  if (!['check', 'emit'].includes(action) || !directory || !couplingPackage || extra.length) {
    throw new Error('Use check <configuration-directory> <package> or emit <new-directory> <package>.');
  }
  if (action === 'emit') {
    const profile = qualityProfile(couplingPackage);
    fs.mkdirSync(directory);
    for (const name of names) fs.writeFileSync(path.join(directory, name), profile[name], {flag: 'wx'});
  } else {
    const findings = checkQualityProfile(directory, couplingPackage);
    for (const item of findings) {
      console.error('QUALITY-PROFILE: %s:%d is %s. Compare the released profile for %s with the project configuration.', item.file, item.line, item.reason, couplingPackage);
    }
    if (findings.length) process.exitCode = 1;
    else console.log('Both quality profiles match the reviewed baseline for %s.', couplingPackage);
  }
}
