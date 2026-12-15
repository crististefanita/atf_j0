import fs from 'node:fs';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {fileURLToPath} from 'node:url';
import {libraryDirectory, toolkitDirectoryAllowed} from './bundle/tools/governance/library-layout-paths.mjs';

const root=path.dirname(fileURLToPath(import.meta.url));
const hash=bytes=>createHash('sha256').update(bytes).digest('hex');
const crc=bytes=>{let value=0xffffffff;for(const byte of bytes){value^=byte;for(let bit=0;bit<8;bit++)value=(value>>>1)^((value&1)?0xedb88320:0);}return (value^0xffffffff)>>>0;};

export function storedZip(files){
  const locals=[],central=[];let offset=0;
  for(const [name,bytes]of [...files].sort(([a],[b])=>a<b?-1:a>b?1:0)){
    const text=Buffer.from(name),checksum=crc(bytes),header=Buffer.alloc(30),directory=Buffer.alloc(46);
    header.writeUInt32LE(0x04034b50);header.writeUInt16LE(20,4);header.writeUInt16LE(0x800,6);header.writeUInt16LE(33,12);header.writeUInt32LE(checksum,14);header.writeUInt32LE(bytes.length,18);header.writeUInt32LE(bytes.length,22);header.writeUInt16LE(text.length,26);
    directory.writeUInt32LE(0x02014b50);directory.writeUInt16LE(0x314,4);directory.writeUInt16LE(20,6);directory.writeUInt16LE(0x800,8);directory.writeUInt16LE(33,14);directory.writeUInt32LE(checksum,16);directory.writeUInt32LE(bytes.length,20);directory.writeUInt32LE(bytes.length,24);directory.writeUInt16LE(text.length,28);directory.writeUInt32LE((0o100644<<16)>>>0,38);directory.writeUInt32LE(offset,42);
    locals.push(header,text,bytes);central.push(directory,text);offset+=header.length+text.length+bytes.length;
  }
  const list=Buffer.concat(central),end=Buffer.alloc(22);end.writeUInt32LE(0x06054b50);end.writeUInt16LE(files.size,8);end.writeUInt16LE(files.size,10);end.writeUInt32LE(list.length,12);end.writeUInt32LE(offset,16);
  return Buffer.concat([...locals,list,end]);
}

export function packToolkit({sourceRoot=path.join(root,'bundle'),version,nodeRequirement='>=24.22.3 <25',qualifiedRuntime=process.version,installDirectory=libraryDirectory}={}){
  if(!toolkitDirectoryAllowed(installDirectory))throw new Error('GOV-TOOLS-PACK: use a supported toolkit install directory');
  if(!/^\d+\.\d+\.\d+-g\d+(?:-t[1-9]\d*)?$/.test(version||''))throw new Error('GOV-TOOLS-PACK: explicit immutable version required');
  if(qualifiedRuntime!==process.version)throw new Error('GOV-TOOLS-PACK: record the actual qualification runtime');
  const files=new Map();
  const walk=(directory,prefix='')=>{for(const entry of fs.readdirSync(directory,{withFileTypes:true})){
    const name=prefix+entry.name,file=path.join(directory,entry.name);
    if(entry.isSymbolicLink()||!entry.isDirectory()&&!entry.isFile()||/\.test\.|(?:^|\/)fixtures(?:\/|$)/.test(name))throw new Error('GOV-TOOLS-PACK: ordinary production source files required: '+name);
    if(entry.isDirectory())walk(file,name+'/');else files.set(name,fs.readFileSync(file));
  }};walk(sourceRoot);
  if(!files.size||!files.has('runtime/context.mjs')||files.has('manifest.json'))throw new Error('GOV-TOOLS-PACK: complete source closure without a prebuilt manifest required');
  for(const [name,bytes]of files)if(name.endsWith('.mjs'))for(const match of bytes.toString('utf8').matchAll(/^import\s+(?:[^'"\n]+?\s+from\s+)?['"]([^'"\n]+)['"]/gm)){
    const target=match[1];if(target.startsWith('node:'))continue;
    const resolved=path.posix.normalize(path.posix.join(path.posix.dirname(name),target));
    if(!target.startsWith('.')||resolved.startsWith('../')||!files.has(resolved))throw new Error('GOV-TOOLS-PACK: unresolved ESM closure '+name+' -> '+target);
  }
  const entries=[...files.keys()].sort(),manifest={api:1,version,nodeRequirement,qualifiedRuntime,
    entrypoints:entries.filter(name=>name.endsWith('.mjs')&&!name.startsWith('runtime/')),
    assets:entries.filter(name=>!name.endsWith('.mjs')),
    files:entries.map(name=>({path:name,sha256:hash(files.get(name)),bytes:files.get(name).length}))};
  const manifestBytes=Buffer.from(JSON.stringify(manifest,null,2)+'\n');files.set('manifest.json',manifestBytes);
  const archive=storedZip(files),loader=fs.readFileSync(path.join(root,'tools-loader.mjs'));
  const stem=installDirectory+'/atf-governance-kit-'+version+'-tools';
  const descriptor={
    api:1,version,classifier:'tools',
    archive:stem+'.zip',archiveSha256:hash(archive),
    loader:stem+'-loader.mjs',loaderSha256:hash(loader),
    manifestSha256:hash(manifestBytes),nodeRequirement,qualifiedRuntime
  };
  return {archive,loader,manifest,descriptor};
}

if(process.argv[1]&&path.resolve(process.argv[1])===fileURLToPath(import.meta.url)){
  const flags=Object.fromEntries(process.argv.slice(2).reduce((pairs,value,index,args)=>index%2?pairs:[...pairs,[value,args[index+1]]],[]));
  if(!flags['--out']||!flags['--version'])throw new Error('GOV-TOOLS-PACK: use --out <new-directory> --version <immutable-version> [--install-directory <project-directory>]');
  const result=packToolkit({version:flags['--version'],installDirectory:flags['--install-directory']});fs.mkdirSync(flags['--out'],{recursive:false});
  for(const [key,bytes]of [['archive',result.archive],['loader',result.loader]])fs.writeFileSync(path.join(flags['--out'],path.basename(result.descriptor[key])),bytes,{flag:'wx'});
  fs.writeFileSync(path.join(flags['--out'],'tools-descriptor.json'),JSON.stringify(result.descriptor,null,2)+'\n',{flag:'wx'});
  console.log(JSON.stringify(result.descriptor));
}
