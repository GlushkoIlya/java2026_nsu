#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"
mkdir -p "$ROOT/target/native" "$ROOT/target/generated-sources/jni" "$ROOT/target/classes"
javac -h "$ROOT/target/generated-sources/jni" -d "$ROOT/target/classes" "$ROOT/src/main/java/ru/nsu/glushko/lab03/NativeOps.java" "$ROOT/src/main/java/ru/nsu/glushko/lab04/NativeMatrix.java"
case "$(uname -s)" in Linux) os=linux; shared="-shared -fPIC"; ext=so;; Darwin) os=darwin; shared="-dynamiclib"; ext=dylib;; *) echo unsupported OS; exit 1;; esac
for f in "$ROOT"/native/*.c; do [ -f "$f" ] || continue; n="$(basename "$f" .c)"; gcc $shared "${C_OPT:--O2}" -I"$ROOT/target/generated-sources/jni" -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/$os" "$f" -o "$ROOT/target/native/lib$n.$ext"; done
