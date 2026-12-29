import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {fileURLToPath} from 'node:url';
import {packToolkit,storedZip} from './pack-toolkit.mjs';
import {loadToolkit,readToolkitArchive} from './tools-loader.mjs';
import {reviewSourceBoundDiagrams} from './bundle/atf-atlas/governance/diagrams/diagram-calibration.mjs';

const diagram = {id: 'request-outcome', kind: 'BEHAVIOR', title: 'Request decision', fit: true,
  reading: [['Decision', 'The service returns its decision.']], references: [], nodes: [], edges: []};
const measurements = {nodeOverlaps: 0, labelOverlaps: 0, labelNodeOverlaps: 0, routeHits: 0, clipped: 0,
  missingArrows: 0, missingBoundaryCues: 0, missingActionCues: 0};
const fittedMeasurements = {...measurements, horizontalOverflow: 0, smallText: 0};

test('diagram source calibration locates a foreign, missing or changed diagram', () => {
  const expected = [diagram];
  const observed = {...diagram, quality: fittedMeasurements};
  assert.deepEqual(reviewSourceBoundDiagrams(expected, [observed], {fitted: true}), []);
  const controls = [
    [[observed, {...observed, id: 'foreign-graph'}], /Unexpected diagram "foreign-graph" at position 2/],
    [[], /Missing diagram "request-outcome" at position 1/],
    [[{...observed, id: 'different-source'}], /Expected diagram "request-outcome".*observed "different-source"/],
    [[{...observed, reading: [['Decision', 'A different source relation']]}], /position 1 differs from its source projection in reading/],
    [[{...observed, references: ['another source']}], /position 1 differs from its source projection in references/],
  ];
  for (const [capture, expectedMessage] of controls) {
    const findings = reviewSourceBoundDiagrams(expected, capture, {fitted: true});
    assert.deepEqual(findings.map(({code}) => code), ['DIAGRAM_SOURCE']);
    assert.match(findings[0].observation, expectedMessage);
  }
});

test('matching source still needs native geometry for the selected presentation', () => {
  const expected = [diagram];
  const fitted = {...diagram, quality: fittedMeasurements};
  assert.deepEqual(reviewSourceBoundDiagrams(expected, [fitted], {fitted: true}), []);
  const geometry = reviewSourceBoundDiagrams(expected, [{...diagram, quality: measurements}], {fitted: true});
  assert.deepEqual(geometry.map(({code}) => code), ['DIAGRAM_GEOMETRY']);
  const absent = reviewSourceBoundDiagrams(expected, [null]);
  assert.deepEqual(absent.map(({code}) => code), ['DIAGRAM_SOURCE', 'DIAGRAM_GEOMETRY']);
  assert.match(absent[1].observation, /diagram at position 1 missing geometry measurements/);
});

const here=path.dirname(fileURLToPath(import.meta.url));
const hash=bytes=>createHash('sha256').update(bytes).digest('hex');
function fixture(t){
  const directory=fs.mkdtempSync(path.join(fs.realpathSync(os.tmpdir()),'governance-toolkit-'));
  t.after(()=>fs.rmSync(directory,{recursive:true,force:true}));
  const source=path.join(directory,'source'),project=path.join(directory,'consumer with spaces');
  fs.mkdirSync(path.join(source,'runtime'),{recursive:true});fs.mkdirSync(path.join(project,'lib'),{recursive:true});
  fs.copyFileSync(path.join(here,'bundle/runtime/context.mjs'),path.join(source,'runtime/context.mjs'));
  fs.writeFileSync(path.join(source,'engine.mjs'),"import {toolPolicy} from './runtime/context.mjs';\nexport const identity=()=>toolPolicy().projectRoot;\nexport const selected=()=>toolPolicy().subject;\nexport async function later(){await Promise.resolve();return toolPolicy().subject;}\n");
  const packed=packToolkit({sourceRoot:source,version:'1.0.0-g2'});
  const install=(archive=packed.archive,descriptor=packed.descriptor)=>{
    for(const file of [descriptor.archive,descriptor.loader])fs.mkdirSync(path.dirname(path.join(project,file)),{recursive:true});
    fs.writeFileSync(path.join(project,descriptor.archive),archive);
    fs.writeFileSync(path.join(project,descriptor.loader),packed.loader);
    return {...descriptor,archiveSha256:hash(archive)};
  };
  install();return {directory,source,project,packed,install};
}

