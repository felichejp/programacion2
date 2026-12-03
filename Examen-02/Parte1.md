# Evaluación Final — Parte 1: Análisis técnico

Respuestas basadas en el código de tu proyecto (`ContenedorPowerUps.java`, `PowerUp.java`, `EstrellaVida.java`, `CajaAmetralladora.java`, `BuzonEspacial.java`).

---

## Pregunta 1 — Polimorfismo (`PowerUp` y `ContenedorPowerUps`)

### Cómo se aplican efectos distintos sin `instanceof` ni `if/else`

**1. `PowerUp` declara el contrato.** Es una clase abstracta con un método abstracto:

```java
public abstract class PowerUp extends EntidadMovil {
    public abstract void aplicarA(Nave nave);
}
```

Todo `PowerUp` sabe aplicarse a una nave, pero cada subclase decide **cómo**.

**2. Cada subclase sobrescribe `aplicarA` con su propio efecto.**

```java
// EstrellaVida.java
@Override
public void aplicarA(Nave nave) { nave.ganarVida(); }

// CajaAmetralladora.java
@Override
public void aplicarA(Nave nave) { nave.equiparAmetralladora(nave.municionPorCaja()); }
```

**3. `ContenedorPowerUps<T extends PowerUp>` solo conoce el tipo base.** Dentro de `recolectarColisiones(Nave)`:

```java
T item = it.next();
if (Collision.overlaps(nave.circulo(), item.circulo())) {
    item.aplicarA(nave);     // <-- una sola llamada, sin preguntar el tipo
    recogidos.add(item);
    it.remove();
}
```

**4. El enlace dinámico (*dynamic dispatch / late binding*) decide en ejecución.** El tipo declarado de `item` es `T` (cuya cota es `PowerUp`), pero el tipo **real** del objeto es `EstrellaVida` o `CajaAmetralladora`. La JVM invoca el `aplicarA` de la clase real del objeto, no el de la variable. Por eso la misma línea produce efectos distintos.

**5. La cota `T extends PowerUp` hace posible el código.** Garantiza en compilación que `T` tiene `circulo()`, `update()`, `expirado()`, `draw()` y `aplicarA()`, así que no hacen falta *casts*.

### ¿Qué cambiaría en `ContenedorPowerUps` si se agrega un tercer tipo?

**Nada.** Solo hay que:

1. Crear la nueva clase (`class NuevoPowerUp extends PowerUp`).
2. Sobrescribir `aplicarA(Nave nave)`.
3. Crearla y agregarla donde se generan los ítems.

Esto es el **principio abierto/cerrado**: el contenedor está *cerrado a modificación* y el sistema está *abierto a extensión*. Si el contenedor usara `instanceof` con una cadena de `if/else`, habría que editarlo (y recompilarlo) cada vez que aparezca un tipo nuevo, y olvidar un caso sería un error silencioso.


## Pregunta 2 — Concurrencia y monitor (`BuzonEspacial`)
### Observación adicional (por si el docente pregunta)

`CajaAmetralladora.actualizarReaparicion(...)` **sí** usa `instanceof` (`p instanceof CajaAmetralladora`) para saber si ya hay una caja en pantalla. Eso está en `CajaAmetralladora`, no en `ContenedorPowerUps`, así que no contradice la explicación: el contenedor sigue sin conocer los tipos concretos.

---
Contexto: hay dos hilos.

- **Productor:** `GeneradorPowerUps` (hilo `generador-powerups`) llama a `depositar(...)`.
- **Consumidor:** el hilo principal de gamelab llama a `extraerPendientes()` en cada `update()`.

### a) ¿Por qué `extraerPendientes()` crea una copia antes de `clear()`?

```java
List<PowerUp> copia = new ArrayList<>(pendientes);
pendientes.clear();
return copia;
```

