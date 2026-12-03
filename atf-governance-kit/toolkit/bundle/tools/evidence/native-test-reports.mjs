const MAX_REPORT_TEXT = 64 * 1024 * 1024;
const cancellationTypes = new Set(['cancelledByParent', 'testAborted', 'testTimeoutFailure']);
const tapFields = {tests: 'tests', pass: 'passed', fail: 'failed', cancelled: 'cancelled', skipped: 'skipped', todo: 'todo'};
const outcomes = {PASSED: 'passed', FAILED: 'failed', CANCELLED: 'cancelled', SKIPPED: 'skipped', TODO: 'todo'};

function nativeFailure(code, message) {
  return Object.assign(new Error(code + ': ' + message), {code});
}

function checkedText(value, fail) {
  if (typeof value !== 'string' || value.length === 0 || value.length > MAX_REPORT_TEXT
      || Buffer.byteLength(value, 'utf8') > MAX_REPORT_TEXT) {
    fail('Supply nonempty original report text within 64 MiB.');
  }
  return value.replace(/^\uFEFF/, '').replace(/\r\n?/g, '\n');
}

function integer(value, label, fail) {
  const count = Number(value);
  if (!/^\d+$/.test(value ?? '') || !Number.isSafeInteger(count)) {
    fail('Missing or invalid ' + label + ' counter.');
  }
  return count;
}

