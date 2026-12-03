

## 1. Identidad de objetos: `equals` y `hashCode`

En Java, si dos objetos son iguales según `equals`, deben producir el mismo valor de `hashCode`. El contrato no exige lo contrario: dos objetos distintos pueden tener el mismo hash. Este contrato es necesario para que las colecciones basadas en hash puedan localizar y comparar correctamente sus elementos.

Por ejemplo, dos objetos `Piloto` creados con el mismo `callsign` representan el mismo piloto aunque tengan nombres distintos. Si se sobrescribiera `equals` para reconocerlos como iguales, pero no `hashCode`, se heredaría el hash de `Object`, que no tiene por qué ser igual para ambos. Cuando los hashes difieren, un `HashSet<Piloto>` puede ubicarlos en cubetas distintas y no comparar entre sí esos objetos: podría aceptar dos pilotos que `equals` considera iguales, o no encontrar uno al usar `contains` o `remove`. La implementación actual evita ese problema porque tanto `equals` como `hashCode` usan `callsign`.

## 2. Orden natural vs. alternativo: `Comparable` y `Comparator` (10 puntos)


`Comparable<RegistroPuntuacion>` define el orden natural de la propia clase: `compareTo` ofrece una ordenación predeterminada, que en este caso prioriza la puntuación más alta y después el indicativo. En cambio, un `Comparator<RegistroPuntuacion>` define una estrategia de ordenación externa. Se pueden tener varios comparadores para ordenar los mismos objetos de maneras distintas; aquí `POR_CALLSIGN` ordena por indicativo.

Para comparar enteros es preferible `Integer.compare(otro.puntos, this.puntos)` a restar los valores. La resta puede desbordarse y devolver un resultado con signo incorrecto. Por ejemplo, `Integer.MAX_VALUE - Integer.MIN_VALUE` desborda; sin embargo, `Integer.compare(Integer.MAX_VALUE, Integer.MIN_VALUE)` conserva correctamente el orden. En ambos casos se busca ordenar los puntos de mayor a menor, sin arriesgar una comparación incorrecta.

