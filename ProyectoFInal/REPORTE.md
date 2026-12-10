# Reporte del proyecto: *Messirve Attack*

## 1. Descripción general

*Messirve Attack* es un juego 2D de supervivencia hecho en **Java** con la biblioteca **GameLab** (`lib/gamelab-1.0.1.jar`). El jugador controla un personaje dentro de la ventana y tiene que **sobrevivir el mayor tiempo posible** mientras aparecen oleadas de enemigos. El puntaje es el tiempo sobrevivido en segundos y se guarda en `puntajes.csv`. Al terminar la partida se muestra el récord histórico.

### Mecánicas principales
- **Oleadas de enemigos**: cada cierto tiempo aparecen varios enemigos de tamaño y posición aleatorios. Primero se ven como **círculos rojos (aviso)** y, cuando termina el tiempo de aparición, se activan y se dibuja su sprite.
- **Enemigos móviles o estáticos**: cada enemigo tiene una probabilidad de moverse (`prob_enemigo_movil`). Los que se mueven rebotan en los bordes.
- **Choques entre enemigos**: si dos enemigos activos se tocan, los dos se destruyen.
- **Vidas**: si un enemigo activo toca al jugador, el enemigo se destruye, el jugador pierde una vida, **se teletransporta** a un lugar aleatorio y recibe 1 s de invulnerabilidad.
- **Escudos**: el jugador puede activar un escudo (si tiene alguno guardado) y durante ese tiempo no recibe daño. Se dibuja como un círculo azul.
- **Consumibles**: cada cierto tiempo aparece un objeto **V** (verde, +1 vida) o **E** (azul, +1 escudo). Desaparece si no se recoge a tiempo y parpadea durante sus últimos 2 segundos.
- **Game Over**: con 0 vidas el juego se detiene, guarda el tiempo y muestra el resultado y el récord.

### Controles
| Tecla | Acción |
|---|---|
| `W` `A` `S` `D` | Mover al jugador |
| `T` | Teletransportarse a un punto aleatorio |
| `E` | Activar un escudo |
| `ESC` | Salir del juego |

---

## 2. Estructura del proyecto

```
ProyectoFInalProgra/
├── config.txt          # Configuración editable (clave=valor)
├── puntajes.csv        # Historial de partidas (fecha,segundos)
├── lib/                # Biblioteca GameLab
├── sprites/            # Imágenes: player, enemigos (3 tamaños) y fondo
└── inicio/             # Código fuente (paquete "inicio")
    ├── Juego.java                 # Clase principal / ciclo del juego
    ├── Entidad.java               # Clase base abstracta
    ├── Player.java                # Jugador
    ├── Enemy.java                 # Enemigo
    ├── Consumible.java            # Objetos recogibles
    ├── TipoConsumible.java        # enum VIDA / ESCUDO
    ├── Tamanos.java               # enum PEQUENO / MEDIANO / GRANDE
    ├── Generador.java             # Generador genérico por intervalos
    ├── Colisiones.java            # Lógica de choques
    ├── Config.java                # Lectura de config.txt
    ├── Puntajes.java              # Guardar y leer el CSV
    ├── CargaSprites.java          # Carga de imágenes
    ├── RecursoEsencialException.java
    └── Pruebas.java               # 33 pruebas (TDD)
```

### Jerarquía de clases

```
GameObject (interfaz de GameLab)
└── Entidad (abstracta)
    ├── Player
    ├── Enemy
    └── Consumible

Game (GameLab) ──► Juego
RuntimeException ──► RecursoEsencialException
```

---

## 3. Funcionamiento: el ciclo del juego

GameLab llama a tres métodos de `Juego`:

1. **`start()`** (una vez): carga los sprites, lee el mejor tiempo del CSV, crea al `Player` y prepara los dos `Generador` (uno de enemigos y otro de consumibles).
2. **`update()`** (cada frame, a unos 60 FPS):
   - Si se presiona `ESC`, termina el juego. Si el jugador está muerto, no actualiza nada.
   - Suma un frame a `framesVivo` (el tiempo de juego).
   - `generar()`: agrega los enemigos y consumibles nuevos sin pasar de los máximos.
   - Actualiza los enemigos, el mundo (jugador) y los consumibles.
   - `Colisiones.resolver(...)` y `Colisiones.resolverConsumibles(...)`.
   - Si el jugador muere en este frame, ejecuta `guardarPuntaje()`.
3. **`draw(canvas)`** (cada frame): dibuja el fondo, los consumibles, los enemigos, el jugador y el HUD (vidas, escudos y tiempo). Al morir, también muestra la pantalla de *GAME OVER*.

> **Nota sobre el tiempo:** todos los tiempos se manejan en **frames**. `Config.SEGUNDO = 60`, así que "3 segundos" equivale a `3 * 60 = 180` frames. Cada `update()` resta 1 a los contadores. No se usan hilos.

---

## 4. Clases y métodos

