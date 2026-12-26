#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
options=()
for arg in "$@"; do
    case "$arg" in
        clean|--clean) options+=(--clean) ;;
        --offline) options+=(--offline) ;;
        *) echo "Unexpected argument: $arg" >&2; exit 2 ;;
    esac
done
"${PYTHON:-python3}" scripts/prepare_release.py --build --minecraft "${MINECRAFT_TARGET:-1.21.1}" "${options[@]}"
