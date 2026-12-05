import {createHash} from 'node:crypto';
import {constants} from 'node:fs';
import {lstat, open, readdir, realpath} from 'node:fs/promises';
import path from 'node:path';

const options = {bigint: true};
const readOnly = constants.O_RDONLY | (constants.O_NOFOLLOW ?? 0) | (constants.O_NONBLOCK ?? 0);

function invalid(reason, relative) {
  return new Error('GOV-EVIDENCE-FILE: ' + reason + ' · ' + relative);
}

function portable(relative) {
  return typeof relative === 'string' && !/[\\:\u0000-\u001f]/u.test(relative)
    && relative.split('/').every(part => part && part !== '.' && part !== '..');
}

function sameEntry(first, last) {
  return first.dev === last.dev && first.ino === last.ino && first.size === last.size
    && first.mtimeNs === last.mtimeNs && first.ctimeNs === last.ctimeNs;
}

async function measure(file, relative, before) {
  const descriptor = await open(file, readOnly);
  try {
    const opened = await descriptor.stat(options);
    if (!opened.isFile() || !sameEntry(before, opened)) throw invalid('file changed before reading', relative);

    const hash = createHash('sha256');
    let bytes = 0;
    for await (const chunk of descriptor.createReadStream({autoClose: false})) {
      hash.update(chunk);
      bytes += chunk.length;
    }

    const after = await lstat(file, options);
    if (!after.isFile() || !sameEntry(opened, after) || !sameEntry(opened, await descriptor.stat(options))
      || !Number.isSafeInteger(bytes) || BigInt(bytes) !== opened.size) {
      throw invalid('file changed while reading', relative);
    }
    return {path: relative, bytes, sha256: hash.digest('hex')};
  } finally {
    await descriptor.close();
  }
}

/** Measure ordinary files under a caller-owned evidence root. Paths use portable slashes and ordinal order. */
export async function inventoryEvidence(root, {excludeFiles = []} = {}) {
  if (!Array.isArray(excludeFiles) || excludeFiles.some(relative => !portable(relative))) {
    throw invalid('expected literal relative file exclusions', '.');
  }
  const excluded = new Set(excludeFiles);
  const requested = path.resolve(root);
  const initial = await lstat(requested, options);
  if (!initial.isDirectory()) throw invalid('expected an ordinary evidence directory', '.');
  const canonical = await realpath(requested);
  if (!sameEntry(initial, await lstat(canonical, options))) throw invalid('evidence root changed', '.');

  const files = [];
  async function visit(directory, prefix, before) {
    if (await realpath(directory) !== directory) throw invalid('expected an ordinary directory', prefix || '.');
    for (const name of await readdir(directory)) {
      const relative = prefix ? prefix + '/' + name : name;
      if (!portable(relative)) throw invalid('path must be portable', relative);
      const file = path.join(directory, name);
      const info = await lstat(file, options);
      if (info.isDirectory()) {
        if (excluded.has(relative)) throw invalid('exclusion must name a file', relative);
        await visit(file, relative, info);
      } else if (!info.isFile() || await realpath(file) !== file) {
        throw invalid('expected an ordinary file', relative);
      } else if (!excluded.has(relative)) {
        files.push(await measure(file, relative, info));
      }
    }
    const after = await lstat(directory, options);
    if (!after.isDirectory() || !sameEntry(before, after)) throw invalid('directory changed while reading', prefix || '.');
  }
  await visit(canonical, '', initial);
  return files.sort((first, last) => first.path < last.path ? -1 : first.path > last.path ? 1 : 0);
}
