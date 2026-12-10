# Proyecto Snake

## Clases: responsabilidad y funciones

### `Snake`

Es la clase principal: coordina GameLab, el modelo de la serpiente, la comida, las bombas y los records.

- `Snake()` configura la ventana de juego.
- `start()` carga recursos, inicializa el estado y carga la tabla de records.
- `update()` procesa cada ciclo del juego: comida, bombas, dirección, movimiento y colisiones.
- `leerDireccion()` convierte las flechas o WASD en cambios de dirección.
- `posicionesSerpienteYBombas()` reúne las celdas que no deben ocupar comida ni bombas.
- `actualizarComida()` avanza el ciclo de aparición y desaparición de la comida.
- `actualizarBombas()` elimina bombas expiradas y genera otras desde el nivel requerido.
- `bombaEn()` busca una bomba situada en una celda.
- `perderVida()` reinicia la serpiente, limpia las bombas y termina la partida si se agotan las vidas.
- `cargarRecords()` lee los resultados guardados.
- `terminarPartida()` solicita el nombre, registra el resultado y guarda el ranking.
- `solicitarNombreJugador()`, `mostrarDialogoNombre()` y `mostrarAviso()` gestionan el ingreso y la validación del nombre.
- `ejecutarEnHiloSwing()` muestra los diálogos en el hilo de interfaz de Swing.
- `draw()` dibuja el fondo, la serpiente, la comida, las bombas, los marcadores y la tabla final.
- `main()` crea e inicia el juego.

### `Viborita`

Mantiene el cuerpo y las reglas de movimiento, puntuación, vidas y niveles.

- `Direccion.recursoSprite()` devuelve el archivo de imagen de la dirección actual; `esOpuesta()` detecta un giro de 180 grados.
- El constructor crea la serpiente inicial dentro del tablero.
- `cabeza()`, `posiciones()`, `direccion()`, `longitud()`, `vidas()`, `puntos()` y `nivel()` consultan el estado.
- `intervaloMovimientoMillis()` calcula la velocidad correspondiente al nivel.
- `contiene()` comprueba si un segmento ocupa una posición.
- `cambiarDireccion()` cambia de rumbo y evita la reversa inmediata.
- `avanzar()` mueve la serpiente con envoltura toroidal y detecta choques con el cuerpo.
- `comer()` suma puntos y programa el crecimiento.
- `perderVidaYReiniciar()` resta una vida y reinicia la posición.
- `reiniciarPosicion()` reconstruye los segmentos iniciales en el centro.

### `Comida`

Controla la ubicación y el tiempo durante el que la manzana está visible.

- El constructor coloca la comida en una celda libre e inicia su temporizador.
- `visible()`, `posicion()`, `framesRestantes()` y `framesHastaReaparicion()` consultan su estado y temporizadores.
- `recoger()` la oculta y programa una espera aleatoria.
- `actualizar()` reduce los temporizadores, la oculta al expirar y la vuelve a colocar cuando termina la espera; si no hay celdas libres, sigue esperando.
- `aparecer()` y `ocultar()` realizan las transiciones de estado.
- `hayCeldaLibre()` verifica si puede reaparecer sin superponerse con entidades.
- `siguienteEspera()` calcula el intervalo aleatorio antes de reaparecer.
- `generar()` selecciona una celda libre; la sobrecarga sin `Random` usa un generador aleatorio nuevo.

### `Bomba`

Representa una bomba temporal y define cuándo puede aparecer.

- El constructor valida y establece la posición y duración.
- `posicion()`, `framesRestantes()` y `activa()` consultan su estado.
- `colisiona()` compara la posición de la bomba con otra celda.
- `actualizar()` descuenta un cuadro y señala si sigue activa.
- `seActivaEnNivel()` indica si el nivel permite bombas.
- `siguienteIntervalo()` genera el tiempo aleatorio hasta la próxima aparición.
- `generar()` crea una bomba en una celda libre con duración aleatoria.

### `Posicion`

Representa una celda inmutable del tablero. El constructor fija sus coordenadas; `x()` y `y()` las consultan; `equals()` y `hashCode()` permiten comparar posiciones; `toString()` genera una representación legible.

### `RegistroRecord`

Representa una entrada inmutable de la tabla.

- El constructor valida nombre, puntos y nivel.
- `normalizarNombre()` elimina espacios externos y rechaza entradas vacías, demasiado largas, con comas o caracteres de control.
- `jugador()`, `puntos()` y `nivel()` consultan los datos.
- `compareTo()` ordena por puntos y nivel; `equals()` y `hashCode()` comparan registros; `toString()` produce el texto mostrado en pantalla.

### `TablaRecords`

Mantiene los resultados ordenados.

- `registrar()` agrega un resultado y reordena la tabla.
- `top()` devuelve una copia inmutable de los primeros resultados hasta el límite solicitado.

### `RepositorioRecords`

Persiste el ranking en `records-snake.csv`.

- `guardar()` escribe los records ordenados en CSV UTF-8.
- `cargar()` lee el CSV y omite filas que no cumplen el formato esperado.

### `CargadorDeSprites`

Carga imágenes desde `proyecto/resources`.

- `cargarDecorativo()` intenta cargar una imagen opcional y conserva el último error si falla.
- `cargarEsencial()` carga una imagen necesaria o lanza `RecursoEsencialException`.
- `rutaDeRecurso()` construye la ruta absoluta del recurso a partir del paquete.
- `ultimoFalloDecorativo()` devuelve el último error de carga decorativa.

### `RecursoEsencialException`

Representa el fallo al cargar una imagen obligatoria. El constructor conserva la ruta, y `ruta()` permite consultarla.

### `InitTestProyecto`

Ejecuta las 40 pruebas autocontenidas y muestra `[VERDE]` o `[ROJO]` para cada comprobación.

- `main()` ejecuta los casos y presenta el resumen final.
- `ejecutar()` captura y reporta el resultado de cada caso.
- `igual()` y `cierto()` comprueban resultados y condiciones.
- `lanza()` verifica que una acción produzca la excepción esperada.

## Recursos y ejecución

Los recursos están en `resources/`: `fondo.png`, `vibora.png` (derecha), `viboraup.png`, `viboradown.png`, `viboraleft.png`, `cuerpo.png`, `cuerpovertical.png`, `manzana.png` y `bombita.png`. Las configuraciones **Snake** e **InitTestProyecto (Snake)** de VS Code agregan esa carpeta al classpath y usan `Java/proyecto` como directorio de trabajo.

Controles: flechas o WASD para dirigir la serpiente; ESC para salir. Cada manzana suma 10 puntos y cada cinco manzanas aumenta el nivel y la velocidad. La comida dura 120–360 cuadros y espera 60–240 cuadros antes de reaparecer. Al perder la última vida se abre un diálogo para ingresar el nombre del record; cancelar guarda el resultado como `ANONIMO`.

A partir del nivel 3, las bombas aparecen cada 120–300 cuadros y duran 180–420 cuadros; pueden coexistir y desaparecen al expirar o cuando la serpiente pierde una vida.

## Pruebas: ciclo TDD

1. **Rojo:** antes de implementar el modelo, la compilación de `InitTestProyecto` falló porque no existían `Viborita`, `Posicion`, `Comida` ni las clases de records.
2. **Verde:** el estado actual de las pruebas registra **40/40 VERDE y 0/40 ROJO**. Se comprueban movimiento toroidal, comida aleatoria y su ocultamiento por recogida o expiración, direcciones y sprites, bombas, ranking y persistencia CSV.
