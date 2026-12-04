#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_PATH="$SCRIPT_DIR/target/market-core-1.0-SNAPSHOT.jar"

if [[ -z "${JAVA_HOME:-}" ]] && [[ -x "/opt/homebrew/opt/openjdk/bin/java" ]]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk"
fi

JAVA_BIN="java"
if [[ -n "${JAVA_HOME:-}" ]] && [[ -x "${JAVA_HOME}/bin/java" ]]; then
    JAVA_BIN="${JAVA_HOME}/bin/java"
fi

if [[ ! -f "$JAR_PATH" ]]; then
    mvn -f "$SCRIPT_DIR/pom.xml" -q -DskipTests package >/dev/null
fi

exec "$JAVA_BIN" -jar "$JAR_PATH" "$@"