test('tool archives are deterministic and load source-free-of-Java in a project with spaces',async t=>{
  const f=fixture(t),again=packToolkit({sourceRoot:f.source,version:'1.0.0-g2'});
  assert.deepEqual(again.archive,f.packed.archive);assert.equal(hash(again.loader),f.packed.descriptor.loaderSha256);
  const tools=await loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{subject:'project-one'}});
  const engine=await tools.load('engine.mjs');assert.equal(engine.selected(),'project-one');assert.equal(engine.identity(),fs.realpathSync(f.project));
  assert.equal(tools.manifest.files.length,2);assert.ok(tools.root.startsWith(path.join(f.project,'target/govtools/1.0.0-g2')));
  await assert.rejects(()=>tools.load('runtime/context.mjs'),/published tools entrypoint/);
});

test('profiles remain isolated across concurrent projects and asynchronous calls',async t=>{
  const f=fixture(t),first=await loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{subject:'first'}});
  const second=await loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{subject:'second'}});
  const a=await first.load('engine.mjs'),b=await second.load('engine.mjs');
  assert.deepEqual(await Promise.all([a.later(),b.later(),a.later()]),['first','second','first']);
});

test('archive and manifest pins fail before executable import and pass after exact repair',async t=>{
  const f=fixture(t),bad=Buffer.from(f.packed.archive);bad[30]^=1;
  fs.writeFileSync(path.join(f.project,f.packed.descriptor.archive),bad);
  await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{}}),/pinned identity/);
  f.install();await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor:{...f.packed.descriptor,manifestSha256:'0'.repeat(64)},profile:{}}),/manifest differs/);
  assert.ok(await loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{}}));
});

test('path traversal, extra entries and symlink modes are refused even with a matching ZIP digest',async t=>{
  const f=fixture(t);
  for(const name of ['../outside.mjs','/absolute.mjs','drive:stream','con.mjs','trailing./file.mjs','extra.mjs']){
    const files=readToolkitArchive(f.packed.archive);files.set(name,Buffer.from('export const unexpected=true;'));
    const archive=storedZip(files),descriptor=f.install(archive);
    await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor,profile:{}}),/GOV-TOOLS/);
  }
  const archive=Buffer.from(f.packed.archive),central=archive.readUInt32LE(archive.length-6);
  archive.writeUInt32LE((0o120777<<16)>>>0,central+38);
  const descriptor=f.install(archive);
  await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor,profile:{}}),/regular stored files/);
});

test('local and central member declarations must agree exactly',t=>{
  const f=fixture(t),archive=Buffer.from(f.packed.archive),end=archive.length-22,central=archive.readUInt32LE(end+16);
  archive.writeUInt32LE(1,central+42);
  assert.throws(()=>readToolkitArchive(archive),/partition/);
  const trailing=Buffer.concat([f.packed.archive,Buffer.from('unclaimed')]);
  assert.throws(()=>readToolkitArchive(trailing),/complete|volume|ZIP/);
});

test('extracted modified files and empty extra directories are rejected without rewriting them',async t=>{
  const f=fixture(t),tools=await loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{}}),file=path.join(tools.root,'engine.mjs');
  const original=fs.readFileSync(file);fs.writeFileSync(file,'export const changed=true;');
  await assert.rejects(()=>tools.load('engine.mjs'),/differs/);assert.equal(fs.readFileSync(file,'utf8'),'export const changed=true;');
  fs.writeFileSync(file,original);fs.mkdirSync(path.join(tools.root,'unclaimed'));
  await assert.rejects(()=>tools.load('engine.mjs'),/extra directory/);
  fs.rmdirSync(path.join(tools.root,'unclaimed'));assert.ok(await tools.load('engine.mjs'));
});

test('distribution and extraction junctions cannot redirect executable ownership',async t=>{
  const f=fixture(t),external=path.join(f.directory,'outside');fs.mkdirSync(external);
  fs.symlinkSync(external,path.join(f.project,'target'),'junction');
  await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor:f.packed.descriptor,profile:{}}),/ancestors cannot be links/);
  assert.deepEqual(fs.readdirSync(external),[]);
});

test('missing import closure and unqualified runtime declarations are actionable refusals',async t=>{
  const f=fixture(t);fs.appendFileSync(path.join(f.source,'engine.mjs'),"\nimport './missing.mjs';\n");
  assert.throws(()=>packToolkit({sourceRoot:f.source,version:'1.0.0-g2'}),/unresolved ESM closure/);
  assert.throws(()=>packToolkit({sourceRoot:f.source,version:'1.0.0-g2',qualifiedRuntime:'v0.0.0'}),/actual qualification runtime/);
  const files=readToolkitArchive(f.packed.archive),manifest=JSON.parse(files.get('manifest.json'));
  manifest.nodeRequirement='>=25.0.0 <26';const bytes=Buffer.from(JSON.stringify(manifest));files.set('manifest.json',bytes);
  const descriptor=f.install(storedZip(files),{...f.packed.descriptor,nodeRequirement:manifest.nodeRequirement,manifestSha256:hash(bytes)});
  await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor,profile:{}}),/outside the declared qualified runtime/);
});

