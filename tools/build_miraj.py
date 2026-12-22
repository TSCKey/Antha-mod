"""Shapes and paints Al-Mi'raj as the hare and as the beast, what is left of him, and the burrow he sits on.

Run it from the project folder after changing something:  python tools/build_miraj.py
It writes MirajGeometry.java, MirajHareGeometry.java and the textures.
"""
import math
from pathlib import Path

from model_maker import CLEAR, java, mix, noise, pack, paint_box, png, shade

TEXTURES = Path('common/src/main/resources/assets/antha/textures')
CODE = Path('common/src/main/java/net/tsckey/dodo/entity/client')
SIZE = 256
HARE_SIZE = 64

GOLDEN = (204, 158, 88)
PALE = (232, 206, 156)
BLACK = (36, 30, 34)
FLESH = (150, 86, 74)
GOLD = (226, 170, 58)
AMBER = (255, 176, 40)
BONE = (214, 203, 176)
END_STONE = (219, 222, 158)


# Materials. See build_slayed.py for what they take and return.

def spot(p):
    return tuple(map(math.floor, p))


def spotted(i, j, seed, size=4.0, amount=0.42):
    """Whether this pixel of a side is inside one of the black spots."""
    column, row = math.floor(i / size), math.floor(j / size)
    for a in range(column - 1, column + 2):
        for b in range(row - 1, row + 2):
            if noise(seed, 'has', a, b) < amount:
                middle = (a + 0.25 + 0.5 * noise(seed, 'x', a, b)) * size, (b + 0.25 + 0.5 * noise(seed, 'y', a, b)) * size
                if math.dist((i, j), middle) < size * (0.2 + 0.24 * noise(seed, 'size', a, b)):
                    return True
    return False


def hide(seed='', dark=0.0, light=GOLDEN, spots=4.0, amount=0.7):
    """Golden and spotted, with a paler belly."""
    def paint(side, i, j, p, size):
        color = shade(light, 0.9 + 0.12 * noise('hair', seed, *spot(p)) - dark)
        if side == 'bottom':
            color = mix(color, PALE, 0.4)
        if spotted(i, j, (seed, side), spots, amount):
            color = shade(BLACK, 0.9 + 0.35 * noise('spot', seed, *spot(p)))
        return color, None
    return paint


def scarred(paint, *scars):
    """Scars are (side, x, y, length, slope) in pixels of that side."""
    def scar(side, i, j, p, size):
        for where, x, y, length, slope in scars:
            if side == where and 0 <= i - x < length:
                off = abs(j - (y + (i - x) * slope))
                if off < 0.6:
                    return shade(FLESH, 0.75 + 0.3 * noise('scar', i, j)), None
                if off < 1.4 and noise('edge', i, j) > 0.4:
                    return shade((112, 76, 52), 1.0), None
        return paint(side, i, j, p, size)
    return scar


def ribcage(side, i, j, p, size):
    """The skin hangs between his ribs."""
    x, y, z = p
    color, _ = hide('chest', amount=0.0 if side in ('right', 'left') else 0.7)(side, i, j, p, size)
    if side in ('right', 'left') and 2 < y < size[1] - 1:
        along = (z + y * 0.35) % 3
        if along < 1:
            return shade(mix(color, (74, 44, 34), 0.75), 0.9), None
        if along < 2:
            return shade(mix(color, PALE, 0.35), 1.04), None
    return color, None


def limb(seed, length, start=0.45):
    """His legs get black towards the ground."""
    def paint(side, i, j, p, size):
        color, _ = hide(seed)(side, i, j, p, size)
        down = p[1] / length + 0.2 * noise('sock', seed, *spot(p))
        return mix(color, BLACK, min(1, max(0, down - start) * 1.6)), None
    return paint


def dark(seed):
    def paint(side, i, j, p, size):
        return shade(BLACK, 0.85 + 0.4 * noise('dark', seed, *spot(p))), None
    return paint


def hair(side, i, j, p, size):
    return shade(mix(BLACK, (92, 66, 44), min(1, p[1] / size[1])), 0.85 + 0.3 * noise('mane', *spot(p))), None


def claw(side, i, j, p, size):
    return shade((206, 188, 150), 0.7 + 0.3 * noise('claw', *spot(p))), None


def tooth(side, i, j, p, size):
    return shade((236, 218, 160), 0.8 + 0.2 * noise('tooth', *spot(p))), None


EYE = ("bbb....",
       ".bbbb..",
       "bAAAbb.",
       "bbAKAb.",
       ".bbbb..",
       "..b....")


