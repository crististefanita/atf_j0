import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
import test from 'node:test';

const producer=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const target=fs.realpathSync(path.join(producer,'target'));
const version=fs.readFileSync(path.join(producer,'pom.xml'),'utf8').match(/<artifactId>atf-governance-kit<\/artifactId>\s*<version>([^<]+)<\/version>/)[1];
const name='atf-governance-kit-'+version;
function fixture(){
  const dir=fs.mkdtempSync(path.join(target,'publication-control-')),root=path.join(dir,'producer');
  fs.mkdirSync(path.join(root,'tools'),{recursive:true});
  for(const file of ['.gitattributes','pom.xml','README.md','tools/publish.mjs'])fs.copyFileSync(path.join(producer,file),path.join(root,file));
  fs.cpSync(path.join(producer,'src'),path.join(root,'src'),{recursive:true,dereference:false});
  fs.cpSync(path.join(producer,'toolkit'),path.join(root,'toolkit'),{recursive:true,dereference:false});
  fs.mkdirSync(path.join(root,'target/surefire-reports'),{recursive:true});
  fs.writeFileSync(path.join(root,'target',name+'.jar'),fs.readFileSync(path.join(producer,'target',name+'.jar')));
  const reports=path.join(root,'target/surefire-reports');
  for(const file of fs.readdirSync(path.join(producer,'target/surefire-reports')).filter(n=>/^TEST-.*\.xml$/.test(n)))
    fs.writeFileSync(path.join(reports,file),fs.readFileSync(path.join(producer,'target/surefire-reports',file)));
  const seal=path.join(dir,'seal.json'),output=path.join(dir,'published');
  const run=(...args)=>spawnSync(process.execPath,[path.join(root,'tools/publish.mjs'),...args],{encoding:'utf8'});
  assert.equal(run('seal',seal).status,0,'Fixture seal must be accepted');
  // A fixed fixture clock avoids Windows copy timestamp races; real evidence is never rewritten.
  const freshEvidence=()=>{
    const receipt=JSON.parse(fs.readFileSync(seal,'utf8'));
    receipt.createdAt=new Date(Date.UTC(2001,0,1)).toISOString();
    fs.writeFileSync(seal,JSON.stringify(receipt));
    const afterSeal=new Date(Date.UTC(2001,0,1,0,1));
    for(const file of fs.readdirSync(reports))fs.utimesSync(path.join(reports,file),afterSeal,afterSeal);
    fs.utimesSync(path.join(root,'target',name+'.jar'),afterSeal,afterSeal);
  };
  freshEvidence();
  return {root,dir,seal,output,reports,run,freshEvidence,close(){
    const resolved=fs.realpathSync(dir);
    assert.ok(resolved.startsWith(target+path.sep)&&path.basename(resolved).startsWith('publication-control-'));
    fs.rmSync(resolved,{recursive:true});
  }};
}
function check(body){const value=fixture();try{body(value);}finally{value.close();}}
function reject(result,diagnostic){assert.notEqual(result.status,0);assert.match(result.stderr,diagnostic);}

test('publication retains exact real binary/POM bytes and separate native evidence',()=>check(f=>{
  const result=f.run('publish',f.seal,f.output);assert.equal(result.status,0,result.stderr);
  const metadata=JSON.parse(fs.readFileSync(path.join(f.output,'governance-library.json'),'utf8'));
  assert.ok(metadata.nativeQualification.tests>0);assert.equal(metadata.sourceIncluded,false);
  assert.ok(metadata.nativeQualification.caseIdentities.includes(
    'atf.governance.jvm.JavaDeclarationSpacingTest#commentInternalBlanksAndAnnotationFormattingCannotSatisfyEitherPolicy'));
  assert.equal(metadata.jarSha256,crypto.createHash('sha256').update(fs.readFileSync(path.join(producer,'target',name+'.jar'))).digest('hex'));
}));
test('a changed implementation requires a new seal and native run',()=>check(f=>{
  const file=path.join(f.root,'src/main/java/atf/governance/Admission.java');fs.appendFileSync(file,'\n// Changed fixture input.\n');
  reject(f.run('publish',f.seal,f.output),/source changed after sealing/);
}));
test('stale reports cannot authorize a newly sealed publication',()=>check(f=>{
  const stale=new Date(Date.parse(JSON.parse(fs.readFileSync(f.seal,'utf8')).createdAt)-10000);
  for(const name of fs.readdirSync(f.reports))fs.utimesSync(path.join(f.reports,name),stale,stale);
  reject(f.run('publish',f.seal,f.output),/stale report/);
}));
test('counters that hide native cases cannot authorize publication',()=>check(f=>{
  for(const name of fs.readdirSync(f.reports)){const file=path.join(f.reports,name);fs.writeFileSync(file,fs.readFileSync(file,'utf8').replace(/tests="\d+"/,'tests="0"'));}
  reject(f.run('publish',f.seal,f.output),/counters differ/);
}));
test('failed or skipped native reports reject publication',()=>check(f=>{
  const file=path.join(f.reports,fs.readdirSync(f.reports)[0]);
  fs.writeFileSync(file,fs.readFileSync(file,'utf8').replace(/failures="\d+"/,'failures="1"')
    .replace(/(<testcase\b[^>]*?)\/>|(<testcase\b[^>]*>)/,(_,empty,open)=>
      empty?empty+'><failure/></testcase>':open+'<failure/>'));
  reject(f.run('publish',f.seal,f.output),/zero failures, errors and skips/);
}));
test('resealing cannot hide a POM that differs from the real binary',()=>check(f=>{
  fs.appendFileSync(path.join(f.root,'pom.xml'),'\n<!-- Different publication fixture. -->\n');
  assert.equal(f.run('seal',f.seal).status,0);
  f.freshEvidence();
  reject(f.run('publish',f.seal,f.output),/published POM must equal/);
}));
test('the producer source directory cannot become a publication target',()=>check(f=>{
  reject(f.run('publish',f.seal,f.root),/publish outside producer source/);
}));
