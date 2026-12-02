# Reto para Casa — Práctica 05 (`ConfiguracionJuego` y `config.txt`)

Resumen de los componentes implementados para el **Reto para Casa** de la Práctica 05.

## Archivos involucrados

1. **Carga de configuración (`inicio/ConfiguracionJuego.java`)**
   - `ConfiguracionJuego.porDefecto()` retorna `(3, 3, 100)`.
   - `ConfiguracionJuego.cargar(Path archivo)` lee pares `clave=valor` en UTF-8 con `try`-with-resources:
     - Ante archivo nulo o inexistente devuelve `porDefecto()`.
     - Descarta líneas en blanco, comentarios iniciados con `#` y entradas sin `=`.
     - Ignora errores de formato numérico (`NumberFormatException`) y fuerza mínimo `1` en cada parámetro.

2. **Archivo de parámetros (`config.txt`)**
   ```ini
   # Parámetros de partida - Práctica 5
   vidasIniciales=3
   asteroidesIniciales=4
   municionAmetralladora=120
   ```

3. **Integración en `inicio/AsteroidsGame.java`**
   - Al iniciar en `start()`, lee `config.txt` y aplica vidas iniciales, cantidad de asteroides de la primera oleada y munición de la caja de ametralladora.

4. **Verificador independiente (`RETO_CASA.java`)**
   ```powershell
   javac -encoding UTF-8 -cp "lib/gamelab-1.0.1.jar;." inicio/*.java RETO_CASA.java
   java -cp "lib/gamelab-1.0.1.jar;." RETO_CASA
   ```
