// Close only the focused value and return focus to its own summary.
document.addEventListener('keydown', function (event) {
  if (event.key !== 'Escape' || !(event.target instanceof Element)) return;
  var value = event.target.closest('details.atf-ui-value[open]');
  if (!value) return;
  var summary = value.querySelector(':scope > summary');
  if (!summary) return;
  value.open = false;
  summary.setAttribute('aria-expanded', 'false');
  summary.focus();
  event.preventDefault();
  event.stopPropagation();
}, true);
