Respuestas del Examen Final Asteroids
Parte 1 - Análisis técnico sobre el código base 

1. Excepciones y diseño resistente (CargadorDeSprites):

- Política de errores:
 * cargarDecorativo(String ruta) captura ResourceException (excepción comprobada de gamelab), guarda el mensaje en ultimoFalloDecorativo y devuelve un null, aplicando degradación elegante porque el juego puede ejecutarse sin elementos puramente visuales.
 * cargarEsencial(String ruta, String proposito) captura ResourceException y la relanza envuelta en RecursoEsencialException, ya que el juego no puede funcionar sin sprites indispensables como la nave, disparos o asteroides.

- Efecto en AsteroidsGame.draw(...) si fondo es null:
 * En draw(GameCanvas canvas), el código eválua if (fondo != null). Si es null, entra al bloque else y ejecuta canvas.clear(Color.BLACK), evitando un NullPointerException y dibujando un fondo negro limpio en su lugar.

- ¿Por qué RecursoEsencialException extiende RuntimeException?
 * Al ser una excepción no comprobada (unchecked), evita contaminar con throws ResourceExpception las firmas de métodos sobreescritos de la librería como Game.start(), donde el contrato de la superclase no declara excepciones comprobadas.

2. Ciclo de vida de hilos (GeneradorPowerUps):

- private volatile boolean activo = true: 
 * Garantiza visibilidad entre hilos en el modelo de memoria de Java. Cuando el hilo principal llama a generador.detener() (activo = false), volatile obliga a que el cambio se escriba directamente en memoria principal y no quede oculto en la caché local de CPU del hilo GeneradorPowerUps, evitando un bucle infinito.
 
- hiloGenerador.setDaemon(true);:
 * Marca el hilo como hilo demonio (de servicio). Esto indica a la JVM que dicho hilo no debe impedir el cierre del programa: cuando el hilo principal del juego termina (por ejemplo, al cerrar la ventana), la JVM finaliza automáticamente sin quedarse colgada esperando al Thread.sleep(...) del generador.
  
- Thread.currentThread().interrupt(); dentro de catch (InterruptedException e):
 * Cuando Java lanza InterruptedException, limpia automáticamente la bandera de interrupción del hilo. Volver a llamar a Thread.currentThread().interrupt() restaura ese estado de interrupción antes de hacer break, preservando la señal por si código superior o llamador necesita saber que el hilo fue interrumpido.