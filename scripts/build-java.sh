#!/usr/bin/env bash
# Build the dependency-free Java CLI and package it as a runnable JAR.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAVA_DIR="$ROOT/java"

command -v javac >/dev/null 2>&1 || { echo "Error: javac no está instalado (JDK 17+)." >&2; exit 1; }
command -v jar >/dev/null 2>&1 || { echo "Error: jar no está instalado (JDK 17+)." >&2; exit 1; }

cd "$JAVA_DIR"
rm -rf build
mkdir -p build/classes build/data dist src/main/resources/data

cp "$ROOT"/data/contacts.csv "$ROOT"/data/people.csv "$ROOT"/data/sources.csv src/main/resources/data/

find src/main/java -name '*.java' > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt

cp -R src/main/resources/. build/classes/
printf 'Manifest-Version: 1.0\nMain-Class: com.prosegur.contactfinder.Main\n' > build/MANIFEST.MF

jar --create --file dist/prosegur-contact-finder.jar \
    --manifest build/MANIFEST.MF -C build/classes .

echo "Java listo: $JAVA_DIR/dist/prosegur-contact-finder.jar"
