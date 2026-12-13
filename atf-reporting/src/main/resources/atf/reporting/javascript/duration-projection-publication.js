function markDuration(element, value, source) {
  if (!element) return;
  if (element.getAttribute('data-duration-ms') !== String(value))
    element.setAttribute('data-duration-ms', String(value));
  if (element.getAttribute('data-duration-source') !== source)
    element.setAttribute('data-duration-source', source);
}
function publishDuration(element, value, source) {
  if (!element) return;
  var formatted = atfFormatDuration(value);
  if (text(element, '') !== formatted) element.textContent = formatted;
  markDuration(element, value, source);
}
function publishLabeledDuration(element, value, source, label) {
  if (!element) return;
  publishDuration(element, value, source);
  var caption = label + ' ' + atfFormatDuration(value);
  durationAttr(element, 'data-duration-label', label);
  durationAttr(element, 'title', caption);
  durationAttr(element, 'aria-label', caption);
}
function classDurationSummary(root) {
  var summary = {total: 0, count: 0, elapsedCount: 0, steps: 0, stepCount: 0},
    cards = isClassRoot(root) ? directScenarioCards(root).filter(durationChildVisible) : [];
  cards.forEach(function (card) {
    var value = durationNumber(card, 'data-duration-ms');
    if (value === null) return;
    summary.total += value;
    summary.count++;
    if (card.getAttribute('data-duration-source') !== 'scenario-elapsed') return;
    summary.elapsedCount++;
    var steps = durationNumber(card, 'data-atf-step-total-ms');
    if (steps !== null) { summary.steps += steps; summary.stepCount++; }
  });
  return summary;
}
function publishClassDuration(root, summary) {
  var labels = q('.test-detail .text-sm > span', root).filter(e => !e.classList.contains('badge'));
  var detail = root.querySelector('.detail-head .info > .badge-default:not(.uri-anchor):not(.pointer)');
  var elapsed = summary.elapsedCount === summary.count, source = elapsed ? 'scenario-elapsed-sum' : 'aggregated';
  [labels.length > 1 ? labels[labels.length - 1] : null, detail].forEach(field => {
    if (elapsed) publishLabeledDuration(field, summary.total, source, 'Scenario elapsed sum');
    else publishDuration(field, summary.total, source);
  });
  markDuration(root, summary.total, source);
  if (elapsed && summary.stepCount) durationAttr(root, 'data-atf-step-total-ms', summary.steps);
  else root.removeAttribute('data-atf-step-total-ms');
}
function aggregateClassDurations() {
  testItems();
  aggregateNodeDurations();
  classItems().forEach(function (root) {
    var summary = classDurationSummary(root);
    if (summary.count) publishClassDuration(root, summary);
  });
  normalizeProjectedDurations();
  normalizeHeaderMetadata();
  var tests = document.getElementById('test-view');
  if (tests) tests.setAttribute('data-atf-duration-ready', 'true');
}
