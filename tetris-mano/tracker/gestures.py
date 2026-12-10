"""Logica pura del rastreador (sin camara ni MediaPipe), para poder probarla.

Cada punto es cualquier objeto con atributos ``x`` e ``y`` normalizados (0..1),
como los landmarks de MediaPipe. Indices de la mano (MediaPipe Hands):
0 muneca, 4 punta del pulgar, 8 punta del indice, 9 nudillo medio, 12/16/20 puntas.
"""
import math

NONE, PINCH, FIST = 0, 1, 2
FINGER_TIPS = (8, 12, 16, 20)
PINCH_RATIO = 0.30      # distancia pulgar-indice / tamano de la mano
CURL_MARGIN = 1.1       # tolerancia para considerar un dedo doblado


def dist(a, b):
    """Distancia euclidea 2D entre dos puntos."""
    return math.hypot(a.x - b.x, a.y - b.y)


def curled_fingers(p):
    """Cuantos dedos (sin contar el pulgar) estan doblados.

    Un dedo esta doblado si su punta queda mas cerca de la muneca que su nudillo (MCP).
    """
    return sum(dist(p[tip], p[0]) < dist(p[tip - 3], p[0]) * CURL_MARGIN for tip in FINGER_TIPS)


def gesture_of(p):
    """Gesto de la mano, independiente de su orientacion (sirve con izquierda o derecha)."""
    size = dist(p[0], p[9]) or 1e-6          # muneca -> nudillo medio = escala de la mano
    curled = curled_fingers(p)
    if curled >= 4:
        return FIST
    if dist(p[4], p[8]) < PINCH_RATIO * size and curled <= 2:
        return PINCH
    return NONE


def side_code(category_name):
    """Lado real de la mano del jugador a partir de la etiqueta de MediaPipe.

    MediaPipe decide la lateralidad suponiendo que la imagen NO esta espejada. Como
    hand_tracker.py voltea el fotograma (modo espejo), sus etiquetas salen al reves:
    'Left' es la mano derecha del jugador y 'Right' la izquierda.
    """
    return "R" if category_name == "Left" else "L"


def encode_hand(side, gesture, points):
    """Bloque de texto de una mano: 'L g x0 y0 ... x20 y20' con 3 decimales."""
    pts = " ".join(f"{lm.x:.3f} {lm.y:.3f}" for lm in points)
    return f"{side} {gesture} {pts}"


def encode_packet(blocks):
    """Une los bloques de cada mano con ';' (cadena vacia = ninguna mano)."""
    return ";".join(blocks)


def decode_packet(text):
    """Inversa de encode_packet (util para pruebas y depuracion).

    Devuelve una lista de tuplas (lado, gesto, [(x, y), ...]).
    """
    out = []
    for block in filter(None, (b.strip() for b in text.split(";"))):
        f = block.split()
        nums = list(map(float, f[2:]))
        out.append((f[0], int(f[1]), list(zip(nums[0::2], nums[1::2]))))
    return out
