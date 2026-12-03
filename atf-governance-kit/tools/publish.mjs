import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import zlib from 'node:zlib';
import {fileURLToPath} from 'node:url';
import {readSurefireXml} from '../toolkit/bundle/tools/evidence/native-test-reports.mjs';

const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const sha=bytes=>crypto.createHash('sha256').update(bytes).digest('hex');
const fail=message=>{throw new Error('GOV-PUBLICATION: '+message);};
function canonical(file){
  if(fs.existsSync(file))return fs.realpathSync(file);
  const parent=path.dirname(file);if(parent===file)fail('cannot resolve output parent');
  return path.join(canonical(parent),path.basename(file));
}
function producerPath(file){
  const relative=path.relative(fs.realpathSync(root),canonical(file));
  return relative===''||relative!=='..'&&!relative.startsWith('..'+path.sep)&&!path.isAbsolute(relative);
}
function inventory(){
  const files=[];
  function walk(dir){for(const entry of fs.readdirSync(dir,{withFileTypes:true})){
    const file=path.join(dir,entry.name);
    if(entry.isSymbolicLink())fail('source inventory must not contain links: '+file);
    if(entry.isDirectory())walk(file);
    else if(entry.isFile())files.push({path:path.relative(root,file).replaceAll('\\','/'),sha256:sha(fs.readFileSync(file))});
    else fail('ordinary source files required: '+file);
  }}
  walk(path.join(root,'src'));
  walk(path.join(root,'tools'));
  walk(path.join(root,'toolkit'));
  for(const name of ['.gitattributes','pom.xml','README.md'])files.push({path:name,sha256:sha(fs.readFileSync(path.join(root,name)))});
  files.sort((a,b)=>a.path<b.path?-1:a.path>b.path?1:0);
  if(!files.some(f=>f.path.startsWith('src/main/'))||!files.some(f=>f.path.startsWith('src/test/')))fail('nonempty implementation and native test inventories required');
  return {files,sha256:sha(Buffer.from(files.map(f=>f.path+'\0'+f.sha256).join('\n')+'\n'))};
}
function embeddedPom(archive){
  let end=-1;
  for(let i=archive.length-22;i>=Math.max(0,archive.length-65557);i--)if(archive.readUInt32LE(i)===0x06054b50){end=i;break;}
  if(end<0)fail('ZIP directory missing');
  let offset=archive.readUInt32LE(end+16); const entries=archive.readUInt16LE(end+10); let pom;
  for(let i=0;i<entries;i++){
    if(archive.readUInt32LE(offset)!==0x02014b50)fail('invalid ZIP directory');
    const method=archive.readUInt16LE(offset+10),size=archive.readUInt32LE(offset+20),length=archive.readUInt16LE(offset+28);
    const name=archive.subarray(offset+46,offset+46+length).toString('utf8');
    if(name.endsWith('.java'))fail('source must not be included in the binary JAR');
    if(name==='META-INF/maven/atf.api/atf-governance-kit/pom.xml'){
      const local=archive.readUInt32LE(offset+42);
      if(archive.readUInt32LE(local)!==0x04034b50)fail('invalid local ZIP header');
      const start=local+30+archive.readUInt16LE(local+26)+archive.readUInt16LE(local+28);
      const data=archive.subarray(start,start+size);
      if(pom)fail('duplicate embedded POM');
      pom=method===0?data:method===8?zlib.inflateRawSync(data,{maxOutputLength:2097152}):fail('unsupported ZIP compression');
    }
    offset+=46+length+archive.readUInt16LE(offset+30)+archive.readUInt16LE(offset+32);
  }
  if(!pom)fail('embedded POM missing');return pom;
}
const args=process.argv.slice(2);
if(args[0]==='seal'&&args.length===2){
  const seal=path.resolve(args[1]);
  if(producerPath(seal))fail('keep the input seal outside the producer');
  fs.mkdirSync(path.dirname(seal),{recursive:true});
  fs.writeFileSync(seal,JSON.stringify({schema:1,createdAt:new Date().toISOString(),...inventory()},null,2)+'\n');
  console.log('Sealed producer inputs: '+seal);
}else if(args[0]==='publish'&&args.length===3){
  const seal=JSON.parse(fs.readFileSync(path.resolve(args[1]),'utf8')),current=inventory();
  if(seal.schema!==1||seal.sha256!==current.sha256||JSON.stringify(seal.files)!==JSON.stringify(current.files))fail('source changed after sealing; seal again and rerun clean native verification');
  const timestamp=Date.parse(seal.createdAt);if(!Number.isFinite(timestamp)||timestamp>Date.now())fail('invalid input seal time');
  const reports=path.join(root,'target/surefire-reports');
  const names=fs.readdirSync(reports).filter(n=>/^TEST-.*\.xml$/.test(n));
  if(names.length===0)fail('native JUnit reports missing');
  let tests=0;
  const caseIdentities=new Set();
  for(const name of names){
    const file=path.join(reports,name),xml=fs.readFileSync(file,'utf8');
    if(fs.statSync(file).mtimeMs+1000<timestamp)fail('stale report '+name+'; run clean verify after sealing');
    let suite;
    try { suite=readSurefireXml(xml); }
    catch(error) { fail('invalid native report '+name+': '+error.message); }
    if(suite.failures||suite.errors||suite.skipped)fail('native reports must have zero failures, errors and skips');
    for(const testcase of suite.testcases){
      if(!testcase.className.trim())fail('native case requires a class identity in '+name);
      caseIdentities.add(testcase.className+'#'+testcase.name);
    }
    tests+=suite.tests;
  }
  if(tests===0)fail('zero native tests');
  const pom=fs.readFileSync(path.join(root,'pom.xml'));
  const version=pom.toString('utf8').match(/<artifactId>atf-governance-kit<\/artifactId>\s*<version>([A-Za-z0-9._-]+)<\/version>/)?.[1];
  if(!version)fail('literal standalone coordinate required');
  const filename='atf-governance-kit-'+version,jar=fs.readFileSync(path.join(root,'target',filename+'.jar'));
  if(fs.statSync(path.join(root,'target',filename+'.jar')).mtimeMs+1000<timestamp)fail('stale binary');
  if(!embeddedPom(jar).equals(pom))fail('published POM must equal the embedded producer POM');
  const output=path.resolve(args[2]);if(producerPath(output))fail('publish outside producer source');
  fs.mkdirSync(output,{recursive:true});
  fs.writeFileSync(path.join(output,filename+'.jar'),jar);fs.writeFileSync(path.join(output,filename+'.pom'),pom);
  const metadata={coordinate:'atf.api:atf-governance-kit:'+version,jar:'lib/'+filename+'.jar',pom:'lib/'+filename+'.pom',jarSha256:sha(jar),pomSha256:sha(pom),producerModule:'atf-governance-kit',producerSourceInputsSha256:current.sha256,producerInputFiles:current.files,nativeQualification:{tests,failures:0,errors:0,skipped:0,reportFiles:names.sort(),caseIdentities:Array.from(caseIdentities).sort(),sealedAt:seal.createdAt},sourceIncluded:false,policySchema:1};
  fs.writeFileSync(path.join(output,'governance-library.json'),JSON.stringify(metadata,null,2)+'\n');
  console.log('Published '+metadata.coordinate+' after '+tests+' native tests; consumer acceptance remains separate.');
}else fail('usage: node tools/publish.mjs seal <external-seal.json> | publish <external-seal.json> <output-directory>');
