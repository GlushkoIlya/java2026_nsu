#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
test -d vendor/gson/gson/src/main/java
main_files="$(find vendor/gson/gson/src/main/java -name '*.java' ! -name module-info.java | wc -l)"
test_files="$(find vendor/gson/gson/src/test/java -name '*.java' | wc -l)"
main_lines="$(find vendor/gson/gson/src/main/java -name '*.java' ! -name module-info.java -print0 | xargs -0 cat | wc -l)"
test "$main_files" -ge 10
test "$test_files" -ge 10
test "$main_lines" -ge 1000
echo "Gson sources: $main_files files, $main_lines lines; upstream tests: $test_files files."
if [[ "${1:-}" == "--sources-only" ]]; then exit 0; fi
for scenario in no-op full keep-classes keep-method-name keep-signature; do
  test -s "target/java2026-labs-1.0-SNAPSHOT-proguard-$scenario.jar"
done
echo "All five ProGuard scenario JARs are present."
