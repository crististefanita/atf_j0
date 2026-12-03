import {AsyncLocalStorage} from 'node:async_hooks';

const policies=new AsyncLocalStorage();
const generic=Object.freeze({diagnostic:Object.freeze({owner:'Toolkit report contract',recheck:'Repeat the native failing component check through the consuming project wrapper.'})});
export const optionalToolPolicy=()=>policies.getStore()||generic;
export function toolPolicy(){
  const profile=policies.getStore();
  if(!profile)throw new Error('GOV-TOOLS-PROFILE: invoke the engine through its admitted profile wrapper');
  return profile;
}

/** Synchronous APIs stay synchronous; concurrent projects retain separate policy contexts. */
export function bindToolModule(module,profile){
  if(!profile||typeof profile.projectRoot!=='string')throw new Error('GOV-TOOLS-PROFILE: explicit project root required');
  return Object.freeze(Object.fromEntries(Object.entries(module).map(([name,value])=>[name,
    typeof value==='function'&&!name.endsWith('Probe')&&!/^class\s/.test(Function.prototype.toString.call(value))
      ? (...args)=>policies.run(profile,()=>value(...args)):value])));
}
