#!/usr/bin/env bash
set -euo pipefail

# Ensure Homebrew OpenJDK is on PATH if system java is not configured
if ! command -v java >/dev/null 2>&1 || ! java -version >/dev/null 2>&1; then
    if [ -d "/opt/homebrew/opt/openjdk/bin" ]; then
        export PATH="/opt/homebrew/opt/openjdk/bin:$PATH"
    fi
fi

mkdir -p target/classes
find src/main/java -name "*.java" > target/sources.txt
javac -d target/classes @target/sources.txt

MODE="${1:---all}"
java -cp target/classes com.dsa2.sorting.benchmark.Main "$MODE"
