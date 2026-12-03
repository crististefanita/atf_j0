import assert from 'node:assert/strict';
import test from 'node:test';
import {readNodeTap, readSurefireXml} from './bundle/tools/evidence/native-test-reports.mjs';
import {nodeTestSummary, surefireSummary} from './bundle/tools/verify-atlas.mjs';

const tap = 'TAP version 13\n# Subtest: a \\# SKIP label\nok 1 -   a \\# SKIP label  \nnot ok 2 - rejected\n'
  + 'not ok 3 - interrupted\n  ---\n  failureType: \'cancelledByParent\'\n  ...\n'
  + 'ok 4 - deferred # SKIP reason\nnot ok 5 - later # TODO\n1..5\n'
  + '# tests 5\n# suites 0\n# pass 1\n# fail 1\n# cancelled 1\n# skipped 1\n# todo 1\n';
const xml = '<?xml version="1.0" encoding="UTF-8"?>'
  + '<testsuite xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:noNamespaceSchemaLocation="surefire.xsd"'
  + ' tests="4" failures="1" errors="1" skipped="1"><properties><property name="working" value="x&gt;y"/></properties>'
  + '<testcase classname="a&#46;Run" name="repeat &amp; current"><system-out><![CDATA[<failure/><testcase/>]]></system-out></testcase>'
  + '<testcase classname=\'a.Run\' name=\'repeat &amp; current\'><failure message="observed"/></testcase>'
  + '<testcase classname="a.Run" name="bad transport"><error><!-- not a testcase --></error></testcase>'
  + '<testcase classname="a.Run" name="deferred"><skipped/></testcase></testsuite>';

test('flat TAP reconciles every ordinal and preserves all native outcomes', () => {
  const cases = [
    {ordinal: 1, name: '  a # SKIP label  ', outcome: 'PASSED'},
    {ordinal: 2, name: 'rejected', outcome: 'FAILED'},
    {ordinal: 3, name: 'interrupted', outcome: 'CANCELLED'},
    {ordinal: 4, name: 'deferred', outcome: 'SKIPPED'},
    {ordinal: 5, name: 'later', outcome: 'TODO'},
  ];
  assert.deepEqual(readNodeTap(tap.replaceAll('\n', '\r\n')),
    {tests: 5, passed: 1, failed: 1, cancelled: 1, skipped: 1, todo: 1, points: cases});
  assert.deepEqual(nodeTestSummary(tap), {tests: 5, failures: 1, errors: 1, skipped: 2, status: 'FAILED'});
});

test('missing, forged or contradictory TAP points and diagnostics are rejected', () => {
  const footer = tap.slice(tap.indexOf('# tests'));
  for (const invalid of [
    footer, '1..5\n' + footer,
    tap.replace('1..5\n', ''), tap.replace('1..5\n', '1..5\n1..5\n'),
    tap.replace('ok 1 -', 'ok 0 -'), tap.replace('not ok 2 -', 'not ok 1 -'), tap.replace('not ok 2 -', 'not ok 7 -'),
    tap.replace('1..5\n', '1..4\n'), tap.replace('# fail 1\n', '# fail 0\n'), tap.replace('# fail 1\n', '# fail 1\n# fail 1\n'),
    tap.replace('cancelledByParent', 'testCodeFailure'), tap.replace('  ...\n', ''), tap.replace('# suites 0', '# suites 1'),
  ]) assert.throws(() => readNodeTap(invalid), {code: 'NATIVE-TAP'});
  assert.throws(() => nodeTestSummary(footer), {code: 'ATLAS-EVIDENCE'});
});

test('Surefire validates direct outcomes while retaining identical TestNG names as distinct invocations', () => {
  const testcases = [
    {occurrence: 1, className: 'a.Run', name: 'repeat & current', outcome: 'PASSED'},
    {occurrence: 2, className: 'a.Run', name: 'repeat & current', outcome: 'FAILED'},
    {occurrence: 3, className: 'a.Run', name: 'bad transport', outcome: 'ERROR'},
    {occurrence: 4, className: 'a.Run', name: 'deferred', outcome: 'SKIPPED'},
  ];
  assert.deepEqual(readSurefireXml(xml), {tests: 4, passed: 1, failures: 1, errors: 1, skipped: 1, testcases});
  assert.deepEqual(surefireSummary(xml), {tests: 4, failures: 1, errors: 1, skipped: 1, status: 'FAILED'});
  const legacy = '<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase name="legacy"/></testsuite>';
  assert.deepEqual(surefireSummary(legacy), {tests: 1, failures: 0, errors: 0, skipped: 0, status: 'PASSED'});
});

test('malformed structure, forged counters and ambiguous native XML outcomes fail closed', () => {
  for (const invalid of [
    xml.replace('failures="1"', 'failures="0"'), xml.replace('tests="4"', 'tests="4" tests="4"'),
    xml.replace('tests="4"', 'tests="9007199254740992"'), xml.replace('</testsuite>', '</bad>'),
    xml.replace('</testsuite>', ''), xml + '<testsuite/>', xml.replace('<testsuite ', '<wrong><testsuite ') + '</wrong>',
    xml.replace('<properties>', '<properties><testsuite/>'), xml.replace('<properties>', '<properties><testcase name="fake"/>'),
    xml.replace('<failure message="observed"/>', '<failure/><error/>'), xml.replace(/<error>.*?<\/error>/, '<system-out><![CDATA[<error/>]]></system-out>'),
    xml.replace('name="deferred"', 'name="&unknown;"'), xml.replace('name="deferred"', 'name="&#0;"'),
    xml.replace('name="deferred"', 'name="x" bad:attribute="1"'), xml.replace('<!-- not a testcase -->', '<!-- a -- b -->'),
    xml.replace('<testsuite ', '<!DOCTYPE testsuite><testsuite '),
  ]) assert.throws(() => readSurefireXml(invalid), {code: 'NATIVE-SUREFIRE'});
  assert.throws(() => surefireSummary(xml.replace('tests="4"', 'tests="3"')), {code: 'ATLAS-EVIDENCE'});
});

test('Surefire distinguishes final verdicts from retry metadata and rejects structural outcome aliases', () => {
  const withCase = (content, failures = 0) => '<testsuite tests="1" failures="' + failures
    + '" errors="0" skipped="0"><testcase classname="a.Run" name="retry">' + content + '</testcase></testsuite>';
  assert.equal(readSurefireXml(withCase(
    '<flakyFailure><stackTrace>original</stackTrace><system-out><![CDATA[<failure/>]]></system-out></flakyFailure>'
    + '<system-out>recovered</system-out>')).testcases[0].outcome, 'PASSED');
  assert.equal(readSurefireXml(withCase('<failure>first</failure><rerunError><stackTrace>retry</stackTrace></rerunError>', 1))
    .testcases[0].outcome, 'FAILED');
  for (const [body, failures] of [
    ['<system-out><failure/></system-out>', 0],
    ['<x:failure xmlns:x="urn:ghost"/>', 0],
    ['<failure xmlns="urn:ghost"/>', 0],
    ['<rerunFailure/>', 0],
    ['<flakyFailure/><failure/>', 1],
  ]) assert.throws(() => readSurefireXml(withCase(body, failures)), {code: 'NATIVE-SUREFIRE'});
});
