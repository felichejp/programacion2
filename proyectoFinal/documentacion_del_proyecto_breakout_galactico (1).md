# Breakout Galáctico — Documentación Técnica y Manual del Proyecto

**Breakout Galáctico** es un videojuego arcade en 2D desarrollado en Java sobre el motor **GameLab**. Combina la disposición en bloques característica del clásico *Breakout* con mecánicas de *Space Invaders*: una nave controlada horizontalmente se enfrenta a formaciones de enemigos con distintas resistencias que avanzan, rebotan en los bordes y contraatacan con disparos normales o dirigidos.

El proyecto implementa conceptos avanzados de Programación Orientada a Objetos (herencia, polimorfismo, enumeraciones y genéricos acotados), programación concurrente mediante el patrón Productor-Consumidor, manejo de excepciones personalizadas, expresiones regulares y persistencia en archivos planos y CSV.

---

## Controles y Mecánicas de Juego

### Controles
| Tecla | Acción |
| :--- | :--- |
| **`←` / `A`** | Mover la nave hacia la izquierda. |
| **`→` / `D`** | Mover la nave hacia la derecha. |
| **`ESPACIO`** | **Modo normal:** Dispara un proyectil simple por pulsación.<br>**Modo ametralladora:** Mantener presionado dispara ráfagas automáticas rápidas. |
| **`P`** | Pausar o reanudar la partida. |
| **`ESC`** | Detener los hilos secundarios y cerrar el juego de forma segura. |

### Mecánicas Principales
* **Tipos de Enemigos:**
  * **Explorador (Azul):** 1 punto de vida | 20 pts base.
  * **Blindado (Naranja):** 3 puntos de vida | 50 pts base.
  * **Comandante (Magenta):** 4 puntos de vida | 100 pts base. Dispara proyectiles dirigidos hacia la posición actual del jugador.
* **Sistema de Escudo e Invulnerabilidad:** Al recibir un impacto (o cuando la formación enemiga alcanza la línea de la nave), el jugador pierde 1 vida y activa automáticamente un escudo temporal de invulnerabilidad (`150 frames` / ~2.5 segundos).
* **Colisión de la Formación con la Nave (Invasión Controlada):** A diferencia del *Space Invaders* tradicional (donde el descenso enemigo provoca derrota inmediata), en cada fotograma el juego verifica si el borde inferior de algún enemigo vivo alcanza la altura superior de la nave (`y = 509.0`). Cuando esto ocurre:
  * **Sin escudo activo:** La nave pierde **1 vida** y activa su escudo temporal de `150 frames`.
  * **Con escudo activo:** El escudo absorbe el impacto y el jugador no pierde vida.
  * **Repliegue táctico:** En ambos casos, toda la formación enemiga retrocede **60 píxeles hacia arriba** (`subirFormacion(60.0)`), otorgando margen al jugador para seguir combatiendo mientras conserve vidas.

---

## Escalado de Dificultad por Nivel

Al eliminar todos los enemigos de una oleada, `BreakoutGalacticoGame` incrementa el contador de nivel (`nivel++`) e invoca `GrupoEnemigos.crearParaNivel(...)`. A medida que sube el nivel, la dificultad escala en **6 dimensiones simultáneas**:

1. **Tamaño de la Formación (Filas y Columnas):**
   * **Filas:** $\min(5,\ 3 + \text{nivel})$. El nivel 1 inicia con 4 filas y alcanza el máximo de 5 filas a partir del nivel 2.
   * **Columnas:** $\min(10,\ \max(4,\ \text{columnasBase} + \lfloor(\text{nivel} - 1) / 2\rfloor))$. Con la configuración por defecto (`columnasBase = 6`), se suma 1 columna cada 2 niveles hasta llegar al tope de 10 columnas en el nivel 9.
2. **Composición de Tropas más Resistentes:**
   * En los **niveles 1 y 2**, solo la fila superior (`fila 0`) está compuesta por **Comandantes** (4 de vida y disparos dirigidos), las filas 1 y 2 son **Blindados** (3 de vida) y las inferiores son **Exploradores** (1 de vida).
   * A partir del **nivel 3**, las **dos filas superiores** (`fila 0` y `fila 1`) se convierten en **Comandantes**, duplicando la presencia de enemigos con puntería dirigida y alta resistencia.
