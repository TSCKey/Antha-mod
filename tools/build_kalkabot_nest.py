"""Writes the structure file of Kalkabot's nest: a closed cave of sculk, webs, bones and glowing egg sacs.

Run it from the project folder after changing something:  python tools/build_kalkabot_nest.py
KalkabotNestStructure has to agree with FLOOR, RADIUS and HEIGHT, and digs the way in.
"""
import math
import random
from pathlib import Path

import structure_file

OUTPUT = Path('common/src/main/resources/data/antha/structure/kalkabot_nest.nbt')
FLOOR = 4  # The first layer of air.
RADIUS = 23.5
HEIGHT = 19.5
WALL = 3.0
WIDTH = 47
MIDDLE = WIDTH // 2
# Rocks to hide behind: angle, distance from the middle, height.
ROCKS = [(20, 11.5, 4), (82, 13, 3), (140, 11, 4), (205, 13, 4), (262, 11.5, 3), (320, 12.5, 4)]
RIBS = (112, 292)  # Directions of the two skeletons.

random.seed(20261218)
blocks = {}


def block(name, **properties):
    return name if ':' in name else 'minecraft:' + name, tuple(sorted(properties.items()))


def pick(**weights):
    name = random.choices(list(weights), list(weights.values()))[0]
    return block(name, axis='y') if name in ('deepslate', 'bone_block', 'verdant_froglight') else block(name)


AIR = block('air')
WEB = block('cobweb')
phases = [random.random() * 6.28 for _ in range(6)]


def bumps(x, y, z):
    """How far the wall bulges inwards here, from 0 to 1.6."""
    a, b, c, d, e, f = phases
    wave = math.sin(x * .45 + a) * math.sin(z * .41 + b) + math.sin(y * .6 + c) * math.sin((x + z) * .33 + d) + .6 * math.sin(x * .9 + e) * math.sin(z * .8 + f)
    return min(1.6, max(0.0, .5 + wave * .7))


def size(x, y, z, shrink):
    """Less than 1 inside the dome after taking this much off its outside."""
    return math.hypot(math.hypot(x, z) / (RADIUS - shrink), y / (HEIGHT - shrink))


def get(x, y, z):
    return blocks.get((x + MIDDLE, y + FLOOR, z + MIDDLE))


def put(x, y, z, made):
    blocks[x + MIDDLE, y + FLOOR, z + MIDDLE] = made


def solid(x, y, z):
    return get(x, y, z) not in (None, AIR, WEB)


def around():
    for x in range(-MIDDLE, MIDDLE + 1):
        for z in range(-MIDDLE, MIDDLE + 1):
            for y in range(-FLOOR, math.ceil(HEIGHT)):
                yield x, y, z


def spot(angle, distance):
    return round(math.cos(math.radians(angle)) * distance), round(math.sin(math.radians(angle)) * distance)


def cave():
    for x, y, z in around():
        r = math.hypot(x, z)
        if y < 0:
            if r > RADIUS - (-1 - y) ** 1.3:
                continue
            if y < -1 or r > 21:
                made = pick(sculk=3, deepslate=5, cobbled_deepslate=2)
            elif r < 4:
                made = pick(sculk=6, bone_block=1)
            else:
                made = pick(sculk=7, deepslate=2, cobbled_deepslate=1.5, moss_block=.8 if bumps(x, 3, z) > .9 else 0, bone_block=.25)
            put(x, y, z, made)
        elif size(x, y, z, 0) <= 1:
            inside = size(x, y, z, WALL + bumps(x, y, z) * (.4 if y < 2 else 1)) < 1
            put(x, y, z, AIR if inside else pick(sculk=6, deepslate=4, cobbled_deepslate=2, tuff=1, bone_block=.15))


def rocks():
    for angle, distance, height in ROCKS:
        px, pz = spot(angle, distance)
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                top = height if not dx and not dz else height - 1 - random.randrange(2) if not dx or not dz else random.randrange(1, 3)
                for y in range(top):
                    put(px + dx, y, pz + dz, pick(deepslate=4, cobbled_deepslate=3, sculk=3))


def ribs():
    """What he ate before: a spine on the ground with ribs bent over it."""
    for angle in RIBS:
        along = spot(angle + 90, 10)
        along = (round(along[0] / 10), round(along[1] / 10))
        side = (-along[1], along[0])
        px, pz = spot(angle, 16)
        axis = 'x' if along[0] else 'z'
        for i in range(-4, 5):
            x, z = px + along[0] * i, pz + along[1] * i
            if solid(x, 0, z):
                continue
            put(x, 0, z, block('bone_block', axis=axis))
            if i % 2 == 0:
                for way in (-1, 1):
                    for out, y in ((1, 0), (2, 1), (2, 2), (1, 3)):
                        rx, rz = x + side[0] * out * way, z + side[1] * out * way
                        if not solid(rx, y, rz) and random.random() < .9:
                            put(rx, y, rz, block('bone_block', axis='y' if out == 2 else 'x' if side[0] else 'z'))


def egg_sacs():
    """Green lights wrapped in white, stuck to the floor's edge, the walls and the ceiling."""
    places = [(*spot(angle, 18.2), 0) for angle in (5, 50, 165, 232, 345)]
    places += [(*spot(angle, 17), 7) for angle in (25, 95, 150, 215, 280, 335)]
    places += [(*spot(angle, 8), 15) for angle in (60, 180, 300)]
    for x, z, y in places:
        for dx in range(-2, 3):
            for dy in range(-2, 3):
                for dz in range(-2, 3):
                    far = math.sqrt(dx * dx + dy * dy * .7 + dz * dz) + random.random() * .5
                    place = (x + dx, y + dy, z + dz)
                    if place[1] < 0 or get(*place) is None or solid(*place) and far > 1.2:
                        continue
                    if far < 1.1:
                        put(*place, pick(verdant_froglight=1))
                    elif far < 1.9:
                        put(*place, pick(calcite=3, bone_block=1, cobweb=2, verdant_froglight=1))
                    elif far < 2.5 and random.random() < .5:
                        put(*place, WEB)


def webs():
    """Thick along the walls and the ceiling, none where the fight is."""
    for x, y, z in around():
        if y < 0 or get(x, y, z) != AIR:
            continue
        depth = size(x, y, z, WALL)
        above = solid(x, y + 1, z)
        beside = solid(x + 1, y, z) or solid(x - 1, y, z) or solid(x, y, z + 1) or solid(x, y, z - 1)
        if y >= 4 and above and random.random() < .10:
            for down in range(random.randint(1, 5)):
                if get(x, y - down, z) == AIR:
                    put(x, y - down, z, WEB)
        elif math.hypot(x, z) > 15 and depth > .85 and beside and random.random() < (.22 if y > 1 else .12):
            put(x, y, z, WEB)


def bones():
    for _ in range(26):
        x, z = spot(random.random() * 360, random.uniform(6, 18))
        if get(x, 0, z) == AIR and solid(x, -1, z):
            put(x, 0, z, block('skeleton_skull', rotation=str(random.randrange(16))) if random.random() < .45
                else block('bone_block', axis=random.choice('xz')))


cave()
rocks()
ribs()
egg_sacs()
webs()
bones()
put(0, -1, 0, block('antha:kalkabot_nest'))
structure_file.save(OUTPUT, (WIDTH, FLOOR + math.ceil(HEIGHT), WIDTH), blocks)
