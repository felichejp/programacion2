#!/usr/bin/env bash

# Termina el script ante cualquier error y evita resultados ambiguos.
set -e

# Ubica la raíz del repositorio aunque el script se ejecute desde otra carpeta.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# Usa Java 21 si está disponible, porque las fuentes están preparadas para JDK 21.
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

# Salida separada del código fuente y compatible con una recompilación limpia.
CLASSES="$SCRIPT_DIR/out/classes"
mkdir -p "$CLASSES"

# Compila todas las clases principales con la biblioteca Gamelab.
"$JAVAC_CMD" -encoding UTF-8 \
    -cp "$REPO_ROOT/lib/gamelab-1.0.1.jar" \
    -d "$CLASSES" \
    "$SCRIPT_DIR"/inicio/*.java

# Ejecuta desde la raíz para que el archivo proyecto_final/datos/record.txt exista.
cd "$REPO_ROOT"
"$JAVA_CMD" \
    -cp "$CLASSES:$REPO_ROOT/lib/gamelab-1.0.1.jar:$SCRIPT_DIR/texturas" \
    proyecto_final.inicio.SerpienteGame
