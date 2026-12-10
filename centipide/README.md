# Centipide

Juego de vista superior implementado en Java con GameLab 1.0.1. El código conserva el acomodo de las prácticas: fuentes en `inicio/` y recursos en `resources/sprites/`.

## Ejecutar

Desde esta carpeta, con JDK 21 y Maven instalados:

- `mvn compile exec:java`
- `mvn package`
- `mvn -Dexec.mainClass=inicio.InitTestCentipide exec:java` para ejecutar las pruebas INIT.

Controles: flechas para moverse, espacio para disparar hacia arriba y Escape para salir.

GameLab se referencia desde `../librerias/gamelab-1.0.1/gamelab-1.0.1.jar`. Los PNG de `resources/sprites/` son conversiones de las ilustraciones de `../imagenes/`, ya que el cargador de imágenes de GameLab solo admite recursos PNG.
