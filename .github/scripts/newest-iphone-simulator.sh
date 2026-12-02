#!/usr/bin/env bash
set -euo pipefail

json=$(xcrun simctl list devices available --json)
runtime=$(echo "$json" | jq -r '.devices | keys[] | select(test("\\.iOS-[0-9-]+$"))' | sort -V | tail -1)
udid=$(echo "$json" | jq -r --arg rt "$runtime" --arg prefix iPhone '
  [.devices[$rt][]? | select(.name | startswith($prefix))] as $all
  | [$all[] | select(.name | test("^" + $prefix + " [0-9]"))] + $all
  | first | .udid // empty')

if [ -z "$udid" ]; then
  echo "::error::no iPhone simulator for runtime '${runtime:-none}'" >&2
  exit 1
fi
name=$(echo "$json" | jq -r --arg rt "$runtime" --arg udid "$udid" '.devices[$rt][] | select(.udid == $udid) | .name')
echo "Using simulator $name ($udid, $runtime)" >&2
echo "$udid"
