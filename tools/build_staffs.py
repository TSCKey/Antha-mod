"""Sculpts and paints the staff variants, and writes their models and textures.

Run it from the project folder: python tools/build_staffs.py

A staff stands upright, and everything on its head is described from the shaft's axis: x and z are 0 in the middle, and
y goes from 0, where the shaft ends, to 14. The other head is the same one turned half a circle about the x axis.
"""
import functools
import json
import math
import re
import struct
import zlib

ASSETS = 'common/src/main/resources/assets/antha/'
DENSITY = 5  # texels per model unit
FRAMES = 8
SHAFT = 10  # half the length of the shaft
SIDES = ('north', 'east', 'south', 'west')
CLEAR = (0, 0, 0, 0)

BLACK = ((34, 29, 38), (42, 36, 47), (28, 24, 32), (50, 43, 56))
STONE = ((46, 41, 48), (56, 50, 58), (37, 33, 40), (68, 61, 69))
BRONZE = ((150, 113, 58), (171, 131, 70), (128, 94, 46), (194, 154, 88))
GOLD = ((196, 144, 46), (210, 158, 56), (178, 127, 38), (232, 188, 88))
HIDE = ((200, 158, 98), (212, 172, 112), (186, 143, 86), (220, 182, 124))
HORN = ((186, 142, 70), (203, 160, 86), (168, 125, 58), (216, 176, 102))
BONE = ((198, 188, 168), (212, 203, 184), (180, 168, 147), (224, 217, 200))
WOOD = ((62, 44, 40), (74, 53, 47), (50, 35, 33), (84, 62, 54))
LAVA = ((196, 52, 14), (232, 96, 20), (250, 142, 34), (255, 198, 72))
FIRE = ((255, 246, 176), (255, 214, 82), (252, 160, 34), (236, 98, 18), (182, 36, 14))
WEB = (214, 214, 208)
CARVED = ((136, 124, 104), (120, 108, 90))
SHADOW = ((30, 26, 42), (38, 33, 54), (22, 19, 31), (52, 45, 74))
RIM = ((60, 52, 86), (74, 65, 106), (20, 17, 28), (98, 88, 138))
PALE = (188, 200, 232)


def rnd(*key):
    return zlib.crc32(repr(key).encode()) / 2 ** 32


def tint(color, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in color[:3])


class Canvas:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.px = [[CLEAR] * w for _ in range(h)]

    def set(self, x, y, color):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y][x] = tuple(color) if len(color) == 4 else (*color, 255)

    def noise(self, palette, seed):
        for j in range(self.h):
            for i in range(self.w):
                n = rnd(seed, i, j)
                self.set(i, j, palette[0 if n < .42 else 1 if n < .7 else 2 if n < .92 else 3])

    def rect(self, x, y, w, h, color):
        for j in range(y, y + h):
            for i in range(x, x + w):
                self.set(i, j, color)

    def frame(self, palette, x=0, y=0, w=None, h=None):
        """A raised edge: light from above, dark below."""
        w, h = w or self.w, h or self.h
        for i in range(x, x + w):
            self.set(i, y, palette[3])
            self.set(i, y + h - 1, palette[2])
        for j in range(y + 1, y + h - 1):
            self.set(x, j, palette[1])
            self.set(x + w - 1, j, palette[0])

    def line(self, x0, y0, x1, y1, color):
        steps = max(abs(x1 - x0), abs(y1 - y0), 1)
        for n in range(round(steps) + 1):
            self.set(round(x0 + (x1 - x0) * n / steps), round(y0 + (y1 - y0) * n / steps), color)


# Paints. Each one gets the size of a face in texels and the frame of the animation, and returns a canvas.

@functools.cache
def plain(palette, seed=0):
    def paint(w, h, frame):
        c = Canvas(w, h)
        c.noise(palette, seed)
        if h > 2:
            for i in range(w):
                c.set(i, 0, tint(c.px[0][i], 1.22))
                c.set(i, h - 1, tint(c.px[h - 1][i], .74))
        return c
    return paint


@functools.cache
def framed(palette, edge, seed=0):
    def paint(w, h, frame):
        c = plain(palette, seed)(w, h, frame)
        c.frame(edge)
        return c
    return paint


@functools.cache
def gradient(palette, tip, seed=0):
    """Turns into another color at the upper end."""
    def paint(w, h, frame):
        c = plain(palette, seed)(w, h, frame)
        for j in range(h):
            for i in range(w):
                if rnd(seed, 'tip', i, j) > j / max(h - 1, 1) * 1.3:
                    c.set(i, j, tip[int(rnd(i, j) * len(tip))])
        return c
    return paint


