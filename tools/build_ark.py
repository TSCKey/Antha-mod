"""Sculpts the ark and writes its two structure files: a goat skull for a bow, a stone hull on legs and a spiked tail.

Run it from the project folder after changing something:  python tools/build_ark.py [preview.png]
Coordinates: x across (the ship is symmetrical), y up, z from the snout (0) to the tail.
"""
import gzip
import math
import random
import struct
import sys
import zlib
from pathlib import Path

FOLDER = Path('common/src/main/resources/data/antha/structure/ark')
DATA_VERSION = 3953  # Minecraft 1.21
WIDTH, HEIGHT, LENGTH = 23, 24, 72
CENTER = WIDTH // 2
DECK = 9
SPAWN_Z = 40  # Also where the two files meet.
HULL_START, HULL_END = 13, 66
RIBS = range(20, 61, 8)
LEGS = ((24, 1), (32, 1), (48, -1), (56, -1))  # Position and which way the foot points.

random.seed(20261217)
blocks = {}


def block(name, **properties):
    return name if ':' in name else 'minecraft:' + name, tuple(sorted(properties.items()))


def mix(*choices):
    names, weights = zip(*choices)
    return lambda: block(random.choices(names, weights)[0])


def bone():
    return block('calcite') if random.random() < 0.12 else block('bone_block', axis='y')


STONE = mix(('stone_bricks', 60), ('cracked_stone_bricks', 14), ('andesite', 16), ('stone', 10))
BLACK = mix(('polished_blackstone_bricks', 62), ('cracked_polished_blackstone_bricks', 18), ('blackstone', 20))
HORN = mix(('blackstone', 55), ('polished_blackstone_bricks', 45))
VEIN = mix(('red_nether_bricks', 60), ('redstone_block', 40))
GUMS = mix(('red_nether_bricks', 70), ('nether_wart_block', 30))


def put(x, y, z, kind):
    """Places a block on both sides of the ship."""
    made = kind() if callable(kind) else kind
    for side in {x, WIDTH - 1 - x}:
        assert 0 <= side < WIDTH and 0 <= y < HEIGHT and 0 <= z < LENGTH, f'{x, y, z} is outside the ark'
        if made is None:
            blocks.pop((side, y, z), None)
        else:
            blocks[side, y, z] = made


def curve(points, steps=60):
    """A smooth line through points of x, y, z and thickness."""
    points = [points[0], *points, points[-1]]
    for a, b, c, d in zip(points, points[1:], points[2:], points[3:]):
        for i in range(steps):
            t = i / steps
            yield [0.5 * (2 * q + (r - p) * t + (2 * p - 5 * q + 4 * r - s) * t * t + (3 * q - p - 3 * r + s) * t ** 3)
                   for p, q, r, s in zip(a, b, c, d)]


def tube(points, kind):
    cells = {}
    for x, y, z, radius in curve(points):
        reach = math.ceil(radius)
        for dx in range(-reach, reach + 1):
            for dy in range(-reach, reach + 1):
                for dz in range(-reach, reach + 1):
                    cell = round(x) + dx, round(y) + dy, round(z) + dz
                    if math.dist(cell, (x, y, z)) <= radius:
                        cells[cell] = True
    for cell in cells:
        put(*cell, kind)


def half_width(y, z):
    """How far the hull reaches from the middle, or -1 where there is none."""
    inset = {9: 0, 8: 0, 7: 0, 6: 1, 5: 2, 4: 3, 3: 5}[y]
    from_bow = z - HULL_START - inset
    from_stern = HULL_END - round(inset * 1.4) - z
    if from_bow < 0 or from_stern < 0:
        return -1
    bow = (5, 6, 6)[from_bow] if from_bow < 3 else 7
    stern = (2, 4, 5, 6, 6)[from_stern] if from_stern < 5 else 7
    return max(min(bow, stern) - inset, 1)


