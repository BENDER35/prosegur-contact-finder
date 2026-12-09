#!/usr/bin/env bash
# Build both deliverables.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$ROOT/scripts/build-java.sh"
"$ROOT/scripts/build-dotnet.sh"
echo "Compilación completa."
