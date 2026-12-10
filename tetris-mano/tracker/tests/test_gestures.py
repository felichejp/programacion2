"""Pruebas de la logica pura del rastreador. Ejecutar:  python3 -m unittest discover -s tracker/tests"""
import os
import sys
import unittest
from types import SimpleNamespace as P

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import gestures as g  # noqa: E402


def hand(tips_curled=(), pinch=False):
    """Mano sintetica vertical: muneca abajo (y=0.9), dedos hacia arriba."""
    pts = [P(x=0.5, y=0.5) for _ in range(21)]
    pts[0] = P(x=0.5, y=0.9)                       # muneca
    for i, tip in enumerate((8, 12, 16, 20)):
        x = 0.40 + i * 0.05
        pts[tip - 3] = P(x=x, y=0.6)               # nudillo (MCP)
        pts[tip - 2] = P(x=x, y=0.5)
        pts[tip - 1] = P(x=x, y=0.45)
        pts[tip] = P(x=x, y=0.75 if tip in tips_curled else 0.35)
    pts[9] = P(x=0.45, y=0.6)
    pts[4] = P(x=pts[8].x + 0.01, y=pts[8].y) if pinch else P(x=0.2, y=0.6)
    return pts


class GestureTests(unittest.TestCase):
    def test_open_hand_is_none(self):
        self.assertEqual(g.NONE, g.gesture_of(hand()))

    def test_fist(self):
        self.assertEqual(g.FIST, g.gesture_of(hand(tips_curled=(8, 12, 16, 20))))

    def test_pinch(self):
        self.assertEqual(g.PINCH, g.gesture_of(hand(pinch=True)))

    def test_pinch_with_three_curled_is_not_pinch(self):
        self.assertEqual(g.NONE, g.gesture_of(hand(tips_curled=(12, 16, 20), pinch=True)))

    def test_curled_count(self):
        self.assertEqual(2, g.curled_fingers(hand(tips_curled=(16, 20))))

    def test_degenerate_hand_does_not_crash(self):
        self.assertIn(g.gesture_of([P(x=0.5, y=0.5)] * 21), (g.NONE, g.PINCH, g.FIST))


class ProtocolTests(unittest.TestCase):
    def test_side_code_swaps_mediapipe_labels(self):
        # MediaPipe etiqueta la mano suponiendo imagen NO espejada; como volteamos el
        # fotograma, su "Left" es en realidad la mano derecha del jugador y viceversa.
        self.assertEqual("R", g.side_code("Left"))
        self.assertEqual("L", g.side_code("Right"))

    def test_encode_hand_has_44_fields(self):
        block = g.encode_hand("R", 1, [P(x=0.1234, y=0.5) for _ in range(21)])
        fields = block.split()
        self.assertEqual(44, len(fields))
        self.assertEqual(["R", "1", "0.123", "0.500"], fields[:4])

    def test_empty_packet(self):
        self.assertEqual("", g.encode_packet([]))
        self.assertEqual([], g.decode_packet(""))

    def test_round_trip_two_hands(self):
        left = g.encode_hand("L", 2, [P(x=0.1, y=0.2)] * 21)
        right = g.encode_hand("R", 0, [P(x=0.9, y=0.8)] * 21)
        decoded = g.decode_packet(g.encode_packet([left, right]))
        self.assertEqual(["L", "R"], [d[0] for d in decoded])
        self.assertEqual(2, decoded[0][1])
        self.assertEqual(21, len(decoded[1][2]))
        self.assertAlmostEqual(0.9, decoded[1][2][0][0])


if __name__ == "__main__":
    unittest.main()
