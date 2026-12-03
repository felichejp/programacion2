***1. Identidad de objetos (equals y hashCode)***

El contrato general de Object.hashCode() en Java exige que:

* Si dos objetos son iguales según equals(Object) (a.equals(b) == true), deben retornar el mismo valor int de hashCode().
* Durante la ejecución de una aplicación, invocaciones repetidas de hashCode() sobre el mismo objeto deben devolver consistentemente el mismo entero, siempre que no cambien los campos utilizados en equals (en ambas clases los campos implicados son final, lo cual favorece la inmutabilidad y consistencia).
* Que hashCode() devuelva el mismo valor para dos objetos no implica que equals() deba ser true (colisiones válidas), aunque una buena dispersión reduce colisiones y mejora el rendimiento en tablas hash.
* Piloto.java: La igualdad lógica se define únicamente por callsign (normalizado con trim().toUpperCase(Locale.ROOT) en el constructor), ignorando nombre. En concordancia, hashCode() delega en callsign.hashCode().   
* RegistroPuntuacion.java: La igualdad lógica compara puntos, asteroidesDestruidos y callsign (callsign.equals(otro.callsign)). De forma coherente, hashCode() combina exactamente esos tres componentes mediante Objects.hash(callsign, puntos, asteroidesDestruidos)

Si se sobrescribiera equals(Object) en Piloto (comparando callsign) pero no se sobrescribiera hashCode(), se heredaría Object.hashCode(), que típicamente deriva de la identidad de referencia/memoria del objeto. Al insertar y buscar elementos en un HashSet<Piloto> (respaldado internamente por un HashMap):
* Duplicados lógicos en el conjunto: Si se agregan p1 = new Piloto("viper", "Ana") y p2 = new Piloto("VIPER", "Ana M."), p1.equals(p2) es true, pero es muy probable que p1.hashCode() != p2.hashCode(). El HashSet enviará p1 y p2 a buckets distintos y no evaluará equals entre ellos, permitiendo que ambos "iguales" queden almacenados, violando la semántica de conjunto sin duplicados.
* Fallos en contains, remove y size: Al buscar un Piloto equivalente a uno ya insertado usando otra instancia, HashSet calcula primero el bucket a partir de hashCode(). Si cae en un bucket vacío o distinto al del objeto insertado, contains(...) devolverá false y remove(...) no eliminará el elemento, incluso cuando equals sí devolvería true.


***2. Orden natural vs. alternativo (Comparable y Comparator)***

**Diferencia conceptual entre Comparable<RegistroPuntuacion> y Comparator<RegistroPuntuacion>**

Comparable<T> (orden natural / intrínseco): Lo implementa la propia clase (RegistroPuntuacion implements Comparable<RegistroPuntuacion>) para definir su criterio de ordenación por defecto (compareTo). En RegistroPuntuacion, el orden natural prioriza mayor puntos (Integer.compare(otro.puntos, puntos)), luego mayor asteroidesDestruidos (Integer.compare(otro.asteroidesDestruidos, asteroidesDestruidos)) y, en caso de empate, callsign en orden ascendente (callsign.compareTo(otro.callsign)). Solo puede haber un orden natural por clase.
Comparator<T> (orden alternativo / externo / estratégico): Es un objeto comparador separado (Comparator.compare(a, b)) que define criterios de ordenación adicionales o contextuales sin modificar compareTo ni alterar la clase base. En RegistroPuntuacion, se exponen constantes public static final Comparator<RegistroPuntuacion> como POR\_CALLSIGN (alfabético por callsign y desempate por puntos descendente) y POR\_ASTEROIDES\_DESTRUIDOS (descendente por asteroidesDestruidos y desempate con Comparator.naturalOrder()), lo que encaja con un método como ordenadosPor(Comparator<RegistroPuntuacion>) en TablaRanking.


**Por qué usar Integer.compare(otro.puntos, this.puntos) en lugar de otro.puntos - this.puntos**

Prevención de integer overflow (desbordamiento aritmético): Si otro.puntos es muy positivo (cercano a Integer.MAX\_VALUE) y this.puntos es muy negativo (cercano a Integer.MIN\_VALUE), la resta otro.puntos - this.puntos puede desbordar el rango de 32 bits con signo de int y producir un resultado con el signo invertido (por ejemplo, devolver un número negativo cuando el verdadero orden requiere positivo), rompiendo la transitividad/antisimetría exigida por el contrato de compareTo. Integer.compare(a, b) realiza la comparación segura sin desbordamiento.

Claridad, legibilidad y cero riesgo de resta invertida: Integer.compare(x, y) expresa explícitamente la intención de comparar dos enteros (< 0 si x < y, 0 si x == y, > 0 si x > y), reduciendo errores al invertir el orden descendente (otro.puntos frente a this.puntos).