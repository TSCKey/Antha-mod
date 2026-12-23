"""Paints the Cooked Dragon Egg, its empty shell, the Heart of Iram and the icon of Dread.

Run it from the project folder after changing something:  python tools/build_dread.py
"""
import math
from pathlib import Path

from model_maker import mix, noise, png, shade

TEXTURES = Path('common/src/main/resources/assets/antha/textures')
EGG = (34, 24, 42)
SPECK = (92, 44, 122)
FIRE = (255, 156, 48)
YOLK = (122, 66, 190)
INSIDE = (196, 178, 206)
EYE = (206, 216, 248)


def width(y, top, bottom):
    """Half of how wide an egg is at this height."""
    t = (y + 0.5 - top) / (bottom - top)
    return 5.9 * math.sin(math.pi * t ** 1.4) ** 0.62 if 0 < t < 1 else 0


def shell(x, y, half):
    side = (x - 7.5) / max(half, 1)
    color = SPECK if noise('speck', x // 2, y) < 0.2 else EGG
    color = shade(color, 1.25 - 0.45 * side + 0.25 * noise('shell', x, y))
    if side < -0.35 and 5 <= y <= 8 and side > -0.8:
        color = mix(color, (150, 130, 176), 0.45)
    return color


def cooked():
    pixels = {}
    for y in range(3, 16):
        half = width(y, 2.6, 15.9)
        for x in range(16):
            if abs(x - 7.5) > half:
                continue
            color = shell(x, y, half)
            if abs(x - 7.5) > half - 1:
                color = shade(color, 0.6)
            # Cracks that still glow from the fire.
            crack = 9.2 + 1.5 * math.sin(x * 1.9) + (0.7 if x % 3 == 0 else 0)
            if abs(y - crack) < 0.62 or x in (5, 10) and 0 < (y - crack) * (1 if x == 5 else -1) < 3.2:
                color = mix(FIRE, (255, 236, 150), noise('hot', x, y) * 0.8)
            elif abs(y - crack) < 1.6:
                color = mix(color, (170, 62, 24), 0.55)
            pixels[x, y] = color
    for x, y in ((5, 1), (4, 0), (6, 2), (10, 1), (11, 0), (10, 2)):
        pixels[x, y] = (*(196, 176, 220), 150 if y else 80)
    return pixels


def empty():
    pixels = {}
    for y in range(4, 16):
        half = width(y, 2.6, 15.9)
        for x in range(16):
            rim = 8 + (0, -2, 1, -1, -3, 0, 2, -1)[x // 2 % 8] * 0.8
            if abs(x - 7.5) > half or y < rim - 1.5:
                continue
            if y < rim + 1.6 and abs(x - 7.5) < half - 1:
                # Looking in over the edge.
                pixels[x, y] = shade(INSIDE, 0.5 + 0.12 * (y - rim)) if y > rim - 0.5 else shade(INSIDE, 1.05)
            else:
                pixels[x, y] = shade(shell(x, y, half), 0.6 if abs(x - 7.5) > half - 1 else 1)
    for x, y in ((1, 14), (2, 14), (2, 13), (14, 14), (13, 15), (14, 15)):
        pixels[x, y] = shade(EGG, 1.3 + 0.6 * noise('bit', x, y))
    return pixels


def heart():
    """The Heart of Iram: stone and shadow with a burning seam, like the one who left it."""
    pixels = {}
    for y in range(1, 15):
        for x in range(1, 15):
            u, v = (x - 7.5) / 6.6, (7.2 - y) / 6.4
            if (u * u + v * v - 0.72) ** 3 - 1.25 * u * u * v ** 3 > 0:
                continue
            edge = (u * u * 1.15 + v * v - 0.72) ** 3 - 1.0 * u * u * v ** 3 > -0.045
            if x in (7, 8):
                pixels[x, y] = mix((255, 156, 48), (255, 236, 150), noise('seam', x, y))
                continue
            color = (204, 186, 148) if x > 8 else (58, 48, 86)
            color = shade(color, 1.16 - 0.03 * y - 0.02 * abs(x - 7.5) + 0.22 * noise('heart', x, y))
            if noise('vein', x, y // 2) < 0.14:
                color = (232, 120, 44) if x > 8 else (138, 116, 226)
            pixels[x, y] = shade(color, 0.6) if edge else color
    for x, y in ((3, 0), (2, 1), (4, 1)):
        pixels[x, y] = (108, 88, 190, 150)
    for x, y in ((12, 0), (13, 1), (11, 1)):
        pixels[x, y] = (255, 156, 48, 170)
    return pixels


def dread():
    """Two pale eyes in a shadow that smokes."""
    pixels = {}
    for x in range(18):
        for y in range(18):
            r = math.hypot((x - 8.5) / 7.4, (y - 9.5) / 7.6)
            if r < 1 - 0.28 * noise('smoke', x, y // 3) * (1.3 if y < 8 else 0.6):
                pixels[x, y] = shade(mix((26, 21, 40), (92, 78, 150), max(0, r - 0.45)), 0.85 + 0.35 * noise('dread', x, y))
    for left in (4, 11):
        for x in range(left, left + 3):
            for y in range(8, 11):
                pixels[x, y] = (255, 255, 255) if (x, y) == (left + 1, 9) else EYE
    return pixels


if __name__ == '__main__':
    png(TEXTURES / 'item/cooked_dragon_egg.png', cooked(), 16, 16)
    png(TEXTURES / 'item/dragon_egg_shell.png', empty(), 16, 16)
    png(TEXTURES / 'item/heart_of_iram.png', heart(), 16, 16)
    png(TEXTURES / 'mob_effect/dread.png', dread(), 18, 18)
