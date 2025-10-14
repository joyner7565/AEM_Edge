#!/usr/bin/env bash
set -euo pipefail
if [[ $# -lt 1 ]]; then
  echo "Usage: $0 path/to/some.jar" >&2
  exit 1
fi
JAR="$1"
if [[ ! -f "$JAR" ]]; then
  echo "Jar not found: $JAR" >&2
  exit 1
fi
jar tf "$JAR" | sed -n '1,200p'
