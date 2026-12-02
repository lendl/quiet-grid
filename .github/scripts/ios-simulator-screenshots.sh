#!/usr/bin/env bash
set -euo pipefail

if [ $# -ne 2 ]; then
  echo "usage: IOS18=<required|optional|skip> ios-simulator-screenshots.sh <path to QuietGrid.app> <output dir>" >&2
  exit 2
fi

app=$1
out=$2
ios18_mode=${IOS18:-optional}
bundle_id=com.quietgrid.app
mkdir -p "$out"
out=$(cd "$out" && pwd)

sim() {
  local attempt status
  for attempt in 1 2 3 4; do
    status=0
    xcrun simctl "$@" || status=$?
    if [ "$status" -ne 134 ]; then
      return "$status"
    fi
    echo "::warning::simctl $1 aborted (exit 134), retry $attempt of 4 in 10 s" >&2
    sleep 10
  done
  xcrun simctl "$@"
}

json=$(sim list devices available --json)
runtimes=$(echo "$json" | jq -r '.devices | keys[] | select(test("\\.iOS-[0-9-]+$"))' | sort -V)
newest=$(echo "$runtimes" | tail -1)
ios18=$(echo "$runtimes" | grep '\.iOS-18-' | tail -1 || true)

pick() {
  echo "$json" | jq -r --arg rt "$1" --arg prefix "$2" '
    [.devices[$rt][]? | select(.name | startswith($prefix))] as $all
    | [$all[] | select(.name | test("^" + $prefix + " [0-9]"))] + $all
    | first | .udid // empty'
}

collect_crash_evidence() {
  local label=$1 udid=$2
  local container prefs
  container=$(xcrun simctl get_app_container "$udid" "$bundle_id" data 2>/dev/null || true)
  prefs="$container/Library/Preferences/$bundle_id.plist"
  if [ -n "$container" ] && [ -f "$prefs" ]; then
    plutil -p "$prefs" > "$out/$label-user-defaults.txt" 2>&1 || true
  fi
  xcrun simctl spawn "$udid" log show --last 3m --style compact \
    --predicate 'process == "QuietGrid" OR eventMessage CONTAINS "com.quietgrid.app"' \
    > "$out/$label-system.log" 2>&1 || true
  find "$HOME/Library/Logs/DiagnosticReports" -name 'QuietGrid*' -mmin -10 -exec cp {} "$out/" \; 2>/dev/null || true
  echo "::group::$label exception messages"
  grep -n -E 'Exception|Error' "$out/$label-stderr.log" 2>/dev/null | grep -v -E '^\S+\s+at ' | head -n 20 || echo "no exception line in stderr"
  echo "::endgroup::"
  echo "::group::$label app stderr (first 40 lines)"
  head -n 40 "$out/$label-stderr.log" 2>/dev/null || echo "no stderr captured"
  echo "::endgroup::"
  echo "::group::$label app stderr (last 80 lines)"
  tail -n 80 "$out/$label-stderr.log" 2>/dev/null || echo "no stderr captured"
  echo "::endgroup::"
  echo "::group::$label recorded crash report"
  grep -A 60 'crash_report_text' "$out/$label-user-defaults.txt" 2>/dev/null || echo "no crash report in user defaults"
  echo "::endgroup::"
  echo "::group::$label crash report files"
  ls -la "$out"/QuietGrid* 2>/dev/null || echo "no .ips crash report found"
  echo "::endgroup::"
}

shoot() {
  local label=$1 runtime=$2 prefix=$3 required=$4
  shift 4
  local udid=""
  if [ -n "$runtime" ]; then
    udid=$(pick "$runtime" "$prefix")
  fi
  if [ -z "$udid" ]; then
    if [ "$required" = "yes" ]; then
      echo "::error::$label: no $prefix simulator for runtime '${runtime:-none}'"
      exit 1
    fi
    echo "::warning::$label: no $prefix simulator for runtime '${runtime:-none}', skipped"
    return 0
  fi

  echo "$label: $udid ($runtime)"
  sim boot "$udid"
  sim bootstatus "$udid" -b
  sim install "$udid" "$app"
  local launched pid
  launched=$(sim launch --stdout="$out/$label-stdout.log" --stderr="$out/$label-stderr.log" "$udid" "$bundle_id" ${@+"$@"})
  pid=${launched##* }
  echo "$label: launched as pid $pid"
  sleep 15
  if ! kill -0 "$pid" 2>/dev/null; then
    echo "::error::$label: app is not running (pid $pid is gone)"
    sim io "$udid" screenshot "$out/$label-not-running.png" || true
    collect_crash_evidence "$label" "$udid"
    exit 1
  fi
  sim io "$udid" screenshot "$out/$label.png"
  sim shutdown "$udid"
}

shoot iphone-newest "$newest" iPhone yes
shoot iphone-newest-fr "$newest" iPhone yes -AppleLanguages "(fr)" -AppleLocale fr_FR
shoot ipad-newest "$newest" iPad yes
case "$ios18_mode" in
  required) shoot iphone-ios18 "$ios18" iPhone yes ;;
  optional) shoot iphone-ios18 "$ios18" iPhone no ;;
  skip) echo "iphone-ios18: skipped (IOS18=skip)" ;;
  *) echo "::error::unknown IOS18 mode '$ios18_mode'"; exit 2 ;;
esac
