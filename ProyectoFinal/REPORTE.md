# Reporte de Proyecto Final — Pesca

## 1. Descripción General del Juego

**Pesca** es un videojuego 2D desarrollado en Java sobre el motor gráfico `gamelab` (`800×600` píxeles). El objetivo del juego es tranquilo y de exploración: navegar en una barca sobre la superficie del mar para bajar el anzuelo y **descubrir las distintas especies y hallazgos marinos** mientras transcurre el tiempo y el paisaje cambia automáticamente entre **Día** y **Noche**.

### Mecánicas y reglas principales
- **Movimiento y control manual:** las flechas `←` / `→` desplazan la barca horizontalmente sobre la línea del agua, mientras que `↓` / `↑` bajan y suben el anzuelo.
- **Descubrimiento (8 hallazgos):** cuando el anzuelo entra en contacto con un pez (o con la reliquia en el fondo), lo engancha. Con algo enganchado ya no se puede seguir bajando: el jugador debe subirlo hasta la superficie para capturarlo y sumarlo a su contador de especies descubiertas (`X/8`).
- **Obstáculos de basura (2 tipos):** si el anzuelo toca una lata o una bota vieja, queda ocupada la línea hasta subirla a la barca. Al sacarla del agua, la caña queda **bloqueada durante 5 segundos** sin poder volver a lanzarse.
- **Peligros marinos (6 criaturas):** en distintas profundidades nadan peligros (*Piraña, Anguila Eléctrica, Tiburón Martillo, Tiburón Blanco, Orca* y *Tiburón Ballena*). Si el anzuelo toca cualquiera de ellos, la criatura jala o corta la caña y la partida termina de inmediato (**Game Over**).
- **Ciclo Día / Noche:** el ambiente alterna automáticamente según el tiempo sobrevivido, cambiando entre fotografía con sol y nocturna con luna.
- **Pantalla de resultados y Ranking:** al perder, la ventana muestra qué criatura jaló la caña, el tiempo sobrevivido, cuántas especies se descubrieron y la tabla **Top 5** ordenada por hallazgos y tiempo (`R` o `ENTER` reinician la partida; `ESC` cierra el juego).

---

## 2. Flujo de Ejecución y Arquitectura (Explicación `inicio/`)

### Motor principal y ambiente
- **`PescaGame.java`:** clase principal que hereda de `Game` y coordina el ciclo completo de la partida. `start()` carga las imágenes y arranca la sesión; `actualizarPartida()` refresca la entrada de teclado de la barca, recoge lo depositado en el buzón sincronizado, mueve las entidades, evalúa si el anzuelo enganchó un pez, basura o peligro y administra la transición a `terminarPartida(...)`; `draw(canvas)` alterna entre dibujar el océano con su marcador (`dibujarMarcador`) o la pantalla azul de resultados (`dibujarGameOver`).
- **`Ambiente.java`:** `enum` con las constantes `DIA` y `NOCHE`, la ruta de su fondo PNG y la duración `SEGUNDOS_POR_CICLO`. Su método estático `segunTiempo(segundos)` divide el tiempo transcurrido entre la duración del ciclo para alternar automáticamente entre día y noche, mientras que `siguiente()` devuelve el ambiente contrario.
- **`CargadorDeSprites.java`:** centraliza la carga de los 19 archivos PNG recorriendo los valores de `Ambiente`, `TipoPez`, `TipoPeligro` y `Basura.Tipo` para almacenarlos en colecciones `EnumMap`. El método `cargarDecorativo(ruta)` captura excepciones de carga para registrar cualquier archivo ausente en `rutasFaltantes()` y devolver `null`, permitiendo que el juego siga funcionando con figuras geométricas de respaldo si faltara una imagen.

### Jerarquía de entidades y jugador
- **`EntidadMovil.java`:** clase abstracta base que implementa `GameObject` y protege mediante encapsulación las coordenadas centrales `(x, y)` y velocidades `(velocidadX, velocidadY)`, además de definir constantes globales como el tamaño de ventana (`800×600`) y `LINEA_AGUA`. Ofrece métodos comunes como `avanzarSegunVelocidad()`, `fijarPosicion(...)`, `circulo(radio)` y `fueraHorizontal(margen)`.
- **`Barca.java`:** hereda de `EntidadMovil` y modela al jugador junto con su caña y anzuelo. `mover(izquierda, derecha, bajar, subir)` separa la lógica física del teclado (facilitando las pruebas sin ventana), limita la posición horizontal para que ni el casco ni la punta de la caña salgan de la pantalla, y restringe el descenso del anzuelo cuando está bloqueado o ya trae algo enganchado. `intentarEngancharElemento(elemento)` usa `Collision.overlaps` entre `circuloAnzuelo()` y `cajaColision()` del elemento para atraparlo y hacer que siga la posición del anzuelo. `recogerSiLlegoArriba()` libera la captura al llegar a la superficie y activa los 300 frames de penalización si era `Basura`. `draw(canvas)` traza la línea de pesca con `drawLine` desde la punta exacta de la caña hasta el anzuelo, dibuja la barca y colorea el anzuelo según su estado.
- **`ElementoMarino.java`:** clase abstracta hija de `EntidadMovil` que agrupa el comportamiento común de todo lo que nada en el mar. `anchoVisual()` y `altoVisual()` escalan proporcionalmente las dimensiones de cada PNG en función de su `radio` para conservar su proporción real sin deformarlo. `cajaColision()` genera un `Rectangle` centrado y ajustado al cuerpo dibujado para que las colisiones con especies alargadas o verticales sean precisas. `haSalido()` comprueba únicamente el borde de salida según la dirección de nado (`miraDerecha()`), y `draw(canvas)` dibuja el sprite escalado invirtiéndolo horizontalmente cuando nada hacia la izquierda.

