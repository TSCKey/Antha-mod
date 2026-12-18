"""Shapes and paints Kalkabot with his shell, and the textures of his toxin and his nest block.

Run it from the project folder after changing something:  python tools/build_kalkabot.py
It writes KalkabotGeometry.java and the textures. His spawn are the same model, only smaller.
"""
import math
from pathlib import Path

from model_maker import java, mix, noise, pack, paint_box, png, shade

TEXTURES = Path('common/src/main/resources/assets/antha/textures')
GEOMETRY = Path('common/src/main/java/net/tsckey/dodo/entity/client/KalkabotGeometry.java')
SIZE = 256

PALE = (224, 217, 203)
CLAW = (58, 46, 42)
SKIN = (176, 142, 122)
TOXIN = (116, 214, 40)
GLOW = 0.55


# Materials. See build_slayed.py for what they take and return.

def spot(p):
    return map(math.floor, p)


def hide(seed='', dark=0.0):
    """Pale and dirty, in soft blotches."""
    def paint(side, i, j, p, size):
        x, y, z = spot(p)
        blotch = noise(seed, x // 3, (y + x // 3 % 2) // 3, z // 3)
        color = mix(PALE, (178, 164, 148), max(0, blotch - 0.55) * 1.5)
        return shade(color, 0.9 + 0.08 * noise('hair', seed, x, y, z) + 0.05 * blotch - dark), None
    return paint


def limb(seed, length, axis):
    """His legs get darker towards the claws."""
    def paint(side, i, j, p, size):
        along = p[axis] / length
        color, _ = hide(seed)(side, i, j, p, size)
        return mix(color, (134, 112, 98), max(0, along - 0.7)), None
    return paint


def claw(side, i, j, p, size):
    return shade(CLAW, 0.8 + 0.4 * noise('claw', *spot(p))), None


def spine(side, i, j, p, size):
    """Stiff hairs, lighter where they leave the skin."""
    return shade(mix((128, 108, 94), CLAW, min(1, (size[1] - p[1]) / 3)), 0.85 + 0.3 * noise('spine', *spot(p))), None


EYES = '''
.r......r.
..r....r..
..........
rR......Rr
.RR....RR.
..........
..........
..........
..........
'''.split()
NOSE = ('kkkk', 'kKKk', '.kk.')
RED = {'r': (206, 24, 20), 'R': (255, 62, 44)}


def face(side, i, j, p, size):
    key = EYES[j][i] if side == 'front' else '.'
    return (RED[key], shade(RED[key], 0.8)) if key in RED else hide('head')(side, i, j, p, size)


def snout(side, i, j, p, size):
    if side == 'front' and j < 3 and 1 <= i <= 4 and NOSE[j][i - 1] != '.':
        return ((22, 18, 20) if NOSE[j][i - 1] == 'k' else (48, 42, 46)), None
    if side == 'bottom':
        return shade((112, 38, 40), 0.8 + 0.3 * noise('gum', i, j)), None
    return shade(mix(PALE, SKIN, 0.55), 0.88 + 0.16 * noise('snout', *spot(p))), None


def tooth(side, i, j, p, size):
    return shade((232, 216, 164), 0.82 + 0.18 * noise('tooth', *spot(p))), None


def jaw_inside(side, i, j, p, size):
    if side == 'top':
        return shade((134, 34, 40), 0.75 + 0.4 * noise('tongue', i // 2, j)), None
    return shade(mix(PALE, SKIN, 0.4), 0.82 + 0.16 * noise('jaw', *spot(p))), None


def ear(side, i, j, p, size):
    if side == 'front' and 0 < i < size[0] - 1 and j > 0:
        return shade(SKIN, 0.8 + 0.2 * noise('ear', i, j)), None
    return hide('ear')(side, i, j, p, size)


def pincer(side, i, j, p, size):
    return shade(mix(SKIN, CLAW, max(0.0, p[1] / size[1] - 0.2)), 0.85 + 0.25 * noise('pincer', *spot(p))), None


def drool(side, i, j, p, size):
    color = shade(TOXIN, 0.85 + 0.3 * noise('drool', *spot(p)))
    return color, shade(color, GLOW)


def cocoon(seed):
    """Wound up in web, with toxin shining through the cracks."""
    def paint(side, i, j, p, size):
        x, y, z = spot(p)
        u = x + z
        strand = (u + 2 * y) % 7 == 0 or (u - 2 * y) % 9 == 0
        crack = abs(math.sin(u * 0.45 + noise(seed) * 9) * 3.2 + math.sin(u * 1.3) * 1.2 + size[1] * 0.45 - y)
        if crack < 0.8 and noise('gap', seed, u // 4) > 0.25:
            color = shade(TOXIN, 0.8 + 0.35 * noise('light', u, y))
            return color, shade(color, GLOW)
        if crack < 1.7:
            return shade((74, 76, 62), 0.8 + 0.4 * noise('edge', u, y)), None
        return shade((232, 232, 226) if strand else (190, 188, 178), 0.88 + 0.12 * noise('web', seed, u // 2, y // 2)), None
    return paint


# The model. KalkabotModel moves the parts by their names.
parts = []


def part(name, parent, pivot, turn=(0, 0, 0)):
    made = {'name': name, 'parent': parent, 'pivot': pivot, 'turn': turn, 'boxes': []}
    parts.append(made)

    def box(x, y, z, w, h, d, paint, grow=0.0):
        made['boxes'].append({'at': (x, y, z), 'size': (w, h, d), 'paint': paint, 'grow': grow})
    return box


def hairs(name, parent, pivot, tilt, spots):
    made = part(name, parent, pivot, (tilt, 0, 0))
    for x, z, height in spots:
        made(x - 0.5, -height, z, 1, height + 1, 1, spine)


part('body', None, (0, 24, 0))

chest = part('chest', 'body', (0, -14, 0))
chest(-6, -6, -8, 12, 11, 14, hide('chest'))
hairs('chest_hair', 'chest', (0, -6, -4), -0.45, [(-4, 0, 4), (-1, 1, 6), (2, 0, 5), (4, 2, 4)])
hairs('chest_hair_back', 'chest', (0, -6, 2), -0.5, [(-4, 1, 5), (-2, -1, 6), (1, 1, 7), (4, 0, 5)])

abdomen = part('abdomen', 'chest', (0, -2, 5), (0.32, 0, 0))
abdomen(-7, -7, 0, 14, 13, 13, hide('abdomen'))
hairs('abdomen_hair', 'abdomen', (0, -7, 5), -0.55, [(-5, -1, 4), (-2, 1, 6), (1, -1, 7), (4, 1, 5)])
rear = part('rear', 'abdomen', (0, -1, 12), (0.2, 0, 0))
rear(-5.5, -6, 0, 11, 11, 8, hide('rear', 0.03))
hairs('rear_hair', 'rear', (0, -6, 3), -0.7, [(-4, 0, 5), (-1, 2, 7), (2, 0, 6), (4, 2, 5)])

head = part('head', 'chest', (0, -1, -7))
head(-5, -6, -8, 10, 9, 8, face)
head(-3, -1, -13, 6, 4, 5, snout)
for x, z, height in ((-3, -13, 3), (2, -13, 3), (-1, -13, 1), (0, -13, 2), (-3, -11, 2), (2, -11, 2), (-3, -9, 1), (2, -9, 1)):
    head(x, 3, z, 1, height, 1, tooth, -0.1)
jaw = part('jaw', 'head', (0, 3, -4), (0.62, 0, 0))
jaw(-3, 0, -8, 6, 2, 8, jaw_inside)
for x, z, height in ((-3, -8, 2), (2, -8, 3), (-1, -8, 1), (1, -8, 1), (-3, -6, 2), (2, -6, 1), (-3, -4, 1), (2, -4, 2)):
    jaw(x, -height, z, 1, height, 1, tooth, -0.1)
for x, z, height in ((-2.5, -7.5, 5), (0.5, -8, 3), (1.8, -6, 7)):
    jaw(x, 2, z, 1, height, 1, drool, -0.2)

for side, s in (('right', -1), ('left', 1)):
    def put(box, x, y, z, w, h, d, paint, grow=0.0):
        """Places a box on his left side, or its mirror image on his right."""
        box(x if s > 0 else -x - w, y, z, w, h, d, paint, grow)

    put(part(f'{side}_ear', 'head', (s * 3.2, -5.5, -3), (0, -s * 0.25, s * 0.3)), -1.5, -4, -1, 4, 5, 1, ear)
    pincer1 = part(f'{side}_pincer', 'head', (s * 4.6, 2, -6), (-0.5, 0, -s * 0.5))
    put(pincer1, -1, -1, -1, 2, 7, 2, pincer)
    pincer2 = part(f'{side}_pincer_tip', f'{side}_pincer', (0, 5.5, 0), (-0.35, 0, s * 0.95))
    put(pincer2, -0.5, 0, -0.5, 1, 6, 1, claw, 0.15)

    for leg, (z, turn, upper, lower) in enumerate(((-6, 0.75, 16, 25), (-2.5, 0.28, 18, 27), (1, -0.2, 18, 27), (4, -0.7, 17, 26))):
        name = f'{side}_%s{leg}'
        # The knee bends as far as it takes for the paw to stand on the ground.
        lift = 0.62
        bend = lift + math.asin((11.5 + (upper - 2) * math.sin(lift)) / (lower - 1.5))
        part(name % 'hip', 'chest', (s * 5.5, 1, z), (0, s * turn, 0))
        thigh = part(name % 'thigh', name % 'hip', (0, 0, 0), (0, 0, -s * lift))
        put(thigh, -1, -2, -2, upper, 4, 4, limb(f'thigh{leg}', 40, 0))
        shin = part(name % 'shin', name % 'thigh', (s * (upper - 2), 0, 0), (0, 0, s * bend))
        put(shin, -1, -1.5, -1.5, lower, 3, 3, limb(f'shin{leg}', lower, 0))
        paw = part(name % 'paw', name % 'shin', (s * (lower - 1.5), 0, 0), (0, 0, s * (lift - bend)))
        put(paw, -2, -1.5, -3, 5, 3, 5, hide(f'paw{leg}', 0.08))
        for toe in range(3):
            put(paw, -2 + toe * 2, -0.5, -6, 1, 2, 4, claw, 0.1)

# The shell: four sides that lean together and a lid, so that they can fall apart.
for name, x, z, turn in (('front', 0, -15, 0), ('back', 0, 15, math.pi), ('right', -15, 0, math.pi / 2), ('left', 15, 0, -math.pi / 2)):
    part(f'shell_{name}', None, (x, 24, z), (0, turn, 0))
    side = part(f'shell_{name}_side', f'shell_{name}', (0, 0, 0), (-0.1, 0, 0))
    side(-15, -18, 0, 30, 19, 4, cocoon(name))
    top = part(f'shell_{name}_top', f'shell_{name}_side', (0, -17, 0), (-0.42, 0, 0))
    top(-12.5, -15, 0, 25, 16, 4, cocoon(name + 'top'))
lid = part('shell_lid', None, (0, -7, 0))
lid(-10, -4, -10, 20, 5, 20, cocoon('lid'))
lid(-6, -7, -6, 12, 3, 12, cocoon('knob'))


def toxin():
    image = {}
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5) + noise('blob', x // 2, y // 2) * 1.6
            if r < 7:
                image[x, y] = shade(TOXIN, 1.35 if math.hypot(x - 5.5, y - 5) < 2 else 1.0 - 0.05 * r + 0.15 * noise('toxin', x, y))
    png(TEXTURES / 'entity/kalkabot/toxin.png', image, 16, 16)


def nest_block():
    """What his shell stands on: webs around a green pit."""
    top, side = {}, {}
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7.5, y - 7.5
            r, angle = math.hypot(dx, dy), math.atan2(dy, dx)
            web = abs(math.sin(angle * 4)) * r < 0.9 or abs(r % 3.2 - 1.6) < 0.35
            top[x, y] = shade(TOXIN, 0.7 + 0.5 * noise('pit', x, y)) if r < 2.6 else shade((214, 214, 206) if web else (36, 46, 50), 0.82 + 0.3 * noise('nest', x, y))
            side[x, y] = shade((206, 206, 198) if (x + y * 2) % 7 == 0 or (x - y * 2) % 9 == 0 else (44, 50, 54), 0.8 + 0.35 * noise('nest side', x, y))
    png(TEXTURES / 'block/kalkabot_nest.png', top, 16, 16)
    png(TEXTURES / 'block/kalkabot_nest_side.png', side, 16, 16)


boxes = [b for made in parts for b in made['boxes']]
pack(boxes, SIZE)
skin, glow = {}, {}
for b in boxes:
    paint_box(*b['uv'], b['size'], b['paint'], skin, glow)

if __name__ == '__main__':
    png(TEXTURES / 'entity/kalkabot/kalkabot.png', skin, SIZE, SIZE)
    png(TEXTURES / 'entity/kalkabot/kalkabot_glow.png', glow, SIZE, SIZE)
    GEOMETRY.write_text(java(parts, SIZE, 'KalkabotGeometry', "Kalkabot's", 'build_kalkabot.py'), encoding='utf-8', newline='\n')
    toxin()
    nest_block()
    print(len(parts), 'parts,', len(boxes), 'boxes')
