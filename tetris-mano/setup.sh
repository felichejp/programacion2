#!/usr/bin/env bash
# Prepara el entorno de Python (una sola vez): crea .venv e instala MediaPipe y OpenCV.
set -euo pipefail
cd "$(dirname "$0")"
if [[ ! -d .venv ]]; then
    python3 -m venv .venv
fi
.venv/bin/pip install --upgrade pip
.venv/bin/pip install -r tracker/requirements.txt
echo "Listo. Ejecuta ./run.sh"
