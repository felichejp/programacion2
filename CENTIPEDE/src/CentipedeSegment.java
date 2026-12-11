import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa un segmento del ciempiés dentro de una lista doblemente enlazada.
 * - La cabeza (isHead == true) navega la cuadrícula evaluando bordes, hongos y escapes.
 * - Los segmentos cuerpo (isHead == false) siguen el historial circular de su predecesor.
 */
public final class CentipedeSegment extends EntidadCentipede {

    // Búfer circular (ring buffer) que evita que los segmentos se separen o solapen al girar
    private static final int HISTORY_SIZE = 12;
    private final double[] histX = new double[HISTORY_SIZE];
    private final double[] histY = new double[HISTORY_SIZE];
    private final int[] histDirX = new int[HISTORY_SIZE];
    private final boolean[] histTurning = new boolean[HISTORY_SIZE];
    private int histCursor = 0;

    private boolean isHead;
    private int dirX; // 1 = derecha, -1 = izquierda
    private int dirY; // 1 = bajando, -1 = subiendo
    private double speed;
    private boolean poisonedDive;   // True cuando cae en picado tras tocar un hongo envenenado
    private boolean turning;        // True durante la transición vertical de cambio de fila
    private boolean escapingPocket; // True mientras asciende para salir de un embudo o bolsillo en U
    private double turnTargetY;

    // Enlaces de la lista doblemente enlazada
    private CentipedeSegment prev;
    private CentipedeSegment next;

    public CentipedeSegment(double x, double y, boolean isHead, int dirX, double speed) {
        super(x, y, GameConstants.CELL_SIZE, GameConstants.CELL_SIZE);
        this.isHead = isHead;
        this.dirX = (dirX >= 0) ? 1 : -1;
        this.dirY = 1;
        this.speed = speed;
        this.turnTargetY = y;
        this.animDelay = 3;
        initHistory(x, y, this.dirX);
    }

    /** Inicializa todas las ranuras del historial circular con la posición de nacimiento. */
    private void initHistory(double x, double y, int dX) {
        for (int i = 0; i < HISTORY_SIZE; i++) {
            histX[i] = x;
            histY[i] = y;
            histDirX[i] = dX;
            histTurning[i] = false;
        }
    }

    /** Construye una cadena completa de N segmentos enlazados (índice 0 = HEAD, resto = BODY). */
    public static List<CentipedeSegment> createChain(int length, double startX, double startY, int dirX, double speed) {
        List<CentipedeSegment> chain = new ArrayList<>(length);
        CentipedeSegment previous = null;
        for (int i = 0; i < length; i++) {
            double segX = startX - i * dirX * (GameConstants.CELL_SIZE * 0.75);
            CentipedeSegment seg = new CentipedeSegment(segX, startY, i == 0, dirX, speed);
            if (previous != null) {
                previous.next = seg;
                seg.prev = previous;
            }
            chain.add(seg);
            previous = seg;
        }
        return chain;
    }

    public boolean isHead() { return isHead; }
    public int dirX() { return dirX; }
    public int dirY() { return dirY; }
    public double speed() { return speed; }
    public boolean isPoisonedDive() { return poisonedDive; }
    public boolean isTurning() { return turning; }
    public CentipedeSegment prev() { return prev; }
    public CentipedeSegment next() { return next; }

    public void setPoisonedDive(boolean poisonedDive) { this.poisonedDive = poisonedDive; }
    public void setSpeed(double speed) { this.speed = speed; }

    /**
     * Promueve este segmento a cabeza independiente limpiando cualquier estado de giro
     * heredado para evitar saltos verticales anómalos al dividirse en pleno giro.
     */
    public void promoteToHead(boolean invertHorizontal) {
        this.isHead = true;
        this.prev = null;
        this.turning = false;
        this.escapingPocket = false;
        this.turnTargetY = y();
        if (invertHorizontal) {
            this.dirX = -this.dirX;
        }
        initHistory(x(), y(), dirX);
    }

