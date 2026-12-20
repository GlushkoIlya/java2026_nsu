#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
mvn -B -DskipTests package
RESULT="${1:-matrix-benchmarks.txt}"
: > "$RESULT"
for optimization in -O0 -O2 -O3; do
  echo "C_OPT=$optimization" | tee -a "$RESULT"
  C_OPT="$optimization" bash native/build.sh
  java -Djava.library.path=target/native -cp target/classes \
    ru.nsu.glushko.lab04.MatrixBenchmark --sizes=128,1024 --repeats=3 | tee -a "$RESULT"
done
