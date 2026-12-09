#!/usr/bin/env bash
# Functional smoke tests for both implementations.
# Usage: scripts/test.sh [--network]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR="$ROOT/java/dist/prosegur-contact-finder.jar"
DOTNET_BIN="$ROOT/dotnet/bin/Release/net10.0/prosegur-contact-finder"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

RUN_NETWORK=0
[[ "${1:-}" == "--network" ]] && RUN_NETWORK=1

fail() { echo "FALLO: $*" >&2; exit 1; }
ok() { echo "  ok - $*"; }

echo "== Compilando versiones de prueba =="
"$ROOT/scripts/build-java.sh" >/dev/null
dotnet build "$ROOT/dotnet/ProsegurContactFinder.csproj" -c Release -v q >/dev/null
[[ -f "$JAR" ]] || fail "no se generó el JAR"
[[ -x "$DOTNET_BIN" ]] || fail "no se generó el binario .NET"

run_java() { java -jar "$JAR" "$@"; }
run_dotnet() { "$DOTNET_BIN" "$@"; }

echo "== Pruebas básicas =="
run_java version | grep -q "1.0.1" || fail "version Java"
run_dotnet version | grep -q "1.0.1" || fail "version .NET"
ok "version"

run_java --help | grep -qi "search" || fail "ayuda Java"
run_dotnet --help | grep -qi "search" || fail "ayuda .NET"
ok "ayuda"

run_java --lang en stats | grep -q "Contacts: 72" || fail "stats en inglés Java"
run_dotnet --lang en stats | grep -q "Contacts: 72" || fail "stats en inglés .NET"
for lang in es en eu ast; do
    run_java --lang "$lang" version >/dev/null || fail "idioma $lang Java"
    run_dotnet --lang "$lang" version >/dev/null || fail "idioma $lang .NET"
done
ok "estadísticas e idiomas"

run_java search "Christian Gut" --limit 5 | grep -q "Christian Gut Revoredo" || fail "búsqueda Java"
run_dotnet search "Christian Gut" --limit 5 | grep -q "Christian Gut Revoredo" || fail "búsqueda .NET"
ok "búsqueda por nombre"

run_java search Madrid --type contacts --country ES | grep -q "Delegación Madrid" || fail "filtros Java"
run_dotnet search Madrid --type contacts --country ES | grep -q "Delegación Madrid" || fail "filtros .NET"
ok "filtros de país y tipo"

run_java contacts --country ES --format json > "$WORK/es-java.json"
run_dotnet contacts --country ES --format json > "$WORK/es-dotnet.json"
run_java contacts --country US --format json > "$WORK/us-java.json"
python3 - "$WORK/es-java.json" "$WORK/es-dotnet.json" "$WORK/us-java.json" <<'PY'
import json, sys
es_j = json.load(open(sys.argv[1], encoding="utf-8"))
es_d = json.load(open(sys.argv[2], encoding="utf-8"))
us = json.load(open(sys.argv[3], encoding="utf-8"))
def codes(doc):
    return {r["country_code"] for r in doc["results"]}
if codes(es_j) != {"ES"} or codes(es_d) != {"ES"}:
    raise SystemExit(f"--country ES devolvió países incorrectos: {codes(es_j)} / {codes(es_d)}")
if es_j["count"] != 10 or es_d["count"] != 10:
    raise SystemExit(f"--country ES recuento inesperado: {es_j['count']} / {es_d['count']}")
if codes(us) != {"US"} or us["count"] != 36:
    raise SystemExit(f"--country US devolvió {codes(us)} ({us['count']})")
PY
ok "filtro de país exacto (ES no casa con Estados Unidos)"

run_java contacts --country MX --format csv | head -1 | grep -q "^type,id,name" || fail "csv Java"
run_dotnet contacts --country MX --format csv | head -1 | grep -q "^type,id,name" || fail "csv .NET"
ok "salida CSV"

run_java people --area board --format json > "$WORK/java.json"
run_dotnet people --area board --format json > "$WORK/dotnet.json"
python3 - "$WORK/java.json" "$WORK/dotnet.json" <<'PY'
import json, sys
a = json.load(open(sys.argv[1], encoding="utf-8"))
b = json.load(open(sys.argv[2], encoding="utf-8"))
if a["count"] != 20 or b["count"] != 20:
    raise SystemExit(f"recuento inesperado: {a['count']} / {b['count']}")
if a["results"] != b["results"]:
    raise SystemExit("las salidas JSON de Java y .NET no coinciden")
PY
ok "JSON y paridad Java/.NET"

run_java search "zzzz-no-existe" | grep -q "Sin resultados" || fail "sin resultados Java"
run_dotnet search "zzzz-no-existe" | grep -q "Sin resultados" || fail "sin resultados .NET"
ok "sin resultados"

if run_java comando-invalido >/dev/null 2>&1; then fail "comando inválido devolvió 0"; fi
if run_dotnet --format xml version >/dev/null 2>&1; then fail "formato inválido devolvió 0"; fi
ok "errores de uso"

if [[ $RUN_NETWORK -eq 1 ]]; then
    echo "== Comprobación de fuentes (red) =="
    run_java check-sources --timeout 15 > "$WORK/sources.txt" || true
    tail -1 "$WORK/sources.txt" | grep -q "Fuentes verificadas" || fail "check-sources Java"
    grep -q "\[OK" "$WORK/sources.txt" || fail "ninguna fuente respondió"
    ok "check-sources"
fi

echo
echo "Todas las pruebas han pasado."