def vein_height(z):
    """The jagged red line along the hull."""
    nodes = ((13, 8), (18, 8), (19, 6), (26, 6), (28, 8), (38, 8), (40, 5), (46, 5), (48, 7), (53, 7), (55, 6), (58, 8), (66, 8))
    for (z0, y0), (z1, y1) in zip(nodes, nodes[1:]):
        if z0 <= z <= z1:
            return round(y0 + (y1 - y0) * (z - z0) / (z1 - z0))


def hull():
    inside = {(x, y, z) for y in range(3, DECK + 1) for z in range(LENGTH)
              for x in range(CENTER - half_width(y, z), CENTER + half_width(y, z) + 1) if half_width(y, z) >= 0}
    for x, y, z in sorted(inside):
        if x > CENTER:
            continue
        around = ((x + 1, y, z), (x - 1, y, z), (x, y + 1, z), (x, y - 1, z), (x, y, z + 1), (x, y, z - 1))
        if y == DECK:
            edge = any((x + dx, y, z + dz) not in inside for dx in (-1, 0, 1) for dz in (-1, 0, 1))
            put(x, y, z, BLACK if edge else block('dark_oak_planks'))
        elif any(cell not in inside for cell in around):
            side = (x - 1, y, z) not in inside
            height = vein_height(z)
            joins = height is not None and (y == height or min(height, vein_height(z - 1) or height) <= y <= max(height, vein_height(z - 1) or height))
            put(x, y, z, VEIN if side and joins else STONE)


def emblem():
    """A red ring in the deck around the spawn block."""
    for x in range(CENTER - 4, CENTER + 1):
        for z in range(SPAWN_Z - 4, SPAWN_Z + 5):
            distance = math.dist((x, z), (CENTER, SPAWN_Z))
            if 2.6 <= distance < 3.6:
                put(x, DECK, z, block('red_nether_bricks'))
            elif distance < 1.5:
                put(x, DECK, z, block('polished_blackstone'))


def ribs_and_railing():
    for z in RIBS:
        for y in range(3, DECK + 1):
            put(CENTER - half_width(y, z) - 1, y, z, BLACK)
            put(CENTER - half_width(y, z), y, z, BLACK)
        put(CENTER - 7, DECK + 1, z, BLACK)
        put(CENTER - 7, DECK + 2, z, block('polished_blackstone_brick_wall', up='true'))
        put(CENTER - 7, DECK + 3, z, block('lantern', hanging='false'))
    for x in range(CENTER + 1):
        for z in range(LENGTH):
            on_deck = lambda a, b: abs(a - CENTER) <= half_width(DECK, b) if 0 <= b < LENGTH and half_width(DECK, b) >= 0 else False
            edge = on_deck(x, z) and not all(on_deck(x + dx, z + dz) for dx in (-1, 0, 1) for dz in (-1, 0, 1))
            if edge and (x, DECK + 1, z) not in blocks:
                put(x, DECK + 1, z, block('nether_brick_fence'))


def legs():
    for z, foot in LEGS:
        for y in range(1, 9):
            reach = 8 if y > 6 else 9
            lean = foot if y < 3 else 0
            for x in (CENTER - reach, CENTER - reach + 1):
                for dz in (0, 1):
                    put(x, y, z + dz + lean, BLACK)
        for x in (CENTER - 9, CENTER - 8):
            for dz in (0, 1, 2):
                put(x, 0, z + (dz if foot > 0 else 1 - dz) + foot, HORN)