3. **Velocidad Horizontal y "Factor Furia":**
   * La rapidez base de la formación aumenta linealmente: $1.7 + (\text{nivel} - 1) \times 0.45\text{ px/frame}$.
   * Además, dentro de un mismo nivel existe un **factor furia dinámico**: conforme se destruyen enemigos, los sobrevivientes aceleran progresivamente hasta alcanzar un **+85% de velocidad extra** cuando queda el último bloque (`1.0 + 0.85 * (1.0 - proporcionRestante)`).
4. **Cadencia de Disparo Enemigo:**
   * El intervalo de espera entre ráfagas enemigas se reduce en 9 frames por nivel hasta un mínimo de 16 frames: $\max(16,\ 55 - (\text{nivel} - 1) \times 9)$.
5. **Cantidad de Tiradores Simultáneos por Ráfaga:**
   * El número de enemigos que disparan al mismo tiempo se calcula como $\min(\text{enemigosVivos},\ 1 + \min(2,\ \text{nivel} - 1))$. En el nivel 1 dispara 1 enemigo por turno; en el nivel 2 disparan 2 simultáneamente; y a partir del nivel 3 disparan **3 enemigos a la vez** por ráfaga.
6. **Velocidad de los Proyectiles Enemigos:**
   * Los disparos enemigos viajan más rápido en cada nivel, partiendo de `5.2 px/frame` en el nivel 1 y sumando `0.55 px/frame` por nivel hasta un máximo de `8.5 px/frame`: $\min(8.5,\ 5.2 + (\text{nivel} - 1) \times 0.55)$.

*Nota de recompensa:* Como compensación por el aumento de riesgo, los puntos otorgados al destruir cada enemigo se multiplican directamente por el número de nivel actual (`enemigo.tipo().puntos() * nivel`).

### Tabla Comparativa de Progresión (con `columnasIniciales = 6`)

| Nivel | Formación (Filas x Cols) | Total Enemigos | Filas de Comandantes | Rapidez Base | Intervalo Disparo | Tiradores / Ráfaga | Rapidez Proyectil |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **1** | 4 x 6 | 24 | 1 (fila 0) | 1.70 px/f | 55 frames (~0.92 s) | 1 | 5.20 px/f |
| **2** | 5 x 6 | 30 | 1 (fila 0) | 2.15 px/f | 46 frames (~0.77 s) | 2 | 5.75 px/f |
| **3** | 5 x 7 | 35 | 2 (filas 0 y 1) | 2.60 px/f | 37 frames (~0.62 s) | 3 | 6.30 px/f |
| **5** | 5 x 8 | 40 | 2 (filas 0 y 1) | 3.50 px/f | 19 frames (~0.32 s) | 3 | 7.40 px/f |
| **9+** | 5 x 10 | 50 (máx.) | 2 (filas 0 y 1) | 5.30+ px/f | 16 frames (~0.27 s) | 3 | 8.50 px/f (máx.) |

---

## Sistema y Probabilidades de Aparición de Power-Ups

Las mejoras aparecen en pantalla mediante **dos mecanismos independientes**: al derrotar enemigos y mediante un generador automático por tiempo.

### 1. Caída al Destruir Enemigos (`soltarMejoraOpcional`)
Para que un enemigo suelte una mejora, primero deben cumplirse dos condiciones obligatorias desde el último drop obtenido por combate:
1. Haber eliminado al menos **5 enemigos** (`BAJAS_MINIMAS_ENTRE_MEJORAS = 5`).
2. Haber transcurrido un enfriamiento de **8 segundos** (`COOLDOWN_ENTRE_MEJORAS_FRAMES = 480` frames a 60 FPS).

Si ambas condiciones se cumplen, la probabilidad base de que el enemigo suelte un objeto depende de su clase:

| Tipo de Enemigo | Probabilidad de Drop |
| :--- | :---: |
| **Explorador** | **0%** (nunca suelta mejoras) |
| **Blindado** | **6%** (`0.06`) |
| **Comandante** | **14%** (`0.14`) |

