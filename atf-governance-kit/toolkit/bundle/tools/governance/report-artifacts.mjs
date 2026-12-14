import { spawnSync } from 'node:child_process';
import { lstatSync, readFileSync, readdirSync, realpathSync } from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { artifactKinds, collectArtifacts } from '../collect-artifacts.mjs';

const profilePath = 'config/atf-report-artifacts.json';
const catalogPath = 'artifacts/README.md';
const runDirectory = 'artifacts/runs';

function fail(message) {
  throw new Error('REPORT-ARTIFACTS: ' + message);
}

function portableParts(relative) {
  if (typeof relative !== 'string' || relative.split('/').some(part =>
    !/^[\w.-]+$/.test(part) || part === '.' || part === '..')) {
    fail('Use a project-relative path with portable segments: ' + relative);
  }
  return relative.split('/');
}

function projectPath(root, relative, { file = false, missing = false } = {}) {
  let current = root;
  const parts = portableParts(relative);
  for (const [index, part] of parts.entries()) {
    current = path.join(current, part);
    let stat;
    try { stat = lstatSync(current); }
    catch (error) {
      if (missing && error.code === 'ENOENT') return path.join(root, ...parts);
      throw error;
    }
    const regular = file && index === parts.length - 1 ? stat.isFile() : stat.isDirectory();
    if (stat.isSymbolicLink() || !regular) fail('Expected an ordinary project entry: ' + relative);
  }
  return current;
}

function configuredOutput(root, { source, key, baseKey }) {
  const file = projectPath(root, source, { file: true });
  const separator = source.endsWith('.properties') ? '=' : source.endsWith('.yaml') || source.endsWith('.yml') ? ':' : null;
  const lines = readFileSync(file, 'utf8').replace(/^\uFEFF/, '').split(/\r?\n/);
  function setting(name) {
    if (!separator || typeof name !== 'string' || !/^[\w.-]+$/.test(name)) {
      fail('Declare a literal key in a YAML or properties file: ' + source);
    }
    const entry = new RegExp('^\\s*' + name.replaceAll('.', '\\.') + '\\s*' + separator + '\\s*(.*?)\\s*$');
    const values = lines.map(line => entry.exec(line)?.[1]).filter(value => value !== undefined);
    if (values.length !== 1) fail('Expected exactly one ' + name + ' in ' + source);
    return values[0].replace(/^(['"])(.*)\1$/, '$2');
  }
  if (baseKey !== undefined && setting(baseKey) !== 'project') fail(source + ' ' + baseKey + ' must select the project root');
  const value = setting(key);
  if (!value.startsWith('artifacts/')) fail(source + ' ' + key + ' must write under artifacts/ (found ' + value + ')');
  projectPath(root, value, { missing: true });
  return value;
}

function git(root, args, allowed) {
  const result = spawnSync('git', args, { cwd: root, encoding: 'utf8' });
  if (!allowed.includes(result.status)) fail(result.error?.message ?? result.stderr.trim());
  return result;
}

function ignored(root, relative) {
  return git(root, ['check-ignore', '--quiet', '--no-index', '--', relative], [0, 1]).status === 0;
}

export function verifyReportArtifacts(projectRoot) {
  const root = realpathSync(projectRoot);
  const catalog = projectPath(root, catalogPath, { file: true });
  if (!readFileSync(catalog, 'utf8').trim() || ignored(root, catalogPath)) {
    fail('Keep a visible ownership guide at ' + catalogPath);
  }
  const profile = JSON.parse(readFileSync(projectPath(root, profilePath, { file: true }), 'utf8'));
  if (profile?.schemaVersion !== 1 || !Array.isArray(profile.outputs) || !Array.isArray(profile.nativeSources)
      || (profile.outputs.length + profile.nativeSources.length === 0)) {
    fail('Declare the actual report settings or native report sources in ' + profilePath);
  }
  const settings = profile.outputs.map(output => configuredOutput(root, output));
  const outputs = [...new Set([runDirectory, ...settings])];
  for (const output of outputs) {
    projectPath(root, output, { missing: true });
    if (!ignored(root, output + '/report-layout-probe/report.html')) fail('Ignore generated reports under ' + output);
  }
  if (git(root, ['ls-files', '--', runDirectory], [0]).stdout.trim()) fail('Keep generated runs outside the Git index');
  const nativeSources = profile.nativeSources.map(({ directory, kind, base = 'project' }) => {
    if (!artifactKinds.includes(kind) || ['build', 'unclassified'].includes(kind)) {
      fail('Use a reporting kind for ' + directory);
    }
    portableParts(directory);
    if (!['project', 'run'].includes(base)) fail('Use a project or run base for ' + directory);
    if (base === 'project') projectPath(root, directory, { missing: true });
    return { directory, kind, base };
  });
  return { root, outputs, nativeSources };
}

function hasFiles(directory) {
  let entries;
  try { entries = readdirSync(directory, { withFileTypes: true }); }
  catch (error) { if (error.code === 'ENOENT') return false; throw error; }
  return entries.some(entry => entry.isFile() || entry.isSymbolicLink() ||
    (entry.isDirectory() && hasFiles(path.join(directory, entry.name))));
}

export function retainReportArtifacts(projectRoot, runId, runRoot) {
  const { root, nativeSources } = verifyReportArtifacts(projectRoot);
  const execution = runRoot === undefined ? undefined : ordinaryDirectory(runRoot);
  const includes = nativeSources.flatMap(({ directory, kind, base }) => {
    if (base !== (execution ? 'run' : 'project')) return [];
    const origin = execution ?? root;
    const source = projectPath(origin, directory, { missing: true });
    return hasFiles(source) ? [{ kind, root: source }] : [];
  });
  if (includes.length === 0) fail('No original reports found at the declared native sources');
  const revision = git(root, ['rev-parse', 'HEAD'], [0]).stdout.trim();
  return collectArtifacts({ sourceRoot: root, outputRoot: path.join(root, runDirectory), runId,
    revision, includes, projectReports: true });
}

function ordinaryDirectory(directory) {
  const stat = lstatSync(directory);
  const resolved = realpathSync(directory);
  if (stat.isSymbolicLink() || !stat.isDirectory() || path.relative(path.resolve(directory), resolved)) {
    fail('Use an ordinary native run directory');
  }
  return resolved;
}

if (process.argv[1] && pathToFileURL(path.resolve(process.argv[1])).href === import.meta.url) {
  try {
    const [mode, root = '.', runId, runRoot, ...extra] = process.argv.slice(2);
    if (extra.length || (mode === 'check' ? runId !== undefined : mode !== 'retain' || !runId)) {
      fail('Use check <project-root> or retain <project-root> <run-id> [native-run-root]');
    }
    if (mode === 'check') {
      const { outputs } = verifyReportArtifacts(root);
      console.log('Report destinations verified: ' + outputs.join(', '));
    } else {
      const { destination, manifest } = retainReportArtifacts(root, runId, runRoot);
      console.log('Retained ' + manifest.files.length + ' original files: ' + destination);
    }
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
