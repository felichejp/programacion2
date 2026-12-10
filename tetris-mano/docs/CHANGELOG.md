# Cambios

## 2.0.0 — 2026-12-08

### Nuevo
* **Tabla de mejores puntajes en CSV** (`puntajes.csv`): top 10 con nombre, puntos, líneas, nivel y fecha.
  Se ve en el menú con **T** y al perder se indica el puesto conseguido.
* **Guardar partida y continuarla más tarde**: en pausa pulsa **G**; en el menú pulsa **C** para seguir.
  Además, si cierras la ventana a mitad de partida se guarda sola.
* **Guardar pieza (hold)** con **C** o **Shift**, con panel "GUARDADA".
* Panel de ayuda de teclado en pantalla y mensajes breves ("Partida guardada").
* Opciones de línea de comandos: `--name`, `--no-camera`, `--camera`, `--preview`, `--port`, `--scores`, `--save`, `--help`.
* Uso automático del entorno virtual `.venv` para Python; script `setup.sh` para crearlo.
* Migración automática del `record.txt` de la versión 1 a la tabla CSV.

### Corregido
* **Manos invertidas**: la mano derecha se detectaba como izquierda y al revés. MediaPipe etiqueta la
  lateralidad suponiendo imagen sin espejar y el rastreador voltea la cámara; `gestures.side_code` ahora lo compensa.

### Mejorado
* Arquitectura por capas (`model`, `input`, `game`, `persistence`, `config`, `ui`) en lugar de una clase de 600 líneas.
* **193 pruebas automáticas** (183 JUnit 5 + 10 unittest) escritas con TDD.
* Proyecto Maven (`pom.xml`) con JUnit 5 y Javadoc; `run.sh` sigue funcionando sin Maven.
* Rastreador de Python reorganizado en `tracker/` con la lógica de gestos separada (`gestures.py`) y probada.
* Escritura atómica de puntajes y partidas; lectura tolerante a archivos dañados.
* Documentación: README, arquitectura, pruebas y diagramas UML (PlantUML + PNG/SVG).

### Eliminado
* Archivo vacío `deactivate` y la carpeta de compilación `out/`.

## 1.0.0
* Versión original: Tetris controlado con la mano (MediaPipe + GameLab), récord en `record.txt`.