### `Juego` (extiende `Game`)
Coordina todo el juego. Guarda las listas de `enemigos` y `consumibles`, el `Player`, los generadores y un `EnumMap<Tamanos, GameImage>` con el sprite de cada tamaño de enemigo.

| Método | Qué hace |
|---|---|
| `start()` | Inicializa los recursos y los objetos. |
| `update()` | Lógica de cada frame (ver sección 3). |
| `draw(GameCanvas)` | Dibuja la escena y el HUD. |
| `segundosVivo()` | `framesVivo / 60`. |
| `guardarPuntaje()` | Guarda el tiempo una sola vez por partida y revisa si hay nuevo récord. |
| `generar()` / `agregarHasta(...)` | Agrega objetos nuevos sin pasar del máximo (método genérico `<T>`). |
| `main(String[])` | Punto de entrada: `new Juego().run()`. |

### `Entidad` (abstracta, implementa `GameObject`)
Base de todo lo que está en el mapa. Atributos: `x`, `y`, `velocidadX`, `velocidadY` y `radio` (todas las entidades son círculos).
- Tiene **tres constructores sobrecargados** (con velocidad y radio, solo radio o solo posición). Al construir, la posición se ajusta para quedar dentro de la pantalla.
- `movX(dir)` / `movY(dir)`: mueven según la velocidad × la dirección (+1 o −1).
- `desplazar(dx, dy)`, `dentroPantalla()`, y getters y setters.

### `Player` (extiende `Entidad`)
- **Estado**: `vidas`, `escudos`, `timpoEscudo` (frames restantes de protección; empieza con 3 s) y el `Input` del teclado.
- `movX` / `movY` (**sobrescritos**): después de moverse, limitan la posición para que no salga de la ventana.
- `movimiento(top, down, right, left)`: mueve según las teclas presionadas.
- `teletransportacion(boolean)`: mueve al jugador a una posición aleatoria válida.
- `ganarVidas`, `perderVidas`, `setVidas`: siempre entre 0 y `VIDAS_MAX`.
- `activarEscudo(boolean)`: gasta un escudo si no hay uno activo y quedan escudos.
- `ganarEscudos(int)`: hasta `ESCUDOS_MAX`.
- `recibirImpacto()`: si no tiene escudo, pierde 1 vida, se teletransporta y queda 1 s invulnerable.
- `estaMuerto()`, `tieneEscudo()`, `circulo()` (para las colisiones).
- `update()`: baja el escudo, lee las teclas WASD, T y E. `draw()`: sprite y, si tiene escudo, un círculo azul.

### `Enemy` (extiende `Entidad`)
- **Estado**: `timeLife` (frames de aviso), `activo`, `seMueve`, `destruido`, la dirección `dirX`/`dirY` y el sprite.
- `aleatorio(Random, Map)` (**método fábrica estático**): crea un enemigo con tamaño y posición aleatorios y decide si se mueve.
- `setSeMueve(boolean)`: si se mueve, le asigna una velocidad aleatoria de 1 a 5 y una dirección aleatoria; si no, velocidad 0.
- `avisoAparicion()`: baja el contador y, al llegar a 0, activa al enemigo.
- `mover()`: solo si está activo y es móvil. **Rebota** al tocar un borde.
- `destruir()`, `estaDestruido()`, `estaActivo()`, `setTiempoAparicion()`, `circulo()`.
- `draw()`: círculo rojo mientras está en aviso y su sprite cuando ya está activo.

### `Consumible` (extiende `Entidad`)
- **Estado**: `tipo` (`TipoConsumible`), `tiempoRestante` y `recogido`.
- `aleatorio(Random)`: posición y tipo aleatorios.
- `aplicar(Player)`: da +1 vida o +1 escudo (con `switch` sobre el enum). Solo funciona una vez y antes de que caduque.
- `estaCaducado()`, `estaRecogido()`, `update()` (baja el tiempo).
- `draw()`: círculo del color del tipo con su letra. Parpadea en los últimos 2 s.

### Enums
- **`Tamanos`**: `PEQUENO(10)`, `MEDIANO(20)` y `GRANDE(30)`, cada uno con su radio.
- **`TipoConsumible`**: `VIDA(verde, "V")` y `ESCUDO(azul, "E")`, cada uno con su color y su letra.

### `Generador<T>` (clase genérica)
Crea objetos de cualquier tipo cada cierto número de frames.
- Constructor: `intervalo`, `primeraEspera`, `min`, `max`, una **fábrica** `Function<Random, T>` y un `Random`. Lanza `IllegalArgumentException` si la configuración no es válida.
- `update()`: resta un frame. Cuando el contador llega a 0, lo reinicia y devuelve una lista con entre `min` y `max` objetos nuevos; si todavía no toca, devuelve una lista vacía.
- En `Juego` se usa con **lambdas y referencias a métodos**: `r -> Enemy.aleatorio(r, spritesEnemy)` y `Consumible::aleatorio`.

