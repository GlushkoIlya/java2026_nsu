#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mvn -B -DskipTests package
bash native/build.sh
ulimit -c unlimited || true
set +e
java -Djava.library.path=target/native -cp target/classes \
  ru.nsu.glushko.lab03.NativeCrashDemo
status=$?
set -e
if [[ "$status" -eq 0 ]]; then
  echo "The isolated native crash did not occur as expected." >&2
  exit 1
fi
echo "The demo JVM exited with status $status; inspect hs_err_pid*.log/core with gdb and addr2line."
