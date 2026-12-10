# Arquitectura de Tetris Mano 2.0

Este documento describe cómo está organizado el código, por qué, y cómo encajan las piezas.
Para instalar y jugar, ver el [README](../README.md). Para las pruebas, ver [PRUEBAS.md](PRUEBAS.md).

## 1. Visión general

El juego son **dos procesos** que se comunican por UDP en la misma máquina:

![Componentes](uml/componentes.png)

| Proceso | Responsabilidad |
|---|---|
| **Python** (`tracker/`) | Lee la cámara con OpenCV, detecta hasta 2 manos con MediaPipe, clasifica el gesto (nada / pinza / puño) y envía 30–60 paquetes por segundo a `127.0.0.1:5005`. |
| **Java** (`src/main/java`) | Recibe las manos, aplica las reglas del Tetris, dibuja con GameLab, guarda puntajes (CSV) y partidas. |

Java lanza el proceso de Python al arrancar (salvo con `--no-camera`) y lo cierra al salir.

## 2. Capas y paquetes

La versión 1 tenía toda la lógica (reglas + entrada + dibujo + archivos) en una sola clase de ~600 líneas,
imposible de probar sin abrir una ventana. La versión 2 separa **lógica pura** de **detalles** (GameLab, sockets, archivos):

```
tetrismano
├── model        Reglas del Tetris. Java puro, sin E/S.            ← 100 % probado
├── input        Manos: protocolo UDP, filtro de gestos, mapeo.    ← probado (socket aparte)
├── game         Controlador: teclado + mano → acciones del motor. ← probado con dobles
├── persistence  Puntajes en CSV y partida guardada.                ← probado con @TempDir
├── config       Opciones de línea de comandos.                     ← probado
└── ui           GameLab: ventana, dibujo, teclas reales.           ← verificado visualmente
```

Las dependencias van siempre **hacia dentro** (`ui → game → model`); el modelo no conoce a nadie.
Cuando el modelo necesita algo de fuera (guardar un puntaje) lo hace a través de un **puerto**
(interfaz) que implementa la capa externa:

| Puerto (interfaz) | Lo usa | Implementaciones |
|---|---|---|
| `model.ScoreKeeper` | `TetrisEngine` | `persistence.HighScores` |
| `input.HandSource` | `GameController` | `input.HandInput` (UDP), `FakeHands` (pruebas) |
| `game.Controls` | `GameController` | `ui.GameLabControls` (teclado), `FakeControls` (pruebas) |
| `persistence.HighScoreRepository` | `HighScores` | `CsvHighScoreRepository`, `InMemoryHighScoreRepository` |
| `persistence.SaveGameRepository` | `GameController` | `FileSaveGameRepository`, `InMemorySaveGameRepository` |

Este patrón (puertos y adaptadores / inversión de dependencias) es lo que permite que el 90 % del código
se pruebe con JUnit sin cámara, sin ventana y sin disco.

## 3. Diagrama de clases

![Diagrama de clases](uml/clases.png)

Fuente PlantUML: [`uml/clases.puml`](uml/clases.puml) · versión vectorial: [`uml/clases.svg`](uml/clases.svg)

### Clases principales

| Clase | Rol |
|---|---|
| `Tetromino` | Enum con las 7 piezas, sus celdas normalizadas y su color. |
| `Piece` | Pieza en juego **inmutable**: mover/rotar devuelve otra pieza, así se "prueba" un movimiento antes de aceptarlo. |
| `Board` | Rejilla 10×20: colisiones, fijar piezas, detectar y borrar líneas. |
| `PieceBag` | Generador "bolsa de 7" (sin rachas injustas); se puede fijar la secuencia para pruebas. |
| `Scoring` | Reglas de puntos, nivel y velocidad. |
| `TetrisEngine` | Orquesta las reglas: gravedad, retardo de bloqueo, *wall kicks*, *hold*, líneas, fin de partida, instantáneas. |
| `GameSnapshot` | Foto inmutable de una partida (para guardar/continuar). |
| `HandPacketParser` / `Hand` | Protocolo UDP → objetos. |
| `GestureFilter` | Antirrebote (3 frames), detección de flanco y suavizado de la posición. |
| `GameController` | Máquina de estados de la interfaz: menú, partida, pausa, guardar/continuar, mensajes. |
| `HighScores` / `HighScoreTable` | Top 10 con orden y empates; persistencia en CSV. |
| `Renderer` | Todo el dibujo; solo lee el estado. |

## 4. Estados del juego

![Diagrama de estados](uml/estados.png)

```mermaid
stateDiagram-v2
    [*] --> MENU
    MENU --> PLAYING: ENTER / pinza 0,5 s
    MENU --> PAUSED: C (continuar partida guardada)
    MENU --> [*]: ESC
    PLAYING --> PAUSED: P / sin mano 1 s
    PAUSED --> PLAYING: P / ENTER / pinza / vuelve la mano
    PAUSED --> MENU: G (guardar) / ESC
    PLAYING --> CLEARING: líneas completas
    CLEARING --> PLAYING: 20 frames
    PLAYING --> GAME_OVER: la pieza no cabe (se registra en CSV)
    PLAYING --> MENU: ESC
    GAME_OVER --> PLAYING: ENTER / pinza
    GAME_OVER --> MENU: ESC
```

## 5. Secuencias

### Un frame de juego (60 por segundo)

