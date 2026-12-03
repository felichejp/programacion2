# === RETO PARA CASA — Práctica 05 (`ConfiguracionJuego` y `config.txt`) ===

Este documento señala exactamente dónde se encuentra implementado el **Reto para Casa** solicitado al final de la Práctica 05.

---

## 1. ¿Dónde están los archivos del Reto para Casa?

1. **Clase principal del reto:** [`inicio/ConfiguracionJuego.java`](file:///C:/Users/VICTUS/OneDrive/PROGRAMACION_2/practica-05/inicio/ConfiguracionJuego.java)
   - Marcada al inicio con el bloque:
     ```java
     // =================================================================================
     // === RETO PARA CASA: ConfiguracionJuego (Lectura de archivos clave=valor)      ===
     // =================================================================================
     ```
   - Implementa `ConfiguracionJuego.porDefecto()` devolviendo `(3, 3, 100)`.
   - Implementa `ConfiguracionJuego.cargar(Path archivo)` con `Files.newBufferedReader(archivo, StandardCharsets.UTF_8)` y `try-con-recursos`:
     - Si el archivo no existe (`!Files.exists(archivo)`), devuelve `porDefecto()` sin lanzar `NoSuchFileException`.
     - Ignora líneas vacías, comentarios que inician con `#` y líneas sin `=`.
     - Captura `NumberFormatException` en valores inválidos y garantiza un valor mínimo de `1` con `Math.max(1, valor)`.

2. **Archivo de configuración:** [`config.txt`](file:///C:/Users/VICTUS/OneDrive/PROGRAMACION_2/practica-05/config.txt)
   ```ini
   # Configuración inicial de Asteroids (RETO PARA CASA - Práctica 5)
   vidasIniciales=3
   asteroidesIniciales=4
   municionAmetralladora=120
   ```

3. **Integración en el juego:** [`inicio/AsteroidsGame.java`](file:///C:/Users/VICTUS/OneDrive/PROGRAMACION_2/practica-05/inicio/AsteroidsGame.java#L69-L90)
   - En el método `start()`, delimitado con comentarios `// === RETO PARA CASA: Integración de ConfiguracionJuego desde config.txt ===`, carga `config.txt` y aplica:
     - `nave.fijarVidas(config.vidasIniciales())`
     - `Asteroide.crearOleadaInicial(config.asteroidesIniciales(), spritesAsteroide)`
     - `n.equiparAmetralladora(config.municionAmetralladora())`

4. **Verificador exclusivo del Reto para Casa:** [`RETO_CASA.java`](file:///C:/Users/VICTUS/OneDrive/PROGRAMACION_2/practica-05/RETO_CASA.java)
   - Puedes compilarlo y ejecutarlo por separado para demostrar que el reto funciona al 100%:
     ```powershell
     cd C:\Users\VICTUS\OneDrive\PROGRAMACION_2\practica-05
     javac -cp "lib/gamelab-1.0.1.jar;." inicio/*.java RETO_CASA.java
     java -cp "lib/gamelab-1.0.1.jar;." RETO_CASA
     ```