def skull():
    def cranium(x, y, z):
        return ((x - CENTER) / 6.6) ** 2 + ((y - 14.5) / 6.4) ** 2 + ((z - 9) / 6.6) ** 2 <= 1

    def snout(x, y, z):
        return 9 <= y <= 12 and 0 <= z <= 9 and abs(x - CENTER) <= (3 if z < 1 else 4 if z < 4 else 5) - (y == 12)

    def cheek(x, y, z):
        return 3 <= y <= 11 and 11 <= z <= 14 and 3 <= abs(x - CENTER) <= 5

    def jaw(x, y, z):
        floor = 1 if z > 2 else 2
        return floor <= y <= 4 and 1 <= z <= 13 and abs(x - CENTER) <= (3 if z < 3 else 4 if z < 8 else 5) - (y == 1)

    for x in range(CENTER + 1):
        for y in range(HEIGHT):
            for z in range(17):
                if cranium(x, y, z) or snout(x, y, z) or cheek(x, y, z) or jaw(x, y, z):
                    put(x, y, z, bone)
    # The mouth: red inside the lower jaw and on the palate, dark at the throat.
    for x in range(CENTER - 4, CENTER + 1):
        for z in range(3, 13):
            if abs(x - CENTER) <= (2 if z < 8 else 3):
                put(x, 4, z, None)
                put(x, 3, z, GUMS)
                put(x, 9, z, GUMS)
        for y in range(4, 9):
            put(x, y, 13, block('black_concrete'))
    # Teeth: long ones in front, shorter ones towards the back.
    for x, z, size in ((CENTER - 3, 0, 3), (CENTER - 1, 0, 2), (CENTER - 4, 3, 2), (CENTER - 5, 6, 2), (CENTER - 5, 9, 1)):
        for y in range(size):
            put(x, 8 - y, z, block('smooth_quartz'))
    for x, z, size in ((CENTER - 2, 1, 2), (CENTER, 1, 1), (CENTER - 3, 4, 2), (CENTER - 4, 7, 1)):
        for y in range(size):
            put(x, 5 + y, z, block('smooth_quartz'))
    put(CENTER - 2, 11, 0, block('black_concrete'))  # Nostrils.
    # The brow hangs over the single eye, which sits in a dark socket above the snout.
    eye_x, eye_y, eye_z = CENTER, 15, 3
    for dx in range(-3, 1):
        for dy in range(-2, 3):
            for z in range(eye_z):
                put(eye_x + dx, eye_y + dy, z, None)
            ring = max(-dx, abs(dy))
            name = ('black_concrete', 'yellow_concrete', 'shroomlight', 'black_concrete')[ring]
            if dx == -2 and abs(dy) == 2:
                name = 'red_concrete'
            put(eye_x + dx, eye_y + dy, eye_z, block(name))
    for dy in range(-2, 4):
        for z in range(2, 6):
            put(eye_x - 4, eye_y + dy, z, bone)
    for dx in range(-3, 1):
        for z in range(1 if dx > -3 else 2, 6):
            put(eye_x + dx, eye_y + 3, z, bone)
    # Horns sweep up, back and down again, with a ridge every few blocks.
    tube([(CENTER - 3, 19, 8, 2.0), (CENTER - 5, 21.4, 9, 1.8), (CENTER - 7, 21.8, 13, 1.6), (CENTER - 9, 20.6, 17, 1.3),
          (CENTER - 9.6, 17.5, 19, 1.0), (CENTER - 9.6, 15, 18, 0.7)], HORN)


def tail():
    tube([(CENTER - 5, 8, 62, 1.5), (CENTER - 6, 10, 66, 1.4), (CENTER - 6, 14, 69, 1.2), (CENTER - 5, 18, 69.6, 0.9), (CENTER - 4, 20, 67.5, 0.7)], BLACK)
    tube([(CENTER, 5, 59, 1.4), (CENTER, 4, 64, 1.2), (CENTER, 4, 68, 1.0), (CENTER, 6, 70.4, 0.7)], BLACK)


def connect_fences():
    solid = ('fence', 'bricks', 'blackstone', 'bone', 'calcite')
    for (x, y, z), (name, _) in list(blocks.items()):
        if name.endswith('_fence'):
            sides = {'north': (0, -1), 'south': (0, 1), 'west': (-1, 0), 'east': (1, 0)}
            joined = {side: str(any(s in blocks.get((x + dx, y, z + dz), ('',))[0] for s in solid)).lower() for side, (dx, dz) in sides.items()}
            blocks[x, y, z] = block(name, waterlogged='false', **joined)