test('the production bundle loads every declared engine and retains probe source for native inspection',async t=>{
  const f=fixture(t),packed=packToolkit({version:'1.0.0-g2'}),descriptor=f.install(packed.archive,packed.descriptor);
  const tools=await loadToolkit({projectRoot:f.project,descriptor,profile:{}});
  for(const entry of tools.manifest.entrypoints)assert.ok(await tools.load(entry),entry);
  assert.ok(tools.manifest.assets.includes('atf-atlas/assets/atlas.css'));
  assert.ok(tools.manifest.assets.includes('atf-atlas/assets/construction-extent.css'));
  assert.ok(tools.manifest.assets.includes('atf-atlas/knowledge/atlas-contracts.json'));
  assert.ok(!tools.manifest.files.some(file=>/\.test\.|\/fixtures\//.test(file.path)));
  const probes=await tools.load('atf-atlas/governance/evidence/extent.mjs');
  assert.match(probes.constructionExtentProbe.toString(),/document\.querySelector/);
  assert.doesNotMatch(probes.constructionExtentProbe.toString(),/policies\.run/);
  const knowledge=await tools.load('tools/atlas/analysis/atlas-knowledge.mjs');
  assert.ok(knowledge.loadAtlasKnowledge().records.length>0);
  assert.equal(fs.existsSync(path.join(f.project,'atf-atlas')),false);
});

test('documentation rendering inventories are profiled, nonempty and tested through repair',async t=>{
  const f=fixture(t),packed=packToolkit({version:'1.0.0-g2'}),descriptor=f.install(packed.archive,packed.descriptor);
  const empty=await loadToolkit({projectRoot:f.project,descriptor,profile:{readme:{modules:[],editions:[],widths:[]}}});
  const rejected=await empty.load('atf-governance/tools/readme-rendering.mjs');
  assert.throws(()=>rejected.reviewReadmeRendering({}),/GOV-TOOLS-PROFILE/);
  const profile={readme:{modules:['component'],editions:['DOC'],widths:[800],packageDisclosureExemptions:[],owner:'docs/Policy.md'}};
  const tools=await loadToolkit({projectRoot:f.project,descriptor,profile}),engine=await tools.load('atf-governance/tools/readme-rendering.mjs');
  const source='```mermaid\nflowchart LR\nA["Alpha"] --> B["Beta"] --> C["Gamma"]\n```\n',sourceSha256=hash(source),htmlSha256='c'.repeat(64),inputsSha256='b'.repeat(64);
  const assets=[{name:'renderer',sha256:'a'.repeat(64)},{name:'style',sha256:'d'.repeat(64)}],rendererSha256=engine.rendererFingerprint(assets);
  const inputs={schemaVersion:2,assets,rendererSha256,pages:[{module:'component',edition:'DOC',sourceSha256,htmlSha256}]};
  const page={name:'DOC-component',width:800,sourceSha256,htmlSha256,domSourceSha256:sourceSha256,errors:[],closed:{details:1,open:0,packageAnchors:1,packageNotesOpen:false,pageOverflow:0},expanded:{pageOverflow:0,sections:[{}]},
    diagrams:[{width:600,height:100,containerWidth:700,overflow:0,nodes:3,labels:['Alpha','Beta','Gamma'].map(text=>({text,font:14,left:1,top:1,right:90,bottom:18}))}],tables:[{width:600,overflow:0,cells:[{text:'Owner',width:100,height:20,overflow:0}]}]};
  const capture={schemaVersion:2,browser:'Synthetic component input; no browser execution',inputsSha256,rendererSha256,pages:[page]},documents={'DOC-component':source};
  assert.equal(engine.reviewReadmeRendering({inputs,capture,documents,inputsSha256}).status,'PASSED');
  assert.equal(engine.reviewReadmeRendering({inputs,capture:{...capture,pages:[]},documents,inputsSha256}).status,'FAILED');
  assert.equal(engine.reviewReadmeRendering({inputs,capture,documents,inputsSha256}).status,'PASSED');
});

test('independent tool revisions reject a copied facade and admit the actual stable shared bindings',async t=>{
  const f=fixture(t),packed=packToolkit({sourceRoot:f.source,version:'1.0.0-g2-t2'}),descriptor=f.install(packed.archive,packed.descriptor);
  const tools=await loadToolkit({projectRoot:f.project,descriptor,profile:{subject:'owned-subject'}}),engine=await tools.load('engine.mjs');
  assert.equal(tools.manifest.version,'1.0.0-g2-t2');
  assert.strictEqual(await tools.load('engine.mjs'),engine);
  assert.equal(engine.selected(),'owned-subject');
  const copied={...engine,selected:()=> 'owned-subject'};
  await assert.rejects(()=>tools.verifyFacade('engine.mjs',copied),/GOV-TOOLS-DELEGATION/);
  assert.equal((await tools.verifyFacade('engine.mjs',engine)).status,'ADMITTED');
  await assert.rejects(()=>tools.verifyFacade('engine.mjs',{}),/GOV-TOOLS-DELEGATION/);
  await assert.rejects(()=>tools.verifyFacade('engine.mjs',{unknown:engine.selected}),/GOV-TOOLS-DELEGATION/);
  assert.throws(()=>packToolkit({sourceRoot:f.source,version:'1.0.0-g2-t0'}),/immutable version/);
  await assert.rejects(()=>loadToolkit({projectRoot:f.project,descriptor:{...descriptor,version:'1.0.0-g2-t0'},profile:{}}),/pinned tools descriptor/);
});

test('publication profiles preserve the strict default and isolate separately owned run evidence',async t=>{
  const f=fixture(t),packed=packToolkit({version:'1.0.0-g2-t2'}),descriptor=f.install(packed.archive,packed.descriptor);
  const artifactRoot=path.join(f.project,'artifacts');fs.mkdirSync(path.join(artifactRoot,'reports'),{recursive:true});
  fs.writeFileSync(path.join(artifactRoot,'README.md'),'Artifacts');fs.writeFileSync(path.join(artifactRoot,'reports/README.md'),'Reports');
  const strict=await (await loadToolkit({projectRoot:f.project,descriptor,profile:{}})).load('tools/publication/extent-publication.mjs');
  assert.equal(strict.validateExtentPublication({artifactRoot}).status,'SOURCE_ONLY');
  fs.mkdirSync(path.join(artifactRoot,'runs'));fs.writeFileSync(path.join(artifactRoot,'runs/native.json'),'{}');
  assert.throws(()=>strict.validateExtentPublication({artifactRoot}),/does not belong/);
  const tools=await loadToolkit({projectRoot:f.project,descriptor,profile:{publication:{evidenceDirectories:['runs'],repairHint:'Retain the run bundle.'}}});
  const engine=await tools.load('tools/publication/extent-publication.mjs');
  assert.equal(engine.validateExtentPublication({artifactRoot}).status,'SOURCE_ONLY');
  fs.mkdirSync(path.join(artifactRoot,'reports/current/subject'),{recursive:true});
  fs.writeFileSync(path.join(artifactRoot,'reports/current/index.html'),'<a href="subject/ExtentReport.html">Reader</a>');
  const reader=path.join(artifactRoot,'reports/current/subject/ExtentReport.html'),markup='<div class="test-view"></div><ul class="test-list"></ul>';
  fs.writeFileSync(reader,markup+'<a href="../../../runs/native.json">Hidden dependency</a>');
  assert.throws(()=>engine.validateExtentPublication({artifactRoot}),/independent of generated run files/);
  fs.writeFileSync(reader,markup);assert.equal(engine.validateExtentPublication({artifactRoot}).status,'EXTENT_ONLY');
  fs.rmSync(path.join(artifactRoot,'runs'),{recursive:true});fs.writeFileSync(path.join(artifactRoot,'runs'),'not a directory');
  assert.throws(()=>engine.validateExtentPublication({artifactRoot}),/ordinary directory/);
  fs.unlinkSync(path.join(artifactRoot,'runs'));fs.mkdirSync(path.join(artifactRoot,'runs'));
  assert.equal(engine.validateExtentPublication({artifactRoot}).status,'EXTENT_ONLY');
  for(const evidenceDirectories of [['reports'],['runs','RUNS'],['../runs']]){
    const invalid=await (await loadToolkit({projectRoot:f.project,descriptor,profile:{publication:{evidenceDirectories}}})).load('tools/publication/extent-publication.mjs');
    assert.throws(()=>invalid.validateExtentPublication({artifactRoot}),/publication profile/);
  }
});

test('native test readers load and run from the isolated production tools ZIP',async t=>{
  const f=fixture(t),packed=packToolkit({version:'1.0.0-g2-t3'}),descriptor=f.install(packed.archive,packed.descriptor);
  const entry='tools/evidence/native-test-reports.mjs';
  const tools=await loadToolkit({projectRoot:f.project,descriptor,profile:{}});
  const readers=await tools.load(entry);
  assert.equal((await tools.verifyFacade(entry,readers)).status,'ADMITTED');
  const tap=['TAP version 13','ok 1 - case','1..1','# tests 1','# pass 1','# fail 0',
    '# cancelled 0','# skipped 0','# todo 0',''].join('\n');
  assert.equal(readers.readNodeTap(tap).passed,1);
  assert.equal(readers.readSurefireXml('<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase classname="Suite" name="case"/></testsuite>').passed,1);
});

test('the evidence inventory loads from the ZIP and preserves full bytes and portable ordering', async t => {
  const f = fixture(t);
  const entry = 'tools/evidence/evidence-inventory.mjs';
  const module = path.join(f.source, entry);
  fs.mkdirSync(path.dirname(module), {recursive: true});
  fs.copyFileSync(path.join(here, 'bundle', entry), module);
  const packed = packToolkit({sourceRoot: f.source, version: '1.0.0-g2'});
  const descriptor = f.install(packed.archive, packed.descriptor);
  const tools = await loadToolkit({projectRoot: f.project, descriptor, profile: {}});
  const {inventoryEvidence} = await tools.load(entry);
  const root = path.join(f.project, 'evidence');
  fs.mkdirSync(path.join(root, 'reports', 'empty'), {recursive: true});
  fs.writeFileSync(path.join(root, 'receipt.json'), '{}');
  fs.writeFileSync(path.join(root, 'reports', 'native.xml'), 'one\r\ntwo\n');
  const png = Buffer.alloc(512 * 1024, 0x7f);
  fs.writeFileSync(path.join(root, 'Z.png'), png);
  const rows = await inventoryEvidence(root, {excludeFiles: ['receipt.json']});
  assert.deepEqual(rows, [
    {path: 'Z.png', bytes: png.length, sha256: hash(png)},
    {path: 'reports/native.xml', bytes: 9, sha256: hash('one\r\ntwo\n')},
  ]);
  assert.equal((await inventoryEvidence(root)).length, 3);
  png[0] = 0;
  fs.writeFileSync(path.join(root, 'Z.png'), png);
  assert.notEqual((await inventoryEvidence(root))[0].sha256, rows[0].sha256);
});

test('the evidence inventory rejects linked entries and directory or escaping exclusions', async t => {
  const f = fixture(t);
  const {inventoryEvidence} = await import('./bundle/tools/evidence/evidence-inventory.mjs');
  const root = path.join(f.project, 'evidence');
  const outside = path.join(f.directory, 'outside');
  fs.mkdirSync(path.join(root, 'reports'), {recursive: true});
  fs.mkdirSync(outside);
  await assert.rejects(() => inventoryEvidence(root, {excludeFiles: ['reports']}), /exclusion must name a file/);
  await assert.rejects(() => inventoryEvidence(root, {excludeFiles: ['../outside']}), /literal relative file exclusions/);
  fs.symlinkSync(outside, path.join(root, 'linked'), 'junction');
  await assert.rejects(() => inventoryEvidence(root, {excludeFiles: ['linked']}), /expected an ordinary file/);
  await assert.rejects(() => inventoryEvidence(path.join(root, 'linked')), /ordinary evidence directory/);
});

test('the distribution directory changes the descriptor paths and preserves package bytes', async t => {
  const f=fixture(t);
  for(const installDirectory of ['lib/atf-governance-kit','config/atf-governance-tools']){
    const grouped=packToolkit({sourceRoot:f.source,version:'1.0.0-g2',installDirectory});
    assert.deepEqual(grouped.archive,f.packed.archive);
    assert.deepEqual(grouped.loader,f.packed.loader);
    assert.equal(path.posix.dirname(grouped.descriptor.archive),installDirectory);
    assert.equal(path.posix.dirname(grouped.descriptor.loader),installDirectory);
    const descriptor=f.install(grouped.archive,grouped.descriptor);
    const loaded=await loadToolkit({projectRoot:f.project,descriptor,profile:{}});
    assert.equal((await loaded.load('engine.mjs')).identity(),fs.realpathSync(f.project));
  }
  assert.throws(()=>packToolkit({sourceRoot:f.source,version:'1.0.0-g2',installDirectory:'lib/another-kit'}),
    /supported toolkit install directory/);
});
