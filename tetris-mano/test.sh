#!/usr/bin/env bash
# Ejecuta todas las pruebas: JUnit 5 (Java, via Maven) y unittest (Python).
set -euo pipefail
cd "$(dirname "$0")"

echo "== Pruebas Java (JUnit 5) =="
mvn -q test
echo "OK: pruebas Java en verde (informe en target/surefire-reports)"

echo
echo "== Pruebas Python (unittest) =="
PY="python3"
[[ -x ".venv/bin/python" ]] && PY=".venv/bin/python"
"$PY" -m unittest discover -s tracker/tests -v
