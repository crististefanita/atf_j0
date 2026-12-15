import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { appendFileSync, lstatSync, readFileSync, realpathSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

import { governanceToolsDirectory, isLibraryAsset, libraryDirectory, libraryPathAllowed, mavenIdentity } from './library-layout-paths.mjs';

const catalog = 'lib/README.md';

function trackedFiles(root) {
  return execFileSync('git', ['-C', root, 'ls-files', '--cached', '-z', '--', libraryDirectory, governanceToolsDirectory], {
    encoding: 'utf8', windowsHide: true
  }).split('\0').filter(Boolean).sort();
}

function ordinaryFile(root, relative) {
  const segments = relative.split('/');
  try {
    let candidate = root;
    for (const [index, segment] of segments.entries()) {
      candidate = path.join(candidate, segment);
      const entry = lstatSync(candidate);
      if (index === segments.length - 1 ? !entry.isFile() : !entry.isDirectory()) return false;
    }
    return true;
  } catch (error) {
    if (error.code === 'ENOENT' || error.code === 'ENOTDIR') return false;
    throw error;
  }
}

function archiveEntry(jar, name) {
  const windows = process.platform === 'win32';
  return execFileSync(windows ? 'tar.exe' : 'unzip', [windows ? '-xOf' : '-p', jar, name], {
    maxBuffer: 1024 * 1024, windowsHide: true, stdio: ['ignore', 'pipe', 'ignore']
  });
}

function mavenProperties(bytes) {
  const properties = new Map();
  for (const line of bytes.toString('utf8').split(/\r?\n/)) {
    const field = /^(groupId|artifactId|version)=(\S+)$/.exec(line);
    if (!field) continue;
    if (properties.has(field[1])) return [];
    properties.set(field[1], field[2]);
  }
  return ['groupId', 'artifactId', 'version'].map(name => properties.get(name));
}

function sha256(bytes) {
  return createHash('sha256').update(bytes).digest('hex');
}

function inspectPair(root, jar, pom, findings, archiveCache) {
  const identity = mavenIdentity(jar);
  if (!identity) {
    findings.push({ code: 'MAVEN_NAME', path: jar, detail: 'Expected the published ATF artifact and version' });
    return;
  }
  const { artifact, version } = identity;
  const coordinate = `atf.api:${artifact}:${version}`;
  const jarPath = path.join(root, jar);
  const jarSha256 = sha256(readFileSync(jarPath));
  const adjacentPom = readFileSync(path.join(root, pom));
  try {
    const key = coordinate + '/' + jarSha256;
    let metadata = archiveCache.get(key);
    if (!metadata) {
      const prefix = 'META-INF/maven/atf.api/' + artifact;
      metadata = {
        embedded: archiveEntry(jarPath, prefix + '/pom.xml'),
        declared: mavenProperties(archiveEntry(jarPath, prefix + '/pom.properties'))
      };
      archiveCache.set(key, metadata);
    }
    const { embedded, declared } = metadata;
    if (declared.join(':') !== coordinate) {
      findings.push({ code: 'EMBEDDED_COORDINATE', path: jar, detail: 'Expected ' + coordinate });
      return;
    }
    if (!adjacentPom.equals(embedded)) {
      findings.push({ code: 'EMBEDDED_POM', path: pom, detail: 'Adjacent POM differs from the POM in ' + jar });
      return;
    }
  } catch (error) {
    if (error.code === 'ENOENT') throw new Error('Install tar.exe on Windows or unzip on Linux to inspect JAR metadata');
    findings.push({ code: 'MAVEN_ARCHIVE', path: jar, detail: 'Could not read the embedded Maven POM and properties' });
    return;
  }
  return { coordinate, jar, pom, jarSha256, pomSha256: sha256(adjacentPom) };
}

const manifest = 'lib/library-provenance.json';

export function producerSelectionFindings(provenance, inventory) {
  const descriptor = provenance?.governanceLibrary;
  const invalid = [{ code: 'PRODUCER_SELECTION', path: manifest, detail: 'Declare the active Maven pairs and toolkit' }];
  if (!descriptor || !Array.isArray(descriptor.dependencies)) return invalid;
  const selected = [descriptor, ...descriptor.dependencies].flatMap(pair => [pair?.jar, pair?.pom]);
  selected.push(descriptor.tools?.archive, descriptor.tools?.loader);
  if (selected.some(file => typeof file !== 'string' || !file.startsWith('lib/'))
      || new Set(selected).size !== selected.length) return invalid;
  const expected = new Set(selected);
  const deployed = new Set([
    ...inventory.pairs.flatMap(pair => [pair.jar, pair.pom]),
    ...inventory.toolkits.flatMap(toolkit => [toolkit.archive, toolkit.loader]),
    ...inventory.classifiers.map(classifier => classifier.path)
  ]);
  return [
    ...selected.filter(file => !deployed.has(file))
      .map(file => ({ code: 'SELECTED_ASSET_MISSING', path: file, detail: 'Restore the package selected by the active manifest' })),
    ...[...deployed].filter(file => !expected.has(file))
      .map(file => ({ code: 'UNSELECTED_ASSET', path: file, detail: 'Keep only the packages selected by the active manifest' }))
  ];
}

function producerProvenance(root, files) {
  if (!files.includes(manifest) || !ordinaryFile(root, manifest)) return null;
  try {
    return JSON.parse(readFileSync(path.join(root, manifest), 'utf8'));
  } catch (error) {
    if (error instanceof SyntaxError) return null;
    throw error;
  }
}

export function inspectLibraryLayout(projectRoot, archiveCache = new Map(), { producerSelection = false } = {}) {
  const root = realpathSync(projectRoot);
  const files = trackedFiles(root);
  const findings = [];
  if (!files.includes(catalog) || !ordinaryFile(root, catalog) || !readFileSync(path.join(root, catalog), 'utf8').trim()) {
    findings.push({ code: 'LIBRARY_CATALOG', path: catalog, detail: 'Keep a nonempty tracked library guide' });
  }

  const admitted = new Set();
  for (const file of files.filter(isLibraryAsset)) {
    if (!libraryPathAllowed(file)) {
      findings.push({ code: 'LIBRARY_PATH', path: file, detail: 'Keep packages in the library root or their declared package directory' });
    } else if (!ordinaryFile(root, file)) {
      findings.push({ code: 'LIBRARY_FILE', path: file, detail: 'Expected an ordinary tracked file' });
    } else {
      admitted.add(file);
    }
  }

  const pairs = [];
  const classifiers = [];
  const toolkits = [];
  for (const file of admitted) {
    if (file.endsWith('.pom')) {
      const jar = file.replace(/\.pom$/, '.jar');
      if (!admitted.has(jar)) findings.push({ code: 'MISSING_JAR', path: file, detail: 'Expected ' + jar });
    } else if (file.endsWith('.jar')) {
      const classifier = /-(sources|javadoc)\.jar$/.exec(file);
      if (classifier) {
        const base = file.slice(0, classifier.index);
        if (!admitted.has(base + '.jar') || !admitted.has(base + '.pom')) {
          findings.push({ code: 'ORPHAN_CLASSIFIER', path: file, detail: 'Expected the matching runtime JAR/POM' });
        } else {
          classifiers.push({ path: file, kind: classifier[1], runtimeJar: base + '.jar' });
        }
        continue;
      }
      const pom = file.replace(/\.jar$/, '.pom');
      if (!admitted.has(pom)) {
        findings.push({ code: 'MISSING_POM', path: file, detail: 'Expected ' + pom });
      } else {
        const pair = inspectPair(root, file, pom, findings, archiveCache);
        if (pair) pairs.push(pair);
      }
    } else {
      const archive = file.replace(/-loader\.mjs$/, '.zip');
      const loader = file.replace(/\.zip$/, '-loader.mjs');
      if (!admitted.has(archive) || !admitted.has(loader)) {
        findings.push({ code: 'TOOLKIT_PAIR', path: file, detail: 'Keep the archive and its loader beside each other' });
      } else if (file === archive) {
        toolkits.push({ archive, loader });
      }
    }
  }
  const installed = new Map();
  const physicalPackages = [
    ...pairs.map(pair => [pair.coordinate, pair.jar]),
    ...toolkits.map(toolkit => [path.posix.basename(toolkit.archive), toolkit.archive])
  ];
  for (const [identity, file] of physicalPackages) {
    if (installed.has(identity)) {
      findings.push({ code: 'DUPLICATE_PACKAGE', path: file, detail: 'Already present at ' + installed.get(identity) });
    } else {
      installed.set(identity, file);
    }
  }
  if (!pairs.length && !findings.length) {
    findings.push({ code: 'LIBRARY_PAIRS', path: 'lib', detail: 'Expected a published ATF runtime pair' });
  }
  const inventory = { pairs, classifiers, toolkits, findings };
  if (producerSelection) findings.push(...producerSelectionFindings(producerProvenance(root, files), inventory));
  return inventory;
}

function markdown(result) {
  const rows = [
    ...result.pairs.map(({ coordinate, jar, pom }) => [coordinate, jar + ' · ' + pom]),
    ...result.classifiers.map(({ kind, path: file }) => [kind + ' classifier', file]),
    ...result.toolkits.map(({ archive, loader }) => ['Governance toolkit', archive + ' · ' + loader])
  ];
  rows.sort(([first], [second]) => first.localeCompare(second));
  return ['## Library inventory', '', '| Package or role | Tracked files |', '|---|---|',
    ...rows.map(([role, files]) => `| ${role} | ${files} |`), '',
    result.findings.length ? `**Layout rejected** · ${result.findings.length} findings. See the JSON verdict.`
      : 'Layout and embedded Maven identities verified.', ''].join('\n');
}

if (process.argv[1] && pathToFileURL(path.resolve(process.argv[1])).href === import.meta.url) {
  const [project, receipt] = process.argv.slice(2);
  if (!project) throw new Error('Usage: library-layout.mjs <project-root> [receipt-file]');
  const result = inspectLibraryLayout(project, undefined, {
    producerSelection: process.env.ATF_LIBRARY_PRODUCER_SELECTION === 'true'
  });
  const json = JSON.stringify(result, null, 2) + '\n';
  if (receipt) writeFileSync(receipt, json);
  if (process.env.GITHUB_STEP_SUMMARY) appendFileSync(process.env.GITHUB_STEP_SUMMARY, markdown(result));
  console.log(json.trimEnd());
  if (result.findings.length) process.exitCode = 1;
}