    /**
     * Destruye este segmento al recibir un disparo, planta un hongo en su celda,
     * rompe los enlaces prev/next y promueve el segmento posterior a nueva cabeza.
     */
    public CentipedeSegment splitAndDestroy(PlayField field) {
        int row = PlayField.worldToRow(centerY());
        int col = PlayField.worldToCol(centerX());
        if (field != null) {
            field.spawnMushroom(row, col);
        }

        CentipedeSegment promotedHead = null;
        if (next != null) {
            promotedHead = next;
            promotedHead.promoteToHead(true);
            promotedHead.dirY = this.dirY;
            // Si la cadena estaba en caída por veneno, la nueva cabeza hereda el descenso rápido
            if (this.poisonedDive) {
                promotedHead.setPoisonedDive(true);
                promotedHead.dirY = 1;
                promotedHead.turning = true;
                promotedHead.turnTargetY = Math.min(
                    (GameConstants.ROWS - 1) * GameConstants.CELL_SIZE,
                    promotedHead.y() + GameConstants.CELL_SIZE
                );
            }
        }
        if (prev != null) {
            prev.next = null;
        }
        this.prev = null;
        this.next = null;
        destroy();
        return promotedHead;
    }

    /** Actualización polimórfica invocada en cada fotograma desde CentipedeGame.updateAll(). */
    @Override
    public void update(PlayField field) {
        if (!isAlive()) return;

        // Registra su posición actual en el historial circular para que el segmento 'next' la siga
        histX[histCursor] = x();
        histY[histCursor] = y();
        histDirX[histCursor] = dirX;
        histTurning[histCursor] = turning;
        histCursor = (histCursor + 1) % HISTORY_SIZE;

        if (isHead) {
            moveAsHead(field);
        } else {
            followPredecessor();
        }
        advanceAnimation(turning ? 6 : 8);
    }

    public void updateSegment(PlayField field) {
        update(field);
    }

    private boolean isSideBlocked(int row, int col, PlayField field) {
        if (col < 0 || col >= GameConstants.COLS) return true;
        return field != null && field.isCellBlocked(row, col);
    }

