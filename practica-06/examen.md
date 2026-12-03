1.-Colecciones e iteradores ( Iterator.remove() ): Revisa AsteroidsGame.java (actualización de disparos y
colisiones disparo-asteroide) y ContenedorPowerUps.java . Explica por qué el proyecto utiliza Iterator con
it.remove() al eliminar elementos durante el recorrido en lugar de usar list.remove(elemento) dentro de un bucle
for-each . ¿Qué excepción exacta lanzaría Java si se hiciera en un for-each ?  
si se haria con un foreach al momento de eliminar causaria problemas pues el foreach espera tal cual la lista como se la entregas en un principio  y al eliminar elementos detectara cambios y se detendra por seguridad ConcurrentModificationException

2.-Internacionalización ( Locale ): Revisa FormateadorMarcador.java . Explica por qué formatearResumen(...)
recibe un Locale explícito en lugar de llamar a String.format(...) sin Locale , y da un ejemplo concreto de cómo
cambia la salida para puntos = 12500 y precision = 87.5 entre Locale.US y Locale.GERMANY .
es para regionalizar la manera en que se muestra pues difiere segun el pais por ejemplo en US se mostraria para puntos 12,500 y en GERMANY 12.500, y en presicion en US seria 87.5 y n GERMANY 87,5