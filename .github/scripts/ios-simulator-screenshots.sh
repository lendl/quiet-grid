#!/usr/bin/env bash
set -euo pipefail

if [ $# -ne 2 ]; then
  echo "usage: IOS18=<required|optional|skip|only> [SHOT=<label>] ios-simulator-screenshots.sh <path to QuietGrid.app> <output dir>" >&2
  exit 2
fi

app=$1
out=$2
ios18_mode=${IOS18:-optional}
case "$ios18_mode" in
  required|optional|skip|only) ;;
  *) echo "::error::unknown IOS18 mode '$ios18_mode'"; exit 2 ;;
esac
only_shot=${SHOT:-}
shot_matched=""
bundle_id=com.quietgrid.app
mkdir -p "$out"
out=$(cd "$out" && pwd)
failed=""

with_limit() {
  local limit=$1
  shift
  perl -e '
    my $limit = shift;
    my $pid = fork() // die "fork: $!\n";
    if ($pid == 0) { setpgrp(0, 0); exec @ARGV or die "exec $ARGV[0]: $!\n"; }
    $SIG{ALRM} = sub { kill "KILL", -$pid; waitpid($pid, 0); exit 142; };
    alarm $limit;
    waitpid($pid, 0);
    exit(($? & 127) ? 128 + ($? & 127) : $? >> 8);
  ' "$limit" "$@"
}

sim() {
  local limit=$1 attempt status
  shift
  for attempt in 1 2 3 4 5; do
    echo "[$(date +%T)] simctl $*" >&2
    status=0
    with_limit "$limit" xcrun simctl "$@" || status=$?
    if [ "$status" -eq 142 ]; then
      echo "::error::simctl $1 did not finish within $limit s" >&2
      return "$status"
    fi
    if [ "$status" -ne 134 ] || [ "$attempt" -eq 5 ]; then
      return "$status"
    fi
    echo "::warning::simctl $1 aborted (exit 134), retry $attempt of 4 in 10 s" >&2
    sleep 10
  done
}

sw_vers > "$out/env-macos.txt" 2>&1 || true
xcodebuild -version >> "$out/env-macos.txt" 2>&1 || true
sim 120 list --json > "$out/simctl-list.json" || true

json=$(sim 120 list devices available --json)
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
  container=$(sim 60 get_app_container "$udid" "$bundle_id" data 2>/dev/null || true)
  prefs="$container/Library/Preferences/$bundle_id.plist"
  if [ -n "$container" ] && [ -f "$prefs" ]; then
    plutil -p "$prefs" > "$out/$label-user-defaults.txt" 2>&1 || true
  fi
  sim 120 spawn "$udid" log show --last 3m --style compact \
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

collect_simulator_evidence() {
  local label=$1 udid=$2 logs="$HOME/Library/Logs/CoreSimulator"
  ps axo pid,etime,command | grep -i -E 'simctl|CoreSimulator|launchd_sim|SimulatorTrampoline' | grep -v grep \
    > "$out/$label-simulator-processes.txt" 2>&1 || true
  cp "$logs/CoreSimulator.log" "$out/$label-CoreSimulator.log" 2>/dev/null || true
  if [ -d "$logs/$udid" ]; then
    tar -czf "$out/$label-device-logs.tar.gz" -C "$logs" "$udid" 2>/dev/null || true
  fi
  with_limit 180 log show --last 20m --style compact \
    --predicate 'subsystem BEGINSWITH "com.apple.CoreSimulator" OR process == "CoreSimulatorService" OR process == "simctl"' \
    > "$out/$label-host-coresimulator.log" 2>&1 || true
  echo "::group::$label simulator processes"
  cat "$out/$label-simulator-processes.txt" 2>/dev/null || true
  echo "::endgroup::"
  echo "::group::$label CoreSimulator host log (last 60 lines)"
  tail -n 60 "$out/$label-host-coresimulator.log" 2>/dev/null || true
  echo "::endgroup::"
}

shoot() {
  local label=$1 udid=$2
  shift 2
  sim 300 boot "$udid"
  sim 600 bootstatus "$udid" -b
  sim 300 install "$udid" "$app"
  local launched pid
  launched=$(sim 300 launch --stdout="$out/$label-stdout.log" --stderr="$out/$label-stderr.log" "$udid" "$bundle_id" ${@+"$@"})
  pid=${launched##* }
  echo "$label: launched as pid $pid"
  sleep 15
  if ! kill -0 "$pid" 2>/dev/null; then
    echo "::error::$label: app is not running (pid $pid is gone)"
    sim 300 io "$udid" screenshot "$out/$label-not-running.png" || true
    collect_crash_evidence "$label" "$udid"
    exit 1
  fi
  sim 300 io "$udid" screenshot "$out/$label.png"
  sim 300 shutdown "$udid"
}

run_shot() {
  local label=$1 runtime=$2 prefix=$3 required=$4 udid="" status
  shift 4
  if [ -n "$only_shot" ] && [ "$label" != "$only_shot" ]; then
    echo "$label: skipped (SHOT=$only_shot)"
    return 0
  fi
  shot_matched=yes
  if [ -n "$runtime" ]; then
    udid=$(pick "$runtime" "$prefix")
  fi
  if [ -z "$udid" ]; then
    if [ "$required" = "yes" ]; then
      echo "::error::$label: no $prefix simulator for runtime '${runtime:-none}'"
      failed="$failed $label"
    else
      echo "::warning::$label: no $prefix simulator for runtime '${runtime:-none}', skipped"
    fi
    return 0
  fi

  echo "$label: $udid ($runtime)"
  set +e
  ( set -e; shoot "$label" "$udid" ${@+"$@"} )
  status=$?
  set -e
  if [ "$status" -ne 0 ]; then
    echo "::error::$label failed (exit code $status), going on with the next simulator"
    failed="$failed $label"
    collect_simulator_evidence "$label" "$udid"
    sim 300 shutdown "$udid" || true
  fi
}

if [ "$ios18_mode" = only ]; then
  echo "newest iOS shots: skipped (IOS18=only)"
else
  run_shot iphone-newest "$newest" iPhone yes
  run_shot iphone-newest-fr "$newest" iPhone yes -AppleLanguages "(fr)" -AppleLocale fr_FR
  run_shot ipad-newest "$newest" iPad yes
fi
case "$ios18_mode" in
  required|only) run_shot iphone-ios18 "$ios18" iPhone yes ;;
  optional) run_shot iphone-ios18 "$ios18" iPhone no ;;
  skip) echo "iphone-ios18: skipped (IOS18=skip)" ;;
esac

if [ -n "$only_shot" ] && [ -z "$shot_matched" ]; then
  echo "::error::SHOT=$only_shot matches no shot"
  failed="$failed $only_shot"
fi

if [ -n "$failed" ]; then
  echo "::error::failed:$failed"
  exit 1
fi
