#!/usr/bin/env bash
# Build the .NET console app for Windows (self-contained, single file).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

command -v dotnet >/dev/null 2>&1 || { echo "Error: el SDK de .NET no está instalado (.NET 8+)." >&2; exit 1; }

RID="${RID:-win-x64}"
OUT="$ROOT/dist/$RID"

dotnet publish "$ROOT/dotnet/ProsegurContactFinder.csproj" \
    -c Release \
    -r "$RID" \
    --self-contained true \
    -p:PublishSingleFile=true \
    -p:EnableCompressionInSingleFile=true \
    -o "$OUT"

echo "Windows listo: $OUT/prosegur-contact-finder.exe"
