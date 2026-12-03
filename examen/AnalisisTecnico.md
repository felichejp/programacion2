# Luis Fernando Rosas Garcia - 2217921e

# parte 1 examen

1. Genéricos con cota superior (`<T extends PowerUp>`)

Ventajas frente a declarar `ContenedorPowerUps<T>` sin límite

En [ContenedorPowerUps.java](../inicio/ContenedorPowerUps.java), la clase se declara como:

```java
public final class ContenedorPowerUps<T extends PowerUp>
```

Declarar una "cota superior" (`extends PowerUp`) ofrece dos ventajas fundamentales frente a un parametro de tipo sin limite (`ContenedorPowerUps<T>`):

1. Acceso directo a la API de `PowerUp` sin castings ni `instanceof`:
   En Java, un generico sin límite `<T>` equivale a `<T extends Object>`. Por ello, dentro de la clase el compilador solo permitiria invocar metodos de `Object` (`equals`, `hashCode`, `toString`, etc.). Al acotar con `extends PowerUp`, el compilador garantiza que cualquier elemento de tipo `T` es un `PowerUp` (y, por herencia, una `EntidadMovil` y un `GameObject`), habilitando llamadas polimórficas directas y seguras manteniendo además el tipo específico `T` en los retornos (`List<T> activos()` y `List<T> recolectarColisiones(Nave)`).

2. Seguridad de tipos en tiempo de compilacion ('Type Safety'):
   Restringe los tipos aceptados al dominio de los power-ups (`PowerUp`, `EstrellaVida`, `CajaAmetralladora`). Si alguien intentara declarar `ContenedorPowerUps<String>` o `ContenedorPowerUps<Asteroide>`, el codigo ni siquiera compilaria.

# Llamadas en `ContenedorPowerUps` que dejarían de compilar sin `extends PowerUp`

Si se quitara `extends PowerUp` (dejando `public final class ContenedorPowerUps<T>`), `item` pasaría a tratarse como `Object` y dejarían de compilar las siguientes llamadas:

* `item.update()` (en `updateAll()`): `Object` no posee el método `update()` heredado de `GameObject`/`PowerUp`.
* `item.expirado()` (en `updateAll()`): Método propio de `PowerUp` para saber si agotó su tiempo en pantalla.
* `item.draw(canvas)` (en `drawAll(GameCanvas canvas)`): Método de `GameObject`/`PowerUp` para dibujarse en el lienzo.
* `item.circulo()` (en `recolectarColisiones(Nave nave)`): Método de `PowerUp` que devuelve el `Circle` de colisión.
* `item.aplicarA(nave)` (en `recolectarColisiones(Nave nave)`): Método abstracto de `PowerUp` que aplica polimórficamente el efecto sobre la `Nave`.



# 2. Expresiones regulares (`Pattern` y `Matcher`)

# Analisis pieza por pieza de `^[A-Z]{3}-\d{2}$`

En [`ValidadorPiloto.java`](../inicio/ValidadorPiloto.java), la constante se define como:

```java
private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
```


Cada componente valida lo siguiente:

* `^`: Ancla de inicio de cadena. Exige que la coincidencia comience desde el primer caracter, evitando que haya texto inválido antes del indicativo.

* `[A-Z]{3}`: Clase de caracteres `[A-Z]` (letras mayúsculas ASCII de la `A` a la `Z`) seguida del cuantificador exacto `{3}`. Exige exactamente 3 letras mayúsculas consecutivas (rechaza minusculas como `fox` o longitudes distintas como `FO` o `FOXX`).

* `-`: Caracter literal guion medio. Exige exactamente ese separador entre las letras y los digitos.

* `\d{2}`: `\d` representa cualquier digito numérico (`[0-9]`) y `{2}` exige exactamente 2 digitos consecutivos (rechaza formatos con 1 o más de 2 digitos como `7` o `123`).

* `$`: Ancla de fin de cadena. Exige que la cadena termine inmediatamente despues del segundo digito, impidiendo caracteres extra o inyecciones al final (por ejemplo, `"FOX-07;DROP"`).

En conjunto, la expresion acepta unicamente indicativos con formato exacto de 3 letras mayusculas, guion y 2 digitos (por ejemplo, `"FOX-07"` o `"ACE-99"`).

# ¿Por que conviene `private static final Pattern` en lugar de usar repetidamente `Pattern.compile(...)` o `String.matches(...)`?

1. Rendimiento (compilación única):
   Compilar una expresion regular implica analizar la sintaxis del patron y construir la maquina de estados interna. Metodos como `texto.matches(regex)` o llamar a `Pattern.compile(regex)` dentro de `esCallsignValido(...)` recompilan la expresion en cada invocacion. Con `private static final Pattern`, el patron se precompila una sola vez cuando la clase `ValidadorPiloto` se carga en memoria.

2. Menor uso de memoria y presion en el Garbage Collector:
   Evita instanciar objetos `Pattern` temporales en cada validacion; en cada llamada solo se crea un `Matcher` ligero (`PATRON_CALLSIGN.matcher(texto)`).

3. Inmutabilidad y seguridad en concurrencia (Thread-Safety):
   Las instancias de `Pattern` son inmutables y seguras para ser compartidas entre múltiples hilos concurrentes sin sincronizacion adicional.

4. Encapsulamiento (`private static final`):
   `private` oculta el patrón como detalle interno de la clase, `static` comparte una única instancia para todas las llamadas y `final` impide que la referencia sea reasignada.