### Especies, basura y peligros
- **`TipoPez.java` y `Pez.java`:** `TipoPez` es el `enum` que define los 8 hallazgos descubribles (*Pez Payaso, Pez Dorado, Pez Blanco, Pez Ángel, Huachinango, Tortuga Marina, Pez Vela* y *Reliquia de Oro*), guardando su nombre, radio, rapidez horizontal, rango de profundidad (`profundidadMin` a `profundidadMax`), ruta de sprite y el cálculo acotado `calcularProfundidad(proporcion)`. `Pez` hereda de `ElementoMarino` e inicializa su tamaño y velocidad con base en su `TipoPez`.
- **`TipoPeligro.java` y `Peligro.java`:** `TipoPeligro` enumera las 6 amenazas marinas escalonadas por tamaño y profundidad (*Piraña, Anguila Eléctrica, Tiburón Martillo, Tiburón Blanco, Orca* y *Tiburón Ballena*), incluyendo el texto específico de `mensajeDerrota()` que explica quién jaló o rompió la caña. `Peligro` extiende `ElementoMarino` y expone dicho mensaje al producirse el impacto con el anzuelo.
- **`Basura.java`:** extiende `ElementoMarino` e incluye el `enum` interno `Basura.Tipo` (`BOTA` y `LATA`) con sus radios y rutas de imagen, además de la constante `SEGUNDOS_BLOQUEO = 5.0` utilizada por la barca al recoger un desecho.

### Concurrencia (Hilos) y Ranking
- **`BuzonMarino.java`:** monitor de concurrencia cuyos métodos `synchronized` (`depositar`, `extraerPendientes` y `totalDepositados`) comunican sin condiciones de carrera al hilo generador con el hilo principal de `PescaGame`, rechazando elementos nulos con `IllegalArgumentException`.
- **`GeneradorMarino.java`:** implementa `Runnable` para ejecutarse en un hilo independiente que duerme por intervalos configurables y deposita elementos creados por `crearElemento()` en el `BuzonMarino` hasta que se invoca `detener()` (bandera `volatile`). Para garantizar variedad, administra dos bolsas barajadas (`Collections.shuffle`) en `siguienteTipoPez()` y `siguienteTipoPeligro()`, asegurando que desfilen todas las especies y peligros antes de repetirse.
- **`RegistroPesca.java` y `RankingPesca.java`:** `RegistroPesca` representa de forma inmutable el resultado de una partida (validando invariantes para impedir nombres vacíos o valores negativos, y normalizando el nombre a mayúsculas con longitud máxima de 10) e implementa `Comparable<RegistroPesca>` para ordenar primero por mayor número de peces descubiertos y desempatar por mayor tiempo sobrevivido. `RankingPesca` almacena y ordena la lista de partidas en memoria, devolviendo los mejores resultados con `top(limite)` y dando formato `MM:SS` a los segundos con `formatearTiempo(...)`.

---

## 5. Pruebas Automatizadas y Ejecución

El archivo **`TestPesca.java`** contiene **30 pruebas en Java** que validan la lógica e invariantes del proyecto sin necesidad de abrir ventana gráfica:
- **Pruebas 1–4 (`Ambiente`):** inicio en día, cambio exacto a noche tras un ciclo, retorno a día y manejo de tiempos negativos.
- **Pruebas 5–8 (`TipoPez` y `TipoPeligro`):** cálculo acotado de profundidades, verificación de que todas las especies nadan debajo de `LINEA_AGUA`, existencia de mensajes de derrota y jerarquía de tamaños.
- **Pruebas 9–13 (`ElementoMarino` y subclases):** signo de velocidad según dirección, avance por frame, detección del borde de salida sin eliminar elementos que apenas entran y congelamiento al engancharse.
- **Pruebas 14–22 (`Barca`):** posición inicial, respuesta a flechas mediante instantáneas de `Input`, límites laterales e inferior/superior, enganche de un único elemento por colisión, arrastre hacia arriba, recolección en superficie y bloqueo de 5 segundos (300 frames) al sacar basura.
- **Pruebas 23–26 (Concurrencia y Sprites):** depósito/extracción en `BuzonMarino`, prueba de estrés con **4 hilos × 250 elementos (1000 depósitos simultáneos sin pérdidas)**, parada limpia del hilo `GeneradorMarino` y carga verificada de los **19 sprites PNG** en `CargadorDeSprites`.
- **Pruebas 27–30 (`RegistroPesca` y `RankingPesca`):** normalización de nombres, rechazo de argumentos inválidos, ordenamiento por hallazgos/tiempo y formato `MM:SS`.


### Comandos de uso (desde `ProyectoFinal/`)
Con `make` (usando el `makefile` incluido):
```bash
make        # Compila y abre la ventana del juego
make test   # Compila y ejecuta las 30 pruebas automatizadas
make clean  # Limpia los archivos compilados temporales
```
