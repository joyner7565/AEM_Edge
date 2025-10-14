#!/usr/bin/env bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="${SCRIPT_DIR}/.."
LIB_DIR="${ROOT_DIR}/lib"
BIN_DIR="${ROOT_DIR}/bin"

# Emits a classpath string including bin and all jars under lib/
if [[ -d "${LIB_DIR}" ]]; then
  echo "${BIN_DIR}:${LIB_DIR}/*"
else
  echo "${BIN_DIR}"
fi
