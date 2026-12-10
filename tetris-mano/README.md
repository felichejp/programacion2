# 🖐️ Tetris Mano

Tetris que se juega **moviendo la mano delante de la cámara**. Un rastreador en Python (MediaPipe)
detecta tu mano y sus gestos; el juego en Java (GameLab) los convierte en movimientos.
También se puede jugar con teclado.

![Partida](docs/img/juego.png)

| Mano | Acción |
|---|---|
| Mover la mano a izquierda/derecha | La pieza va a esa columna |
| 🤏 **Pinza** (pulgar + índice) | Rotar |
| ✊ **Puño** | Caída instantánea |
| Bajar la mano (zona roja de la cámara) | Caída rápida |
| Esconder la mano 1 s | Pausa automática |

**Novedades de la versión 2.0:** tabla de **mejores puntajes en CSV**, **guardar la partida y continuarla
después**, pieza guardada (*hold*), opciones de línea de comandos, arquitectura por capas y
**193 pruebas automáticas** (TDD). Ver [CHANGELOG](docs/CHANGELOG.md).

---

## Índice

1. [Requisitos](#1-requisitos)
2. [Instalación](#2-instalación)
3. [Ejecución](#3-ejecución)
4. [Cómo se juega](#4-cómo-se-juega)
5. [Guardar partida y mejores puntajes](#5-guardar-partida-y-mejores-puntajes)
6. [Opciones de línea de comandos](#6-opciones-de-línea-de-comandos)
7. [Pruebas](#7-pruebas)
8. [Estructura del proyecto](#8-estructura-del-proyecto)
9. [Documentación y UML](#9-documentación-y-uml)
10. [Solución de problemas](#10-solución-de-problemas)

---

## 1. Requisitos

| Para | Necesitas |
|---|---|
| Jugar | **JDK 21** o superior (`java -version`, `javac -version`) |
| Jugar con la mano | **Python 3.9–3.12** y una **cámara web** |
| Ejecutar las pruebas Java / generar Javadoc | **Maven 3.9+** (`mvn -v`) |

La librería gráfica **GameLab 1.0.1** ya viene incluida en `lib/`.

## 2. Instalación

```bash
cd tetris-mano
```

Prepara el entorno de Python **una sola vez** (crea `.venv` e instala MediaPipe y OpenCV):

```bash
./setup.sh
```

<details>
<summary>Instalación manual de Python (o en Windows)</summary>

```bash
python3 -m venv .venv
.venv/bin/pip install -r tracker/requirements.txt        # Linux / macOS
.venv\Scripts\pip install -r tracker\requirements.txt    # Windows
```
</details>

El modelo de manos (`tracker/hand_landmarker.task`) ya está incluido; si faltara, se descarga solo la primera vez.

## 3. Ejecución

```bash
./run.sh
```

`run.sh` compila el código con `javac` (no hace falta Maven), lanza el rastreador de manos con el
Python de `.venv` y abre la ventana del juego. Al cerrar el juego se cierra también el rastreador.

Otras formas de arrancar:

```bash
./run.sh --name Sergio          # tu nombre en la tabla de puntajes
```

```bash
./run.sh --no-camera            # solo teclado, sin cámara ni Python
```

```bash
./run.sh --preview              # ventana extra con la imagen de la cámara (depuración)
```

<details>
<summary>Con Maven (jar ejecutable)</summary>

```bash
mvn -q package -DskipTests
java -jar target/tetris-mano-2.0.0.jar --name Sergio
```
Ejecuta el jar desde la carpeta del proyecto (busca `lib/` y `tracker/` ahí).
</details>

<details>
<summary>En Windows (sin run.sh)</summary>

```bat
mkdir target\classes
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp lib\gamelab-1.0.1.jar -d target\classes @sources.txt
set TETRIS_PYTHON=.venv\Scripts\python.exe
java -cp "target\classes;lib\gamelab-1.0.1.jar" tetrismano.ui.TetrisMano
```
</details>

### Flujo de una sesión

1. Se abre el **menú**. Abajo, en el recuadro "CÁMARA", verás el esqueleto de tu mano.
2. **Elige la mano**: haz una **pinza** con la mano que quieras usar y mantenla ~0,5 s
   (con las dos manos = "Cualquiera"), o elige con `←` `→` / `I` `D` `A` y pulsa `ENTER`.
3. ¡A jugar! La franja azul del tablero indica la columna a la que apunta tu mano.

![Menú](docs/img/menu.png)

## 4. Cómo se juega

### Con la mano

* **Mover**: desplaza la mano horizontalmente. Entre las dos líneas verticales de la vista de cámara
  está la "zona útil": el borde izquierdo de esa zona es la columna 0 y el derecho la última.
* **Rotar**: junta pulgar e índice (pinza). Mantener la pinza rota una sola vez.
* **Soltar**: cierra el puño.
* **Bajar rápido**: baja la mano hasta la zona roja con la mano abierta.
* **Pausa**: si tu mano desaparece ~1 s el juego se pausa solo y se reanuda al volver a verla.

### Con teclado

| Tecla | Partida | Menú |
|---|---|---|
| `←` `→` | mover | elegir mano |
| `↑` / `X` | rotar | |
| `↓` | caída rápida | |
| `ESPACIO` | caída instantánea | empezar |
| `C` / `Shift` | guardar pieza (*hold*) | **continuar partida guardada** |
| `P` | pausa / seguir | |
| `G` | **guardar partida** (en pausa) | |
| `T` | | **ver mejores puntajes** |
| `I` `D` `A` | | mano izquierda / derecha / cualquiera |
| `ENTER` | otra partida (tras perder) | empezar |
| `ESC` | volver al menú | salir |

### Puntuación

| Acción | Puntos |
|---|---|
| 1 / 2 / 3 / 4 líneas | 100 / 300 / 500 / 800 × nivel |
| Caída rápida | 1 por fila |
| Caída instantánea | 2 por fila |

Cada 10 líneas se sube de nivel y las piezas caen más rápido. Las piezas salen con el sistema
"bolsa de 7" (cada 7 piezas salen las 7 distintas), así nunca hay rachas injustas.

## 5. Guardar partida y mejores puntajes

### Guardar una partida y continuarla más tarde

1. Durante la partida pulsa **`P`** (pausa).
2. Pulsa **`G`**: la partida se guarda en `partida.sav` y vuelves al menú ("Partida guardada").
3. Otro día, en el menú aparece **"C = continuar partida guardada"**. Pulsa **`C`**.
4. La partida se carga **en pausa** (tablero, pieza, pieza guardada, siguientes, puntos y líneas).
   Pulsa `P` o haz una pinza para seguir.

![Pausa](docs/img/pausa.png)

> Si cierras la ventana a mitad de una partida, también se guarda automáticamente.
> La partida guardada se borra al continuarla.

### Mejores puntajes (CSV)

Al terminar una partida, tu resultado se apunta en **`puntajes.csv`** si entra en el **top 10**.
En la pantalla de fin verás `¡RÉCORD!` o tu puesto (`puesto #3`). En el menú, **`T`** muestra la tabla.

![Puntajes](docs/img/puntajes.png)

El archivo es un CSV normal que puedes abrir con LibreOffice Calc o Excel:

```csv
nombre,puntos,lineas,nivel,fecha
Sergio,12840,41,5,2026-12-08T18:00:00
Ana,9120,30,4,2026-12-07T18:00:00
```

* El nombre se elige con `--name` (por defecto `Jugador`).
* Si tenías un `record.txt` de la versión anterior, se importa automáticamente.
* Para reiniciar la tabla, borra `puntajes.csv`.

## 6. Opciones de línea de comandos

```
./run.sh --help
```

| Opción | Por defecto | Descripción |
|---|---|---|
| `--name NOMBRE` | `Jugador` | Nombre para la tabla de puntajes |
| `--no-camera` | — | Solo teclado (no lanza el rastreador de Python) |
| `--camera N` | `0` | Índice de la cámara (prueba `1` si tienes varias) |
| `--preview` | — | Ventana de depuración con la imagen de la cámara |
| `--port N` | `5005` | Puerto UDP local entre Python y Java |
| `--scores ARCHIVO` | `puntajes.csv` | CSV de mejores puntajes |
| `--save ARCHIVO` | `partida.sav` | Archivo de partida guardada |
| `-h`, `--help` | — | Muestra la ayuda |

Variable de entorno `TETRIS_PYTHON`: ruta a un intérprete de Python concreto
(si no se define se usa `.venv` y, si no existe, `python3` / `python` / `py`).

El rastreador también se puede lanzar a mano (útil para depurar la cámara):

```bash
.venv/bin/python tracker/hand_tracker.py 5005 0 --preview
```

## 7. Pruebas

El proyecto se desarrolló con **TDD** (primero la prueba, después el código).

```bash
./test.sh
```

| Conjunto | Herramienta | Pruebas |
|---|---|---:|
| Java | JUnit 5 (`mvn test`) | 183 |
| Python | unittest | 10 |
| **Total** | | **193** |

Detalle de cada clase de prueba y de la estrategia: [docs/PRUEBAS.md](docs/PRUEBAS.md).

## 8. Estructura del proyecto

```
tetris-mano/
├── run.sh                  compila y ejecuta el juego (sin Maven)
├── test.sh                 ejecuta todas las pruebas (Java + Python)
├── setup.sh                crea .venv e instala MediaPipe/OpenCV
├── pom.xml                 proyecto Maven (JUnit 5, Javadoc, jar)
├── lib/gamelab-1.0.1.jar   motor gráfico GameLab
├── src/main/java/tetrismano/
│   ├── model/              reglas del Tetris (TetrisEngine, Board, Piece, Tetromino, PieceBag, Scoring, GameSnapshot)
│   ├── input/              manos: protocolo UDP, HandInput, GestureFilter, HandMapping, TrackerLauncher
│   ├── game/               GameController, menú, selección de mano, acciones de teclado
│   ├── persistence/        HighScores + CSV, partida guardada
│   ├── config/             AppConfig (opciones de línea de comandos)
│   └── ui/                 TetrisMano (main), Renderer, GameLabControls, Palette
├── src/test/java/tetrismano/   pruebas JUnit 5 (mismo árbol de paquetes)
├── tracker/
│   ├── hand_tracker.py     cámara + MediaPipe → UDP
│   ├── gestures.py         lógica pura de gestos y protocolo
│   ├── requirements.txt
│   ├── hand_landmarker.task   modelo de MediaPipe
│   └── tests/test_gestures.py
└── docs/
    ├── ARQUITECTURA.md     capas, puertos, protocolo, formatos, decisiones
    ├── PRUEBAS.md          estrategia TDD y lista de pruebas
    ├── CHANGELOG.md
    ├── img/                capturas
    └── uml/                diagramas (.puml fuente, .dot, .png, .svg)
```

Archivos que crea el juego (ignorados por Git): `puntajes.csv`, `partida.sav`, `target/`.

## 9. Documentación y UML

* **[Arquitectura](docs/ARQUITECTURA.md)**: capas, puertos y adaptadores, protocolo UDP, formatos de archivo, decisiones.
* **Diagramas UML** en [`docs/uml/`](docs/uml):

| Diagrama | Imagen | Fuente |
|---|---|---|
| Clases | [clases.png](docs/uml/clases.png) / [svg](docs/uml/clases.svg) | [clases.puml](docs/uml/clases.puml) |
| Estados | [estados.png](docs/uml/estados.png) / [svg](docs/uml/estados.svg) | [estados.puml](docs/uml/estados.puml) |
| Componentes / despliegue | [componentes.png](docs/uml/componentes.png) / [svg](docs/uml/componentes.svg) | [componentes.puml](docs/uml/componentes.puml) |
| Secuencia de un frame | en [ARQUITECTURA.md](docs/ARQUITECTURA.md#5-secuencias) (Mermaid) | [secuencia_frame.puml](docs/uml/secuencia_frame.puml) |
| Secuencia guardar/continuar | en [ARQUITECTURA.md](docs/ARQUITECTURA.md#5-secuencias) (Mermaid) | [secuencia_guardar.puml](docs/uml/secuencia_guardar.puml) |
| Casos de uso | en [ARQUITECTURA.md](docs/ARQUITECTURA.md#6-casos-de-uso) (Mermaid) | [casos_uso.puml](docs/uml/casos_uso.puml) |

Regenerar imágenes: `dot -Tpng docs/uml/clases.dot -o docs/uml/clases.png` (Graphviz) o
`plantuml docs/uml/*.puml` (PlantUML).

* **Javadoc**: `mvn javadoc:javadoc` → abre `target/site/apidocs/index.html`.

## 10. Solución de problemas

| Síntoma | Solución |
|---|---|
| "Sin cámara · No pude lanzar Python" | Ejecuta `./setup.sh`, o define `TETRIS_PYTHON=/ruta/a/python`. |
| "No se pudo abrir la cámara 0" (en la terminal) | Cierra otras apps que usen la cámara o prueba `./run.sh --camera 1`. |
| "Iniciando cámara..." no desaparece | La primera vez MediaPipe tarda unos segundos. Prueba `--preview` para ver si la cámara funciona. |
| "UDP 5005: Address already in use" | Hay otra instancia abierta; ciérrala o usa `--port 5006`. |
| La mano no llega a los bordes | Usa la zona entre las dos líneas verticales de la vista de cámara. |
| Gestos que fallan | Buena luz, la mano entera en la imagen, de frente a la cámara. |
| `javac: command not found` | Instala un JDK 21 (por ejemplo `sudo apt install openjdk-21-jdk`). |
| Quiero borrar mis datos | Borra `puntajes.csv` y/o `partida.sav`. |
