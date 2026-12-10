"""Rastreo de manos con MediaPipe (API Tasks) para TetrisMano.

Detecta hasta 2 manos y envia por UDP a Java, en cada fotograma, un paquete de texto:
    "L g x0 y0 x1 y1 ... x20 y20;R g x0 y0 ..."     (un bloque por mano visible)
    ""                                              (ninguna mano)
  L/R = mano izquierda/derecha (imagen espejada, como un espejo)
  g   = gesto: 0 nada | 1 pinza (pulgar+indice) | 2 puno
  xi yi = los 21 puntos de la mano normalizados 0..1

Uso: python tracker/hand_tracker.py [puerto=5005] [camara=0] [--preview]
  --preview abre una ventana con la imagen de la camara (ESC para cerrarla).
"""
import os
import socket
import sys
import time
import urllib.request

import cv2
import mediapipe as mp
from mediapipe.tasks import python as mp_python
from mediapipe.tasks.python import vision

from gestures import encode_hand, encode_packet, gesture_of, side_code

HERE = os.path.dirname(os.path.abspath(__file__))
MODEL = os.path.join(HERE, "hand_landmarker.task")
URL = ("https://storage.googleapis.com/mediapipe-models/hand_landmarker/"
       "hand_landmarker/float16/1/hand_landmarker.task")
CONNECTIONS = [(0, 1), (1, 2), (2, 3), (3, 4), (0, 5), (5, 6), (6, 7), (7, 8), (5, 9), (9, 10),
               (10, 11), (11, 12), (9, 13), (13, 14), (14, 15), (15, 16), (13, 17), (17, 18),
               (18, 19), (19, 20), (0, 17)]


def parse_args(argv):
    args = [a for a in argv if not a.startswith("--")]
    port = int(args[0]) if len(args) > 0 else 5005
    cam = int(args[1]) if len(args) > 1 else 0
    return port, cam, "--preview" in argv


def create_landmarker():
    if not os.path.exists(MODEL):
        print("Descargando modelo de manos (una sola vez)...", flush=True)
        urllib.request.urlretrieve(URL, MODEL)
    return vision.HandLandmarker.create_from_options(vision.HandLandmarkerOptions(
        base_options=mp_python.BaseOptions(model_asset_path=MODEL),
        running_mode=vision.RunningMode.VIDEO, num_hands=2,
        min_hand_detection_confidence=0.6, min_hand_presence_confidence=0.6,
        min_tracking_confidence=0.5))


def draw_preview(frame, hands):
    h, w = frame.shape[:2]
    for p in hands:
        for a, b in CONNECTIONS:
            cv2.line(frame, (int(p[a].x * w), int(p[a].y * h)),
                     (int(p[b].x * w), int(p[b].y * h)), (0, 255, 0), 2)
    cv2.imshow("Mano (ESC para salir)", frame)
    return cv2.waitKey(1) & 0xFF != 27


def main(argv):
    port, cam, preview = parse_args(argv)
    landmarker = create_landmarker()
    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    addr = ("127.0.0.1", port)
    cap = cv2.VideoCapture(cam)
    if not cap.isOpened():
        sys.exit("No se pudo abrir la camara " + str(cam))
    cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
    cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)

    print(f"Rastreador de manos listo: camara {cam} -> UDP {port}", flush=True)
    last_ts = 0
    try:
        while True:
            ok, frame = cap.read()
            if not ok:
                break
            frame = cv2.flip(frame, 1)  # modo espejo (side_code corrige la etiqueta de MediaPipe)
            ts = max(int(time.time() * 1000), last_ts + 1)
            last_ts = ts
            image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))
            res = landmarker.detect_for_video(image, ts)

            blocks = [encode_hand(side_code(handed[0].category_name), gesture_of(p), p)
                      for p, handed in zip(res.hand_landmarks, res.handedness)]
            sock.sendto(encode_packet(blocks).encode(), addr)

            if preview and not draw_preview(frame, res.hand_landmarks):
                break
    except KeyboardInterrupt:
        pass
    finally:
        cap.release()
        sock.close()


if __name__ == "__main__":
    main(sys.argv[1:])