Cuando el drop se activa, el sistema genera un número aleatorio (`roll`) para determinar qué mejora cae, dando lugar a las siguientes probabilidades reales por enemigo eliminado (una vez superado el enfriamiento):

| Power-Up | Probabilidad Interna | Probabilidad Real (Blindado) | Probabilidad Real (Comandante) |
| :--- | :---: | :---: | :---: |
| **Mejora de Escudo** | **50%** (`roll >= 0.50`) | **3.0%** | **7.0%** |
| **Caja Ametralladora** | **35%** (`0.15 <= roll < 0.50`) | **2.1%** | **4.9%** |
| **Estrella de Vida (+1)** | **15%** (`roll < 0.15`) | **0.9%** | **2.1%** |

### 2. Generador Automático por Tiempo (`GeneradorPowerUps`)
Paralelamente, un hilo secundario en segundo plano genera **1 mejora garantizada cada 18 segundos** (`INTERVALO_GENERADOR_MS = 18000L`) mientras el juego no esté en pausa. En lugar de ser aleatorio, sigue un ciclo determinista de 6 turnos (`contador % 6` y `contador % 3`):

* **Mejora de Escudo:** Aparece en los turnos 1, 3 y 4 del ciclo (**50%** de las veces — 3 de cada 6).
* **Caja Ametralladora:** Aparece en los turnos 2 y 5 del ciclo (**33.3%** de las veces — 2 de cada 6).
* **Estrella de Vida (+1):** Aparece únicamente en el turno 6 del ciclo (**16.7%** de las veces — 1 de cada 6, equivalente a 1 vida extra garantizada cada **1 minuto y 48 segundos** de partida activa).

---

## Arquitectura y Flujo del Programa

```text
+-------------------------------------------------------------------+
|                   BreakoutGalacticoGame (Bucle 60 FPS)             |
|  - Coordina start(), update() y draw()                            |
|  - Gestiona colisiones, niveles, puntuación y estado de pausa     |
+---------------+-----------------------------------+---------------+
                |                                   |
        (Lee / Extrae)                      (Actualiza / Dibuja)
                v                                   v
+-------------------------------+   +-------------------------------+
|        BuzonEspacial          |   |   Entidades del Tablero       |
|  (Monitor sincronizado)       |   |  - NaveJugador                |
+---------------+---------------+   |  - GrupoEnemigos -> Enemigo   |
                ^                   |  - Disparo                    |
        (Deposita cada 18s)         |  - ContenedorPowerUps<T>      |
                |                   +-------------------------------+
+---------------+---------------+
|      GeneradorPowerUps        |   +-------------------------------+
|  (Hilo Daemon Productor)      |   |   Persistencia y Utilidades   |
+-------------------------------+   |  - ConfiguracionJuego         |
                                    |  - RepositorioRankingArchivo  |
                                    |  - TablaRanking / Validador   |
                                    +-------------------------------+
```

---

## Desglose Detallado por Archivo

### 1. Núcleo y Orquestación del Juego