def face(side, i, j, p, size):
    """Narrow amber eyes under a black brow. They also look around the corner to the front."""
    x, y, z = p
    if side in ('right', 'left') and j < len(EYE):
        key = EYE[j][int(z)] if z < 7 else '.'
        if key == 'A':
            return AMBER, AMBER
        if key == 'K':
            return (40, 10, 6), None
        if key == 'b':
            return shade(BLACK, 0.9 + 0.3 * noise('socket', i, j)), None
    if side == 'front':
        if j == 2 and i in (0, 6):
            return AMBER, AMBER
        if j < 5 and (i < 2 or i > 4) or j < 2:
            return shade(BLACK, 0.9 + 0.3 * noise('brow', i, j)), None
    return hide('head', amount=0.4)(side, i, j, p, size)


def muzzle(side, i, j, p, size):
    if side == 'front' and j == 0 and i in (1, 2) or side == 'top' and p[2] < 1 and i in (1, 2):
        return shade((70, 34, 34), 1.0), None
    if side in ('front', 'right', 'left') and j == 3:
        return shade((74, 28, 28), 0.9 + 0.2 * noise('lip', i)), None
    if side == 'bottom':
        return shade((116, 34, 34), 0.8 + 0.3 * noise('gum', i, j)), None
    return shade(mix(GOLDEN, PALE, 0.45), 0.86 + 0.16 * noise('muzzle', *spot(p))), None