### `Colisiones` (clase utilitaria, solo métodos estáticos)
- `resolver(Player, List<Enemy>)`: revisa jugador contra enemigo y enemigo contra enemigo (cada par una sola vez con `ListIterator`). Solo considera a los enemigos **activos**. Al final elimina los destruidos con `Iterator.remove()` para no modificar la lista mientras se recorre. Devuelve cuántos se destruyeron.
- `resolverConsumibles(Player, List<Consumible>)`: aplica los consumibles que toca el jugador y elimina los recogidos o caducados.
- Usa `Collision.overlaps(Circle, Circle)` de GameLab.

### `Config`
Lee `config.txt` al iniciar y guarda los valores en constantes `static final`.
- `cargarArchivo(Path)`: lee las líneas `clave=valor` y omite las vacías y los comentarios `#`.
- `leerEntero(...)` / `leerDecimal(...)`: validan el tipo y el rango. Si el valor no es válido, usan el valor por defecto y muestran una advertencia en `System.err`.
- Así, el juego **nunca falla por una configuración mal escrita**.

### `Puntajes`
- `guardar(Path, segundos)`: agrega `fecha,segundos` al CSV y crea el encabezado si el archivo no existe. Usa `Locale.US` para que el decimal sea un punto.
- `mejor(Path)`: devuelve el tiempo más alto del CSV y omite las líneas inválidas.

### `CargaSprites` y `RecursoEsencialException`
- `cargarDecorativo(ruta)`: si la imagen falla, devuelve `null` y el juego sigue (por ejemplo, el fondo).
- `cargarEsencial(ruta, propósito)`: si falla, lanza `RecursoEsencialException`, una excepción propia que guarda la ruta y la causa original.

---

## 5. Configuración (`config.txt`)

Algunos parámetros que se pueden cambiar sin recompilar:

| Clave | Significado | Valor por defecto |
|---|---|---|
| `ancho` / `alto` | Tamaño de la ventana | 1520 × 800 |
| `vidas_max` / `vidas_iniciales` | Vidas | 5 / 3 |
| `escudos_max` / `escudos_iniciales` | Escudos | 5 / 1 |
| `velocidad_player` / `radio_player` | Jugador | 10 / 20 |
| `tiempo_oleada` | Segundos entre oleadas | 5 |
| `oleada_min` / `oleada_max` | Enemigos por oleada | 2 / 4 |
| `enemigos_max` | Máximo de enemigos en pantalla | 25 |
| `prob_enemigo_movil` | Probabilidad de que un enemigo se mueva | 0.75 |
| `tiempo_aparicion` | Segundos de aviso | 3 |
| `tiempo_escudo` | Duración del escudo | 3 |
| `tiempo_consumible` / `duracion_consumible` / `consumibles_max` | Consumibles | 8 / 6 / 3 |

---

## 6. Pruebas (`Pruebas.java`)

El proyecto se desarrolló con un enfoque **TDD**. `Pruebas.main` ejecuta **33 pruebas** propias (sin JUnit) con un método `ejecutarPaso` que recibe una lambda y cuenta las que pasan. Están ordenadas por secciones, y cada una usa solo partes que ya se probaron antes:

| Sección | Pruebas | Qué cubre |
|---|---|---|
| A. Config | 1–3 | Valores por defecto, lectura del archivo y valores inválidos |
| B. Base | 4–5 | Carga de sprites e instanciación |
| C. Player | 6–16 | Límites de la pantalla, teletransporte, vidas, impactos, escudos y game over |
| D. Enemy | 17–19 | Tiempo de aviso, enemigos móviles y estáticos, velocidad aleatoria |
| E. Colisiones | 20–24 | Enemigo contra enemigo, enemigo contra jugador, escudo, enemigos inactivos |
| F. Consumibles | 25–28 | Máximos, aparición, recolección y caducidad |
| G. Generación | 29–31 | Intervalos, cantidad aleatoria y enemigos aleatorios |
| H. Puntajes | 32–33 | Guardar en el CSV y leer el mejor tiempo |

---

## 7. Conceptos de programación aplicados

- **Herencia y clases abstractas**: `Entidad` → `Player`, `Enemy`, `Consumible`.
- **Polimorfismo y sobrescritura**: `update()`, `draw()`, `movX()` y `movY()`.
- **Sobrecarga de constructores** en `Entidad`.
- **Encapsulamiento**: atributos privados con getters y setters que validan los rangos.
- **Genéricos**: `Generador<T>` y `agregarHasta<T>`.
- **Enums con atributos**: `Tamanos` y `TipoConsumible`.
- **Programación funcional**: `Function<Random,T>`, lambdas y referencias a métodos.
- **Colecciones**: `ArrayList`, `EnumMap`, `HashMap`, `Iterator` y `ListIterator`.
- **Manejo de excepciones**: una excepción propia, `try/catch` con valores por defecto y `IllegalArgumentException`.
- **Archivos**: lectura de la configuración y escritura y lectura de un CSV con `java.nio.file`.
- **Patrón fábrica**: `Enemy.aleatorio` y `Consumible.aleatorio`.
