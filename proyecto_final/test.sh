#!/usr/bin/env bash

# Termina ante errores y localiza rutas absolutas del proyecto.
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# Selecciona el mismo JDK que usa el ejecutable del juego.
if [ -x /usr/lib/jvm/java-21-openjdk-amd64/bin/java ]; then
    JAVA_CMD=/usr/lib/jvm/java-21-openjdk-amd64/bin/java
    JAVAC_CMD=/usr/lib/jvm/java-21-openjdk-amd64/bin/javac
elif [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
    JAVAC_CMD="$JAVA_HOME/bin/javac"
else
    JAVA_CMD="${JAVA:-java}"
    JAVAC_CMD="${JAVAC:-javac}"
fi

# Guarda las clases compiladas fuera de la carpeta de fuentes.
CLASSES="$SCRIPT_DIR/out/classes"
mkdir -p "$CLASSES"

# Compila todas las clases, incluida la suite manual InitTest.
"$JAVAC_CMD" -encoding UTF-8 \
    -cp "$REPO_ROOT/lib/gamelab-1.0.1.jar" \
    -d "$CLASSES" \
    "$SCRIPT_DIR"/inicio/*.java

# Ejecuta las 33 comprobaciones con las texturas disponibles en el classpath.
cd "$REPO_ROOT"
"$JAVA_CMD" \
    -cp "$CLASSES:$REPO_ROOT/lib/gamelab-1.0.1.jar:$SCRIPT_DIR/texturas" \
    proyecto_final.inicio.InitTest