def jaw(side, i, j, p, size):
    if side == 'top':
        return shade((130, 34, 38), 0.75 + 0.4 * noise('tongue', i // 2, j)), None
    return shade(mix(GOLDEN, PALE, 0.35), 0.8 + 0.16 * noise('jaw', *spot(p))), None


def ear(seed, torn=True):
    def paint(side, i, j, p, size):
        x, y, z = spot(p)
        if torn and size[1] > 6:
            # Bites out of the edge, and a ragged tip.
            if y < 4 * noise(seed, 'tip', x) - 0.5 or (x == size[0] - 1 and y in (4, 5, 6, 9)) or (x == 0 and y == 7):
                return CLEAR, None
        if side == 'front' and 0 < i < size[0] - 1:
            return shade((168, 104, 84), 0.8 + 0.25 * noise('ear', i, j)), None
        return mix(hide(seed)(side, i, j, p, size)[0], BLACK, max(0, 0.75 - y / size[1] * 1.6)), None
    return paint


def spiral(base):
    """Black, with a lighter ridge that climbs around it. Every piece of the horn starts higher up."""
    def paint(side, i, j, p, size):
        around = {'front': i, 'left': size[0] + i, 'back': 2 * size[0] + i, 'right': 3 * size[0] + i}.get(side, 0)
        ridge = (around + (j + base) * 2) % 5 < 1.5
        return shade((92, 80, 88) if ridge else (30, 25, 32), 0.85 + 0.3 * noise('horn', base, around, j)), None
    return paint


def ring(side, i, j, p, size):
    return shade(GOLD, (1.15 if j == 0 else 0.8) + 0.2 * noise('ring', side, i, j)), None


def bone(side, i, j, p, size):
    return shade(BONE, 0.78 + 0.24 * noise('bone', *spot(p))), None


def eye(side, i, j, p, size):
    x, y = i + 0.5 - 2, j + 0.5 - 2
    if side == 'front' and abs(x) < 1 and abs(y) < 2:
        return (36, 14, 8), None
    color = shade(AMBER, 1.15 - 0.12 * math.hypot(x, y) + 0.1 * noise('ball', side, i, j))
    return color, shade(color, 0.9)


def soil(seed):
    """End stone pushed up from below, with dark cracks."""
    def paint(side, i, j, p, size):
        x, y, z = p
        crack = abs(math.sin(x * 0.9 + noise(seed) * 7) * 2 + math.cos(z * 0.8) * 2 + y * 0.6 - 1.2)
        if crack < 0.55:
            return shade((62, 56, 44), 0.8 + 0.4 * noise('gap', *spot(p))), None
        return shade(END_STONE, 0.78 + 0.25 * noise('stone', seed, *(n // 2 for n in spot(p)))), None
    return paint


def cracks(side, i, j, p, size):
    """Drawn over everything else while he grows and when he bursts."""
    x, y, z = p
    line = min(abs(math.sin(x * 0.7 + y * 0.45) * 3 + math.sin(z * 0.55 - y * 0.3) * 3 - 1), abs(math.sin(y * 0.6 - z * 0.4 + 2) * 3 + math.cos(x * 0.8) * 2.5 + 0.5))
    if line < 0.5:
        return (255, 226, 130)
    return (214, 118, 22) if line < 0.95 else None


class Model:
    def __init__(self):
        self.parts = []

    def part(self, name, parent, pivot, turn=(0, 0, 0)):
        made = {'name': name, 'parent': parent, 'pivot': pivot, 'turn': turn, 'boxes': []}
        self.parts.append(made)

        def box(x, y, z, w, h, d, paint, grow=0.0):
            made['boxes'].append({'at': (x, y, z), 'size': (w, h, d), 'paint': paint, 'grow': grow})
        return box

    def paint(self, size):
        boxes = [b for made in self.parts for b in made['boxes']]
        pack(boxes, size)
        self.skin, self.glow, self.cracks = {}, {}, {}
        for b in boxes:
            paint_box(*b['uv'], b['size'], b['paint'], self.skin, self.glow)
            # Only its second color is wanted here.
            paint_box(*b['uv'], b['size'], lambda *place: ((0, 0, 0), cracks(*place)), {}, self.cracks)
        self.cracks = {place: color for place, color in self.cracks.items() if place in self.skin}


def mirrored(s):
    """Places boxes on his left side for 1, or their mirror image on his right for -1."""
    def put(box, x, y, z, w, h, d, paint, grow=0.0):
        box(x if s > 0 else -x - w, y, z, w, h, d, paint, grow)
    return put


def horn(m, name, parent, pivot, turn, segments):
    """A gold ring and pieces that turn a little further each, which makes the spiral."""
    m.part(name, parent, pivot, turn)(-2.5, -2, -2.5, 5, 2, 5, ring, 0.15)
    above = name
    y = -1.5
    for n, (width, height, grow) in enumerate(segments):
        piece = f'{name}{n}'
        m.part(piece, above, (0, y, 0), (0, 0.42, 0))(-width / 2, -height, -width / 2, width, height, width, spiral(n * 2), grow)
        above, y = piece, -height + 0.4


HORN = [(4, 3, 0), (4, 3, -0.35), (3, 3, -0.05), (3, 3, -0.35), (2, 3, 0), (2, 3, -0.3), (1, 3, 0.0)]


def beast():
    """MirajModel moves the parts by their names."""
    m = Model()
    part = m.part
    part('body', None, (0, 24, 0))
    chest = part('chest', 'body', (0, -21, -6))
    chest(-4.5, -7, -7, 9, 14, 13, scarred(ribcage, ('left', 2, 3, 9, 0.7), ('right', 3, 9, 7, -0.8), ('top', 2, 4, 6, 0.6)))
    for n, z in enumerate((-5, -2, 1, 4)):
        part(f'spine{n}', 'chest', (0, -6.5, z), (-0.5, 0, 0))(-0.5, (-4, -5, -4, -3)[n], -0.5, 1, 5, 1, hair)
        chest(-1, -8, z - 0.5, 2, 1, 2, hide('knob', 0.1))

    waist = part('waist', 'chest', (0, -3, 5), (0.2, 0, 0))
    waist(-3.5, -3, 0, 7, 8, 9, hide('waist', 0.05))
    for z in (2, 5):
        waist(-1, -4, z, 2, 1, 2, hide('knob', 0.1))
    haunch = part('haunch', 'waist', (0, 0, 8), (-0.45, 0, 0))
    haunch(-4.5, -4, -1, 9, 12, 11, scarred(hide('haunch'), ('left', 3, 2, 5, 0.9)))
    tail = part('tail', 'haunch', (0, -1, 9.5), (0.7, 0, 0))
    tail(-2, -2, 0, 4, 4, 5, hide('tail', 0, PALE, amount=0.15))

    neck = part('neck', 'chest', (0, -3.5, -5.5), (-0.55, 0, 0))
    neck(-2.5, -3.5, -8, 5, 7, 9, scarred(hide('neck'), ('left', 1, 2, 5, 0.6)))
    for n, z in enumerate((-6, -3.5, -1)):
        part(f'mane{n}', 'neck', (0, -3, z), (-0.6, 0, 0))(-1, (-4, -5, -5)[n], -0.5, 2, 5, 1, hair)
    head = part('head', 'neck', (0, -1.5, -7), (0.8, 0, 0))
    head(-3.5, -5, -7, 7, 7, 8, face)
    head(-2, -2, -12, 4, 4, 5, muzzle)
    head(-1, 1.7, -11.8, 2, 4, 1, tooth, -0.1)
    for x in (-2, 1):
        head(x, 1.8, -9.5, 1, 2, 1, tooth, -0.15)
    under = part('jaw', 'head', (0, 2, -2), (0.12, 0, 0))
    under(-2, 0, -9, 4, 2, 9, jaw)
    under(-1, -2, -9, 2, 2, 1, tooth, -0.1)
    horn(m, 'horn', 'head', (0, -4.6, -4), (0.55, 0, 0), HORN)

    for side, s in (('right', -1), ('left', 1)):
        put = mirrored(s)
        put(part(f'{side}_ear', 'head', (s * 2, -4.2, -0.2), (-1.6, s * 0.2, s * 0.22)), -1.5, -14, -0.5, 3, 14, 1, ear(side))

        thigh = part(f'{side}_thigh', 'haunch', (s * 4.4, 4.6, 4), (-0.3, 0, 0))
        put(thigh, -2, -3, -5, 4, 14, 9, hide(side + 'thigh'))
        shin = part(f'{side}_shin', f'{side}_thigh', (s * 0.2, 9.5, -2), (1.15, 0, 0))
        put(shin, -1.5, -1, -1.5, 3, 16, 3, limb(side + 'shin', 16))
        foot = part(f'{side}_foot', f'{side}_shin', (0, 13.8, 0), (-0.6, 0, 0))
        put(foot, -1.5, -1.5, -11, 3, 3, 13, dark('foot'), -0.05)
        for toe in (-1.4, 0.4):
            put(foot, toe, 0, -13, 1, 1, 3, claw)

        arm = part(f'{side}_arm', 'chest', (s * 4, 3.5, -4), (0.35, 0, 0))
        put(arm, -1.5, -2, -2, 3, 11, 4, hide(side + 'arm'))
        wrist = part(f'{side}_wrist', f'{side}_arm', (0, 8, 0), (-0.65, 0, 0))
        put(wrist, -1, -1, -1.5, 2, 11, 3, limb(side + 'wrist', 11, 0.3), 0.1)
        paw = part(f'{side}_paw', f'{side}_wrist', (0, 9, 0), (0.3, 0, 0))
        put(paw, -1.5, -1, -4, 3, 2, 5, dark('paw'))
        for toe in (-1.4, 0.4):
            put(paw, toe, 0, -5.5, 1, 1, 2, claw)

    # What moves over the ground while he digs.
    mound = part('mound', None, (0, 24, 0))
    mound(-8, -2, -8, 16, 3, 16, soil('low'))
    mound(-5, -4, -5, 10, 3, 10, soil('high'))
    for n, (x, z, lean, turn) in enumerate(((-5, -4, 0.5, 0.6), (4, -6, 0.6, -0.4), (5, 4, -0.5, 0.5), (-4, 5, -0.6, -0.7), (0, 0, 0.2, 0.3))):
        part(f'shard{n}', 'mound', (x, -2, z), (lean, turn, 0.2))(-3, -5, -1.5, 6, 6, 3, soil(n))

    # What is left of him. BossBodyRenderer lays every part down on its own.
    loose = part('loose_hide', None, (0, 24, 0))
    loose(-7, -1, -6, 14, 1, 12, hide('hide'))
    loose(-4, -2, -4, 9, 1, 8, hide('fold', 0.08))
    loose(-6, -3, -5, 5, 2, 5, hide('roll', 0.12))
    loose = part('loose_ribs', None, (0, 24, 0))
    loose(-1, -2, -7, 2, 2, 14, bone)
    for z, height in ((-6, 5), (-3, 7), (0, 7), (3, 6), (6, 4)):
        for x in (-5, 1):
            loose(x, -2, z - 0.5, 4, 1, 1, bone)
        for x in (-6, 5):
            loose(x, -1 - height, z - 0.5, 1, height, 1, bone)
        loose(-5, -1.5 - height, z - 0.5, 2, 1, 1, bone)
        loose(3, -1.5 - height, z - 0.5, 2, 1, 1, bone)
    part('loose_eye', None, (0, 24, 0))(-2, -4, -2, 4, 4, 4, eye)
    part('loose_ear', None, (0, 24, 0))(-1.5, -14, -0.5, 3, 14, 1, ear('loose'))
    loose = part('loose_leg', None, (0, 24, 0))
    loose(-2, -5, -9, 4, 5, 10, hide('leg'))
    loose(-1.5, -4, 0, 3, 3, 9, hide('shank', 0.1))
    loose(-1.5, -9, 7, 3, 9, 3, dark('loose'))
    horn(m, 'loose_horn', None, (0, 24, 0), (0.12, 0, 0.1), HORN)
    m.paint(SIZE)
    return m


def hare():
    m = Model()
    part = m.part

    def coat(seed):
        return hide(seed, light=(224, 178, 92), spots=2.6, amount=0.6)

    def small_face(side, i, j, p, size):
        if side in ('right', 'left') and spot(p)[1:] in ((1, 1), (1, 2)):
            return (28, 16, 12) if spot(p)[2] == 1 else (116, 70, 24), None
        if side == 'front' and i == 2 and j == 2:
            return (214, 128, 118), None
        return hide('face', light=(224, 178, 92), amount=0.6 if side == 'top' else 0.0)(side, i, j, p, size)

    part('body', None, (0, 24, 0))
    torso = part('torso', 'body', (0, -4, 3), (-0.42, 0, 0))
    torso(-3, -3, -7, 6, 6, 10, coat('torso'))
    part('tail', 'torso', (0, -1, 2.5), (0.5, 0, 0))(-1.5, -1.5, 0, 3, 3, 2, hide('tail', light=PALE, amount=0.0))
    # Not on his tilted torso, so that he can look around without the rest of him moving.
    head = part('head', 'body', (0, -8, -2.6))
    head(-2.5, -4, -5, 5, 4, 5, small_face)
    part('nose', 'head', (0, -1.6, -5))(-0.5, -0.5, -0.6, 1, 1, 1, lambda *place: ((206, 112, 104), None), -0.1)
    part('horn', 'head', (0, -4, -3.6), (0.5, 0, 0))(-0.5, -2, -0.5, 1, 2, 1, spiral(0), 0.15)
    part('horn_middle', 'horn', (0, -2, 0), (0, 0.7, 0))(-0.5, -2, -0.5, 1, 2, 1, spiral(2), -0.02)
    part('horn_tip', 'horn_middle', (0, -1.9, 0), (0, 0.7, 0))(-0.5, -2, -0.5, 1, 2, 1, spiral(4), -0.2)
    for side, s in (('right', -1), ('left', 1)):
        put = mirrored(s)
        put(part(f'{side}_ear', 'head', (s * 1.2, -3.8, -0.6), (-0.15, -s * 0.2, s * 0.08)), -1, -6, -0.5, 2, 6, 1, ear(side, torn=False))
        put(part(f'{side}_haunch', 'body', (s * 2.6, -3, 3), (0, 0, 0)), -1, -2.5, -2.5, 2, 5, 5, coat(side + 'haunch'))
        put(part(f'{side}_foot', 'body', (s * 2.6, -1, 2)), -1, 0, -4, 2, 1, 6, hide('foot', light=PALE, amount=0.0))
        put(part(f'{side}_paw', 'body', (s * 1.6, -6, -3), (-0.05, 0, 0)), -1, 0, -1, 2, 6, 2, coat(side + 'paw'))
    m.paint(HARE_SIZE)
    return m


def burrow():
    """The block under the hare: end stone around a hole, with the marks of claws."""
    top, side = {}, {}
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            stone = shade(END_STONE, 0.84 + 0.2 * noise('burrow', x // 2, y // 2) + 0.06 * noise(x, y))
            scratch = r < 7.6 and abs(math.sin(math.atan2(y - 7.5, x - 7.5) * 5 + r * 0.25)) < 0.24
            top[x, y] = shade((44, 36, 38), 0.8 + 0.4 * noise('hole', x, y)) if r < 3.6 else shade((128, 116, 80), 1.0) if r < 4.6 or scratch else stone
            side[x, y] = stone if y < 11 or noise('low', x // 2) * 4 + 9 > y else shade(stone, 0.86)
    png(TEXTURES / 'block/miraj_burrow.png', top, 16, 16)
    png(TEXTURES / 'block/miraj_burrow_side.png', side, 16, 16)


if __name__ == '__main__':
    script = 'build_miraj.py'
    big, small = beast(), hare()
    for name, pixels in (('miraj', big.skin), ('miraj_glow', big.glow), ('miraj_cracks', big.cracks)):
        png(TEXTURES / f'entity/miraj/{name}.png', pixels, SIZE, SIZE)
    png(TEXTURES / 'entity/miraj/hare.png', small.skin, HARE_SIZE, HARE_SIZE)
    (CODE / 'MirajGeometry.java').write_text(java(big.parts, SIZE, 'MirajGeometry', "Al-Mi'raj's", script), encoding='utf-8', newline='\n')
    (CODE / 'MirajHareGeometry.java').write_text(java(small.parts, HARE_SIZE, 'MirajHareGeometry', "The hare's", script), encoding='utf-8', newline='\n')
    burrow()
    for m in (big, small):
        print(len(m.parts), 'parts,', sum(len(made['boxes']) for made in m.parts), 'boxes')