function tapPoint(match, fail) {
  const ordinal = integer(match[2], 'TAP ordinal', fail);
  const label = (match[3] ?? '').replace(/^-[ \t]/, '');
  const directive = /(?:^|[ \t])#[ \t]*(SKIP|TODO)(?:[ \t]+.*)?$/i.exec(label);
  const name = (directive ? label.slice(0, directive.index) : label).replace(/\\([\\#])/g, '$1');
  return {ordinal, name, outcome: directive ? directive[1].toUpperCase().replace(/^SKIP$/, 'SKIPPED')
    : match[1] === 'ok' ? 'PASSED' : 'FAILED'};
}

/** Reconcile one original flat Node TAP stream with its numbered plan and native footer. */
export function readNodeTap(value) {
  const fail = message => { throw nativeFailure('NATIVE-TAP', message); };
  const lines = checkedText(value, fail).split('\n');
  const points = [], footer = {};
  let plan, inDiagnostic = false, diagnosed = false, failureType, version = false;
  for (const line of lines) {
    if (inDiagnostic) {
      if (line === '  ...') {
        inDiagnostic = false;
        const point = points.at(-1);
        if (cancellationTypes.has(failureType) && point.outcome === 'FAILED') point.outcome = 'CANCELLED';
      } else {
        if (!line.startsWith('  ') || line === '  ---') fail('TAP diagnostics must end before the next record.');
        if (line.startsWith('  failureType:')) {
          const match = /^  failureType:[ \t]+(?:(['"])([\w-]+)\1|([\w-]+))[ \t]*$/.exec(line);
          if (!match || failureType !== undefined) fail('Malformed or repeated TAP failureType diagnostic.');
          failureType = match[2] ?? match[3];
        }
      }
      continue;
    }
    if (!line.trim()) continue;
    if (line === 'TAP version 13' && !version && plan === undefined && points.length === 0) {
      version = true;
      continue;
    }
    const match = /^(ok|not ok) ([1-9]\d*)(?:[ \t]+(.*))?$/.exec(line);
    if (match) {
      if (plan !== undefined) fail('TAP test points cannot appear after the flat plan.');
      const point = tapPoint(match, fail);
      if (point.ordinal !== points.length + 1) fail('TAP test point ordinals must be contiguous and unique.');
      points.push(point);
      diagnosed = false;
      failureType = undefined;
      continue;
    }
    if (line === '  ---' && points.length && plan === undefined && !diagnosed) {
      diagnosed = true;
      inDiagnostic = true;
      continue;
    }
    const declared = /^1\.\.(\d+)(?:[ \t]+#[ \t]*SKIP(?:[ \t].*)?)?[ \t]*$/i.exec(line);
    if (declared) {
      if (plan !== undefined) fail('Expected exactly one flat TAP plan.');
      plan = integer(declared[1], 'TAP plan', fail);
      if (plan !== points.length || (plan !== 0 && /#/.test(line))) {
        fail('The TAP plan must match the numbered flat testcase outcomes.');
      }
      continue;
    }
    if (line.startsWith('#')) {
      if (plan === undefined) continue;
      const field = /^#\s*(tests|pass|fail|cancelled|skipped|todo|suites)\b(.*)$/.exec(line);
      if (!field) continue;
      const key = tapFields[field[1]] ?? 'suites';
      if (Object.hasOwn(footer, key)) fail('Repeated TAP footer counter: ' + field[1] + '.');
      footer[key] = integer(field[2].trim(), 'TAP ' + field[1], fail);
      continue;
    }
    fail('Unexpected TAP record outside the flat test stream.');
  }
  if (inDiagnostic || plan === undefined) fail('The flat testcase outcomes require one complete TAP plan.');
  if (footer.suites !== undefined && footer.suites !== 0) fail('Nested TAP suites are outside the flat report contract.');
  const counts = {tests: points.length, passed: 0, failed: 0, cancelled: 0, skipped: 0, todo: 0};
  points.forEach(test => counts[outcomes[test.outcome]]++);
  for (const key of Object.keys(counts)) {
    if (!Object.hasOwn(footer, key) || footer[key] !== counts[key]) {
      fail('TAP footer ' + key + ' differs from the flat testcase outcomes.');
    }
  }
  return {...counts, points};
}

const badRawXml = /[\u0000-\u0008\u000B\u000C\u000E-\u001F\uD800-\uDFFF\uFFFE\uFFFF]/u;
const xmlWhitespace = /^[\t\n ]*$/;
const predefined = new Map([['amp', '&'], ['lt', '<'], ['gt', '>'], ['quot', '"'], ['apos', "'"]]);
const xmlName = '[A-Za-z_][A-Za-z0-9_.-]*(?::[A-Za-z_][A-Za-z0-9_.-]*)?';
const xmlNamespace = 'http://www.w3.org/XML/1998/namespace';
const xmlnsNamespace = 'http://www.w3.org/2000/xmlns/';
const terminal = new Map([['failure', 'FAILED'], ['error', 'ERROR'], ['skipped', 'SKIPPED']]);
const reruns = new Set(['rerunFailure', 'rerunError']);
const flakes = new Set(['flakyFailure', 'flakyError']);
const junitOutcomes = {PASSED: 'passed', FAILED: 'failures', ERROR: 'errors', SKIPPED: 'skipped'};

function xmlText(value, fail) {
  return value.replace(/&([^; \t\n<&]+);|&/g, (entity, name) => {
    if (predefined.has(name)) return predefined.get(name);
    if (!/^#(?:\d+|x[\da-fA-F]+)$/.test(name ?? '')) fail('Unsupported or invalid XML entity: ' + entity + '.');
    const point = name[1] === 'x' ? Number.parseInt(name.slice(2), 16) : Number(name.slice(1));
    if (!Number.isInteger(point) || point > 0x10ffff || badRawXml.test(String.fromCodePoint(point))) {
      fail('Invalid XML character reference: ' + entity + '.');
    }
    return String.fromCodePoint(point);
  });
}

function qualifiedName(name, namespaces, fail) {
  const parts = name.split(':');
  if (parts.length === 1) return ['', name];
  const namespace = namespaces.get(parts[0]);
  if (!namespace || parts[0] === 'xmlns') fail('Unbound XML prefix in ' + name + '.');
  return [namespace, parts[1]];
}

function xmlNamespaces(attributes, parent, fail) {
  const declarations = [...attributes].filter(([name]) => name === 'xmlns' || name.startsWith('xmlns:'));
  const namespaces = declarations.length ? new Map(parent) : parent;
  for (const [name, value] of declarations) {
    const prefix = name === 'xmlns' ? '' : name.slice(6);
    if (prefix === 'xmlns' || value === xmlnsNamespace || (prefix === 'xml') !== (value === xmlNamespace)
        || (prefix && !value)) fail('Invalid XML namespace declaration: ' + name + '.');
    namespaces.set(prefix, value);
  }
  const expanded = new Set();
  for (const name of attributes.keys()) {
    if (name === 'xmlns' || name.startsWith('xmlns:')) continue;
    const key = qualifiedName(name, namespaces, fail).join('\u0000');
    if (expanded.has(key)) fail('Ambiguous repeated XML attribute: ' + name + '.');
    expanded.add(key);
  }
  return namespaces;
}

function suiteXml(text, fail) {
  const opening = new RegExp('<(' + xmlName + ')', 'y');
  const closing = new RegExp('</(' + xmlName + ')[\\t\\n ]*>', 'y');
  const attribute = new RegExp('(' + xmlName + ')[\\t\\n ]*=[\\t\\n ]*([\\x22\\x27])', 'y');
  const whitespace = /[\t\n ]*/y;
  const stack = [], testcases = [];
  const initialNamespaces = new Map([['xml', xmlNamespace]]);
  let cursor = 0, header;
  const at = pattern => { pattern.lastIndex = cursor; return pattern.exec(text); };
  const section = (start, end) => {
    const from = cursor + start.length, until = text.indexOf(end, from);
    if (until < 0) fail('Unclosed XML section: ' + start + '.');
    cursor = until + end.length;
    return text.slice(from, until);
  };
  const finishTestcase = node => {
    const state = node.testcase?.outcome;
    if ((node.flaky && state !== 'PASSED') || (node.rerun && !['FAILED', 'ERROR'].includes(state))) {
      fail('Surefire retry metadata differs from the native testcase outcome.');
    }
  };
  while (cursor < text.length) {
    const parent = stack.at(-1);
    if (text[cursor] !== '<') {
      const stop = text.indexOf('<', cursor), next = stop < 0 ? text.length : stop;
      const content = text.slice(cursor, next);
      if (!parent || parent.name === 'testsuite' || parent.testcase) {
        if (!xmlWhitespace.test(content)) fail('Unexpected text outside an XML diagnostic element.');
      } else {
        if (content.includes(']]>')) fail('Invalid XML text containing a CDATA terminator.');
        xmlText(content, fail);
      }
      cursor = next;
    } else if (text.startsWith('<!--', cursor)) {
      const comment = section('<!--', '-->');
      if (comment.includes('--') || comment.endsWith('-')) fail('Malformed XML comment.');
    } else if (text.startsWith('<?', cursor)) {
      const position = cursor, instruction = section('<?', '?>');
      if (!/^[A-Za-z_][\w:.-]*(?:[\t\n ]|$)/.test(instruction)) fail('Malformed XML processing instruction.');
      if (/^xml(?:[\t\n ]|$)/i.test(instruction)
          && (position !== 0 || !/^xml[\t\n ]+version[\t\n ]*=[\t\n ]*(?:"1\.0"|'1\.0')(?:[\t\n ]+encoding[\t\n ]*=[\t\n ]*(?:"[Uu][Tt][Ff]-8"|'[Uu][Tt][Ff]-8'))?(?:[\t\n ]+standalone[\t\n ]*=[\t\n ]*(?:"(?:yes|no)"|'(?:yes|no)'))?[\t\n ]*$/.test(instruction))) {
        fail('Invalid or misplaced UTF-8 XML declaration.');
      }
    } else if (text.startsWith('<![CDATA[', cursor)) {
      if (!parent || parent.name === 'testsuite' || parent.testcase) fail('CDATA must belong to an XML diagnostic element.');
      section('<![CDATA[', ']]>');
    } else if (text.startsWith('</', cursor)) {
      const tag = at(closing);
      if (!tag || parent?.name !== tag[1]) fail('Unmatched XML closing element.');
      finishTestcase(stack.pop());
      cursor = closing.lastIndex;
    } else {
      const tag = at(opening);
      if (!tag) fail('Unsupported XML declaration or malformed element. Document types and external entities are forbidden.');
      const name = tag[1], attributes = new Map();
      cursor = opening.lastIndex;
      let empty;
      for (;;) {
        const space = at(whitespace)[0].length;
        cursor += space;
        if (text.startsWith('/>', cursor) || text[cursor] === '>') {
          empty = text[cursor] === '/';
          cursor += empty ? 2 : 1;
          break;
        }
        const item = space && at(attribute);
        if (!item) fail('Malformed XML attribute or missing attribute separator.');
        if (attributes.has(item[1])) fail('Ambiguous repeated XML attribute: ' + item[1] + '.');
        cursor = attribute.lastIndex;
        const end = text.indexOf(item[2], cursor);
        if (end < 0 || text.slice(cursor, end).includes('<')) fail('Unclosed or malformed XML attribute.');
        attributes.set(item[1], xmlText(text.slice(cursor, end).replace(/[\t\n]/g, ' '), fail));
        cursor = end + 1;
      }
      const namespaces = xmlNamespaces(attributes, parent?.namespaces ?? initialNamespaces, fail);
      qualifiedName(name, namespaces, fail);
      const unqualified = !name.includes(':') && !namespaces.get('');
      const local = name.split(':').at(-1);
      const node = {name, namespaces};
      if (!parent) {
        if (header || name !== 'testsuite' || !unqualified) fail('Expected exactly one unqualified testsuite document root.');
        header = attributes;
      } else if (local === 'testsuite' || local === 'testsuites') {
        fail('A Surefire report requires one suite. Nested suites cannot supply native test evidence.');
      } else if (local === 'testcase') {
        if (!unqualified || stack.length !== 1) fail('A Surefire testcase must be an immediate unqualified suite child.');
        const title = attributes.get('name');
        if (!title?.trim()) fail('A native testcase needs a nonempty name.');
        node.testcase = {occurrence: testcases.length + 1, className: attributes.get('classname') ?? '', name: title, outcome: 'PASSED'};
        testcases.push(node.testcase);
      } else if (terminal.has(local) || reruns.has(local) || flakes.has(local)) {
        if (!unqualified || !parent.testcase) fail('A native outcome or retry must be an immediate unqualified testcase child.');
        if (reruns.has(local)) parent.rerun = true;
        else if (flakes.has(local)) parent.flaky = true;
        else {
          if (parent.testcase.outcome !== 'PASSED') fail('A native testcase has multiple terminal outcomes.');
          parent.testcase.outcome = terminal.get(local);
        }
      }
      if (!empty) stack.push(node);
    }
  }
  if (!header || stack.length) fail('The native XML suite root is absent or unclosed.');
  return {header, testcases};
}

/** Verify a Surefire suite and retain every direct testcase occurrence in the original order. */
export function readSurefireXml(value) {
  const fail = message => { throw nativeFailure('NATIVE-SUREFIRE', message); };
  const text = checkedText(value, fail);
  if (badRawXml.test(text)) fail('The native XML contains an invalid character.');
  const {header, testcases} = suiteXml(text, fail);
  const counts = {tests: testcases.length, passed: 0, failures: 0, errors: 0, skipped: 0};
  testcases.forEach(test => counts[junitOutcomes[test.outcome]]++);
  const reported = Object.fromEntries(['tests', 'failures', 'errors', 'skipped']
    .map(key => [key, integer(header.get(key), 'Surefire ' + key, fail)]));
  if (reported.failures + reported.errors + reported.skipped > reported.tests) {
    fail('Contradictory Surefire counters.');
  }
  if (Object.keys(reported).some(key => reported[key] !== counts[key])) {
    fail('Surefire counters differ from testcase outcomes.');
  }
  return {...counts, testcases};
}