#### `BreakoutGalacticoGame.java`
Clase principal que hereda de `gamelab.core.Game` y controla todo el ciclo de vida de la ventana (`800x600`).
* **`main(String[] args)`**: Punto de entrada que instancia y ejecuta el juego.
* **`start()`**: Carga la configuración desde `config.txt`, precarga todos los sprites esenciales y decorativos, inicializa el ranking desde `records_breakout.csv` (creando registros base si está vacío), instancia la nave del jugador, arma el nivel 1 y arranca el hilo daemon `GeneradorPowerUps`.
* **`update()`**: Ejecuta la lógica por fotograma: verifica teclas de salida (`ESC`) y pausa (`P`), vacía el `BuzonEspacial`, actualiza el movimiento y disparo de la nave, mueve la formación enemiga, gestiona los power-ups, resuelve colisiones y avanza de nivel cuando `grupoEnemigos.estaVacio()` es verdadero. Al quedarse sin vidas, guarda automáticamente el récord en CSV.
* **`procesarColisionesDisparos()`**: Evalúa intersecciones círculo-rectángulo (`Collision.overlaps`) entre disparos del jugador y enemigos, o entre disparos enemigos y la nave.
* **`procesarColisionFormacionConNave()`**: Detecta si el borde inferior de algún enemigo alcanza la línea superior de la nave (`alcanzoLinea`), aplica daño a la nave y repliega la formación enemiga 60 píxeles hacia arriba (`subirFormacion`).
* **`soltarMejoraOpcional(Enemigo enemigo)`**: Decide probabilísticamente (respetando un enfriamiento de 8 segundos y un mínimo de 5 bajas) si un enemigo blindado o comandante suelta un power-up al morir.
* **`draw(GameCanvas canvas)`**: Renderiza en capas el fondo, power-ups, enemigos, disparos, nave, el HUD superior (nivel, puntos, vidas, munición, precisión) y las pantallas superpuestas de `PAUSA` o `GAME OVER - TOP RANKING`.

---

### 2. Jerarquía de Entidades y Jugabilidad

#### `EntidadMovil.java`
Clase abstracta base que implementa `GameObject` y encapsula la física bidimensional elemental de todos los objetos en pantalla (`800x600`).
* **`avanzarSegunVelocidad()`**: Actualiza las coordenadas `(x, y)` sumando `(velocidadX, velocidadY)`.
* **`limitarHorizontal(double margen)`**: Mantiene la entidad dentro de los límites izquierdo y derecho del lienzo.
* **`fueraDePantalla(double radio)`**: Determina si un proyectil o entidad ha salido completamente del área visible.

#### `NaveJugador.java`
Representa la nave controlada por el usuario en la parte inferior de la pantalla (`Y_INICIAL = 545.0`).
* **`moverHorizontal(boolean izquierda, boolean derecha)`**: Desplaza la nave a `6.2 px/frame` y restringe su posición dentro de los bordes.
* **`intentarDisparar(...)`**: Gestiona dos modos de disparo:
  * *Normal:* 1 disparo por pulsación con cooldown de `12 frames` y daño `1`.
  * *Ametralladora:* Disparo continuo al mantener `ESPACIO` con cooldown de `5 frames`, daño `2` y consumo de `municionEspecial`.
* **`recibirImpacto()`**: Si no hay escudo activo, resta 1 vida y activa un escudo de invulnerabilidad por `150 frames`.
* **`equiparAmetralladora(int municion)` / `activarEscudo(int frames)` / `ganarVida()`**: Métodos invocados polimórficamente al recoger mejoras.

#### `TipoEnemigo.java`
Enumeración (`enum`) que define las tres clases de bloques enemigos, sus dimensiones (`58x24`), puntos de vida, puntuación base y color de respaldo:
* `EXPLORADOR`: 1 vida, 20 pts.
* `BLINDADO`: 3 vidas, 50 pts.
* `COMANDANTE`: 4 vidas, 100 pts.

#### `Enemigo.java`
Modela cada bloque enemigo individual dentro de la formación.
* **`recibirDano(int cantidad)`**: Reduce `vidaActual` y devuelve `true` cuando llega a `0`.
* **`crearDisparo(double rapidez, GameImage spriteDisparo)`**: Genera un proyectil vertical descendente.
* **`crearDisparoDirigido(...)`**: Utilizado por los enemigos tipo `COMANDANTE`; calcula el vector unitario hacia la posición `(objetivoX, objetivoY)` del jugador para lanzar un disparo en diagonal apuntado.
* **`draw(GameCanvas canvas)`**: Dibuja el sprite del enemigo y, si tiene más de 1 punto de vida máximo, renderiza una barra de salud en su borde inferior.

