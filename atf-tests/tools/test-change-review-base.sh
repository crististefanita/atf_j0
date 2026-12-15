#!/usr/bin/env bash
set -euo pipefail

refuse() {
  printf 'TEST-CHANGE-BASE: %s\n' "$1" >&2
  exit 2
}

candidate="$1"
base="$2"
oid='^([a-f0-9]{40}|[a-f0-9]{64})$'
[[ "$base" =~ $oid ]] || refuse 'supply a full lowercase review commit SHA'

head="$(git rev-parse --verify HEAD)" || refuse 'check out the candidate commit'
[[ "$candidate" == "$head" ]] || refuse 'the checkout differs from the candidate commit'

resolved="$(git rev-parse --verify "$base^{commit}" 2>/dev/null)" \
  || refuse 'fetch the reviewed commit and its history'
[[ "$base" == "$resolved" ]] || refuse 'the review base must name a commit object'
[[ "$base" != "$head" ]] || refuse 'the review base must differ from the candidate'
git merge-base --is-ancestor "$base" "$head" \
  || refuse 'the review base must be an ancestor of the candidate'

printf 'TEST-CHANGE-BASE-ACCEPTED %s %s\n' "$base" "$head"
