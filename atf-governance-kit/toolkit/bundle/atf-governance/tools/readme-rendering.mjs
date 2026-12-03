import {toolPolicy,optionalToolPolicy} from '../../runtime/context.mjs';
import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { pathToFileURL } from 'node:url';

const modules = () => toolPolicy().readme.modules;
const names = () => modules().flatMap(module => toolPolicy().readme.editions.map(edition => `${edition}-${module}`));
const finite = value => typeof value === 'number' && Number.isFinite(value);
const normal = value => value.replace(/<[^>]*>/g, '').replace(/\s+/g, '');
const sha = bytes => createHash('sha256').update(bytes).digest('hex');
const isHash = value => typeof value === 'string' && /^[a-f0-9]{64}$/.test(value);
const owner = () => toolPolicy().readme.owner;
const observed = value => value === undefined ? 'missing' : String(value);
const finding = (code, subject, value, repair) => ({ code, subject, observed: value, meaning: 'The captured module guide does not meet the declared desktop readability boundary.', repair, owner:owner() });

export function rendererFingerprint(assets) {
  if (!Array.isArray(assets) || assets.length < 2 || assets.some(asset => !asset || typeof asset.name !== 'string' || !asset.name.trim() || !isHash(asset.sha256))) return null;
  if (new Set(assets.map(asset => asset.name)).size !== assets.length) return null;
  return sha(assets.map(asset => `${asset.name}:${asset.sha256}`).join('\n'));
}

