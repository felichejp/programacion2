# Soul Knight Dungeon (`gamelab-1.0.1.jar`)

Videojuego 2D estilo *roguelite dungeon crawler* inspirado en **Soul Knight**, desarrollado para **Programación de Computadoras II** utilizando exclusivamente la librería gráfica académica `gamelab-1.0.1.jar` (`960 × 640` px a 60 FPS) bajo el paquete aislado `soulknight`.

---

## Cumplimiento de los 4 Requisitos del Proyecto

1. **Motor `gamelab-1.0.1.jar` completo (dibujos vectoriales + sprites + teclado):**
   - Renderizado híbrido mediante `GameCanvas` (`clear`, `fillRectangle`, `drawRectangle`, `fillCircle`, `drawCircle`, `drawLine`, `drawText`, `Color`) y **15 sprites pixel-art PNG RGBA** cargados con `Images.load` / `GameImage` (`drawImage` y `drawImageRotated`), con respaldo geométrico automático para ejecución *headless* en pruebas.
   - Detección de colisiones con `Collision`, `Circle` y `Rectangle`.
   - Control **100 % por teclado** a través de `Input` y `Key` (`isKeyDown` e `isKeyPressed`), sin uso de ratón ni dependencias directas de `java.awt` o `javax.swing` en las clases del juego.

2. **Movimiento constante de fondos y objetos:**
   - **Fondo dinámico continuo (`FondoMazmorra` y `ParticulaAmbiente`):** Corrientes subterráneas animadas de energía rúnica (pisos `1-1` y `1-2`) y magma carmesí (piso de jefe `1-3`), **30 partículas flotantes** permanentes con ascenso constante y oscilación sinusoidal que se reciclan al cruzar el borde superior, y **4 antorchas murales** con halos cálidos pulsantes.
   - **Objetos y entidades en movimiento continuo (`SalaMazmorra`):** Sierras mecánicas dentadas (`SierraMovil`) patrullando rieles de forma ininterrumpida (incluso en salas ya despejadas), enemigos con IA activa y jefe *bullet-hell* (`Enemigo`), ráfagas de proyectiles (`Proyectil`) y orbes de botín con flotación e imán de cercanía (`OrbeBotin`).

3. **Menú de pausa y persistencia completa en disco (UTF-8):**
   - Pulsar `P` o `ESCAPE` congela de inmediato toda la simulación (fondo, enemigos, proyectiles, sierras y temporizadores) y ejecuta **auto-guardado automático** en `partida_guardada.txt` (`SOULKNIGHT_SAVE_V1`).
   - `GestorPersistencia` escribe en `StandardCharsets.UTF_8` con `Locale.ROOT` y reemplazo atómico (`.tmp` → `Files.move`), preservando estadísticas del Caballero, armas, piso, semilla, grafo de salas conectadas (`visitada`, `limpia`, `cofreAbierto`, puertas) y entidades vivas de la sala actual.
   - Permite guardar manualmente (`G`), recargar desde disco (`C`), iniciar nueva partida (`N`), reanudar (`P`) o continuar la partida guardada al volver a abrir la aplicación.

4. **Batería verificable de 42 pruebas automatizadas (> 30 requeridas):**
   - `soulknight.TestSoulKnight` ejecuta **42 pruebas reales** de dominio, colisiones, combate, *auto-aim*, conectividad BFS de salas, movimiento constante de fondo/objetos, serialización UTF-8 y flujo integral de pausa/carga/victoria:
     - `PruebasNucleo` (`#01–#06`): 6 pruebas de constantes, direcciones, armas, enemigos y carga de los 15 sprites PNG.
     - `PruebasCombate` (`#07–#20`): 14 pruebas de movimiento normalizado, muros, escudo regenerativo, energía, *Doble Arma*, *Auto-Aim*, armas, proyectiles, sierras, jefe radial, imán de botín y cofres.
     - `PruebasMazmorra` (`#21–#29`): 9 pruebas de animación continua del fondo/partículas, grafo conexo BFS, simetría de puertas N/S/E/O, bloqueo/desbloqueo en combate, transición segura sin *bounce-back* y portal.
     - `PruebasPersistencia` (`#30–#35`): 6 pruebas de guardado/carga UTF-8 atómico, ranura secundaria nula (`NINGUNA`), restauración íntegra del mapa/entidades y manejo de archivos inexistentes o corruptos (`PersistenciaPartidaException`).
     - `TestSoulKnight` (`#36–#42`): 7 pruebas integrales del ciclo de juego, pausa con auto-guardado, congelamiento efectivo en pausa, *anti-flicker* de tecla `P`, recarga con `C`, continuación desde `MENU_INICIO` y transición a `VICTORIA` / `GAME_OVER`.

---

## Controles por Teclado

### Durante la Partida (`JUGANDO`)

| Acción | Teclas | Descripción |
|---|---|---|
| Mover al Caballero | `W A S D` o Flechas (`↑ ↓ ← →`) | Movimiento en 8 direcciones con diagonal normalizada y deslizamiento contra muros. |
| Disparar (*Auto-Aim*) | `SPACE` | Apunta automáticamente al enemigo vivo más cercano con línea de visión (o en la última dirección de avance si la sala está despejada). |
| Habilidad *Doble Arma* | `E` o `SHIFT` | Duplica la ráfaga del arma equipada durante 4 s (`240` frames) sin costo extra del segundo disparo; enfriamiento de 8 s (`480` frames). |
| Cambiar de arma | `Q` | Alterna entre la ranura primaria y la ranura secundaria. |
| Interactuar | `F` o `ENTER` | Abre un cofre cercano o activa el portal rúnico al siguiente piso cuando la sala está limpia (las puertas abiertas se cruzan caminando hacia ellas). |
| Pausar y auto-guardar | `P` o `ESCAPE` | Congela la partida, guarda automáticamente en `partida_guardada.txt` y abre el menú de pausa. |

