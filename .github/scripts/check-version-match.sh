#!/usr/bin/env bash
set -euo pipefail

android=$(tr -d '\r' < app/build.gradle.kts | sed -n 's/^ *versionName *= *"\([^"]*\)".*$/\1/p' | head -1)
ios=$(tr -d '\r' < iosApp/project.yml | sed -n 's/^ *MARKETING_VERSION: *"\{0,1\}\([0-9.]*\)"\{0,1\} *$/\1/p' | head -1)

if [ -z "$android" ]; then
  echo "::error file=app/build.gradle.kts::versionName not found"
  exit 1
fi
if [ -z "$ios" ]; then
  echo "::error file=iosApp/project.yml::MARKETING_VERSION not found"
  exit 1
fi
if [ "$android" != "$ios" ]; then
  echo "::error file=iosApp/project.yml::MARKETING_VERSION is $ios but versionName in app/build.gradle.kts is $android. Bump both together."
  exit 1
fi
echo "Android versionName and iOS MARKETING_VERSION are both $android"