def nbt(kind, value):
    if kind == 3:
        return struct.pack('>i', value)
    if kind == 8:
        return struct.pack('>H', len(value.encode())) + value.encode()
    if kind == 9:
        inner, values = value
        return struct.pack('>bi', inner, len(values)) + b''.join(nbt(inner, v) for v in values)
    return b''.join(struct.pack('>b', k) + nbt(8, name) + nbt(k, v) for name, (k, v) in value.items()) + b'\0'


def write(name, start, end):
    chosen = sorted((y, z - start, x, made) for (x, y, z), made in blocks.items() if start <= z < end)
    palette = sorted({made for *_, made in chosen})
    states = []
    for block_name, properties in palette:
        state = {'Name': (8, block_name)}
        if properties:
            state['Properties'] = (10, {key: (8, value) for key, value in properties})
        states.append(state)
    data = {'DataVersion': (3, DATA_VERSION), 'size': (9, (3, [WIDTH, HEIGHT, end - start])), 'palette': (9, (10, states)),
            'blocks': (9, (10, [{'pos': (9, (3, [x, y, z])), 'state': (3, palette.index(made))} for y, z, x, made in chosen])),
            'entities': (9, (10, []))}
    (FOLDER / f'{name}.nbt').write_bytes(gzip.compress(b'\x0a\0\0' + nbt(10, data), mtime=0))
    print(name, (WIDTH, HEIGHT, end - start), len(chosen), 'blocks')


def preview(path):
    colors = {'bone': (226, 221, 198), 'calcite': (240, 240, 236), 'quartz': (255, 255, 255), 'dark_oak': (67, 43, 20), 'yellow': (241, 175, 21), 'red_': (130, 20, 20),
              'redstone': (190, 20, 10), 'wart': (115, 5, 5), 'black': (42, 36, 42), 'froglight': (255, 225, 80), 'shroom': (245, 150, 60), 'lantern': (255, 180, 80),
              'fence': (60, 30, 36), 'antha': (80, 130, 150)}
    views = (('side', LENGTH, lambda x, y, z: (z, y, -x)), ('front', WIDTH, lambda x, y, z: (x, y, -z)), ('top', LENGTH, lambda x, y, z: (z, HEIGHT - 1 - x, y)))
    wide, tall = (LENGTH + WIDTH) * 12 + 24, HEIGHT * 24 + 12
    rows = [bytearray((150, 180, 240) * wide) for _ in range(tall)]
    for (view, _, project), (ox, oy) in zip(views, ((0, 0), (LENGTH * 12 + 12, 0), (0, HEIGHT * 12 + 12))):
        nearest = {}
        for cell, (name, _) in blocks.items():
            a, b, depth = project(*cell)
            if (a, b) not in nearest or depth > nearest[a, b][0]:
                nearest[a, b] = depth, next((c for key, c in colors.items() if key in name), (125, 125, 125))
        depths = [d for d, _ in nearest.values()]
        for (a, b), (depth, color) in nearest.items():
            shade = 0.55 + 0.45 * (depth - min(depths)) / (max(depths) - min(depths))
            left = ox + a * 12
            for row in range(oy + (HEIGHT - 1 - b) * 12, oy + (HEIGHT - b) * 12 - 1):
                rows[row][left * 3:(left + 11) * 3] = bytes(int(c * shade) for c in color) * 11
    chunk = lambda name, body: struct.pack('>I', len(body)) + name + body + struct.pack('>I', zlib.crc32(name + body))
    Path(path).write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', wide, tall, 8, 2, 0, 0, 0))
                           + chunk(b'IDAT', zlib.compress(b''.join(b'\0' + row for row in rows))) + chunk(b'IEND', b''))


hull()
emblem()
skull()
legs()
tail()
ribs_and_railing()
put(CENTER, DECK + 1, SPAWN_Z, block('antha:antha_spawn_block', facing='north', summoning='false'))
connect_fences()
write('bow', 0, SPAWN_Z)
write('stern', SPAWN_Z, LENGTH)
if len(sys.argv) > 1:
    preview(sys.argv[1])