```mermaid
sequenceDiagram
    participant Py as hand_tracker.py
    participant HI as HandInput (hilo UDP)
    participant GL as GameLab
    participant GC as GameController
    participant GF as GestureFilter
    participant TE as TetrisEngine
    participant R as Renderer
    Py->>HI: UDP "R 1 x0 y0 … x20 y20"
    HI->>HI: HandPacketParser.parse() → HandFrame (volatile)
    GL->>GC: update(GameLabControls)
    GC->>HI: hand(side)
    GC->>GF: update(hand)
    GF-->>GC: pressed(PINCH)? pressed(FIST)?
    GC->>TE: move / rotate / hold / hardDrop
    GC->>TE: tick(softDrop)
    GL->>R: draw(canvas)
    R->>TE: board(), current(), ghost(), next(i)
```

### Guardar y continuar una partida

```mermaid
sequenceDiagram
    actor J as Jugador
    participant GC as GameController
    participant TE as TetrisEngine
    participant FS as FileSaveGameRepository
    J->>GC: P (pausa) y luego G
    GC->>TE: snapshot()
    TE-->>GC: GameSnapshot
    GC->>FS: save(snapshot) → partida.sav
    GC->>TE: toMenu()
    Note over J,FS: …otro día…
    J->>GC: C en el menú
    GC->>FS: load()
    FS-->>GC: Optional<GameSnapshot>
    GC->>TE: restore(snapshot) (queda en PAUSA)
    GC->>FS: delete()
    J->>GC: P / pinza
    GC->>TE: resume()
```

Fuentes PlantUML: [`secuencia_frame.puml`](uml/secuencia_frame.puml), [`secuencia_guardar.puml`](uml/secuencia_guardar.puml),
[`casos_uso.puml`](uml/casos_uso.puml), [`componentes.puml`](uml/componentes.puml), [`estados.puml`](uml/estados.puml).

## 6. Casos de uso

```mermaid
flowchart LR
    J((Jugador))
    J --> U1[Elegir mano]
    J --> U2[Jugar con gestos]
    J --> U3[Jugar con teclado]
    J --> U4[Guardar pieza - hold]
    J --> U5[Pausar / reanudar]
    J --> U6[Guardar partida]
    J --> U7[Continuar partida guardada]
    J --> U8[Ver mejores puntajes]
    U2 -. al perder .-> U9[Registrar puntaje en CSV]
    U6 -. incluye .-> U5
```

## 7. Protocolo UDP (Python → Java)

Un datagrama de texto UTF-8 por fotograma, enviado a `127.0.0.1:<puerto>` (5005 por defecto):

```
L g x0 y0 x1 y1 … x20 y20;R g x0 y0 … x20 y20
```

| Campo | Valores |
|---|---|
| `L` / `R` | mano izquierda / derecha (la imagen ya está espejada) |
| `g` | 0 = nada, 1 = pinza, 2 = puño (`Gesture.fromCode`) |
| `xi yi` | los 21 puntos de MediaPipe normalizados 0..1, con 3 decimales |

Un paquete vacío significa "veo la cámara pero ninguna mano". Los bloques mal formados se descartan.
Una mano con más de 300 ms se considera perdida; sin paquetes durante 1 s el rastreador se considera caído.

## 8. Formatos de archivo

### `puntajes.csv` — mejores puntajes (top 10)

CSV estándar (RFC 4180), se abre con LibreOffice Calc o Excel:

```csv
nombre,puntos,lineas,nivel,fecha
Sergio,12840,41,5,2026-12-08T18:00:00
"O'Neil, ""el Rayo""",9120,30,4,2026-12-07T18:00:00
```

* Ordenado de mayor a menor; en empate gana el más antiguo.
* Solo se guardan los 10 mejores; un puntaje de 0 no se registra.
* Escritura atómica (archivo temporal + renombrar): un corte de luz no deja el CSV a medias.
* Las líneas dañadas se ignoran sin perder las demás.
* Si existe el `record.txt` de la versión 1 y la tabla está vacía, se importa como "Récord v1".

### `partida.sav` — partida guardada

Texto `clave=valor` (`java.util.Properties`), legible y editable:

```properties
version=1
score=1234
lines=12
piece=T
x=4
y=5
cells=1,0;0,1;1,1;2,1
held=I
canHold=false
queue=O,S,Z,I,T,L,J
rows=20
cols=10
row.0=0000000000
...
row.19=3000000007
```

Se borra al continuarla (una partida guardada se juega una vez). Si se cierra la ventana a mitad de una
partida, se guarda automáticamente.

## 9. Decisiones de diseño

| Decisión | Motivo |
|---|---|
| `Piece` y `GameSnapshot` inmutables | Probar movimientos sin efectos secundarios; instantáneas seguras. |
| Motor sin reloj propio (`tick()`) | Las pruebas avanzan frames de forma determinista, sin `sleep`. |
| `PieceBag.fixed(...)` y `Random` con semilla | Partidas reproducibles en pruebas. |
| `HandInput` con reloj inyectable (`LongSupplier`) | Probar la caducidad de manos sin esperar. |
| Lógica del rastreador en `gestures.py` | Se prueba sin cámara ni MediaPipe. |
| `run.sh` compila con `javac` | Para jugar no hace falta Maven; Maven solo para pruebas/Javadoc. |
| GameLab como dependencia `system` en `lib/` | La librería no está en Maven Central. |

## 10. Javadoc

```bash
mvn javadoc:javadoc
```

Genera la referencia de la API en `target/site/apidocs/index.html`.
