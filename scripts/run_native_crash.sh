#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mvn -B -DskipTests package
bash native/build.sh
mkdir -p target/native-crash
ulimit -c unlimited || true
set +e
java -XX:ErrorFile=target/native-crash/hs_err_pid%p.log \
  -Djava.library.path=target/native -cp target/classes \
  ru.nsu.glushko.lab03.NativeCrashDemo
status=$?
set -e
if [[ "$status" -eq 0 ]]; then
  echo "The isolated native crash did not occur as expected." >&2
  exit 1
fi
shopt -s nullglob
logs=(target/native-crash/hs_err_pid*.log)
if [[ "${#logs[@]}" -eq 0 || ! -s "${logs[0]}" ]]; then
  echo "The JVM exited with status $status but no hs_err_pid log was created." >&2
  exit 1
fi
if ! grep -Eq "SIGSEGV|Problematic frame" "${logs[0]}"; then
  echo "Fatal error log does not identify a SIGSEGV/native problematic frame." >&2
  exit 1
fi
echo "Confirmed native SIGSEGV (exit=$status). JVM report: ${logs[0]}"
grep -A8 -E "Problematic frame|Native frames" "${logs[0]}" | head -40 || true