**1. `clear()` vacía el mismo objeto.** Si se devolviera la propia lista `pendientes` y luego se llamara a `clear()`, el que recibe la referencia obtendría una lista **vacía**: el contenido se perdería. La copia es una lista **distinta**, que conserva los elementos aunque la original se vacíe.

**2. Es una copia defensiva.** Se devuelve una lista que ya no comparte estado con el monitor. El hilo del juego puede recorrerla tranquilamente mientras el productor sigue depositando en `pendientes`. Si ambos compartieran la misma lista, el hilo del juego recorriéndola mientras el productor agrega provocaría `ConcurrentModificationException` o lecturas inconsistentes.

**3. Asegura la semántica "extraer = tomar y dejar vacío".** Cada ítem se entrega **una sola vez**: ni se pierde ni se duplica.

### b) ¿Qué pasaría si quitamos `synchronized` de `depositar` y `extraerPendientes`?

Se produciría una **condición de carrera** (*race condition*): el resultado dependería de cómo se intercalen los hilos. Problemas concretos:

| Problema | Qué ocurre |
|---|---|
| **Pérdida de ítems al depositar** | `ArrayList` no es *thread-safe*. Dos hilos haciendo `add` a la vez pueden pisarse el índice de escritura: un elemento sobrescribe a otro, o se producen errores internos como `ArrayIndexOutOfBoundsException`. |
| **Contador incorrecto** | `totalDepositados++` no es atómico: son tres pasos (leer, sumar, escribir). Dos hilos pueden leer el mismo valor y escribir el mismo resultado, perdiendo un incremento. Por eso el Paso 4 del test (4 hilos × 250 = 1000) fallaría con valores como 987. |
| **Pérdida entre copiar y vaciar** | En `extraerPendientes`, si el productor deposita **después** de `new ArrayList<>(pendientes)` pero **antes** de `clear()`, ese ítem **no entra en la copia** y luego `clear()` lo borra: el power-up desaparece sin que nadie lo reciba. |
| **Excepción al copiar** | Copiar `pendientes` mientras otro hilo la modifica puede dar resultados inconsistentes o `ConcurrentModificationException`. |
| **Visibilidad de memoria** | Sin `synchronized` no hay relación *happens-before*: el hilo consumidor podría no ver los cambios que hizo el productor. |

### Qué soluciona `synchronized`

Al ser métodos de instancia `synchronized`, el **monitor** es el propio objeto `BuzonEspacial`:

1. **Exclusión mutua:** solo un hilo a la vez ejecuta `depositar`, `extraerPendientes` o `totalDepositados`.
2. **Atomicidad:** "copiar + vaciar" se ejecuta como una unidad indivisible; ningún depósito puede colarse en medio.
3. **Visibilidad:** al liberar el monitor, los cambios quedan visibles para el siguiente hilo que lo adquiera.

### Por qué existe el buzón

`ContenedorPowerUps` **no es thread-safe**, y solo debe tocarlo el hilo del juego. El productor no puede llamar a `powerUps.agregar(...)` directamente. Por eso deposita en el buzón (que sí es seguro) y el hilo del juego lo vacía en `update()` y agrega los ítems al contenedor. Patrón **productor–consumidor**.

---

## Resumen para la hoja de respuestas

**P1:** El polimorfismo funciona porque `PowerUp` declara `aplicarA` abstracto, cada subclase lo sobrescribe, y `recolectarColisiones` solo llama `item.aplicarA(nave)`; la JVM elige la versión según el tipo real del objeto (enlace dinámico). Con un tercer tipo no se cambia nada en `ContenedorPowerUps`: se crea la subclase con su `aplicarA` (principio abierto/cerrado).

**P2:** La copia evita que `clear()` vacíe la lista que se devuelve y aísla al consumidor del productor. Sin `synchronized` habría condiciones de carrera: pérdida de ítems por `add` concurrente en un `ArrayList`, contador `totalDepositados` incorrecto por `++` no atómico, ítems depositados entre la copia y el `clear()` que se perderían, y posibles excepciones por modificación concurrente.