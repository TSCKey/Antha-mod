"""Shapes and paints the Slain, his devil goats, the Antha Core, the Slayed Heart and the seal.

Run it from the project folder after changing something:  python tools/build_slayed.py
It writes SlayedGeometry.java and the textures. Model coordinates: x to his left, y down, z to his back.
"""
import math
import struct
import zlib
from pathlib import Path

TEXTURES = Path('common/src/main/resources/assets/antha/textures')
GEOMETRY = Path('common/src/main/java/net/tsckey/dodo/entity/client/SlayedGeometry.java')
SIZE = 128
# Every pixel of his texture is this many pixels wide in the file, so that his eye can have finer ones.
FINE = 3

CLEAR = (0, 0, 0, 0)
BONE = (214, 202, 172)


def noise(*key):
    """The same random number from 0 to 1 for the same place every time."""
    return zlib.crc32(repr(key).encode()) / 0xFFFFFFFF


def shade(color, amount):
    return tuple(max(0, min(255, round(c * amount))) for c in color[:3])


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


# Materials. Each takes the place on the box and returns a color, and a second one if it glows in the dark.
# p is the place on the box's surface from its corner, size the box, (i, j) the pixel on this side.

def fur_color(p, seed=''):
    """Dirty gray-brown, in soft blotches two pixels wide with some darker tufts."""
    x, y, z = map(math.floor, p)
    blotch = noise(seed, x // 2, (y + x // 2 % 2) // 2, z // 2)
    tuft = 0.16 if noise('tuft', seed, x, y, z) > 0.93 else 0
    return shade((155, 147, 136), 0.84 + 0.14 * blotch + 0.07 * noise(seed, x, y, z) - tuft)


def flesh_color(p, seed=''):
    x, y, z = map(math.floor, p)
    if noise('raw', seed, x // 2, y // 2, z // 2) > 0.8:
        return shade((128, 59, 50), 0.8 + 0.25 * noise('flesh', seed, x, y, z))
    n = noise('flesh', seed, x, y, z)
    return (42, 19, 16) if n < 0.35 else (84, 37, 30) if n > 0.8 else (60, 27, 22)


def fur(*wounds, seed=''):
    """His fur. Wounds are spheres (x, y, z, radius) where the skin is gone."""
    def paint(side, i, j, p, size):
        depth = max((r + 2.2 * (noise('edge', seed, *map(math.floor, p)) - 0.5) - math.dist(p, (x, y, z)) for x, y, z, r in wounds), default=-9)
        if depth > 0.6:
            return flesh_color(p, seed), None
        if depth > 0:
            return shade((92, 78, 67), 0.8 + 0.4 * noise('frayed', seed, *map(math.floor, p))), None
        return fur_color(p, seed), None
    return paint


def flesh(side, i, j, p, size):
    """The inside of his chest."""
    return flesh_color(p), None


def ribs(side, i, j, p, size):
    """Bones around a hole. Only his back still has skin."""
    if side == 'back':
        return fur((3, 3, 8, 2.4), (9, 5, 8, 2), seed='back')(side, i, j, p, size)
    if side in ('top', 'bottom'):
        return CLEAR, None
    gap = side == 'front' and 4 <= i <= 8
    if j in (1, 3, 5) and not gap:
        return shade(BONE, 0.88 + 0.12 * noise('rib', side, i, j)), None
    if side != 'front' and i in (0, 1) and side == 'right' or side == 'left' and i >= size[2] - 2:
        return fur_color(p), None
    return CLEAR, None


def iron(side, i, j, p, size):
    edge = j in (0, size[1] - 1) and side not in ('top', 'bottom')
    return shade((58, 54, 60), (1.25 if edge else 0.85) + 0.25 * noise('iron', *map(math.floor, p))), None


def horn(side, i, j, p, size):
    ring = j % 2 == 0 if side not in ('top', 'bottom') else False
    return shade((62, 56, 58), (1.15 if ring else 0.62) + 0.2 * noise('horn', side, i, j)), None


def stump(side, i, j, p, size):
    """Where his hooves were: torn off."""
    depth = p[1] + 1.8 * (noise('stump', math.floor(p[0]), math.floor(p[2])) - 0.5)
    if depth < 1.2:
        return fur_color(p), None
    x, y, z = map(math.floor, p)
    n = noise('meat', x, y // 3, z)
    return shade((168, 78, 67) if n > 0.6 else (108, 44, 37) if n > 0.3 else (50, 21, 19), 0.88 + 0.2 * noise('grain', x, y, z)), None


def shaft(side, i, j, p, size):
    along = p[2] / size[2]
    if along < 0.2:
        return (92, 34, 26), None
    return shade((92, 66, 44), 0.75 + 0.4 * noise('wood', *map(math.floor, p))), None


def blade(side, i, j, p, size):
    along = p[2] / size[2]
    if along > 0.75:
        return shade((70, 46, 30), 0.8 + 0.4 * noise('grip', *map(math.floor, p))), None
    rust = noise('rust', *map(math.floor, p))
    return ((112, 62, 40) if rust > 0.6 else (104, 100, 102) if rust > 0.25 else (74, 72, 76)), None


FACE = '''
fffffffff
fsssssssf
fsdddddsf
fdoOoOodf
fdO...odf
fdo...Odf
fso...odf
fdoOooOdf
fsdddddsf
fffffffff
ffftrtfff
ttgtttdtd
gtmtttmtd
dtmgtmmtg
dgmmmmgmm
dmmgmmmmd
'''.split()
JAW = ('tmtmtmt', 'frfffrf', 'fffrfff')
PALETTE = {'d': (44, 38, 40), 's': (112, 101, 90), 'o': (190, 92, 38), 'O': (222, 146, 70), 'c': (66, 166, 184), 'C': (112, 206, 214), 'k': (16, 38, 50), '.': (66, 166, 184),
           'm': (52, 18, 17), 'g': (98, 38, 33), 't': (222, 208, 176), 'r': (92, 42, 36)}
GLOWING = 'oOcC'
GLOW = 0.4
# The middle of his eye, the dots above, in finer pixels: cracks in the blue.
EYE = '''
cCccccCcc
ckkcCkkcc
cckkckkcC
Ccckkkccc
ccCckkkkc
kkcckkkcc
ckkcckccC
cckCccCkc
CcccCcckc
'''.split()


def drawn(rows, rest):
    def paint(side, i, j, p, size):
        key = rows[j][i] if side == 'front' else 'f'
        if key == 'f':
            return rest(side, i, j, p, size)
        return PALETTE[key], shade(PALETTE[key], GLOW) if key in GLOWING else None
    return paint


def jaw_top(side, i, j, p, size):
    if side == 'top':
        return PALETTE['t'] if i in (0, size[0] - 1) and j % 2 else PALETTE['m'], None
    return drawn(JAW, fur((5, 2, 2, 1.6), seed='jaw'))(side, i, j, p, size)


# The model. Names match Antha's, so that his animations fit.
parts = []


def part(name, parent, pivot, turn=(0, 0, 0)):
    made = {'name': name, 'parent': parent, 'pivot': pivot, 'turn': turn, 'boxes': []}
    parts.append(made)

    def box(x, y, z, w, h, d, paint, grow=0.0):
        made['boxes'].append({'at': (x, y, z), 'size': (w, h, d), 'paint': paint, 'grow': grow})
    return box


part('antha', None, (0, 24, 0))

torso = part('torso', 'antha', (0, -18, 0), (0.08, 0, 0))
torso(-5.5, -4, -4, 11, 5, 8, fur((6, 0, 0, 1.8), (5, 1, 7, 2.2), seed='hip'))
torso(-5, -12, -3, 10, 9, 6, flesh)
torso(-6.5, -11, -4.25, 13, 7, 8, ribs)
torso(-7.5, -18, -4.5, 15, 7, 9, fur((8.5, 7.5, 0, 2.2), (4, 3, 9, 3), (15, 5, 5, 2), seed='chest'))

spear = part('spear', 'torso', (-3.5, -14, 2.5), (0.75, -0.45, 0))
spear(-0.5, -0.5, 0, 1, 1, 17, shaft)
sword = part('sword', 'torso', (4.5, -8, -1.5), (-0.25, 2.3, 0.2))
sword(-0.5, -1, -2, 1, 2, 14, blade)

head = part('head', 'torso', (0, -18, -2), (-0.08, 0, 0))
head(-4.5, -16, -5.5, 9, 16, 9, drawn(FACE, fur((0, 13, 3, 2.4), (9, 8, 6, 2.2), (5, 10, 9, 3), (3, 0, 5, 1.6), seed='head')))
head(-4.5, -16.25, -6.5, 9, 1, 1, fur(seed='brow'))
head(-5, -15.25, -6.4, 1, 9, 1, fur((0, 7, 0, 1.6), seed='cheek1'))
head(4, -15.25, -6.4, 1, 9, 1, fur(seed='cheek2'))
head(-4.5, -6.25, -6.6, 9, 1, 2, fur(seed='lip'))
jaw = part('jaw', 'head', (0, -0.75, -1.5), (0.2, 0, 0))
jaw(-3.5, 0, -5.5, 7, 3, 6, jaw_top)
jaw(-1.5, 3, -5, 3, 2, 2, fur((3, 2, 0, 1.2), seed='beard'))

for side, s in (('right', -1), ('left', 1)):
    def put(box, x, y, z, w, h, d, paint, grow=0.0):
        """Places a box on his right side, or its mirror image on his left."""
        box(x if s < 0 else -x - w, y, z, w, h, d, paint, grow)

    ear = part(f'{side}_ear', 'head', (s * 4.5, -10, 0.5), (0, s * 0.35, s * 0.45))
    put(ear, -6, -1.5, -0.5, 6, 3, 1, fur((1, 2, 0, 1.3), seed=side + 'ear'))
    horn1 = part(f'{side}_horn', 'head', (s * 2.8, -15.5, -0.5), (-0.3, 0, s * 0.3))
    put(horn1, -1.5, -6, -1.5, 3, 6, 3, horn)
    horn2 = part(f'{side}_horn_middle', f'{side}_horn', (0, -5.5, 0), (-0.45, 0, s * 0.12))
    put(horn2, -1.5, -5, -1.5, 3, 5, 3, horn, -0.3)
    horn3 = part(f'{side}_horn_tip', f'{side}_horn_middle', (0, -4.5, 0), (-0.7, 0, s * 0.1))
    put(horn3, -1, -4, -1, 2, 4, 2, horn)
    horn4 = part(f'{side}_horn_end', f'{side}_horn_tip', (0, -3.6, 0), (-0.6, 0, 0))
    put(horn4, -0.5, -3, -0.5, 1, 3, 1, horn)

    arm = part(f'{side}_arm', 'torso', (s * 7.5, -15.5, 0), (0, 0, -s * 0.1))
    put(arm, -5.5, -2.5, -3, 6, 11, 6, fur(*(((2.5, 4.5, 0, 2.9), (4, 1, 5, 2)) if s < 0 else ((3.5, 4.5, 0, 2.6), (5, 8, 5, 2))), seed=side + 'arm'))
    forearm = part(f'{side}_forearm', f'{side}_arm', (s * 2.5, 8, 0), (-0.15, 0, 0))
    put(forearm, -2.5, 0, -2.5, 5, 9, 5, fur((0, 1, 4, 1.8) if s < 0 else (3, 4, 0, 1.2), seed=side + 'forearm'))
    put(forearm, -3.5, 5.5, -3.5, 7, 3, 7, iron)
    hand = part(f'{side}_hand', f'{side}_forearm', (0, 9, 0))
    put(hand, -3, -0.5, -2.5, 6, 4, 5, fur(seed=side + 'hand'))
    for finger in range(3):
        put(hand, -3 + finger * 2, 3.5, -2.5, 2, 2, 3, fur(seed=f'{side}finger{finger}'))
    put(hand, 2.5, 1, -3, 1, 3, 2, fur(seed=side + 'thumb'))

    leg = part(f'{side}_leg', 'antha', (s * 3.25, -18, 0), (-0.35, 0, 0))
    put(leg, -2.5, -1, -3, 5, 10, 6, fur(*(((2, 4, 0, 2),) if s < 0 else ((2.5, 3, 0, 1.3), (4, 7, 4, 2))), seed=side + 'leg'))
    shin = part(f'{side}_shin', f'{side}_leg', (0, 7.5, 0), (0.85, 0, 0))
    put(shin, -2, 0, -2, 4, 7, 4, fur((2, 5, 0, 1.8), seed=side + 'shin'))
    foot = part(f'{side}_foot', f'{side}_shin', (0, 6, 0), (-0.5, 0, 0))
    put(foot, -2.5, 0, -2.5, 5, 6, 5, stump, -0.25)


# Textures

def png(path, pixels, width, height):
    chunk = lambda name, body: struct.pack('>I', len(body)) + name + body + struct.pack('>I', zlib.crc32(name + body))
    rows = b''.join(b'\0' + b''.join(bytes((*c, 255)[:4]) if (c := pixels.get((x, y))) else b'\0\0\0\0' for x in range(width)) for y in range(height))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
                     + chunk(b'IDAT', zlib.compress(rows, 9)) + chunk(b'IEND', b''))


def paint_box(u, v, size, paint, skin, glow):
    w, h, d = size
    # Where each side is on the texture, and the place on the box for a pixel of it.
    sides = {'top': (u + d, v, w, d, lambda i, j: (i, 0, d - j)), 'bottom': (u + d + w, v, w, d, lambda i, j: (i, h, d - j)),
             'right': (u, v + d, d, h, lambda i, j: (0, j, d - i)), 'front': (u + d, v + d, w, h, lambda i, j: (i, j, 0)),
             'left': (u + d + w, v + d, d, h, lambda i, j: (w, j, i)), 'back': (u + 2 * d + w, v + d, w, h, lambda i, j: (w - i, j, d))}
    for side, (left, top, wide, tall, place) in sides.items():
        for i in range(wide):
            for j in range(tall):
                color, light = paint(side, i, j, place(i + 0.5, j + 0.5), size)
                if len(color) < 4:
                    skin[left + i, top + j] = color
                    if light:
                        glow[left + i, top + j] = light


def pack(boxes):
    """Finds room on the texture, tallest boxes first."""
    x = y = row = 0
    for box in sorted(boxes, key=lambda b: -(b['size'][1] + b['size'][2])):
        w, h, d = box['size']
        if x + 2 * (w + d) > SIZE:
            x, y, row = 0, y + row, 0
        box['uv'] = x, y
        x, row = x + 2 * (w + d), max(row, h + d)
        assert y + row <= SIZE, 'the texture is full'


def java():
    f = lambda n: f'{n:.4f}'.rstrip('0') + ('0F' if f'{n:.4f}'.rstrip('0').endswith('.') else 'F')
    lines = []
    for made in parts:
        boxes = ''.join(f'\n                .texOffs({b["uv"][0]}, {b["uv"][1]}).addBox({", ".join(map(f, b["at"] + b["size"]))}, new CubeDeformation({f(b["grow"])}))' for b in made['boxes'])
        pose = f'PartPose.offsetAndRotation({", ".join(map(f, made["pivot"] + made["turn"]))})'
        parent = made['parent'] or 'root'
        used = any(p['parent'] == made['name'] for p in parts)
        lines.append(f'        {"PartDefinition " + made["name"] + " = " if used else ""}{parent}.addOrReplaceChild("{made["name"]}", CubeListBuilder.create(){boxes},\n                {pose});')
    return '''package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Slain's shape. Written by tools/build_slayed.py together with his texture: edit that instead. */
final class SlayedGeometry {
    private SlayedGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
''' + '\n'.join(lines) + f'''
        return LayerDefinition.create(model, {SIZE}, {SIZE});
    }}
}}
'''


def goat():
    """Black goats with burning cracks. The boxes are those of the game's goat model."""
    def coat(side, i, j, p, size):
        n = noise('crack', *(math.floor(c / 1.5) for c in p))
        if n > 0.9:
            return (196, 52, 18), (170, 44, 12)
        return shade((46, 34, 38), 0.7 + 0.6 * noise('coat', *map(math.floor, p))), None

    def face(side, i, j, p, size):
        if side in ('right', 'left') and j in (1, 2) and round(p[2] - 0.5) in (5, 6):
            return (255, 190, 60), (255, 170, 40)
        return shade((40, 28, 32), 0.7 + 0.6 * noise('face', *map(math.floor, p))), None

    def horns(side, i, j, p, size):
        hot = p[1] < 2.5
        return ((208, 70, 22) if hot else shade((34, 28, 30), 1.0 + 0.5 * (j % 2))), (170, 50, 12) if hot else None

    def leg(side, i, j, p, size):
        hot = p[1] > size[1] - 1.5
        return ((214, 84, 26) if hot else coat(side, i, j, p, size)[0]), (180, 60, 14) if hot else None
    skin, glow = {}, {}
    for u, v, size, paint in ((2, 61, (3, 2, 1), coat), (23, 52, (0, 7, 5), coat), (12, 55, (2, 7, 2), horns), (34, 46, (5, 7, 10), face),
                              (1, 1, (9, 11, 16), coat), (0, 28, (11, 14, 11), coat), (36, 29, (3, 6, 3), leg), (49, 29, (3, 6, 3), leg),
                              (49, 2, (3, 10, 3), leg), (35, 2, (3, 10, 3), leg)):
        paint_box(u, v, size, paint, skin, glow)
    png(TEXTURES / 'entity/slayed/devil_goat.png', skin, 64, 64)
    png(TEXTURES / 'entity/slayed/devil_goat_glow.png', glow, 64, 64)


def picture(path, rows, palette):
    png(path, {(x, y): palette[key] for y, row in enumerate(rows) for x, key in enumerate(row) if key != '.'}, len(rows[0]), len(rows))


def icons():
    # A nether star with his eye in it, held by quartz and glowstone.
    picture(TEXTURES / 'item/antha_core.png', '''
.......ww.......
......wssw......
..qq..wssw..qq..
.qQQg.wssw.gQQq.
.qQgGgwssWgGgQq.
..gGdooooood Gg.
...goOccccOog...
wwwwocCkccCowwww
wsssocckkccosssw
.wwwocCkccCowww.
...goOccccOog...
..gGdoooooodGg..
.qQgGgwssWgGgQq.
.qQQg.wssw.gQQq.
..qq..wssw..qq..
.......ww.......
'''.replace(' ', '').split(), {'w': (150, 158, 170), 's': (236, 242, 246), 'W': (190, 198, 208), 'q': (170, 150, 146), 'Q': (238, 230, 224), 'g': (150, 98, 40),
                              'G': (250, 206, 104), 'd': (60, 40, 34), 'o': (190, 88, 30), 'O': (240, 156, 66), 'c': (74, 198, 222), 'C': (190, 246, 252), 'k': (14, 34, 58)})
    picture(TEXTURES / 'item/slayed_heart.png', '''
................
.....d..dd......
....drd.drd.....
....drddrrd.....
..ddrrrdrrddd...
.drrRRrrrrrrrd..
.drRPRrrekrrrd..
drrRRrrekkerrrd.
drrRrrekrkkerrd.
drrrrekkrrekrrd.
.drrkkerrrrekd..
.ddrekrrrrrrrd..
..ddrekrrrrrd...
...ddrrkrrrd....
.....ddrrdd.....
.......dd.......
'''.split(), {'d': (40, 12, 16), 'r': (112, 26, 28), 'R': (160, 48, 42), 'P': (214, 110, 92), 'e': (250, 164, 50), 'k': (224, 92, 26)})
    # The seal: a cyan eye burnt into blackstone.
    top = {}
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            color = shade((52, 44, 52), 0.7 + 0.5 * noise('seal', x, y))
            if x in (0, 15) or y in (0, 15):
                color = shade((34, 28, 34), 0.8 + 0.4 * noise('rim', x, y))
            if 5.2 < r < 6.4 and noise('ring', x, y) > 0.2:
                color = (206, 100, 36)
            if r < 3.2:
                color = (20, 40, 60) if r < 1.2 or (x - y) % 5 == 0 else (74, 198, 222)
            top[x, y] = color
    png(TEXTURES / 'block/slayed_seal.png', top, 16, 16)


boxes = [b for made in parts for b in made['boxes']]
pack(boxes)
skin, glow = {}, {}
for b in boxes:
    paint_box(*b['uv'], b['size'], b['paint'], skin, glow)
skin, glow = ({(x * FINE + i, y * FINE + j): c for (x, y), c in image.items() for i in range(FINE) for j in range(FINE)} for image in (skin, glow))
face = next(made for made in parts if made['name'] == 'head')['boxes'][0]
u, v = face['uv']
for j, row in enumerate(EYE):
    for i, key in enumerate(row):
        at = (u + face['size'][2] + 3) * FINE + i, (v + face['size'][2] + 4) * FINE + j
        skin[at] = PALETTE[key]
        glow.pop(at, None)
        if key in GLOWING:
            glow[at] = shade(PALETTE[key], GLOW)
png(TEXTURES / 'entity/slayed/slayed.png', skin, SIZE * FINE, SIZE * FINE)
png(TEXTURES / 'entity/slayed/slayed_glow.png', glow, SIZE * FINE, SIZE * FINE)
GEOMETRY.write_text(java(), encoding='utf-8', newline='\n')
goat()
icons()
print(len(parts), 'parts,', len(boxes), 'boxes')
