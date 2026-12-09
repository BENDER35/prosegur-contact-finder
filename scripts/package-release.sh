#!/usr/bin/env bash
# Stage the release tree and build the distributable ZIP.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="1.0.1"
NAME="prosegur-contact-finder-$VERSION"
STAGE="$ROOT/dist/release/$NAME"
ZIP="$ROOT/dist/release/$NAME.zip"

"$ROOT/scripts/build-all.sh"

rm -rf "$STAGE"
mkdir -p "$STAGE/windows" "$STAGE/linux" "$STAGE/docs" "$STAGE/data"

cp "$ROOT/README.md" "$ROOT/CHANGELOG.md" "$ROOT/LICENSE" "$STAGE/"
cp "$ROOT"/docs/*.md "$STAGE/docs/"
cp "$ROOT"/data/*.csv "$STAGE/data/"
cp "$ROOT/dist/win-x64/prosegur-contact-finder.exe" "$STAGE/windows/"
cp "$ROOT/java/dist/prosegur-contact-finder.jar" "$STAGE/linux/"
cp "$ROOT/linux/prosegur-contact-finder" "$STAGE/linux/"
chmod +x "$STAGE/linux/prosegur-contact-finder"

cat > "$STAGE/windows/LEEME.txt" <<EOF
Prosegur Contact Finder $VERSION (Windows)
=======================================

Ejecuta prosegur-contact-finder.exe desde PowerShell o CMD:

  .\prosegur-contact-finder.exe --help
  .\prosegur-contact-finder.exe search "Christian Gut"
  .\prosegur-contact-finder.exe contacts --country ES

El ejecutable incluye los datos. Para usar datos propios, crea una carpeta
"data" junto al .exe con contacts.csv, people.csv y sources.csv, o indica:

  .\prosegur-contact-finder.exe --data C:\ruta\a\data search Madrid

No requiere instalar .NET. Consulta README.md y docs/ para más información.
EOF

cat > "$STAGE/linux/LEEME.txt" <<EOF
Prosegur Contact Finder $VERSION (Linux/macOS)
===========================================

Requiere Java 17 o superior. Desde una terminal:

  ./prosegur-contact-finder --help
  ./prosegur-contact-finder search "Christian Gut"
  ./prosegur-contact-finder contacts --country ES

También puedes ejecutar directamente el JAR:

  java -jar prosegur-contact-finder.jar --help

El JAR incluye los datos. Para usar datos propios, crea una carpeta "data"
junto al JAR con contacts.csv, people.csv y sources.csv, o indica:

  java -jar prosegur-contact-finder.jar --data /ruta/a/data search Madrid

Consulta README.md y docs/ para más información.
EOF

cd "$ROOT/dist/release"
rm -f "$ZIP"
if command -v zip >/dev/null 2>&1; then
    zip -qr "$ZIP" "$NAME"
else
    python3 - "$NAME" "$ZIP" <<'PY'
import os, sys, zipfile
name, out = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    for base, _, files in os.walk(name):
        for f in files:
            p = os.path.join(base, f)
            z.write(p, p)
PY
fi
( cd "$ROOT/dist/release" && sha256sum "$NAME.zip" > "$NAME.sha256" )

echo "Release: $ZIP"
echo "Hash:    $ZIP.sha256"
