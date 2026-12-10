#!/usr/bin/env bash
# Compila y ejecuta Tetris Mano sin necesidad de Maven (solo JDK 21+).
#   ./run.sh                 juego con camara (lanza tracker/hand_tracker.py)
#   ./run.sh --no-camera     solo teclado
#   ./run.sh --help          todas las opciones
set -euo pipefail
cd "$(dirname "$0")"

CP_LIB="lib/gamelab-1.0.1.jar"
OUT="target/classes"

# Si existe el entorno virtual del proyecto, usarlo para el rastreador de manos
if [[ -z "${TETRIS_PYTHON:-}" && -x ".venv/bin/python" ]]; then
    export TETRIS_PYTHON="$PWD/.venv/bin/python"
fi

mkdir -p "$OUT"
javac -encoding UTF-8 -cp "$CP_LIB" -d "$OUT" $(find src/main/java -name '*.java')
exec java -cp "$OUT:$CP_LIB" tetrismano.ui.TetrisMano "$@"
