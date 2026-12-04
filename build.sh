#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Error: Maven (mvn) is required to build market-core." >&2
    exit 1
fi

if [[ -z "${JAVA_HOME:-}" ]] && [[ -x "/opt/homebrew/opt/openjdk/bin/java" ]]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk"
fi

mvn clean package