#### `GrupoEnemigos.java`
Administra la matriz de enemigos como un bloque coordinado y controla la curva de dificultad.
* **`crearParaNivel(int nivel, int columnasBase, Map<TipoEnemigo, GameImage> sprites)`**: Calcula dinámicamente filas (hasta 5), columnas (hasta 10), velocidad base e intervalo de disparo según el nivel.
* **`velocidadHorizontal()`**: Aplica un "factor furia" que acelera la formación hasta un `+85%` conforme quedan menos enemigos vivos.
* **`actualizarMovimiento()`**: Mueve toda la formación lateralmente; si algún enemigo toca los márgenes laterales (`28 px`), invierte la dirección horizontal y hace descender toda la formación `18 px`.
* **`intentarDisparosEnemigos(...)`**: Controla el temporizador de ataque y selecciona entre 1 y 3 enemigos aleatorios (según el nivel) para disparar en ráfaga.
* **`alcanzoLinea(double limiteY)` / `subirFormacion(double desplazamientoY)`**: Detectan la invasión de la línea del jugador y repliegan la formación hacia arriba.

#### `Disparo.java`
Proyectil con Movimiento Rectilíneo Uniforme (MRU) tanto para el jugador (`vy < 0`) como para los enemigos (`vy > 0`).
* **`circulo()`**: Devuelve su hitbox circular (`Circle`) para la detección de colisiones.
* **`draw(GameCanvas canvas)`**: Dibuja el sprite rotado `0°` (jugador) o `180°` (enemigo), o un círculo de color como respaldo.

---

### 3. Sistema Polimórfico de Power-Ups

#### `PowerUp.java`
Clase abstracta hija de `EntidadMovil` que define el comportamiento común de las mejoras recolectables: caída vertical (`3.4 px/frame`), rebote en las paredes laterales, rotación visual continua y expiración tras `600 frames` o al salir por el borde inferior.
* **`aplicarA(NaveJugador nave)`**: Método abstracto que cada subclase implementa para aplicar su efecto específico.

#### `EstrellaVida.java`
Subclase de `PowerUp` (color respaldo verde) que invoca `nave.ganarVida()` para sumar `+1` vida al jugador.

#### `CajaAmetralladora.java`
Subclase de `PowerUp` (color respaldo amarillo) que invoca `nave.equiparAmetralladora(municionOtorgada)` para dotar a la nave de disparos rápidos de doble daño.

#### `MejoraEscudo.java`
Subclase de `PowerUp` (color respaldo cian) que invoca `nave.activarEscudo(240)` otorgando 4 segundos de protección.

#### `ContenedorPowerUps.java`
Clase genérica acotada (`<T extends PowerUp>`) que gestiona la colección de mejoras activas en pantalla.
* **`updateAll()` / `drawAll(GameCanvas canvas)`**: Actualizan posiciones, eliminan ítems expirados y los dibujan.
* **`recolectarColisiones(NaveJugador nave)`**: Detecta colisiones con la nave, ejecuta polimórficamente `item.aplicarA(nave)` y remueve el objeto recolectado.

---

### 4. Concurrencia (Productor - Consumidor)

#### `BuzonEspacial.java`
Monitor *thread-safe* que actúa como puente entre el hilo generador y el hilo principal de renderizado/actualización de GameLab.
* **`depositar(PowerUp item)`**: Método `synchronized` usado por el productor para encolar una mejora sin condiciones de carrera.
* **`extraerPendientes()`**: Método `synchronized` llamado por `BreakoutGalacticoGame.update()` para extraer atómicamente una copia inmutable de los power-ups pendientes y limpiar la lista interna.

#### `GeneradorPowerUps.java`
Implementa `Runnable` y se ejecuta en un hilo *daemon* independiente.
* **`run()`**: Cada `intervaloMs` (18 segundos en el juego), genera de forma cíclica una `EstrellaVida`, una `CajaAmetralladora` o una `MejoraEscudo` en una posición `X` aleatoria superior y la deposita en `BuzonEspacial`.
* **`detener()`**: Cambia una bandera `volatile` para finalizar el bucle del hilo limpiamente al terminar la partida o cerrar el juego.

---

### 5. Persistencia, Configuración y Ranking

#### `ConfiguracionJuego.java`
Clase inmutable que gestiona los parámetros iniciales de la partida.
* **`cargar(Path archivo)`**: Lee `config.txt` línea por línea ignorando comentarios (`#`), extrae las claves `vidasIniciales`, `columnasIniciales` y `municionAmetralladora`, y aplica valores seguros por defecto (`3`, `6`, `100`) si el archivo no existe o tiene errores de formato.

