#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="${SCRIPT_DIR}/.."
LIB_DIR="${ROOT_DIR}/lib"
BIN_DIR="${ROOT_DIR}/bin"
SRC_DIR="${ROOT_DIR}/src/main/java"
RES_DIR="${ROOT_DIR}/src/main/resources"

mkdir -p "${BIN_DIR}"

CLASSPATH="${LIB_DIR}/*:${BIN_DIR}"

# Compile all Java sources
find "${SRC_DIR}" -name "*.java" >"${BIN_DIR}/sources.list"

if [[ ! -s "${BIN_DIR}/sources.list" ]]; then
  echo "No Java sources found." >&2
  exit 1
fi

javac -encoding UTF-8 -Xlint:deprecation -Xlint:unchecked -d "${BIN_DIR}" -cp "${CLASSPATH}" @"${BIN_DIR}/sources.list"

# Copy resources if present
if [[ -d "${RES_DIR}" ]]; then
  rsync -a --delete "${RES_DIR}/" "${BIN_DIR}/" 2>/dev/null || cp -R "${RES_DIR}/." "${BIN_DIR}/" || true
fi

# Create runnable JAR
MAIN_CLASS=com.example.watermark.cli.WatermarkApp
cd "${BIN_DIR}"
jar --create --file "${ROOT_DIR}/watermark-cli.jar" --main-class "${MAIN_CLASS}" -C "${BIN_DIR}" .

echo "Built watermark-cli.jar"
