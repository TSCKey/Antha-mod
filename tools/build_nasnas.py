"""Shapes and paints the Nasnas and al-jathoom, their auras, and the pictures of the scene at the bed: his hand, the hole and the glow.

Run it from the project folder after changing something:  python tools/build_nasnas.py
It writes JathoomGeometry.java, NasnasGeometry.java and the textures. The proportions come from docs/superpowers/specs/nasnas_concept.py.
"""
import math
from pathlib import Path

from build_miraj import Model, mirrored
from build_staffs import Canvas, rnd, tint
from model_maker import CLEAR, java, mix, noise, png, shade

TEXTURES = Path('common/src/main/resources/assets/antha/textures')
CODE = Path('common/src/main/java/net/tsckey/dodo/iram/client')
SIZE = 128

SHADOW = ((22, 19, 32), (29, 25, 42), (15, 13, 22), (42, 36, 62))
EDGE = (74, 64, 116)
RIM = (98, 86, 146)


def smoke(seed, ragged=0.35):
    """Darkness that frays at the edges of every side."""
    def paint(side, i, j, p, size):
        wide = {'right': size[2], 'left': size[2]}.get(side, size[0])
        tall = size[2] if side in ('top', 'bottom') else size[1]
        edge = min(i, wide - 1 - i)
        n = noise(seed, side, i // 2, j // 3)
        if wide > 2 and edge == 0 and noise(seed, side, i, j // 2, 'edge') < ragged:
            return CLEAR, None
        if side not in ('top', 'bottom') and wide > 2 and j > tall - 2 and noise(seed, side, i, 'end') < ragged:
            return CLEAR, None
        color = SHADOW[int(noise(seed, side, i, j) * 4)]
        if edge <= 1 and n > 0.6:
            color = EDGE
        elif n > 0.9:
            color = (56, 48, 86)
        elif j == 0 and noise(seed, side, i) > 0.5:
            color = RIM
        return color, None
    return paint


EYE = (120, 128, 200), (225, 228, 255)


def face(side, i, j, p, size):
    """No face, only two pale eyes."""
    if side == 'front':
        for middle in (2, 7):
            away = max(abs(i - middle), abs(j - 5))
            if away <= 1:
                # The light is added to what is below it, so that has to be black.
                return (0, 0, 0), EYE[1 if away == 0 else 0]
    return smoke('head', 0.15)(side, i, j, p, size)


def build():
    model = Model()
    part = model.part
    # His hip is 17 pixels above the ground. Everything above it leans together.
    body = part('body', None, (0, 7, 0))
    body(-5, -1, -3, 10, 5, 6, smoke('hip'))
    body(-5, -6, -3, 10, 5, 5, smoke('waist'))
    body(-6, -15, -3, 12, 9, 6, smoke('chest', 0.15))
    body(-2, -17, -2, 4, 3, 4, smoke('neck', 0))
    for n in range(5):
        # Tatters behind him.
        body(-6 + n * 2.6, -13 + 2 * noise('tatter', n), 3, 2, 14 + int(6 * noise('long', n)), 1, smoke(('tatter', n), 0.5))

    head = part('head', 'body', (0, -16, 0))
    head(-5, -9, -5, 10, 10, 9, face)
    head(-5, -10, -5, 10, 1, 9, smoke('cap', 0.2), 0.3)
    for n in range(8):
        x = -5.4 + n * 1.35
        head(x, -10, 3.8, 1, 9 + int(8 * noise('back', n)), 1, smoke(('back', n)))
    for s in (-1, 1):
        put = mirrored(s)
        for n in range(4):
            put(head, 4.7, -10, -3.5 + n * 2, 1, 6 + int(9 * noise('side', s, n)), 1, smoke(('side', s, n)))
    for n in range(7):
        tuft = part(f'tuft{n}', 'head', (-4 + n * 1.35, -10, -3 + 6 * noise('z', n)), (-0.5 + noise('a', n), 0, (n - 3) * 0.16))
        tuft(-0.5, -2 - int(3 * noise('t', n)), -0.5, 1, 3 + int(3 * noise('t', n)), 1, smoke(('tuft', n)))

    for s, side in ((-1, 'right'), (1, 'left')):
        put = mirrored(s)
        arm = part(f'{side}_arm', 'body', (s * 7, -13.5, 0))
        put(arm, -1.5, -1, -1.5, 3, 13, 3, smoke((side, 'arm')))
        elbow = part(f'{side}_elbow', f'{side}_arm', (0, 12, 0))
        put(elbow, -1.5, 0, -1.5, 3, 14, 3, smoke((side, 'elbow')), -0.2)
        hand = part(f'{side}_hand', f'{side}_elbow', (0, 13, 0))
        put(hand, -2, 0, -1, 4, 4, 2, smoke((side, 'hand'), 0))
        for n in range(4):
            finger = part(f'{side}_finger{n}', f'{side}_hand', (s * (-1.6 + n * 1.05), 4, 0), (0, 0, s * (n - 1.5) * -0.12))
            put(finger, -0.5, 0, -0.5, 1, 4, 1, smoke((side, 'finger', n), 0), -0.1)
            claw = part(f'{side}_claw{n}', f'{side}_finger{n}', (0, 3.8, 0), (-0.4, 0, 0))
            put(claw, -0.5, 0, -0.5, 1, 4, 1, smoke((side, 'claw', n), 0), -0.2)
        thumb = part(f'{side}_thumb', f'{side}_hand', (s * -2, 1, 0), (0, 0, s * 0.5))
        put(thumb, -0.5, 0, -0.5, 1, 4, 1, smoke((side, 'thumb'), 0))

        thigh = part(f'{side}_thigh', None, (s * 2.8, 7, 0))
        put(thigh, -2, 0, -2, 4, 9, 4, smoke((side, 'thigh')))
        shin = part(f'{side}_shin', f'{side}_thigh', (0, 8, 0))
        put(shin, -1.5, 0, -1.5, 3, 9, 3, smoke((side, 'shin')))
        foot = part(f'{side}_foot', f'{side}_shin', (0, 8, 0))
        put(foot, -2, 0, -5, 4, 1, 7, smoke((side, 'foot')))

    model.paint(SIZE)
    png(TEXTURES / 'entity/nasnas/jathoom.png', model.skin, SIZE, SIZE)
    png(TEXTURES / 'entity/nasnas/jathoom_eyes.png', model.glow, SIZE, SIZE)
    (CODE / 'JathoomGeometry.java').write_text(java(model.parts, SIZE, 'JathoomGeometry', "Al-jathoom's", 'build_nasnas.py')
                                              .replace('dodo.entity.client;', 'dodo.iram.client;'), encoding='utf-8', newline='\n')
    print('al-jathoom:', sum(len(p['boxes']) for p in model.parts), 'boxes')


# The Nasnas. His skin is painted at twice the usual resolution, or his face would have no room for what is wrong with it.
# Painters here get the size of a side in pixels and return a Canvas. Everything on his left is flesh, and on his right shadow.

FINE = 2
FINE_SIZE = 128
SKIN = (98, 108, 116), (112, 122, 129), (84, 92, 102), (128, 138, 143)
MEAT = (92, 34, 34), (112, 44, 40), (70, 24, 28), (134, 60, 50)
BONE = (198, 188, 168), (212, 203, 184), (176, 164, 143), (226, 219, 202)
HAIR = (22, 19, 22), (32, 27, 30), (14, 12, 15), (44, 37, 40)
CLOTH = (104, 30, 26), (122, 38, 32), (82, 22, 22), (140, 52, 42)
SEAM = (255, 206, 96), (250, 150, 50), (255, 232, 150), (214, 84, 26)
# These shine: the light gets their color, and what is below it is black.
LIGHTS = {(255, 190, 80), (214, 84, 27), (255, 244, 190), (255, 176, 58), (214, 74, 22), (250, 150, 51), *EYE}

DISGUISE = {(255, 244, 190): EYE[1], (255, 176, 58): EYE[0], (214, 74, 22): (60, 66, 110),
            (255, 190, 80): (120, 104, 200), (214, 84, 27): (62, 50, 120), (250, 150, 51): (90, 76, 160)}


def rough(palette, seed, ribs=False, veins=0, rag=0.0):
    def paint(w, h):
        c = Canvas(w, h)
        c.noise(palette, seed)
        for i in range(w):
            c.set(i, 0, tint(c.px[0][i], 1.2))
            c.set(i, h - 1, tint(c.px[h - 1][i], 0.72))
        for j in range(h):
            c.set(w - 1, j, tint(c.px[j][w - 1], 0.8))
        if ribs:
            for j in range(3, h - int(h * 0.35), 4):
                for i in range(1, w - 1):
                    c.set(i, j + i * 2 // w, tint(palette[2], 0.55))
                    c.set(i, j + i * 2 // w - 1, tint(palette[3], 1.12))
        for v in range(veins):
            x = rnd(seed, v) * w
            for j in range(h):
                x += (rnd(seed, v, j) - 0.5) * 1.6
                if rnd(seed, v, j, 'gap') < 0.8:
                    c.set(int(x), j, tint(palette[2], 0.62))
        if rag:
            for i in range(w):
                for j in range(h - int(rnd(seed, 'rag', i // 2) * h * rag), h):
                    c.set(i, j, CLEAR)
        return c
    return paint


def smoky(seed):
    def paint(w, h):
        c = rough(SHADOW, seed)(w, h)
        for j in range(h):
            for i in range(w):
                away, n = min(i, w - 1 - i), rnd(seed, i // 2, j // 3)
                if w > 3 and away == 0 and rnd(seed, i, j // 2, 'edge') < 0.5:
                    c.set(i, j, CLEAR)
                elif w > 3 and away <= 1 and n > 0.55:
                    c.set(i, j, EDGE)
                elif n > 0.9:
                    c.set(i, j, (56, 48, 86))
        return c
    return paint


def cut(w, h):
    """The open side: meat, ribs and a glowing line where his spine was."""
    c = Canvas(w, h)
    c.noise(MEAT, 5)
    for j in range(2, h - 2, 4):
        for i in range(1, w - 1):
            c.set(i, j, BONE[i % 3])
            c.set(i, j + 1, (48, 16, 20))
    for j in range(h):
        x = w // 2 + int(math.sin(j * 0.7) * 1.4)
        c.set(x, j, (255, 190, 80))
        c.set(x - 1, j, (214, 84, 27))
    outline(c, SKIN[2])
    return c


def outline(c, color):
    for i in range(c.w):
        c.set(i, 0, color)
        c.set(i, c.h - 1, color)
    for j in range(c.h):
        c.set(0, j, color)
        c.set(c.w - 1, j, color)


def open_head(w, h):
    c = Canvas(w, h)
    c.noise(MEAT, 9)
    for j in range(int(h * 0.5)):
        for i in range(w):
            c.set(i, j, ((58, 20, 30), (76, 28, 38), (44, 14, 24))[int(rnd(i // 2, j // 2) * 3)])
    for i in range(w // 2, w - 1):
        c.set(i, int(h * 0.72), (230, 220, 196) if i % 2 else (40, 12, 14))
    for i in range(2, w - 2):
        if rnd('glow', i) < 0.6:
            c.set(i, int(h * 0.45), (250, 150, 51))
    outline(c, BONE[2])
    return c


def half_face(w, h):
    """The cut is at the left of the picture. The mouth is stretched too wide."""
    c = rough(SKIN, 31, veins=2)(w, h)
    y = int(h * 0.36)
    for j in range(y - 2, y + 5):
        for i in range(1, 8):
            c.set(i, j, (36, 30, 36))
    for j in range(y - 1, y + 4):
        for i in range(2, 7):
            c.set(i, j, ((255, 244, 190), (255, 176, 58), (214, 74, 22))[max(abs(i - 4), abs(j - y - 1))])
    for j in range(3):
        c.set(4, y + j, (20, 6, 6))
    for i in range(8):
        c.set(i, y - 3 + (i > 4), (52, 56, 62))
    for j in (5, 6):
        c.set(0, y + j, (52, 48, 54))
    mouth = int(h * 0.66)
    for i in range(w - 1):
        up = max(0, i - 4) // 2
        for j in range(mouth - up, mouth + 5 - up):
            c.set(i, j, (30, 8, 12))
        if i % 2 == 0:
            c.set(i, mouth - up, (222, 208, 176))
            c.set(i, mouth + 1 - up, (200, 184, 150))
            c.set(i, mouth + 4 - up, (214, 198, 164))
    return c


def pale_eye(w, h):
    c = smoky(33)(w, h)
    y = int(h * 0.36) + 1
    for j in range(y - 2, y + 3):
        for i in range(2, 7):
            c.set(i, j, EYE[1 if max(abs(i - 4), abs(j - y)) == 0 or abs(i - 4) + abs(j - y) == 1 else 0])
    return c


def seam(w, h):
    c = Canvas(w, h)
    c.noise(SEAM, 3)
    return c


class FineModel(Model):
    """Boxes can be half pixels long. Their sides can have a painter each."""

    def part(self, name, parent, pivot, turn=(0, 0, 0)):
        box = super().part(name, parent, pivot, turn)
        made = self.parts[-1]

        def add(x, y, z, w, h, d, paint, grow=0.0, **sides):
            box(x, y, z, w, h, d, paint, grow)
            made['boxes'][-1]['sides'] = sides
        return add

    def paint(self, size):
        boxes = [b for made in self.parts for b in made['boxes']]
        self.skin, self.glow = {}, {}
        limit = size * FINE
        x = y = row = 0
        for b in sorted(boxes, key=lambda b: -(b['size'][1] + b['size'][2])):
            w, h, d = (round(n * FINE) for n in b['size'])
            if x + 2 * (w + d) > limit:
                x, y, row = 0, y + row, 0
            assert y + h + d <= limit, 'the texture is full'
            b['uv'] = x // FINE, y // FINE
            self.paint_sides(b, x, y, w, h, d)
            x, row = x + 2 * (w + d), max(row, math.ceil((h + d) / FINE) * FINE)

    def paint_sides(self, b, x, y, w, h, d):
        for side, left, top, wide, tall in (('top', x + d, y, w, d), ('bottom', x + d + w, y, w, d), ('right', x, y + d, d, h),
                                            ('front', x + d, y + d, w, h), ('left', x + d + w, y + d, d, h), ('back', x + 2 * d + w, y + d, w, h)):
            if not wide or not tall:
                continue
            paint = b['sides'].get(side, b['paint'])
            pixels = paint(wide, tall).px
            for j in range(tall):
                for i in range(wide):
                    color = pixels[j][i]
                    if color[3]:
                        lit = paint is seam or color[:3] in LIGHTS
                        self.skin[left + i, top + j] = (0, 0, 0) if lit else color[:3]
                        if lit:
                            self.glow[left + i, top + j] = color[:3]


def half(m, s):
    """One half of him: flesh on his left for 1, or its shadow on his right for -1."""
    flesh = s > 0
    side, what = ('left', 'flesh') if flesh else ('right', 'shade')
    paint = (lambda palette, seed, **more: rough(palette, seed, **more)) if flesh else (lambda palette, seed, **more: smoky(seed))
    put = lambda box, x, y, z, w, h, d, painter, grow=0.0, **sides: box(x if flesh else -x - w, y, z, w, h, d, painter, grow, **sides)
    opened = {'right': cut} if flesh else {}

    trunk = m.part(f'{what}_trunk', 'body', (0, 0, 0))
    put(trunk, 0, -1.5, -3, 5, 5, 6, paint(CLOTH, 8))
    put(trunk, 0, -6, -2.5, 4.5, 5, 5, paint(SKIN, 13, veins=1), **opened)
    put(trunk, 0, -14.5, -3, 5.5, 8.5, 6, paint(SKIN, 14, ribs=True), **opened)
    put(trunk, 0, -16.5, -2, 2.5, 3, 3.5, paint(SKIN, 15), **opened)
    if flesh:
        # The cloth hangs down in rags.
        m.part('rag_front', 'body', (0, 3, -3))(0, 0, -0.1, 5, 4.5, 0, rough(CLOTH, 9, rag=0.7))
        m.part('rag_back', 'body', (0, 3, 3))(0, 0, 0.1, 5, 5, 0, rough(CLOTH, 10, rag=0.7))
        m.part('rag_side', 'body', (5, 3, 0))(0.1, 0, -3, 0, 4, 6, rough(CLOTH, 12, rag=0.7))

    head = m.part(f'{what}_head', 'head', (0, 0, 0))
    if flesh:
        head(0, -9, -4.5, 5, 9.5, 8.5, rough(SKIN, 16, veins=2), right=open_head, front=half_face)
    else:
        head(-5, -9, -4.5, 5, 9.5, 8.5, smoky(16), front=pale_eye)
    put(head, 5, -5.5, -1, 0.5, 2.5, 1.5, paint(SKIN, 17))
    put(head, 0, -10, -4.5, 5.5, 1.5, 9, paint(HAIR, 18), 0.02)
    put(head, 0, -9, 4, 5.5, 9, 1, paint(HAIR, 19), 0.02)
    for i in range(9):
        # Strands at the side, shorter in front of the ear.
        long = round(2 * (7 + rnd('side', i) * 10 if i > 2 else 3 + rnd('side', i) * 4)) / 2
        strand = m.part(f'{what}_strand{i}', f'{what}_head', (s * 5.2, -9.5, -4 + i), ((4 - i) * -0.03, 0, s * -(0.05 + rnd(i) * 0.2)))
        strand(-0.5, 0, -0.5, 1, long, 1, paint(HAIR, 20 + i), -0.1)
    for i in range(10):
        x, z = 0.5 + rnd(i, 'x') * 4.4, -4 + i * 0.85
        tuft = m.part(f'{what}_tuft{i}', f'{what}_head', (s * x, -9.8, z), ((rnd(i, 'turn') - 0.6) * -0.9, 0, s * (x - 1) * 0.22))
        long = round(2 * (2 + rnd(i, 'long') * 3.5)) / 2
        tuft(-0.5, -long, -0.5, 1, long, 1, paint(HAIR, 40 + i), -0.1)
    for i in range(5):
        long = round(2 * (9 + rnd('back', i) * 9)) / 2
        strand = m.part(f'{what}_mane{i}', f'{what}_head', (s * (0.6 + i), -9, 4.8), (0.1 + rnd(i, 'mane') * 0.14, 0, 0))
        strand(-0.5, 0, -0.5, 1, long, 1, paint(HAIR, 70 + i), -0.05)

    # The arm nearly reaches the ground.
    arm = m.part(f'{side}_arm', 'body', (s * 6.5, -13.4, 0))
    put(arm, -1.5, -1, -1.5, 3, 13.5, 3, paint(SKIN, 50, veins=2))
    elbow = m.part(f'{side}_elbow', f'{side}_arm', (0, 12, 0))
    put(elbow, -1.5, -0.5, -1.5, 3, 14, 3, paint(SKIN, 51, veins=2), -0.25)
    hand = m.part(f'{side}_hand', f'{side}_elbow', (0, 13, 0))
    put(hand, -1.5, 0, -1, 3, 3.5, 2, paint(SKIN, 52))
    for i in range(4):
        finger = m.part(f'{side}_finger{i}', f'{side}_hand', (s * (-1.3 + i * 0.85), 3.2, 0), (0, 0, s * (1.5 - i) * 0.09))
        put(finger, -0.5, 0, -0.5, 1, 4.5, 1, paint(SKIN, 53 + i), -0.12)
        claw = m.part(f'{side}_claw{i}', f'{side}_finger{i}', (0, 4.2, 0), (-0.45, 0, 0))
        put(claw, -0.5, 0, -0.5, 1, 3.5, 1, paint(HAIR, 57 + i), -0.2)
    thumb = m.part(f'{side}_thumb', f'{side}_hand', (s * -1.4, 0.8, 0), (0, 0, s * 0.45))
    put(thumb, -0.5, 0, -0.5, 1, 4, 1, paint(SKIN, 61), -0.12)

    thigh = m.part(f'{side}_thigh', None, (s * 2.4, 7, 0))
    put(thigh, -2, -0.5, -2, 4, 9, 4, paint(SKIN, 1, veins=2))
    shin = m.part(f'{side}_shin', f'{side}_thigh', (0, 8, 0))
    put(shin, -1.5, -0.5, -1.5, 3, 9, 3, paint(SKIN, 2, veins=1))
    foot = m.part(f'{side}_foot', f'{side}_shin', (0, 8, 0))
    put(foot, -2, 0, -4.5, 4, 1.5, 6.5, paint(SKIN, 3))
    for i in range(4):
        put(foot, -2 + i, 0.5, -6 + i * 0.25, 1, 1, 1.5, paint(SKIN, 4 + i), -0.05)


def nasnas():
    """NasnasModel moves the parts by their names, and hides the half he doesn't have."""
    m = FineModel()
    m.part('body', None, (0, 7, 0))
    m.part('head', 'body', (0, -16, 0))
    half(m, 1)
    half(m, -1)
    m.part('seam_trunk', 'body', (0, 0, 0))(-0.5, -17, -3.2, 1, 21, 6.5, seam, -0.2)
    m.part('seam_head', 'head', (0, 0, 0))(-0.5, -10.2, -4.8, 1, 11, 10, seam, -0.2)
    m.paint(FINE_SIZE)
    png(TEXTURES / 'entity/nasnas/nasnas.png', m.skin, FINE_SIZE * FINE, FINE_SIZE * FINE)
    png(TEXTURES / 'entity/nasnas/nasnas_glow.png', m.glow, FINE_SIZE * FINE, FINE_SIZE * FINE)
    # His shadow in his shape: only the eye gives it away, and what glows in the cut.
    pale = {place: DISGUISE.get(color, color) for place, color in m.glow.items()}
    png(TEXTURES / 'entity/nasnas/disguise_glow.png', pale, FINE_SIZE * FINE, FINE_SIZE * FINE)
    (CODE / 'NasnasGeometry.java').write_text(java(m.parts, FINE_SIZE, 'NasnasGeometry', "The Nasnas'", 'build_nasnas.py')
                                              .replace('dodo.entity.client;', 'dodo.iram.client;'), encoding='utf-8', newline='\n')
    print('the Nasnas:', sum(len(p['boxes']) for p in m.parts), 'boxes')


# The pictures

def limb_distance(x, y, points):
    """How far a place is from a bent line, and how far along it that is from 0 to 1."""
    best = 1e9, 0
    for n, ((ax, ay), (bx, by)) in enumerate(zip(points, points[1:])):
        t = max(0, min(1, ((x - ax) * (bx - ax) + (y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2)))
        best = min(best, (math.hypot(x - ax - t * (bx - ax), y - ay - t * (by - ay)), (n + t) / (len(points) - 1)))
    return best


def hand_picture():
    """His hand in front of the sleeper's eyes, 128 pixels wide, with gaps between the fingers to look through."""
    size, pixels = 128, {}
    # Bent lines from the palm to the tip, half their width at the start and at the end. Later ones lie on top.
    fingers = [([(94, 104), (112, 84), (118, 60)], 8, 5), ([(46, 78), (35, 48), (24, 20)], 7, 4.5), ([(57, 74), (52, 38), (47, 4)], 7.5, 5),
               ([(71, 74), (73, 36), (76, 3)], 7.5, 5), ([(84, 78), (93, 46), (101, 20)], 7, 4.5)]
    for y in range(size):
        for x in range(size):
            found = None
            half = 26 if y < 112 else 17
            if 72 < y and abs(x - 65) < half - 1.5 * noise('side', x > 65, y // 3):
                found = 1 - abs(x - 65) / half, 'palm'
            for n, (points, start, end) in enumerate(fingers):
                away, along = limb_distance(x, y, points)
                wide = start + (end - start) * along - 1.4 * noise('fray', n, y // 3, x > points[1][0])
                if away < wide:
                    found = 1 - away / wide, n
            if found:
                inside, what = found
                n = noise('skin', what, x // 3, y // 6)
                color = SHADOW[int(noise('skin', x // 2, y // 2) * 4)]
                if inside < 0.22 and n > 0.25:
                    color = RIM if n > 0.7 else EDGE
                elif n > 0.8:
                    color = (56, 48, 86)
                elif what != 'palm' and int(y + what * 5) % 24 < 2:
                    color = SHADOW[2]
                pixels[x, y] = color
    png(TEXTURES / 'gui/jathoom_hand.png', pixels, size, size)


def glow_picture():
    """White, so that the game can give it any color."""
    size = 64
    pixels = {(x, y): (255, 255, 255, round(255 * max(0, 1 - math.hypot(x - 31.5, y - 31.5) / 32) ** 1.7)) for x in range(size) for y in range(size)}
    png(TEXTURES / 'gui/jathoom_glow.png', pixels, size, size)


def hole_picture():
    size, pixels = 64, {}
    for y in range(size):
        for x in range(size):
            away = math.hypot(x - 31.5, y - 31.5)
            angle = math.atan2(y - 31.5, x - 31.5)
            edge = 26 + 1.8 * math.sin(angle * 5) + 1.4 * math.sin(angle * 11 + 2) + 2 * noise('edge', int(angle * 12))
            if away < edge - 3:
                pixels[x, y] = (4, 3, 8)
            elif away < edge:
                pixels[x, y] = ((112, 92, 210), (150, 130, 240), (84, 70, 170))[int(noise(x, y) * 3)]
            elif away < edge + 3 and noise('spark', x, y) > 0.7:
                pixels[x, y] = (74, 60, 150)
    png(TEXTURES / 'entity/nasnas/hole.png', pixels, size, size)


def aura_picture(name, dark, light):
    """Four flames of 16 by 64 pixels beside each other, each a bit different."""
    pixels = {}
    for n in range(4):
        for y in range(64):
            up = 1 - (y + 0.5) / 64
            middle = 8 + 2.5 * math.sin(up * 6 + n * 1.7) * up
            half = 7.5 * (1 - up ** 2.2) * (0.82 + 0.25 * noise('wide', n, y // 5))
            for x in range(16):
                away = abs(x + 0.5 - middle) / max(half, 0.1)
                if away < 1 and noise('gap', n, x, y // 6) > 0.08 + 0.4 * up * away + 0.2 * up:
                    bright = noise('bright', n, x, y // 9)
                    color = mix(dark, light, min(1, bright * (1 - up) * 0.9 + 0.15 * (1 - away)))
                    pixels[n * 16 + x, y] = (*color, round(215 * (1 - up) ** 0.8 * (1 - 0.4 * away)))
    png(TEXTURES / f'entity/nasnas/{name}.png', pixels, 64, 64)


if __name__ == '__main__':
    build()
    nasnas()
    hand_picture()
    glow_picture()
    hole_picture()
    aura_picture('aura', (48, 38, 100), (142, 116, 236))
    aura_picture('aura_fire', (120, 34, 14), (255, 168, 58))