### En Menú Inicial, Pausa, Victoria o Game Over

| Acción | Teclas | Contexto |
|---|---|---|
| Continuar / Iniciar | `ENTER` | En `MENU_INICIO` continúa la partida guardada si existe en disco (o inicia una nueva). |
| Reanudar partida | `P` o `ESCAPE` | Regresa de `PAUSADO` a `JUGANDO`. |
| Guardar manualmente | `G` | Guarda el estado completo actual en `partida_guardada.txt` (UTF-8) desde `PAUSADO`. |
| Cargar partida | `C` | Restaura desde disco la última partida guardada en `partida_guardada.txt`. |
| Nueva partida | `N` | Inicia una campaña nueva desde el piso `1-1` (disponible en menú inicial, pausa, victoria y derrota). |
| Salir del juego | `X` | Cierra limpiamente la ventana desde menú o pausa. |

---

## Arsenal, Exploración y Progresión

- **Caballero:** `6` HP máximos, `5` puntos de escudo que absorben daño antes que la vida y se regeneran automáticamente tras 3 s sin recibir impacto, y `180` puntos de energía.
- **4 Armas:**
  - *Pistola Guardia* (`0` energía, daño `2`, cadencia equilibrada).
  - *Rifle Asalto* (`1` energía, daño `2`, ráfaga veloz).
  - *Escopeta Rúnica* (`3` energía, abanico de `5` proyectiles de daño `2`).
  - *Bastón Arcano* (`4` energía, orbe pesado de daño `5`).
- **3 Pisos Conectados (`1-1`, `1-2`, `1-3`) + Minimapa:** Cada piso genera una red conexa de 5 salas (`INICIO`, 2 salas `COMBATE`, bifurcación de `COFRE`, y `PORTAL` en `1-1`/`1-2` o sala `JEFE` custodiada por el **Guardián Rúnico** en `1-3`), mostradas en tiempo real en el minimapa superior derecho.

---

## Estructura del Proyecto

```text
proyecto-soul-knight/
├── lib/
│   └── gamelab-1.0.1.jar          # Motor gráfico académico 2D
├── resources/
│   └── sprites/                   # 15 sprites PNG RGBA pixel-art
│       ├── caballero.png          # 32x32 Caballero con capa carmesí
│       ├── duende.png             # 28x28 Duende lanzador
│       ├── esqueleto.png          # 30x30 Esqueleto escudero
│       ├── mago.png               # 30x30 Mago rúnico
│       ├── jefe.png               # 56x56 Jefe Guardián Rúnico
│       ├── pistola.png            # 24x12 Pistola Guardia
│       ├── rifle.png              # 28x12 Rifle Asalto
│       ├── escopeta.png           # 28x12 Escopeta Rúnica
│       ├── baston.png             # 28x12 Bastón Arcano
│       ├── bala-jugador.png       # 12x12 Proyectil del jugador
│       ├── bala-enemiga.png       # 12x12 Proyectil enemigo
│       ├── sierra.png             # 32x32 Sierra mecánica móvil
│       ├── cofre.png              # 32x28 Cofre de mazmorra
│       ├── portal.png             # 48x48 Portal rúnico
│       └── orbe.png               # 16x16 Cristal de botín/energía
├── soulknight/                    # Código fuente Java (package soulknight;) y suites de prueba
└── README.md
```

---

## Compilación y Ejecución (Windows PowerShell 5.1)

Ejecutar desde una terminal **PowerShell** (usando `;` como separador de sentencias en PowerShell 5.1):

### 1. Ubicarse en la carpeta del proyecto y compilar con verificación estricta (`UTF-8` + `-Xlint:all`)

```powershell
Set-Location "C:\Users\VICTUS\OneDrive\PROGRAMACION_2\proyecto-soul-knight"
New-Item -ItemType Directory -Force -Path "build" | Out-Null
javac -encoding UTF-8 -Xlint:all -cp "lib/gamelab-1.0.1.jar" -d build soulknight\*.java
```

*(Alternativa compilando en el directorio raíz sin subcarpeta `build`:)*

```powershell
Set-Location "C:\Users\VICTUS\OneDrive\PROGRAMACION_2\proyecto-soul-knight"
javac -encoding UTF-8 -Xlint:all -cp "lib/gamelab-1.0.1.jar;." soulknight\*.java
```

### 2. Ejecutar la suite completa de 42 pruebas automatizadas (`TestSoulKnight`)

```powershell
java -cp "lib/gamelab-1.0.1.jar;build;resources" soulknight.TestSoulKnight
```

*(O si se compiló sin `-d build`: `java -cp "lib/gamelab-1.0.1.jar;.;resources" soulknight.TestSoulKnight`)*

Salida final esperada: `Resumen: 42/42 pruebas en VERDE.` con código de salida `0`.

### 3. Iniciar el juego (`SoulKnightGame`)

```powershell
java -cp "lib/gamelab-1.0.1.jar;build;resources" soulknight.SoulKnightGame
```

*(O si se compiló sin `-d build`: `java -cp "lib/gamelab-1.0.1.jar;.;resources" soulknight.SoulKnightGame`)*
