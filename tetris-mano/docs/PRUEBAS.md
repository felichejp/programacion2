# Pruebas y TDD

El proyecto se rehízo con **desarrollo guiado por pruebas (TDD)**: para cada clase primero se escribieron
las pruebas (fase **roja**: ni siquiera compilaban), después la implementación mínima hasta ponerlas en
**verde**, y por último se refactorizó con las pruebas como red de seguridad. Las funciones de
**puntajes en CSV** y **guardar/continuar partida** siguieron el mismo ciclo.

## Cómo ejecutarlas

```bash
./test.sh                                        # todo: Java + Python
mvn test                                         # solo Java (JUnit 5)
mvn test -Dtest=TetrisEngineTest                 # una clase
python3 -m unittest discover -s tracker/tests -v # solo Python
```

Los informes de JUnit quedan en `target/surefire-reports/`.

## Resumen

| | Métodos de prueba | Ejecuciones |
|---|---:|---:|
| Java — JUnit 5 (22 clases de prueba) | 155 | **183** (incluye casos parametrizados) |
| Python — unittest | 10 | **10** |
| **Total** | **165** | **193** |

## Pruebas Java por clase

| Paquete | Clase de prueba | Pruebas | Qué verifica |
|---|---|---:|---|
| model | `TetrominoTest` | 6 | 7 piezas, 4 celdas, normalización, colores únicos, la O no rota, copia defensiva |
| model | `PieceTest` | 8 | aparición centrada, inmutabilidad, rotación (I vertical, 4 giros = identidad), celdas absolutas |
| model | `BoardTest` | 13 | colisiones (paredes, suelo, celdas, encima del tablero), fijar, filas completas, borrado y desplazamiento |
| model | `PieceBagTest` | 7 | bolsa de 7, `peek` sin consumir, semilla reproducible, bolsa fija |
| model | `ScoringTest` | 6 | puntos 0–4 líneas × nivel, nivel cada 10 líneas, velocidad mínima, avisos |
| model | `TetrisEngineTest` | 21 | movimiento, caída rápida/instantánea, gravedad, retardo de bloqueo, línea simple, TETRIS, *wall kick*, fin de partida y registro en la tabla, pausa, *hold*, fantasma, siguientes |
| model | `GameSnapshotTest` | 5 | guardar/restaurar la partida completa, estado inválido, tablero de otro tamaño, igualdad |
| input | `HandTest` | 5 | centro de la palma, 42 coordenadas, inmutabilidad, códigos de gesto y lado |
| input | `HandPacketParserTest` | 8 | paquete vacío, una y dos manos, bloques dañados, lado desconocido, espacios, `null` |
| input | `HandInputTest` | 5 | caducidad de 300 ms, rastreador vivo 1 s, paquete vacío borra manos (reloj falso) |
| input | `GestureFilterTest` | 6 | antirrebote de 3 frames, flanco único, parpadeos, suavizado 60/40, `reset` |
| input | `HandMappingTest` | 3 | zona útil de la cámara, columna objetivo, zona de caída rápida |
| input | `TrackerLauncherTest` | 3 | prioridad `TETRIS_PYTHON` → `.venv` → sistema |
| game | `MenuSelectorTest` | 6 | navegación circular, pinza mantenida, ambas manos = cualquiera |
| game | `ActiveHandSelectorTest` | 3 | modo fijo, cambio de mano en modo "cualquiera" |
| game | `GameControllerTest` | 20 | menú (ENTER, I, ESC, pinza), pausa manual/automática, pinza rota una vez, puño suelta, mano mueve la pieza, teclado, reinicio, *hold*, **guardar con G, continuar con C, sin partida, tabla con T, mensajes** |
| persistence | `ScoreEntryTest` | 3 | validación y limpieza de nombres |
| persistence | `HighScoreTableTest` | 6 | orden, puesto, top 10, empates, `qualifies` |
| persistence | `CsvHighScoreRepositoryTest` | 6 | ida y vuelta, cabecera, comas y comillas, líneas dañadas, carpetas |
| persistence | `HighScoresTest` | 4 | registro con fecha (reloj fijo), 0 puntos no cuenta, carga, migración de `record.txt` |
| persistence | `FileSaveGameRepositoryTest` | 6 | ida y vuelta, borrar, archivo dañado, formato legible, versión en memoria |
| config | `AppConfigTest` | 5 | valores por defecto, todas las opciones, puerto inválido, opción desconocida, ayuda |

## Pruebas Python (`tracker/tests/test_gestures.py`)

| Prueba | Qué verifica |
|---|---|
| `test_open_hand_is_none`, `test_fist`, `test_pinch` | clasificación de gestos con manos sintéticas |
| `test_pinch_with_three_curled_is_not_pinch` | la pinza exige ≤ 2 dedos doblados |
| `test_curled_count`, `test_degenerate_hand_does_not_crash` | conteo de dedos y robustez |
| `test_side_code_swaps_mediapipe_labels` (izquierda/derecha correctas con imagen espejada), `test_encode_hand_has_44_fields`, `test_empty_packet`, `test_round_trip_two_hands` | protocolo UDP compatible con `HandPacketParser` de Java |

## Dobles de prueba

| Doble | Sustituye a |
|---|---|
| `FakeHands` | la cámara + UDP (`HandSource`) |
| `FakeControls` | el teclado de GameLab (`Controls`) |
| `HandFixtures` | manos y paquetes sintéticos |
| `InMemoryHighScoreRepository`, `InMemorySaveGameRepository` | los archivos |
| `PieceBag.fixed(...)` | el azar |
| `Clock.fixed(...)`, `AtomicLong::get` | el reloj |

## Qué no cubren las pruebas automáticas

* **El dibujo** (`ui.Renderer`): se verificó renderizando cada pantalla a PNG con un `GameCanvas` de Java2D
  (las capturas de `docs/img/` salen de ahí).
* **La cámara real y MediaPipe**: dependen del hardware; se prueban a mano con `./run.sh --preview`.
* **El socket UDP real** (`HandInput.listen`): se prueba su lógica (`accept`) pero no la red.
