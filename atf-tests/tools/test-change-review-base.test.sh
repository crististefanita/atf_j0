#!/usr/bin/env bash
set -euo pipefail

guard="$(cd -- "$(dirname -- "$0")" && pwd -P)/test-change-review-base.sh"
temp_root="$(cd -- "${TMPDIR:-/tmp}" && pwd -P)"
fixture="$(mktemp -d "$temp_root/atf-review-fixture.XXXXXXXX")"
[[ "$(cd -- "$fixture" && pwd -P)" == "$temp_root/atf-review-fixture."* ]]
trap 'rm -rf -- "$fixture"' EXIT
cd -- "$fixture"
git init -q --initial-branch=main
git config user.name 'ATF review fixture'
git config user.email 'fixture@example.invalid'
git config commit.gpgsign false
git config tag.gpgsign false
git commit -qm base --allow-empty
base="$(git rev-parse HEAD)"

git checkout -qb sibling
git commit -qm sibling --allow-empty
sibling="$(git rev-parse HEAD)"

git checkout -q main
git commit -qm candidate --allow-empty
candidate="$(git rev-parse HEAD)"
git tag -am 'Annotated ref' fixture-tag "$base"
tag="$(git rev-parse fixture-tag)"

expect_refusal() {
  local detail="$1" output status=0
  shift
  output="$(bash "$guard" "$@" 2>&1)" || status=$?
  if [[ "$status" != 2 || "$output" != "TEST-CHANGE-BASE: $detail" ]]; then
    printf 'Expected "%s", observed exit %s and "%s"\n' "$detail" "$status" "$output" >&2
    return 1
  fi
}

[[ "$(bash "$guard" "$candidate" "$base")" == "TEST-CHANGE-BASE-ACCEPTED $base $candidate" ]]
expect_refusal 'the review base must differ from the candidate' "$candidate" "$candidate"
expect_refusal 'the review base must be an ancestor of the candidate' "$candidate" "$sibling"
expect_refusal 'the review base must name a commit object' "$candidate" "$tag"
expect_refusal 'the checkout differs from the candidate commit' "$sibling" "$base"
expect_refusal 'supply a full lowercase review commit SHA' "$candidate" HEAD
printf 'Git review base fixtures passed\n'