    /** Lógica de navegación autónoma de la cabeza en la cuadrícula. */
    private void moveAsHead(PlayField field) {
        int currentRow = PlayField.worldToRow(centerY());
        int currentCol = PlayField.worldToCol(centerX());

        if (poisonedDive) {
            dirY = 1;
            escapingPocket = false;
        } else if (!escapingPocket && currentRow < GameConstants.PLAYER_ZONE_START_ROW && dirY < 0) {
            // Fuera de la zona del jugador siempre tiende a descender salvo en escape de chimenea
            dirY = 1;
        }

        // 1. Fase de giro vertical entre filas
        if (turning) {
            double stepY = dirY * speed;
            int nextRow = PlayField.worldToRow(centerY() + stepY);

            // Detecta si la celda destino vertical está bloqueada por un hongo
            if (!poisonedDive && field != null && nextRow != currentRow && field.isCellBlocked(nextRow, currentCol)) {
                if (dirY > 0 && field.isCellPoisoned(nextRow, currentCol)) {
                    poisonedDive = true;
                    dirY = 1;
                } else if (dirY > 0 && isSideBlocked(currentRow, currentCol - dirX, field)
                        && currentRow > GameConstants.HUD_ROWS
                        && !field.isCellBlocked(currentRow - 1, currentCol)) {
                    // Bolsillo o embudo en U: asciende fila por fila hasta hallar una salida lateral libre
                    setPosition(currentCol * GameConstants.CELL_SIZE, currentRow * GameConstants.CELL_SIZE);
                    escapingPocket = true;
                    dirY = -1;
                    turnTargetY = Math.max(
                        GameConstants.HUD_ROWS * GameConstants.CELL_SIZE,
                        (currentRow - 1) * GameConstants.CELL_SIZE
                    );
                    return;
                } else if (dirY < 0 && !escapingPocket
                        && isSideBlocked(currentRow, currentCol - dirX, field)
                        && currentRow < GameConstants.ROWS - 1
                        && !field.isCellBlocked(currentRow + 1, currentCol)) {
                    // Bolsillo en U invertida en el borde inferior: desciende 1 fila para salir
                    setPosition(currentCol * GameConstants.CELL_SIZE, currentRow * GameConstants.CELL_SIZE);
                    escapingPocket = true;
                    dirY = 1;
                    turnTargetY = Math.min(
                        (GameConstants.ROWS - 1) * GameConstants.CELL_SIZE,
                        (currentRow + 1) * GameConstants.CELL_SIZE
                    );
                    return;
                } else {
                    // Tope vertical bloqueado: cancela giro e invierte sentido lateral
                    setPosition(currentCol * GameConstants.CELL_SIZE, currentRow * GameConstants.CELL_SIZE);
                    turning = false;
                    dirX = -dirX;
                    if (escapingPocket) {
                        boolean salidaLibre = !isSideBlocked(currentRow, currentCol + dirX, field);
                        if (salidaLibre) {
                            escapingPocket = false;
                            dirY = 1;
                        } else {
                            int prevEscapeDir = dirY;
                            escapingPocket = false;
                            dirY = (prevEscapeDir < 0) ? 1 : -1;
                        }
                    } else if (PlayField.worldToRow(centerY()) >= GameConstants.ROWS - 1) {
                        poisonedDive = false;
                        dirY = -1;
                    }
                    return;
                }
            }

            moveBy(0, stepY);
            if ((dirY > 0 && y() >= turnTargetY) || (dirY < 0 && y() <= turnTargetY)) {
                setPosition(x(), turnTargetY);
                turning = false;
                dirX = -dirX;

                int landedRow = PlayField.worldToRow(centerY());
                if (escapingPocket) {
                    // Solo concluye el escape cuando el costado hacia donde giró está despejado
                    boolean salidaLibre = !isSideBlocked(landedRow, currentCol + dirX, field);
                    if (salidaLibre || landedRow <= GameConstants.HUD_ROWS) {
                        escapingPocket = false;
                        dirY = 1;
                    }
                } else if (landedRow >= GameConstants.ROWS - 1) {
                    // Al tocar el fondo del tablero desactiva veneno y rebota hacia arriba
                    poisonedDive = false;
                    dirY = -1;
                }
            }
            return;
        }

        // 2. Fase de avance horizontal
        double nextX = x() + dirX * speed;
        int aheadCol = PlayField.worldToCol(dirX > 0 ? nextX + width() - 2 : nextX + 2);

        boolean hitWall = (nextX < 0) || (nextX + width() > GameConstants.SCREEN_WIDTH);
        boolean hitMushroom = (field != null && !hitWall && aheadCol != currentCol
                && field.isCellBlocked(currentRow, aheadCol));

        if (hitMushroom && field.isCellPoisoned(currentRow, aheadCol)) {
            poisonedDive = true;
            dirY = 1;
            escapingPocket = false;
        }

        if (hitWall || hitMushroom || poisonedDive) {
            if (nextX < 0) {
                setPosition(0, y());
            } else if (nextX + width() > GameConstants.SCREEN_WIDTH) {
                setPosition(GameConstants.SCREEN_WIDTH - width(), y());
            } else if (hitMushroom) {
                setPosition(currentCol * GameConstants.CELL_SIZE, y());
            }

            if (poisonedDive) {
                dirY = 1;
            } else if (currentRow >= GameConstants.ROWS - 1) {
                dirY = -1;
            } else if (dirY < 0 && !escapingPocket && currentRow <= GameConstants.PLAYER_ZONE_START_ROW) {
                dirY = 1;
            }

            turning = true;
            turnTargetY = Math.max(
                GameConstants.HUD_ROWS * GameConstants.CELL_SIZE,
                Math.min((GameConstants.ROWS - 1) * GameConstants.CELL_SIZE,
                         y() + dirY * GameConstants.CELL_SIZE)
            );
        } else {
            setPosition(nextX, y());
        }
    }

    /** Copia la posición histórica del segmento predecesor con un desfase proporcional a la velocidad. */
    private void followPredecessor() {
        if (prev == null) {
            promoteToHead(false);
            return;
        }
        int delaySteps = Math.max(1, Math.min(HISTORY_SIZE - 1,
                (int) Math.round((GameConstants.CELL_SIZE * 0.75) / Math.max(1.0, speed))));
        int readIdx = (prev.histCursor - delaySteps + HISTORY_SIZE) % HISTORY_SIZE;
        setPosition(prev.histX[readIdx], prev.histY[readIdx]);
        this.dirX = prev.histDirX[readIdx];
        this.turning = prev.histTurning[readIdx];
    }

    @Override
    public void update() {
        update((PlayField) null);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.centipedeHeadRight[0] == null) return;
        GameImage sprite;
        if (turning) {
            int idx = animFrame % 6;
            sprite = isHead ? Assets.centipedeHeadTurn[idx] : Assets.centipedeBodyTurn[idx];
        } else {
            int idx = animFrame % 8;
            if (isHead) {
                sprite = (dirX >= 0) ? Assets.centipedeHeadRight[idx] : Assets.centipedeHeadLeft[idx];
            } else {
                sprite = (dirX >= 0) ? Assets.centipedeBodyRight[idx] : Assets.centipedeBodyLeft[idx];
            }
        }
        canvas.drawImage(sprite, x() - width() * 0.35, y(), width() * 1.7, height());
    }
}