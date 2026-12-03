Pregunta 1 — Genéricos con cota superior

#Qué ventaja ofrece <T extends PowerUp> frente a ContenedorPowerUps<T> sin límite?

-Seguridad de tipos en tiempo de compilación:

Limita T exclusivamente a PowerUp o sus subclases (EstrellaVida, CajaAmetralladora).
Sin esa cota, alguien podría instanciar ContenedorPowerUps<String> o 
ContenedorPowerUps<Asteroide> y el compilador no lo impediría.

-Acceso directo al contrato de PowerUp sin casts ni instanceof:

Con <T> sin límite, Java solo garantiza los métodos de Object (equals, hashCode, toString),
lo que obligaría a hacer conversiones inseguras como (PowerUp) item.
Con <T extends PowerUp>, el compilador garantiza que cada T item posee todos los métodos
de PowerUp y permite el polimorfismo directo al llamar item.aplicarA(nave).

#Llamadas dentro de ContenedorPowerUps que dejarían de compilar si se quitara extends PowerUp:

1.-item.circulo() en recolectarColisiones(Nave)  

2.-item.aplicarA(nave) en recolectarColisiones(Nave)

porque Object no define esos métodos



pregunta 2 Expresiones regulares

#Qué valida ^[A-Z]{3}-\d{2}$:

^:inicio de cadena. Exige que la coincidencia empiece desde el primer carácter.

[A-Z]{3}:Exige exactamente 3 letras mayúsculas (A a Z). Rechaza minúsculas, longitudes distintas ("FO-07", "FOXX-07") o dígitos en esa parte ("A1-99").

-: Carácter guion literal entre las 3 letras y los 2 números

\d{2}:Exige exactamente 2 dígitos numéricos (0 a 9).  

$:fin de cadena. Exige que no haya ningún carácter después del segundo dígito

#por qué conviene precompilarla en una constante private static final Pattern en lugar de 
usar texto.matches(...) repetidamente.

Porque texto.matches(regex) recompila la expresión regular desde cero cada vez que se ejecuta (internamente llama a Pattern.compile(regex) y crea un autómata/Matcher nuevo en memoria en cada validación). 
Al guardarla en private static final Pattern PATRON_CALLSIGN el patron se compila una sola vez y despues solo se reutiliza