@functools.cache
def cracked(palette, seed=0, amount=.5):
    """Stone with glowing cracks that run along the longer side."""
    def paint(w, h, frame):
        c = plain(palette, seed)(w, h, frame)
        length, width = max(w, h), min(w, h)
        put = (lambda a, b, color: c.set(a, b, color)) if w >= h else (lambda a, b, color: c.set(b, a, color))
        at = width / 2
        for a in range(length):
            n = rnd(seed, 'crack', a, length)
            at = max(0, min(width - 1, at + (1 if n > .72 else -1 if n < .28 else 0)))
            b = int(at)
            if a % 5 == int(rnd(seed, 'side') * 5):
                for k in range(width):
                    if rnd(seed, 'branch', a, k) < .45:
                        put(a, k, LAVA[1 if abs(k - b) < 2 else 0])
            put(a, b, LAVA[1 if rnd(seed, 'heat', a) < .5 else 2 if rnd(seed, 'heat', a) < .88 else 3])
            if rnd(seed, 'glow', a) < amount:
                put(a, b + 1, LAVA[0])
        return c
    return paint


@functools.cache
def scribble(edge, seed=0):
    """Pale webbing on black, in a metal frame."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        c.noise(BLACK, seed)
        middle = (h - 1) / 2
        for i in range(w):
            y = round(middle + math.sin(i * .75 + seed) * (middle - .8))
            c.set(i, y, tint(WEB, .55 + .4 * rnd(seed, i)))
            if i % 4 == 0:
                c.set(i, round(2 * middle - y), tint(WEB, .6))
        c.frame(edge)
        return c
    return paint


def trim(w, h, frame):
    """The edge of a black slab with a bronze rim."""
    c = Canvas(w, h)
    c.noise(BLACK, 5)
    for i in range(w):
        c.set(i, 0, BRONZE[3 if rnd(i, 3) < .4 else 1])
        if h > 3:
            c.set(i, h - 1, BRONZE[2])
    return c


def lace(c, palette, top, bottom):
    """Lace hanging from the top corners, and fans in the bottom ones."""
    half = (c.w - 1) / 2
    for i in range(c.w):
        d = abs(i - half) / half
        y = round(top * (1 - d) + 1)
        if d < .75:
            c.set(i, y, palette[1])
            if i % 2:
                c.set(i, y - 1, palette[2])
        if d > .35:
            edge = round(c.h - 2 - bottom * max(0, d * 1.55 - .55))
            c.set(i, edge, palette[1])
            if i % 2 == 0:
                for j in range(edge + 1, c.h - 1):
                    c.set(i, j, palette[2])


# The shafts are one long box, about 12 texels wide and 100 high.

def slayed_shaft(w, h, frame):
    c = Canvas(w, h)
    c.noise(STONE, 11)
    for top in range(4, h, 16):
        for j in range(3):
            for i in range(w):
                if rnd('band', top, i, j) < (.5, .95, .45)[j]:
                    c.set(i, top + j + i // 4 % 2, LAVA[1 + int(rnd(i, j, top) * 3)])
        c.rect(0, top + 7, w, 1, STONE[3])
        c.rect(0, top + 8, w, 1, (24, 21, 26))
    return c


def kalkabot_shaft(w, h, frame):
    c = Canvas(w, h)
    c.noise(BLACK, 12)
    for j in range(h):
        if j % 26 < 17:
            for shift, step in ((0, 1), (5, -1), (8, 2)):
                x = (shift + step * (j * 2 // 3) + int(rnd(j // 3, shift) * 2)) % w
                c.set(x, j, BRONZE[1 if step == 1 else 0 if step == -1 else 2])
    for top in range(17, h, 26):
        c.rect(0, top, w, 1, BRONZE[3])
        c.rect(0, top + 8, w, 1, BRONZE[2])
    return c


def miraj_shaft(w, h, frame):
    c = Canvas(w, h)
    for j in range(h):
        spotted = j // 14 % 2
        for i in range(w):
            c.set(i, j, (HIDE if spotted else BLACK)[int(rnd(i, j, 8) * 3)])
            if spotted and rnd('spot', i // 2, j // 2) < .2:
                c.set(i, j, BLACK[1])
        if not spotted:
            c.set((j * 2 // 3) % w, j, BRONZE[1])
            c.set((-j * 2 // 3 + 4) % w, j, BRONZE[0])
    for top in range(13, h, 14):
        c.rect(0, top, w, 1, BRONZE[3])
    return c


def grooved(w, h, frame):
    """Bone with carved chevrons: a dark cut below a light edge."""
    c = plain(BONE, 21)(w, h, frame)
    for j in range(h):
        for i in range(w):
            k = (j + abs(i - w / 2 + .5)) % 5
            if k < 2:
                c.set(i, j, CARVED[1] if k < 1 else BONE[3])
    return c


def runes(w, h, frame):
    c = plain(BONE, 22)(w, h, frame)
    c.frame((BONE[2], CARVED[0], BONE[3], CARVED[1]))
    for y in range(2, h - 3, 5):
        for dx, dy in ((0, 0), (1, 1), (0, 2), (-1, 1)):
            c.set(w // 2 + dx, y + dy, CARVED[1])
    return c


@functools.cache
def wrapped(palette):
    """A grip with a cord wound around it."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        for j in range(h):
            for i in range(w):
                turn = (j + i // 2) % 4
                if palette is SHADOW:
                    c.set(i, j, SHADOW[3 if turn == 0 else 0])
                else:
                    c.set(i, j, tint(palette[turn // 2], 1.25 if turn == 0 else .95))
        return c
    return paint


# Moving paints.

@functools.cache
def flame(seed=0, background=None, spread=.9):
    """A pixel flame. On a background it's a window into a fire, otherwise it's cut out."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        turn = frame / FRAMES * math.tau
        for j in range(h):
            up = 1 - (j + .5) / h
            sway = math.sin(turn + up * 5 + seed) * up * w * .13
            width = spread * (w / 2) * (1 - up ** 2.4) * min(1, .6 + up * 2)
            for i in range(w):
                d = abs(i + .5 - w / 2 - sway) / max(width, .3)
                lick = rnd(seed, i, (j + frame * h // FRAMES) % h) * .32
                if d < 1:
                    c.set(i, j, FIRE[min(4, int((d * .9 + abs(up - .25) * .75 + lick) * 3.5))])
                elif background:
                    c.set(i, j, background[int(rnd(seed, 'back', i, j) * len(background))])
        return c
    return paint


@functools.cache
def drip(seed):
    """Lava that gathers at the top and falls."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        for i in range(w):
            for j in range(1 + int(rnd(seed, i) * h * .35)):
                c.set(i, j, LAVA[2 - min(2, j // 2)])
        fall = (frame + int(rnd(seed) * FRAMES)) % FRAMES * h // FRAMES
        c.rect(w // 2, fall, 1, 2, LAVA[2])
        c.set(w // 2 - 1, fall + 1, LAVA[1])
        return c
    return paint


@functools.cache
def motes(colors, seed, count):
    """Specks that drift upwards."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        for n in range(count):
            y = h - 1 - int((rnd(seed, n, 'y') + frame / FRAMES) % 1 * h)
            x = int(rnd(seed, n, 'x') * w + math.sin((frame / FRAMES + rnd(n)) * math.tau))
            color = colors[n % len(colors)]
            c.set(x, y, color)
            if n % 3 == 0:
                c.set(x + 1, y, color)
                c.set(x, y + 1, tint(color, .8))
        return c
    return paint


@functools.cache
def sparkles(seed, count):
    """Golden stars that grow and fade."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        for n in range(count):
            size = (0, 1, 2, 1, 0, -1, -1, -1)[(frame + int(rnd(seed, n) * FRAMES)) % FRAMES]
            x, y = 2 + int(rnd(seed, n, 'x') * (w - 4)), 2 + int(rnd(seed, n, 'y') * (h - 4))
            for k in range(1, size + 1):
                for dx, dy in ((k, 0), (-k, 0), (0, k), (0, -k)):
                    c.set(x + dx, y + dy, (246, 190, 60))
            if size >= 0:
                c.set(x, y, (255, 250, 206))
        return c
    return paint


@functools.cache
def gem(colors, seed=0):
    def paint(w, h, frame):
        light, mid, dark = colors
        c = Canvas(w, h)
        glint = frame * (w + h + 4) // FRAMES - 2
        for j in range(h):
            for i in range(w):
                d = (i + .5) / w * .45 + (j + .5) / h * .75 + rnd(seed, i, j) * .14
                c.set(i, j, light if d < .42 or h > 3 and i + j == glint else mid if d < .84 else dark)
        if w > 2 and h > 2:
            c.set(w // 3, h // 3, tint(light, 1.7))
        return c
    return paint


def eye(w, h, frame):
    """A burning iris that flares, with a slit for a pupil."""
    c = Canvas(w, h)
    flare = .06 * math.sin(frame / FRAMES * math.tau)
    for j in range(h):
        for i in range(w):
            x, y = (i + .5) / w * 2 - 1, (j + .5) / h * 2 - 1
            d = math.hypot(x, y) + flare + .1 * (rnd(i, j) - .5)
            c.set(i, j, (30, 12, 10) if abs(x) < .24 and abs(y) < .5 else (255, 226, 160) if d < .5
                  else (250, 150, 50) if d < .74 else (208, 72, 22) if d < 1.02 else (104, 30, 18))
    return c


@functools.cache
def split_eye(mirrored):
    """Burning on the side of bone, and pale on the side of shadow."""
    def paint(w, h, frame):
        c = eye(w, h, frame)
        for row in c.px:
            for i in range(w // 2):
                light = sum(row[i][:3]) / 600
                row[i] = (*(min(255, round(p * light * .9 + 10)) for p in PALE), 255)
            if mirrored:
                row.reverse()
        return c
    return paint


def pale_eye(w, h, frame):
    c = Canvas(w, h)
    for j in range(h):
        for i in range(w):
            d = math.hypot((i + .5) / w * 2 - 1, (j + .5) / h * 2 - 1)
            c.set(i, j, PALE if d < .6 else (96, 104, 140) if d < 1 else SHADOW[1])
    return c


def seam(w, h, frame):
    """Fire that runs along it."""
    c = Canvas(w, h)
    for j in range(h):
        glow = .5 + .5 * math.sin((j / 9 - frame / FRAMES) * math.tau)
        c.rect(0, j, w, 1, (255, 214, 110) if glow > .75 else (250, 150, 50) if glow > .3 else (214, 84, 26))
    return c


@functools.cache
def web(corner_x, corner_y):
    """Strands fanning out of a corner, joined by arcs."""
    def paint(w, h, frame):
        c = Canvas(w, h)
        cx, cy = corner_x * (w - 1), corner_y * (h - 1)
        reach = math.hypot(w, h)
        for spoke in range(5):
            angle = (spoke + .25) / 5 * math.pi / 2
            dx = math.cos(angle) * (1 if corner_x == 0 else -1)
            dy = math.sin(angle) * (1 if corner_y == 0 else -1)
            c.line(cx, cy, cx + dx * reach, cy + dy * reach, (*WEB, 220))
        for j in range(h):
            for i in range(w):
                d = math.hypot(i - cx, j - cy)
                angle = math.atan2(abs(j - cy), abs(i - cx)) / (math.pi / 2) * 5
                sag = math.sin(angle % 1 * math.pi) * 1.3
                if d > 2 and (d + sag) % 4.4 < .85 and rnd('web', i, j) < .86:
                    c.set(i, j, (*tint(WEB, .86), 200))
        return c
    return paint


class Staff:
    def __init__(self, name):
        self.name = name
        self.elements = []
        self.sheets = {'#0': {}, '#1': {}}  # '#0' stands still, '#1' is animated
        self.pieces = []

    def piece(self, name):
        """What is added from here on can also be shown on its own, while a staff is reforged (see StaffPieces)."""
        self.pieces.append((name, len(self.elements)))

    def box(self, frm, to, paint, turn=None, moving=False, glow=False, both=True):
        """Adds a box to both heads. Turn is an axis, an angle and the point to turn about."""
        size = [b - a for a, b in zip(frm, to)]
        paints = paint if isinstance(paint, dict) else {'all': paint}
        sheet = '#1' if moving else '#0'
        faces = {}
        for side in (*SIDES, 'up', 'down'):
            w, h = {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1)}.get(side, (0, 2))
            own = paints.get(side, paints.get('side' if side in SIDES else 'end', paints.get('all')))
            if size[w] > 0 and size[h] > 0 and own:
                key = own, max(1, round(size[w] * DENSITY)), max(1, round(size[h] * DENSITY))
                self.sheets[sheet][key] = None
                faces[side] = sheet, key
        for flipped in (False, True) if both else (False,):
            self.elements.append((frm, to, faces, turn, glow or moving, flipped, both))

    def slab(self, half, y0, y1, paint, **more):
        self.box((-half, y0, -half), (half, y1, half), paint, **more)

    def chain(self, side, reach, y, offset, segments):
        """A horn or leg that grows outwards from one side: (angle above the horizon, length, height, width, paint).

        Angles have to be multiples of 22.5, which is all that item models can do.
        """
        sign = 1 if side[1] == '+' else -1
        for angle, length, thick, wide, paint in segments:
            dx, dy = math.cos(math.radians(angle)), math.sin(math.radians(angle))
            mid_r, mid_y = reach + dx * length / 2, y + dy * length / 2
            reach, y = reach + dx * length, y + dy * length
            lean = angle % 180
            upright = 45 < lean < 135
            lean = lean - 90 if upright else lean - 180 if lean >= 135 else lean
            along, across = length / 2 + thick * .18, thick / 2
            r, v = (across, along) if upright else (along, across)
            if side[0] == 'x':
                middle, half, turn = (sign * mid_r, mid_y, offset), (r, v, wide / 2), ('z', lean * sign)
            else:
                middle, half, turn = (offset, mid_y, sign * mid_r), (wide / 2, v, r), ('x', -lean * sign)
            self.box([m - n for m, n in zip(middle, half)], [m + n for m, n in zip(middle, half)], paint,
                     turn=(*turn, middle))

    def plane(self, center, w, h, paint, axis='z', turn=None, moving=True):
        """A flat picture, seen from both sides."""
        half = (w / 2, h / 2, 0) if axis == 'z' else (0, h / 2, w / 2)
        self.box([m - n for m, n in zip(center, half)], [m + n for m, n in zip(center, half)], paint,
                 turn=turn, moving=moving, glow=True)

    def cross(self, center, w, h, paint):
        for angle in (45, -45):
            self.plane(center, w, h, paint, turn=('y', angle, center))

    def save(self):
        item = 'antha:item/' + self.name
        sizes = {sheet: self.save_texture(sheet, rects) for sheet, rects in self.sheets.items()}
        textures = {'0': item, '1': item + '_glow', 'particle': item}
        elements = [self.element(sizes, *e) for e in self.elements]
        overrides = [{'predicate': {'throwing': 1}, 'model': item + '_throwing'}]
        for n, (piece, start) in enumerate(self.pieces):
            end = self.pieces[n + 1][1] if n + 1 < len(self.pieces) else len(elements)
            overrides.append({'predicate': {'antha:piece': (n + 1) / 8}, 'model': f'{item}_{piece}'})
            write_json(f'{ASSETS}models/item/{self.name}_{piece}.json', {'textures': textures, 'elements': elements[start:end]})
        write_json(f'{ASSETS}models/item/{self.name}.json', {
            'parent': 'antha:item/antha_staff', 'overrides': overrides, 'textures': textures, 'elements': elements})
        with open(ASSETS + 'models/item/antha_staff_throwing.json', encoding='utf8') as file:
            throwing = json.load(file)
        write_json(f'{ASSETS}models/item/{self.name}_throwing.json', {'parent': item, 'display': throwing['display']})
        print(self.name, len(self.elements), 'boxes, textures', *sizes.values())

    def save_texture(self, sheet, rects):
        size = 16
        while not pack(rects, size):
            size *= 2
        frames = FRAMES if sheet == '#1' else 1
        rows = []
        for frame in range(frames):
            page = [[CLEAR] * size for _ in range(size)]
            for (paint, w, h), (x, y) in rects.items():
                art = paint(w, h, frame)
                # One more texel all around, so that neighbors don't bleed into each other from afar.
                for j in range(-1, h + 1):
                    for i in range(-1, w + 1):
                        page[y + j][x + i] = art.px[max(0, min(h - 1, j))][max(0, min(w - 1, i))]
            rows += page
        path = f'{ASSETS}textures/item/{self.name}' + ('_glow' if frames > 1 else '') + '.png'
        write_png(path, rows)
        if frames > 1:
            write_json(path + '.mcmeta', {'animation': {'frametime': 2}})
        return size

    def element(self, sizes, frm, to, faces, turn, glow, flipped, head):
        base = 8 + SHAFT if head else 8
        a, b = [8 + frm[0], base + frm[1], 8 + frm[2]], [8 + to[0], base + to[1], 8 + to[2]]
        axis, angle, about = turn or ('x', 0, (0, 0, 0))
        about = [8 + about[0], base + about[1], 8 + about[2]]
        if flipped:
            a, b = [a[0], 16 - b[1], 16 - b[2]], [b[0], 16 - a[1], 16 - a[2]]
            about = [about[0], 16 - about[1], 16 - about[2]]
            angle = angle if axis == 'x' else -angle
        assert min(*a, *b) >= -16 and max(*a, *b) <= 32, f'{self.name} is too big: {a} {b}'
        out = {}
        for side, (sheet, key) in faces.items():
            x, y = self.sheets[sheet][key]
            uv = [n * 16 / sizes[sheet] for n in (x, y, x + key[1], y + key[2])]
            if flipped:
                if side in SIDES:
                    uv = uv[2:] + uv[:2]
                side = {'up': 'down', 'down': 'up', 'north': 'south', 'south': 'north'}.get(side, side)
            out[side] = {'uv': [round(n, 4) for n in uv], 'texture': sheet}
        element = {'from': [round(n, 3) for n in a], 'to': [round(n, 3) for n in b]}
        if angle:
            element['rotation'] = {'angle': angle, 'axis': axis, 'origin': [round(n, 3) for n in about]}
        if glow:
            element['shade'] = False
        element['faces'] = out
        return element


def pack(rects, size):
    x = y = row = 0
    for key in sorted(rects, key=lambda k: (-k[2], -k[1])):
        w, h = key[1] + 2, key[2] + 2
        if x + w > size:
            x, y, row = 0, y + row, 0
        if w > size or y + h > size:
            return False
        rects[key] = (x + 1, y + 1)
        x, row = x + w, max(row, h)
    return True


def write_png(path, rows):
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in rows)
    with open(path, 'wb') as file:
        file.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', len(rows[0]), len(rows), 8, 6, 0, 0, 0))
                   + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def write_json(path, value):
    text = json.dumps(value, indent=2)
    text = re.sub(r'\[\s+([^\[\]{}]*?)\s+\]', lambda m: '[' + re.sub(r'\s+', ' ', m.group(1)) + ']', text)
    with open(path, 'w', encoding='utf8', newline='\n') as file:
        file.write(text + '\n')


def slayed():
    """Al-Maslukh, the flayed one: cracked lava stone with a fire inside."""
    s = Staff('slayed_staff')
    s.box((-1.3, -SHAFT, -1.3), (1.3, SHAFT, 1.3), {'side': slayed_shaft}, both=False)
    dark = plain(STONE, 2)

    def ring(w, h, frame):
        c = plain(STONE, 3)(w, h, frame)
        for x in (w // 2 - 2, 2, w - 6):
            c.rect(x - 1, 1, 6, h - 2, STONE[2])
            c.rect(x, 2, 4, h - 4, LAVA[1])
            c.rect(x + 1, 2, 2, max(1, h - 5), LAVA[3])
        return c

    def body(w, h, frame):
        c = plain(STONE, 4)(w, h, frame)
        for x in (2, w - 5):
            for y in (2, h - 5):
                c.rect(x, y, 3, 3, LAVA[0])
                c.set(x + 1, y + 1, LAVA[2])
        for j in range(4, h - 4):
            for x, seed in ((2 + j % 2, 0), (w - 3 - j % 2, 1)):
                c.set(x, j, LAVA[int(rnd(j, seed) * 2)] if rnd('vein', j, seed) < .4 else STONE[2])
        return c

    s.slab(2, 0, .9, cracked(STONE, 1))
    s.slab(3.1, .9, 2.5, {'side': ring, 'end': dark})
    s.slab(2.6, 2.5, 7.4, body)
    s.slab(3.3, 7.4, 8.3, dark)
    s.slab(2.6, 8.3, 8.9, dark)
    s.slab(1.9, 8.9, 9.6, dark)

    # A fire behind an arch on every side.
    fire = flame(1, ((150, 28, 12), (120, 20, 10), (92, 16, 10)), 1.15)
    for sign in (-1, 1):
        z = sign * 2.66
        s.box((-1, 3, z - .04), (1, 6.9, z + .04), {'south' if sign > 0 else 'north': fire}, moving=True)
        s.box((z - .04, 3, -1), (z + .04, 6.9, 1), {'east' if sign > 0 else 'west': fire}, moving=True)

    # The horns turn around the head like a pinwheel, one at each corner.
    shell = cracked(STONE, 7, .35)
    tip = cracked(((70, 24, 20), (92, 28, 20), (52, 22, 24), (110, 34, 22)), 8, .3)
    for side, offset in (('x+', 1.55), ('z-', 1.55), ('x-', -1.55), ('z+', -1.55)):
        s.chain(side, 2.3, 5.2, offset, ((0, 1.5, 1.95, 1.9, shell), (22.5, 1.5, 1.75, 1.66, shell),
                                         (67.5, 1.8, 1.5, 1.5, shell), (90, 1.6, 1.2, 1.2, shell),
                                         (112.5, 1.5, .8, .82, tip), (112.5, 1, .45, .46, tip)))
        s.chain(side, 2.9, 1.8, -offset * .4, ((22.5, 1, .8, .9, plain(STONE, 6)),
                                               (45, 1.1, .5, .6, gradient(STONE, BONE[:3], 9))))
        s.chain(side, 1.45, 9.4, offset * .55, ((90, 2, .6, .7, plain(BONE, 4)), (112.5, 1.2, .34, .4, plain(BONE, 5))))
        # Flames float beside the head, and lava drips off the ring.
        x, z = {'x+': (1, 0), 'x-': (-1, 0), 'z+': (0, 1), 'z-': (0, -1)}[side]
        s.plane((x * 4.6 + z * 1.5, 3.4, z * 4.6 + x * 1.5), .8, 1.5, flame(2), 'z' if x else 'x')
        s.plane((x * 3.12 + z * 1.2, .1, z * 3.12 + x * 1.2), 1, 1.7, drip(side), 'x' if x else 'z')
    s.cross((0, 10.7, 0), 1.9, 2.4, flame(3))
    s.cross((0, 12.4, 0), 4, 3, motes((LAVA[1], LAVA[2], (40, 36, 42)), 4, 6))
    s.save()


def kalkabot():
    """The spider: eight jointed legs, red eyes and fangs around a green stone."""
    s = Staff('kalkabot_staff')
    s.piece('shaft')
    s.box((-1.15, -SHAFT, -1.15), (1.15, SHAFT, 1.15), {'side': kalkabot_shaft}, both=False)
    black = plain(BLACK, 1)

    def body(w, h, frame):
        c = Canvas(w, h)
        c.noise(BLACK, 2)
        lace(c, BRONZE, 5, 7)
        c.frame(BRONZE)
        return c

    s.piece('body')
    s.slab(1.75, 0, .5, trim)
    s.slab(1.4, .5, 1, black)
    s.slab(2, 1, 2, {'side': scribble(BRONZE, 1), 'end': black})
    s.slab(2.6, 2, 2.9, {'side': scribble(BRONZE, 2), 'end': black})
    s.slab(2.3, 2.9, 6.9, body)
    s.slab(2.9, 6.9, 7.3, plain(BRONZE, 3))
    s.slab(2.65, 7.3, 7.9, trim)
    s.slab(2.1, 7.9, 8.5, trim)

    ruby = gem(((232, 48, 56), (196, 18, 30), (112, 6, 18)))
    for x, y in ((1.15, 6.1), (.55, 5.55), (1.5, 5.1), (.55, 4.5)):
        for middle in (-x, x):
            for z in (-2.4, 2.4):
                s.box((middle - .3, y - .3, z - .2), (middle + .3, y + .3, z + .2), ruby, moving=True)

    limb, joint, claw = framed(BLACK, BRONZE, 4), plain(BRONZE, 5), plain(BRONZE, 6)
    s.piece('legs')
    for side, sign in (('x+', 1), ('x-', -1)):
        for z in (-1.35, 1.35):
            s.chain(side, 2.1, 5.2, z, ((22.5, 2.5, .8, .86, limb), (22.5, .5, 1, 1.06, joint), (90, 2.5, .74, .8, limb),
                                        (112.5, 1.3, .5, .56, claw), (112.5, .8, .26, .3, claw)))
            s.chain(side, 2.1, 4.4, z * .92, ((-22.5, 2.5, .8, .84, limb), (-22.5, .5, 1, 1.04, joint), (-90, 2.4, .74, .78, limb),
                                              (-112.5, 1.3, .5, .54, claw), (-112.5, .8, .26, .28, claw)))
            # Webs between the body and the legs.
            for y, corner in ((6.6, 1), (3, 0)):
                s.plane((sign * 3.4, y, z * .96), 2.2, 2.2, web(0 if sign > 0 else 1, corner), moving=False)
    s.piece('crown')
    fang, point = plain(BLACK, 8), gradient(BLACK, ((150, 22, 30), (190, 36, 40)), 9)
    for side, offset in (('x+', .75), ('z-', .75), ('x-', -.75), ('z+', -.75)):
        s.chain(side, 1.1, 8.3, offset, ((67.5, 1.5, 1, 1, fang), (90, 1.6, .85, .86, fang),
                                         (112.5, 1.3, .6, .62, fang), (135, .9, .36, .4, point)))
    emerald = gem(((190, 255, 190), (52, 214, 92), (16, 120, 62)), 3)
    for half, y0, y1 in ((.45, 8.9, 9.3), (.7, 9.3, 10.4), (.45, 10.4, 10.9)):
        s.slab(half, y0, y1, emerald, moving=True, turn=('y', 45, (0, 9, 0)))
    s.cross((0, 10.6, 0), 6, 5, motes(((70, 220, 90), (40, 160, 60), (190, 30, 40)), 6, 6))
    s.save()


def nasnas():
    """The Reaching Hand: one half of it is bone, the other shadow, and it grips an eye that is split as well."""
    s = Staff('nasnas_staff')
    bone, joint = plain(BONE, 8), plain((BONE[2], BONE[0], (158, 146, 124), BONE[1]), 9)
    shade, dusk = framed(SHADOW, RIM, 3), framed(SHADOW, RIM, 11)
    collar = framed(GOLD, GOLD, 5)

    # The shaft: a spine of carved pieces beside a broken shadow, held together by the seam.
    s.box((-.16, -SHAFT, -1.22), (.16, SHAFT, 1.22), seam, moving=True, both=False)

    def half(y0, y1, inner, outer, deep, paint):
        """A piece on one side of the shaft, and the same one below the grip."""
        for sign in (1, -1):
            low, high = sorted((sign * y0, sign * y1))
            left, right = sorted((inner, outer))
            s.box((left, low, -deep), (right, high, deep), paint, both=False)

    y = 3.4
    for height, out, deep, paint in ((.5, 1.62, 1.45, bone), (1.5, 1.2, 1.05, grooved), (.45, 1.5, 1.35, bone), (1.5, 1.2, 1.05, runes),
                                     (.45, 1.5, 1.35, bone), (1.5, 1.25, 1.1, grooved), (.7, 1.65, 1.5, bone)):
        half(y, y + height, .16, out, deep, paint)
        y += height
    y = 3.4
    for n, (height, out, deep) in enumerate(((.8, 1.5, 1.4), (1.1, 1.1, 1), (.7, 1.45, 1.2), (1.2, 1.05, 1.05), (.6, 1.6, 1.3),
                                             (1, 1.15, 1), (1.2, 1.45, 1.25))):
        half(y, y + height, -.16, -out, deep, shade if n % 2 else dusk)
        y += height
    # Splinters of shadow that came loose.
    for x, y, size in ((-1.95, 4.6, .22), (-2.2, 6.9, .3), (-1.9, 8.6, .18)):
        for at in (y, -y):
            s.box((x - size, at - size, -size), (x + size, at + size, size), shade, turn=('z', 45, (x, at, 0)), both=False)
    half(3, 3.4, -1.35, 1.35, 1.35, collar)
    s.box((.16, -3, -.92), (1, 3, .92), wrapped(WOOD), both=False)
    s.box((-1, -3, -.92), (-.16, 3, .92), wrapped(SHADOW), both=False)

    # The wrist and the palm.
    s.box((0, 0, -1.75), (1.75, .8, 1.75), collar)
    s.box((-1.75, 0, -1.75), (0, .8, 1.75), shade)
    s.box((0, .8, -1.3), (1.35, 1.5, 1.3), bone)
    s.box((-1.35, .8, -1.3), (0, 1.5, 1.3), dusk)
    s.box((-.16, 1.5, -1.5), (.16, 4.6, 1.5), seam, moving=True)
    s.box((.16, 1.5, -.95), (1.3, 2.6, .95), bone)
    s.box((-1.3, 1.5, -.95), (-.16, 2.6, .95), shade)
    s.box((.16, 2.5, -1.2), (2.3, 4.6, 1.2), runes)
    s.box((-2.3, 2.5, -1.2), (-.16, 4.6, 1.2), dusk)
    s.box((1.2, 1.45, -1.3), (1.6, 2.55, 1.3), plain(GOLD, 2))

    def fingers(side, first, second):
        """Two fingers and a thumb. The shadow's are in pieces that float apart."""
        long = ((67.5, 1.7, .85, .85, first), (90, .45, 1.05, 1.05, second), (90, 1.7, .75, .75, first),
                (112.5, .4, .95, .95, second), (112.5, 1.6, .62, .62, first), (135, 1.5, .4, .4, second))
        thumb = ((22.5, 1.2, .8, .8, first), (67.5, 1.5, .65, .65, second), (90, 1.1, .4, .4, first))
        for reach, y, offset, segments in ((1.7, 4.3, -.85, long), (1.7, 4.3, .85, long), (2.1, 3.2, 0, thumb)):
            if side == 'x+':
                s.chain(side, reach, y, offset, segments)
                continue
            for angle, length, thick, wide, paint in segments:
                dx, dy = math.cos(math.radians(angle)) * length, math.sin(math.radians(angle)) * length
                s.chain(side, reach + dx * .1, y + dy * .1, offset, ((angle, length * .8, thick, wide, paint),))
                reach, y = reach + dx, y + dy

    fingers('x+', bone, joint)
    fingers('x-', shade, dusk)
    s.box((-1.5, 6.2, -1.5), (1.5, 9.2, 1.5), {'south': split_eye(False), 'north': split_eye(True), 'east': eye, 'west': pale_eye,
                                               'all': plain(((104, 30, 18), (130, 44, 20), (84, 24, 16), (150, 60, 24)), 5)}, moving=True)
    s.cross((0, 8.6, 0), 7, 8, motes((LAVA[2], SHADOW[3], SHADOW[0]), 4, 10))
    s.plane((-3.2, 8, 0), 4, 9, motes((SHADOW[3], SHADOW[1], (66, 58, 90), SHADOW[0]), 7, 16))
    s.save()


def miraj():
    """The horned hare: spotted hide, golden horns and a black spiral horn."""
    s = Staff('miraj_staff')
    s.piece('hide')
    s.box((-1.15, -SHAFT, -1.15), (1.15, SHAFT, 1.15), {'side': miraj_shaft}, both=False)
    black = plain(BLACK, 1)

    def body(w, h, frame):
        c = Canvas(w, h)
        c.noise(HIDE, 2)
        for x, y in ((4, 6), (8, 4), (3, 10), (7, 9), (5, 13), (9, 15)):
            for at in (x, w - 1 - x):
                c.rect(at - 1, y - 1, 2, 2, BLACK[1])
                c.set(at, y, BLACK[2])
        lace(c, (BRONZE[2], BLACK[3], (96, 70, 36)), 4, 6)
        c.frame(BRONZE)
        return c

    s.slab(1.75, 0, .5, trim)
    s.slab(1.4, .5, 1, black)
    s.slab(2, 1, 2, {'side': scribble(BRONZE, 1), 'end': black})
    s.slab(2.6, 2, 2.9, {'side': scribble(BRONZE, 2), 'end': black})
    s.slab(2.3, 2.9, 6.8, body)
    s.slab(2.95, 6.8, 7.2, plain(BRONZE, 3))
    for half, y in ((2.65, 7.2), (2.3, 7.7), (1.85, 8.2), (1.4, 8.7)):
        s.slab(half, y, y + .5, trim)
    s.piece('stone')
    amber = gem(((255, 232, 140), (246, 160, 32), (176, 92, 14)), 2)
    for sign in (-1, 1):
        s.box((-.55, 4.2, sign * 2.34 - .12), (.55, 5.7, sign * 2.34 + .12), plain(BRONZE, 7))
        s.box((-.38, 4.36, sign * 2.4 - .2), (.38, 5.54, sign * 2.4 + .2), amber, moving=True)
    s.piece('horns')
    horn = plain(HORN, 5)
    for side in ('x+', 'x-'):
        s.chain(side, 2.1, 4.5, 0, ((0, .7, 1.5, 1.5, framed(HORN, BRONZE, 4)), (22.5, 1.3, 1.3, 1.36, horn),
                                    (67.5, 1.8, 1.1, 1.2, horn), (90, 1.7, .95, 1, horn),
                                    (112.5, 1.2, .62, .68, horn), (135, .8, .36, .42, horn)))

    def ridge(w, h, frame):
        c = Canvas(w, h)
        for j in range(h):
            for i in range(w):
                c.set(i, j, tint(BLACK[0], .8 + .5 * ((j * 3 + i) % 6 < 2)))
        return c

    s.piece('spire')
    count = 13
    for n in range(count):
        y = 9.2 + n * 4.8 / count
        s.slab(.95 * (1 - n / count) ** .8 + .07, y, y + 4.8 / count, ridge, turn=('y', (0, 22.5, 45, -22.5)[n % 4], (0, y, 0)))
    for x, z in ((2.2, 1), (-2.4, -1)):
        s.plane((x, 10, z), 3.6, 5, sparkles(x, 4))
        s.plane((z, 10, -x), 3.6, 5, sparkles(x + 9, 4), 'x')
    s.save()


if __name__ == '__main__':
    slayed()
    kalkabot()
    nasnas()
    miraj()
