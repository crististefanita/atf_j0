import {toolPolicy,optionalToolPolicy} from '../../runtime/context.mjs';
import fs from 'node:fs';
import path from 'node:path';

/** Checks selected Extent readers, not native verdicts retained in external evidence. */
export function validateExtentPublication({artifactRoot}) {
  const policy = optionalToolPolicy().publication ?? {};
  const evidenceDirectories = policy.evidenceDirectories ?? [];
  const repairHint = policy.repairHint ?? 'Keep only Extent readers and their required assets under reports/current. Move native XML, JSON, TAP, Atlas and review history to the external evidence root; preserve original bytes before removal.';
  const fail = (observed, meaning) => { throw new Error('ARTIFACT-PUBLICATION\nObserved: ' + observed
    + '\nFailure meaning: ' + meaning
    + '\nRepair hint: ' + repairHint
    + '\nOwner: artifacts/README.md#ownership\nRecheck: node tools/collect-artifacts.mjs --check-layout <artifact-root>'); };
  if (!Array.isArray(evidenceDirectories) || evidenceDirectories.some(name => typeof name !== 'string'
      || !/^[a-z0-9][a-z0-9_-]*$/i.test(name) || /^(?:readme|reports)$/i.test(name))
      || new Set(evidenceDirectories.map(name => name.toLowerCase())).size !== evidenceDirectories.length
      || typeof repairHint !== 'string' || !repairHint.trim()) fail('publication profile', 'Declare unique ordinary evidence directories and a nonempty repair hint.');
  if (typeof artifactRoot !== 'string' || !artifactRoot) fail('<artifact-root>', 'Supply an existing artifact root.');
  const root = path.resolve(artifactRoot), readers = [], assets = [], requiredAssets = new Set();
  const publishedMarkup = html => html.replace(/<!--[\s\S]*?(?:-->|$)|<(script|style)\b[^>]*>[\s\S]*?<\/\1\s*>/gi, '');
  const inside = file => file.startsWith(root + path.sep);
  const entries = relative => {
    const directory = path.join(root, relative);
    if (!fs.existsSync(directory) || fs.lstatSync(directory).isSymbolicLink() || !fs.statSync(directory).isDirectory()) fail(relative || '.', 'Use an ordinary directory without links.');
    return fs.readdirSync(directory, {withFileTypes:true});
  };
  const regular = relative => {
    const file = path.join(root, relative);
    if (!fs.existsSync(file) || fs.lstatSync(file).isSymbolicLink() || !fs.statSync(file).isFile()) fail(relative, 'Use an existing ordinary file without links.');
    return file;
  };
  const owner = (relative, allowed) => {
    for (const entry of entries(relative)) if (!allowed.includes(entry.name) || entry.isSymbolicLink()) fail(path.join(relative, entry.name), 'This output does not belong to the Extent publication.');
  };
  owner('', ['README.md', 'reports', ...evidenceDirectories]); regular('README.md');
  for (const name of evidenceDirectories) {
    const directory = path.join(root, name);
    if (fs.existsSync(directory) && (fs.lstatSync(directory).isSymbolicLink() || !fs.lstatSync(directory).isDirectory()))
      fail(name, 'Use an ordinary directory for separately owned run evidence.');
  }
  owner('reports', ['README.md', 'current']); regular('reports/README.md');
  const current = path.join(root, 'reports/current');
  if (!fs.existsSync(current)) return {status:'SOURCE_ONLY', reports:0, assets:0};
  regular('reports/current/index.html');
  const walk = relative => {
    for (const entry of entries(relative)) {
      const location = path.join(relative, entry.name);
      if (entry.isSymbolicLink()) fail(location, 'Publication paths cannot contain links.');
      if (entry.isDirectory()) {
        if (!/^[a-z0-9][a-z0-9_-]*$/i.test(entry.name) || /^(?:target|runs|history|archive|temp|tmp|atlas|reviews)$/i.test(entry.name)) fail(location, 'Use subject directories; historical, Atlas and temporary trees stay external.');
        walk(location); continue;
      }
      regular(location);
      if (relative === 'reports/current' && entry.name === 'index.html') continue;
      if (entry.name === 'ExtentReport.html') {
        const html = fs.readFileSync(path.join(root, location), 'utf8');
        const markup = publishedMarkup(html);
        if (!/<div\b[^>]*class=["'][^"']*\btest-view\b/i.test(markup)
            || !/<(?:div|ul)\b[^>]*class=["'][^"']*\btest-list\b/i.test(markup)) fail(location, 'The selected HTML must contain published Extent test views, not marker text inside scripts or comments.');
        const resourceMarkup = html.replace(/<!--[\s\S]*?(?:-->|$)|(<(script|style)\b[^>]*>)[\s\S]*?<\/\2\s*>/gi,
          (_, opening, tag) => opening ? opening + '</' + tag + '>' : '');
        const readerRoot = path.dirname(path.join(root, location));
        for (const match of resourceMarkup.matchAll(/\b(src|href)=(["'])(.*?)\2/gi)) {
          const href = match[3]; if (!href || /^(?:[a-z][a-z0-9+.-]*:|\/\/|#)/i.test(href)) continue;
          let decoded;try { decoded = decodeURIComponent(href.split(/[?#]/, 1)[0]); } catch { fail(location, 'An asset reference has invalid URL encoding.'); }
          const resource = path.resolve(readerRoot, decoded);
          if (!inside(resource) || !fs.existsSync(resource) || !fs.statSync(resource).isFile()) fail(location, 'A required local report asset is missing or escapes the publication.');
          if (evidenceDirectories.some(name => name.toLowerCase() === path.relative(root, resource).split(path.sep)[0].toLowerCase()))
            fail(location, 'Selected readers must be independent of generated run files.');
          const asset = match[1].toLowerCase() === 'src' || /\.(?:png|jpe?g|gif|webp|svg|css|js|woff2?|ttf)$/i.test(resource);
          if (asset && !resource.startsWith(readerRoot + path.sep)) fail(location, 'Local assets must belong to this reader; another report cannot supply its image, script or stylesheet.');
          requiredAssets.add(resource);
        }
        readers.push(location);continue;
      }
      if (location.split(path.sep).includes('assets') && /\.(?:png|jpe?g|gif|webp|svg|css|js|woff2?|ttf)$/i.test(entry.name)) {assets.push(location);continue;}
      fail(location, 'Only ExtentReport.html, its required assets and the current index belong here.');
    }
  };
  walk('reports/current');
  if (!readers.length) fail('reports/current', 'An empty publication is not a report; omit current until readers are selected.');
  for (const asset of assets) if (!requiredAssets.has(path.join(root, asset))
      || !readers.some(reader => asset.startsWith(path.dirname(reader) + path.sep))) fail(asset, 'Assets must be required by a selected reader.');
  const index = publishedMarkup(fs.readFileSync(path.join(current, 'index.html'), 'utf8'));
  const links = new Set([...index.matchAll(/<a\b[^>]*\bhref=(["'])(.*?)\1/gi)].map(match=>match[2]));
  for (const reader of readers) {
    const href = path.relative(current, path.join(root, reader)).split(path.sep).map(encodeURIComponent).join('/');
    if (!links.has(href)) fail(reader, 'The current index must visibly link every selected reader.');
  }
  return {status:'EXTENT_ONLY', reports:readers.length, assets:assets.length};
}
