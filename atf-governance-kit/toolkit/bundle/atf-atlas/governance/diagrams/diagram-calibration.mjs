const browserFields = new Set([
  'quality', 'issues', 'spacing', 'band', 'labelSurface', 'labelRoutes', 'appearance', 'density',
]);
const geometryKeys = [
  'nodeOverlaps', 'labelOverlaps', 'labelNodeOverlaps', 'routeHits', 'clipped',
  'missingArrows', 'missingBoundaryCues', 'missingActionCues',
];
const fittedGeometryKeys = [...geometryKeys, 'horizontalOverflow', 'smallText'];

const isRecord = value => value !== null && typeof value === 'object' && !Array.isArray(value);
const sameProjection = (left, right) => JSON.stringify(left) === JSON.stringify(right);

function nativeProjection(diagram) {
  if (!isRecord(diagram)) return diagram;
  return Object.fromEntries(Object.entries(diagram).filter(([field]) => !browserFields.has(field)));
}

function sourceDifference(expected, observed) {
  if (!Array.isArray(observed)) return 'Missing native diagram inventory. Capture the ordered diagrams with their labels, legends and references.';
  for (let index = 0; index < Math.max(expected.length, observed.length); index++) {
    const source = expected[index];
    const actual = observed[index];
    if (!source) return `Unexpected diagram ${JSON.stringify(actual?.id ?? '(unidentified)')} at position ${index + 1}; the source projection ends at ${expected.length}.`;
    if (index >= observed.length) return `Missing diagram ${JSON.stringify(source.id)} at position ${index + 1}.`;
    if (actual?.id !== source.id) {
      return `Expected diagram ${JSON.stringify(source.id)} at position ${index + 1}, observed ${JSON.stringify(actual?.id ?? '(unidentified)')}.`;
    }
    if (!sameProjection(source, actual)) {
      const fields = [...new Set([...Object.keys(source), ...Object.keys(actual)])];
      const difference = fields.find(field => !sameProjection(source[field], actual[field]));
      return `Diagram ${JSON.stringify(source.id)} at position ${index + 1} differs from its source projection in ${difference ?? 'field order'}.`;
    }
  }
  return null;
}

function geometryDifference(observed, keys) {
  if (!Array.isArray(observed)) return 'Missing native graph observations.';
  return observed.flatMap((diagram, index) => {
    const quality = diagram?.quality;
    if (isRecord(quality) && Object.keys(quality).length === keys.length
        && keys.every(key => Object.hasOwn(quality, key) && quality[key] === 0)) return [];
    const id = diagram?.id ?? `diagram at position ${index + 1}`;
    const details = Array.isArray(diagram?.issues) && diagram.issues.length
      ? diagram.issues.join('; ')
      : JSON.stringify(quality) ?? 'missing geometry measurements';
    return [`${id} ${details}`];
  }).join(' | ');
}

/** Review the selected source projection and the captured native geometry as separate observations. */
export function reviewSourceBoundDiagrams(expected, observed, {fitted = false} = {}) {
  const findings = [];
  const source = sourceDifference(expected, Array.isArray(observed) ? observed.map(nativeProjection) : observed);
  if (source) findings.push({code: 'DIAGRAM_SOURCE', observation: source});
  const geometry = geometryDifference(observed, fitted ? fittedGeometryKeys : geometryKeys);
  if (geometry) findings.push({code: 'DIAGRAM_GEOMETRY', observation: `Repair observed graph geometry and visible cues: ${geometry}`});
  return findings;
}
