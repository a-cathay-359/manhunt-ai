#!/usr/bin/env bash
set -euo pipefail

if ! command -v java >/dev/null 2>&1; then
  echo "Error: Java 21 (JDK 21) is required." >&2
  exit 1
fi

if [ -x "./gradlew" ]; then
  ./gradlew build
elif command -v gradle >/dev/null 2>&1; then
  gradle build
else
  echo "Error: Install Gradle 8.10+ (e.g. 'brew install gradle' or 'sdk install gradle') and re-run." >&2
  exit 1
fi

echo "Done. Compiled JARs are in build/libs/"
ls -lh build/libs/*.jar
