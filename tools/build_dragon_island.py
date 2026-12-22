"""Writes the structure file of Dragon Island: end stone over the void, with the bones of a dragon on it.

Run it from the project folder after changing something:  python tools/build_dragon_island.py
DragonIslandStructure has to agree with FLOOR and RADIUS, and Al-Mi'raj leaps onto the ribs.
"""
import math
import random
from pathlib import Path

import structure_file

OUTPUT = Path('common/src/main/resources/data/antha/structure/dragon_island.nbt')
FLOOR = 12  # The first layer of air.
RADIUS = 23.5
HEIGHT = FLOOR + 14
WIDTH = 47
MIDDLE = WIDTH // 2
RIM = 20.6  # Where the rocks around the edge begin.
RIM_HEIGHT = 3
STEPS = (35, 125, 215, 305)  # Where players can climb over the rim: angles.
RIB_SPACING = 5
RIB_PAIRS = range(-2, 3)
ARMS = ('north', 'east', 'south', 'west')
CHORUS = ((60, 17), (100, 16.5), (140, 18), (178, 17.5), (15, 18), (85, 11))

random.seed(20261222)
blocks = {}


def block(name, **properties):
    return name if ':' in name else 'minecraft:' + name, tuple(sorted(properties.items()))


def bone(axis):
    return block('bone_block', axis=axis)


def spot(angle, distance):
    return round(math.cos(math.radians(angle)) * distance), round(math.sin(math.radians(angle)) * distance)


def put(x, y, z, made):
    blocks[x + MIDDLE, y + FLOOR, z + MIDDLE] = made


def get(x, y, z):
    return blocks.get((x + MIDDLE, y + FLOOR, z + MIDDLE))


def around():
    for x in range(-MIDDLE, MIDDLE + 1):
        for z in range(-MIDDLE, MIDDLE + 1):
            if math.hypot(x, z) <= RADIUS:
                yield x, z, math.hypot(x, z)


phases = [random.random() * 6.28 for _ in range(4)]


def bumps(x, z):
    a, b, c, d = phases
    return math.sin(x * .5 + a) * math.sin(z * .45 + b) + .6 * math.sin(x * .9 + c) * math.sin(z * .8 + d)


def rock():
    """Flat on top, and hanging down in ragged points."""
    for x, z, r in around():
        depth = (FLOOR - 1) * (1 - (r / RADIUS) ** 1.7) + 1.6 * bumps(x, z) + random.random()
        for y in range(-1, -FLOOR - 1, -1):
            if y == -1 or -y <= max(1, depth):
                put(x, y, z, block('end_stone'))
        # Nothing of the small islands that the game may put here stays in the way.
        for y in range(HEIGHT - FLOOR):
            put(x, y, z, block('air'))


def rim():
    for x, z, r in around():
        edge = r - RIM - .5 * bumps(x * 2, z * 2)
        if edge <= 0 and r < RADIUS - 1.6:
            continue
        height = RIM_HEIGHT + max(0, round(1.1 * bumps(x * 1.7, z * 1.7) + random.random()))
        for y in range(height):
            put(x, y, z, block('end_stone'))
    for angle in STEPS:
        # Two wide, one higher with every step outwards.
        for step in range(RIM_HEIGHT):
            for side in (-1, 0, 1):
                a, d = math.radians(angle), RIM - 1.4 + step
                x, z = round(math.cos(a) * d - math.sin(a) * side), round(math.sin(a) * d + math.cos(a) * side)
                for y in range(HEIGHT - FLOOR):
                    put(x, y, z, block('end_stone') if y <= step else block('air'))


def spine(x):
    """How far back the spine is here. It bends around the middle, where the hare sits."""
    return round(-11 + x * x * .018)


def skeleton():
    for x in range(-17, 13):
        z = spine(x)
        put(x, -1, z, bone('x'))
        if x > -15:
            put(x, 0, z, bone('x'))
        if x % 2 == 0 and -12 < x:
            put(x, 1, z, bone('y'))
    # Ribs grow out of the ground on both sides and bend over the spine.
    for pair in RIB_PAIRS:
        x = pair * RIB_SPACING
        height = 8 - abs(pair)
        for way in (-1, 1):
            z = spine(x)
            reach = 5 if abs(pair) < 2 else 4
            for y in range(-1, height - 2):
                put(x, y, z + way * reach, bone('y'))
            put(x, height - 2, z + way * (reach - 1), bone('y'))
            put(x, height - 3, z + way * (reach - 1), bone('z'))
            put(x, height - 1, z + way * (reach - 2), bone('z'))
            put(x, height - 2, z + way * (reach - 2), bone('z'))
    skull()


def skull():
    """At the end of the spine, with its mouth towards the edge and two horns."""
    left, z0 = 13, spine(13)
    for x in range(left, left + 6):
        for z in range(z0 - 2, z0 + 3):
            for y in range(4):
                snout = x > left + 3
                if snout and (y > 1 or abs(z - z0) > 1):
                    continue
                if math.hypot(x, z) < RADIUS - 1:
                    put(x, y, z, bone('x'))
    for z in (z0 - 2, z0 + 2):
        put(left + 2, 2, z, block('air'))
        put(left + 2, 2, z0 - 1 if z < z0 else z0 + 1, block('black_concrete'))
        for n in range(3):
            put(left - n, 4 + n // 2, z, bone('x'))


def chorus():
    for angle, distance in CHORUS:
        x, z = spot(angle, distance)
        if get(x, 0, z) != block('air') or get(x, -1, z) != block('end_stone'):
            continue
        tall = random.randint(3, 5)
        # Without flowers, which arrows would break.
        for y in range(tall):
            # The game breaks a plant with something above, below and beside it, so the arm is at the top.
            arms = {side: 'true' if y == tall - 1 and side == ARMS[x % 4] else 'false' for side in ARMS}
            put(x, y, z, block('chorus_plant', down='true', up=str(y < tall - 1).lower(), **arms))
        dx, dz = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}[ARMS[x % 4]]
        back = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}[ARMS[x % 4]]
        put(x + dx, tall - 1, z + dz, block('chorus_plant', down='false', up='false', **{side: str(side == back).lower() for side in ARMS}))


rock()
rim()
skeleton()
chorus()
put(0, -1, 0, block('antha:miraj_burrow'))
structure_file.save(OUTPUT, (WIDTH, HEIGHT, WIDTH), blocks)
if __name__ == '__main__':
    for y in (0, 3, 6):
        print('layer', y)
        for z in range(-MIDDLE, MIDDLE + 1):
            print(''.join({'air': ' ', 'end_stone': '#', 'bone_block': 'B', 'chorus_plant': 'c', 'black_concrete': 'o', None: '.'}
                          .get((get(x, y, z) or (':None',))[0].split(':')[1] if get(x, y, z) else None, '?') for x in range(-MIDDLE, MIDDLE + 1)))
