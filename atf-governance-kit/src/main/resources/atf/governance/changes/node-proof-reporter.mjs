import { isAbsolute, relative, resolve, sep } from 'node:path';

function ownedFile(data) {
  if (!data.file || !data.entryFile) return '';
  const entry = resolve(data.entryFile);
  if (resolve(data.file) !== entry) return '';
  const file = relative(process.cwd(), entry);
  return file && file !== '..' && !file.startsWith('..' + sep) && !isAbsolute(file)
    ? file.split(sep).join('/') : '';
}

export default async function* nodeProof(events) {
  const cases = [];
  const stamps = [];
  let summary;
  for await (const { type, data } of events) {
    if (type === 'test:stdout') {
      for (const line of data.message.split(/\r?\n/)) {
        const match = /^ATF_CHANGE_PROOF ([a-f0-9]{64})$/.exec(line);
        if (match) stamps.push({ file: ownedFile(data), stamp: match[1] });
      }
    } else if (type === 'test:summary' && !data.file) {
      if (summary) throw new Error('Expected one global node:test summary for the native proof.');
      summary = { success: data.success, counts: data.counts };
    } else if ((type === 'test:pass' || type === 'test:fail') && data.details?.type === 'test') {
      const error = data.details.error;
      const flat = data.nesting === 0 && data.skip === undefined && data.todo === undefined
        && data.details.attempt === undefined;
      const outcome = !flat ? 'unsupported' : type === 'test:pass' ? 'pass'
        : error?.failureType === 'testCodeFailure' ? 'failure' : 'unsupported';
      cases.push({
        file: ownedFile(data), name: data.name, outcome,
        message: outcome === 'failure' ? String(error.cause?.message ?? '') : ''
      });
    }
  }
  yield JSON.stringify({ schema: 'atf-node-test/1', stamps, cases, summary }) + '\n';
}