function sourceDiagrams(source) {
  const graphs = [];
  let fence = null, graph = null, comment = false;
  for (const raw of source.split(/\r?\n/)) {
    const line = raw.trim();
    if (comment) { if (line.includes('-->')) comment = false; continue; }
    if (!fence && line.startsWith('<!--')) { comment = !line.includes('-->'); continue; }
    const marker = /^(`{3,}|~{3,})(.*)$/.exec(line);
    if (fence) {
      if (marker && marker[1][0] === fence[0] && marker[1].length >= fence.length && !marker[2].trim()) {
        if (graph) graphs.push(graph);
        fence = null; graph = null;
      } else if (graph && !line.startsWith('%%')) {
        for (const node of line.matchAll(/\b([A-Za-z_]\w*)\s*(?:\[|\{)\s*"([^"\r\n]+)"\s*(?:\]|\})/g)) graph.set(node[1], normal(node[2]));
      }
    } else if (marker) { fence = marker[1]; graph = marker[2].trim() === 'mermaid' ? new Map() : null; }
  }
  return graphs;
}

/** Browser measurements complement source policy; they do not establish business semantics. */
export function reviewReadmeRendering({ inputs, capture, documents, inputsSha256 }) {
  const profile=toolPolicy().readme;
  if(!profile||!Array.isArray(profile.modules)||!profile.modules.length||!Array.isArray(profile.editions)||!profile.editions.length||!Array.isArray(profile.widths)||!profile.widths.length
    ||[profile.modules,profile.editions,profile.widths].some(values=>new Set(values).size!==values.length)
    ||[...profile.modules,...profile.editions].some(value=>typeof value!=='string'||!value.trim())||profile.widths.some(value=>!Number.isSafeInteger(value)||value<1)
    ||!Array.isArray(profile.packageDisclosureExemptions)||profile.packageDisclosureExemptions.some(name=>!names().includes(name))||typeof profile.owner!=='string'||!profile.owner.trim())
    throw new Error('GOV-TOOLS-PROFILE: nonempty unique module, edition, desktop-width and owner inventories required');
  const findings = [];
  const add = (code, subject, value, repair) => findings.push(finding(code, subject, value, repair));
  const invalid = (subject, observed) => add('README-RENDER-DATA', subject, observed, 'Capture all declared modules and editions at every profile width. Retain original source, HTML, browser result and renderer identities; do not substitute a passing summary for missing measurements.');
  if (!Array.isArray(inputs?.pages) || !Array.isArray(capture?.pages) || !capture.browser || !documents) {
    invalid('capture', 'Missing page inventory, browser identity or exact source documents.');
    return { status: 'FAILED', findings };
  }
  const identityRepair = 'Build the reader from the exact reviewed Markdown and pinned assets, then collect fresh schema-2 browser evidence with source, HTML and DOM digests. Preserve historical captures; do not relabel old geometry or edit its identity fields.';
  if (inputs.schemaVersion !== 2 || capture.schemaVersion !== 2) add('README-RENDER-IDENTITY', 'capture/schema', `inputs=${observed(inputs.schemaVersion)}; capture=${observed(capture.schemaVersion)}; expected=2`, identityRepair);
  if (!isHash(inputsSha256) || capture.inputsSha256 !== inputsSha256) add('README-RENDER-IDENTITY', 'capture/inputs', `expected=${observed(inputsSha256)}; captured=${observed(capture.inputsSha256)}`, identityRepair);
  const renderer = rendererFingerprint(inputs.assets);
  if (!renderer || inputs.rendererSha256 !== renderer || capture.rendererSha256 !== renderer) add('README-RENDER-IDENTITY', 'capture/renderer', `expected=${observed(renderer)}; declared=${observed(inputs.rendererSha256)}; captured=${observed(capture.rendererSha256)}`, identityRepair);
  const declared = new Set();
  const sourcePages = new Map();
  for (const page of inputs.pages) {
    if (!page || typeof page !== 'object') { invalid('inputs', 'Malformed source page.'); continue; }
    const name = `${page.edition}-${page.module}`;
    if (!names().includes(name) || declared.has(name) || typeof documents[name] !== 'string') invalid(name, 'Unexpected, duplicate or missing source document.');
    declared.add(name);
    sourcePages.set(name, page);
    if (!isHash(page.sourceSha256) || !isHash(page.htmlSha256) || typeof documents[name] === 'string' && sha(documents[name]) !== page.sourceSha256) add('README-RENDER-IDENTITY', `${name}/source`, `declared=${observed(page.sourceSha256)}; actual=${typeof documents[name] === 'string' ? sha(documents[name]) : 'missing'}`, identityRepair);
  }
  if (declared.size !== names().length || names().some(name => !declared.has(name))) invalid('inputs', 'Expected the exact declared module/edition sources.');
  const seen = new Set();
  for (const page of capture.pages) {
    if (!page || typeof page !== 'object') { invalid('capture', 'Malformed desktop view.'); continue; }
    const subject = `${page.name}@${page.width}`, key = subject;
    if (!names().includes(page.name) || !toolPolicy().readme.widths.includes(page.width) || seen.has(key)) invalid(subject, 'Unexpected or duplicate desktop view.');
    seen.add(key);
    const source = sourcePages.get(page.name);
    if (source && (page.sourceSha256 !== source.sourceSha256 || page.htmlSha256 !== source.htmlSha256 || page.domSourceSha256 !== source.sourceSha256)) add('README-RENDER-IDENTITY', subject, `source expected=${source.sourceSha256}, captured=${observed(page.sourceSha256)}; HTML expected=${source.htmlSha256}, captured=${observed(page.htmlSha256)}; DOM=${observed(page.domSourceSha256)}`, identityRepair);
    if (!Array.isArray(page.errors) || page.errors.length || !finite(page.closed?.details) || page.closed.details < 1 || page.closed.open !== 0) invalid(subject, 'Browser errors or missing/default-open disclosures.');
    if (!toolPolicy().readme.packageDisclosureExemptions.includes(page.name)
        && (page.closed?.packageAnchors !== 1 || page.closed?.packageNotesOpen !== false)) invalid(subject, `Verification-package disclosure: anchors=${observed(page.closed?.packageAnchors)}; open=${observed(page.closed?.packageNotesOpen)}`);
    for (const [state, value] of [['closed', page.closed?.pageOverflow], ['expanded', page.expanded?.pageOverflow]]) {
      if (!finite(value) || value < 0 || value > 1) add('README-RENDER-OVERFLOW', subject, `${state} page overflow=${value}`, 'Shorten or reflow the offending content. Recapture the real closed and expanded states; hiding page overflow does not repair the source.');
    }
    if (!Array.isArray(page.expanded?.sections) || !page.expanded.sections.length) invalid(subject, 'Missing expanded section measurements.');
    const expected = sourceDiagrams(typeof documents[page.name] === 'string' ? documents[page.name] : '');
    if (!Array.isArray(page.diagrams) || !expected.length || page.diagrams.length !== expected.length) {
      invalid(subject, 'Rendered diagrams do not match the exact source inventory.');
    } else page.diagrams.forEach((diagram, index) => {
      const graph = `${subject}/diagram-${index + 1}`;
      if (!diagram || typeof diagram !== 'object') { invalid(graph, 'Malformed diagram geometry.'); return; }
      if (!finite(diagram.width) || !finite(diagram.height) || diagram.width <= 0 || diagram.height <= 0 || !finite(diagram.containerWidth) || diagram.width > diagram.containerWidth + 1 || diagram.containerWidth > page.width || !finite(diagram.overflow) || diagram.overflow < 0 || diagram.overflow > 1) add('README-RENDER-OVERFLOW', graph, `width=${observed(diagram.width)}; height=${observed(diagram.height)}; container=${observed(diagram.containerWidth)}; overflow=${observed(diagram.overflow)}; viewport=${page.width}`, 'Recapture the full visible SVG and its container. Repair the source layout without clipping or artificial expansion.');
      if (!Array.isArray(diagram.labels) || diagram.labels.length === 0 || diagram.nodes !== expected[index].size) invalid(graph, 'Missing labels or mismatched native node count.');
      const labels = Array.isArray(diagram.labels) ? diagram.labels : [];
      for (const text of expected[index].values()) if (!labels.some(label => label && typeof label.text === 'string' && normal(label.text) === text)) add('README-RENDER-SOURCE', graph, `Missing live source label: ${text}`, 'Render the exact reviewed Markdown and preserve every node meaning. Do not reuse screenshots or metrics from another source revision.');
      for (const [labelIndex, label] of labels.entries()) {
        const labelSubject = `${graph}/label-${labelIndex + 1}`;
        if (!label || typeof label !== 'object') { invalid(graph, 'Malformed label geometry.'); continue; }
        if (typeof label.text !== 'string' || !label.text.trim() || !finite(label.font) || label.font < 12.99) add('README-RENDER-TEXT', labelSubject, `Effective label size=${observed(label.font)}; minimum=13: ${label.text}`, 'Shorten the responsibility name, wrap at a word boundary or simplify the map. Keep the meaning in the legend; recapture at the declared profile widths with labels of at least 13 px.');
        if (!['left', 'right', 'top', 'bottom'].every(key => finite(label[key])) || label.left < -1 || label.top < -1 || label.right < label.left || label.bottom < label.top || label.right > diagram.width + 1 || label.bottom > diagram.height + 1) add('README-RENDER-CLIP', labelSubject, `label=${JSON.stringify(label.text)}; left=${observed(label.left)}; right=${observed(label.right)}; top=${observed(label.top)}; bottom=${observed(label.bottom)}; SVG=${diagram.width}x${diagram.height}`, 'Retain the complete label and SVG bounds. Repair the real layout, then inspect the capture rather than masking the overflow.');
      }
    });
    if (!Array.isArray(page.tables) || !page.tables.length) invalid(subject, 'Missing expanded technology/owner tables.');
    else page.tables.forEach((table, index) => {
      if (!table || typeof table !== 'object') { invalid(subject, 'Malformed table geometry.'); return; }
      // Collapsed borders can make the integer scrollWidth-clientWidth delta -1 without any overflow.
      if (!finite(table.width) || table.width <= 0 || table.width > page.width - 24 || !finite(table.overflow) || table.overflow < -1 || table.overflow > 1 || !Array.isArray(table.cells) || !table.cells.length) add('README-RENDER-TABLE', `${subject}/table-${index + 1}`, `width=${observed(table.width)}; overflow=${observed(table.overflow)}; maximum width=${page.width - 24}; cells=${Array.isArray(table.cells) ? table.cells.length : 'missing'}`, 'Open the real disclosure, balance concise columns and retain the measured table and cells.');
      for (const [cellIndex, cell] of (Array.isArray(table.cells) ? table.cells : []).entries()) if (!cell || !finite(cell.width) || !finite(cell.height) || cell.width <= 0 || cell.height <= 0 || !finite(cell.overflow) || cell.overflow < -1 || cell.overflow > 1) add('README-RENDER-TABLE', `${subject}/table-${index + 1}/cell-${cellIndex + 1}`, `text=${JSON.stringify(cell?.text)}; width=${observed(cell?.width)}; height=${observed(cell?.height)}; overflow=${observed(cell?.overflow)}`, 'Shorten the cell or move secondary explanation below the table. Recapture the expanded table.');
    });
  }
  for (const name of names()) for (const width of toolPolicy().readme.widths) if (!seen.has(`${name}@${width}`)) invalid(`${name}@${width}`, 'Missing required desktop view.');
  return { status: findings.length ? 'FAILED' : 'PASSED', views: seen.size, findings };
}

export function runCli(){
  const flags = new Map();
  let result;
  try {
    const allowed = ['--inputs', '--capture', '--out'];
    for (let index = 2; index < process.argv.length; index += 2) {
      const flag = process.argv[index], value = process.argv[index + 1];
      if (!allowed.includes(flag) || flags.has(flag) || !value || value.startsWith('--')) throw new Error(`Invalid or duplicate argument: ${flag}`);
      flags.set(flag, value);
    }
    if (!allowed.every(key => flags.get(key))) throw new Error('Use --inputs <reader inputs.json> --capture <native capture.json> --out <new review.json>.');
    const inputFile = path.resolve(flags.get('--inputs')), inputRoot = path.dirname(inputFile), inputBytes = fs.readFileSync(inputFile), inputs = JSON.parse(inputBytes.toString('utf8')), documents = {};
    if (!Array.isArray(inputs.pages)) throw new Error('Reader inputs must contain a page inventory.');
    for (const page of inputs.pages) {
      const name = `${page?.edition}-${page?.module}`;
      if (!names().includes(name) || page.html !== name + '.html') throw new Error(`Unsafe or unowned reader source: ${name}`);
      const bytes = fs.readFileSync(path.join(inputRoot, name + '.md')), html = fs.readFileSync(path.join(inputRoot, page.html));
      if (sha(bytes) !== page.sourceSha256 || sha(html) !== page.htmlSha256) throw new Error(`Reader source identity changed: ${name}`);
      documents[name] = bytes.toString('utf8');
    }
    if (!rendererFingerprint(inputs.assets)) throw new Error('Reader inputs need distinct pinned renderer assets.');
    for (const asset of inputs.assets) if (sha(fs.readFileSync(asset.path)) !== asset.sha256) throw new Error(`Renderer asset identity changed: ${asset.name}`);
    const captureFile = path.resolve(flags.get('--capture')), captureBytes = fs.readFileSync(captureFile);
    result = { ...reviewReadmeRendering({ inputs, capture: JSON.parse(captureBytes.toString('utf8')), documents, inputsSha256: sha(inputBytes) }), inputSha256: sha(inputBytes), captureSha256: sha(captureBytes) };
  } catch (error) {
    result = { status: 'FAILED', findings: [finding('README-RENDER-INPUT', 'reader/input', error.message, 'Correct the named argument, JSON, source file or pinned asset. Use --inputs, --capture and a new --out path. Preserve original evidence and regenerate schema-2 captures after a source change.')] };
  }
  if (flags.get('--out')) {
    try { fs.writeFileSync(flags.get('--out'), JSON.stringify(result, null, 2) + '\n', { flag: 'wx' }); }
    catch (error) { result = { status: 'FAILED', findings: [finding('README-RENDER-OUTPUT', 'reader/output', error.message, 'Choose a new writable output file. Existing results are immutable; do not delete a failed observation merely to reuse its name.')] }; }
  }
  console.log(JSON.stringify(result));
  process.exitCode = result.status === 'PASSED' ? 0 : 1;
}
