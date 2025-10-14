#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="${SCRIPT_DIR}/.."
LIB_DIR="${ROOT_DIR}/lib"
BIN_DIR="${ROOT_DIR}/bin"

JAR="${ROOT_DIR}/watermark-cli.jar"

if [[ ! -f "${JAR}" ]]; then
  echo "Build artifact not found. Building..." >&2
  "${SCRIPT_DIR}/build.sh"
fi

# Include vendor jars on classpath when running
exec java -cp "${JAR}:${LIB_DIR}/*" com.example.watermark.cli.WatermarkApp "$@"