#### `RegistroPuntuacion.java`
Modelo inmutable que implementa `Comparable<RegistroPuntuacion>` para representar una entrada en la tabla de récords (`callsign`, `puntos`, `enemigosEliminados`).
* **`compareTo(RegistroPuntuacion otro)`**: Define el orden natural descendente por `puntos`, desempatando por `enemigosEliminados` descendente y luego alfabéticamente por `callsign`. Incluye comparadores alternativos (`POR_CALLSIGN` y `POR_ENEMIGOS_ELIMINADOS`).

#### `TablaRanking.java`
Administra la lista ordenada de puntuaciones en memoria.
* **`registrar(RegistroPuntuacion nuevo)`**: Inserta el registro y mantiene ordenada la lista mediante `Collections.sort`.
* **`top(int limite)`**: Devuelve una sublista inmutable con los `N` mejores puntajes.
* **`buscarPorPuntos(int puntosBuscados)`**: Implementa una búsqueda binaria adaptada a orden descendente.

#### `RepositorioRankingArchivo.java`
Gestiona la lectura y escritura del historial de récords en `records_breakout.csv` utilizando bloques `try-with-resources` y codificación `UTF-8`.
* **`guardar(Path archivo, TablaRanking ranking)`**: Serializa todos los registros en formato `CALLSIGN,PUNTOS,ENEMIGOS`.
* **`cargar(Path archivo)`**: Reconstruye la `TablaRanking` omitiendo y contabilizando líneas corruptas o mal formadas sin interrumpir la ejecución.

---

### 6. Recursos, Validación y Pruebas

#### `CargadorDeSprites.java`
Centraliza la carga de imágenes con tolerancia a fallos diferenciada:
* **`cargarDecorativo(String ruta)`**: Si falla la carga (ej. `fondo.png`), captura `ResourceException` y devuelve `null` para que el juego dibuje un fondo negro sólido sin cerrarse.
* **`cargarEsencial(String ruta, String proposito)`**: Si falta un sprite indispensable (nave, disparos, enemigos), lanza `RecursoEsencialException`.

#### `RecursoEsencialException.java`
Excepción personalizada no comprobada (`RuntimeException`) que almacena la ruta del recurso faltante y la causa original del error.

#### `ValidadorPiloto.java`
Clase utilitaria con expresiones regulares (`Pattern`) precompiladas:
* **`esCallsignValido(String texto)`**: Valida que el identificador del piloto cumpla el formato exacto de 3 letras mayúsculas, un guion y 2 dígitos (`^[A-Z]{3}-\d{2}$`, por ejemplo `JUG-01`).
* **`parsearLineaSegura(String linea)`**: Extrae y valida registros con formato `CALLSIGN;PUNTOS;ENEMIGOS`.

#### `FormateadorMarcador.java`
* **`formatearResumen(...)`**: Formatea la cadena de estadísticas del HUD (`PILOTO`, `PUNTOS` con separador de miles y `PRECISION` porcentual) respetando la configuración regional (`Locale`).

#### `InitTestProyectoFinal.java`
Suite de pruebas automatizadas (TDD) independiente del motor gráfico que verifica 7 escenarios críticos antes de desplegar:
1. Límites de movimiento horizontal de `NaveJugador`.
2. Creación y escalado de dificultad por nivel en `GrupoEnemigos`.
3. Daño de disparos y resistencia diferenciada de `EXPLORADOR`, `BLINDADO` y `COMANDANTE`.
4. Ráfagas enemigas y protección del escudo de `NaveJugador`.
5. Física de caída/rebote y aplicación polimórfica de los 3 tipos de `PowerUp`.
6. Prueba de estrés concurrente con 4 hilos productores depositando 1,000 ítems simultáneos en `BuzonEspacial` y cierre limpio de `GeneradorPowerUps`.
7. Lectura de `ConfiguracionJuego`, validación regex en `ValidadorPiloto`, formato HUD y persistencia CSV en `RepositorioRankingArchivo`.