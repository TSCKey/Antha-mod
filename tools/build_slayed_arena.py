"""Writes the structure file of the Slain's arena: a round island with lava, broken pillars and blue fire.

Run it from the project folder after changing something:  python tools/build_slayed_arena.py
The game hollows out the dome above it. SlayedArenaStructure has to agree with FLOOR and RADIUS.
"""
import math
import random
from pathlib import Path

import structure_file

OUTPUT = Path('common/src/main/resources/data/antha/structure/slayed_arena.nbt')
FLOOR = 9  # The first layer of air.
RADIUS = 23.5
HEIGHT = FLOOR + 12
WIDTH = 47
MIDDLE = WIDTH // 2
# Inner pillars are there to hide behind.
PILLARS = [(angle, 11.5, 5) for angle in (45, 135, 225, 315)] + [(angle, 18, 4 + i * 5 % 7) for i, angle in enumerate(range(10, 360, 40))]
LAVA = ((75, 17, 3.4), (160, 18, 4.0), (250, 16.5, 3.2), (345, 17.5, 3.8), (200, 14, 1.8), (20, 15, 2.0))

random.seed(20261218)
blocks = {}


def block(name, **properties):
    return name if ':' in name else 'minecraft:' + name, tuple(sorted(properties.items()))


def pick(**weights):
    name = random.choices(list(weights), list(weights.values()))[0]
    return block(name, axis='y') if 'basalt' in name and name != 'smooth_basalt' else block(name)


def spot(angle, distance):
    return round(math.cos(math.radians(angle)) * distance), round(math.sin(math.radians(angle)) * distance)


def put(x, y, z, made):
    blocks[x + MIDDLE, y, z + MIDDLE] = made


def ground():
    pools = [(*spot(angle, distance), size) for angle, distance, size in LAVA]
    for x in range(-MIDDLE, MIDDLE + 1):
        for z in range(-MIDDLE, MIDDLE + 1):
            r = math.hypot(x, z)
            if r > RADIUS:
                continue
            # The underside gets narrower, like a floating rock.
            for y in range(FLOOR - 1):
                if r <= RADIUS - (FLOOR - 2 - y) ** 1.4 + random.random() * 1.5:
                    put(x, y, z, pick(netherrack=5, blackstone=3, basalt=2) if r < RADIUS - 2 else pick(blackstone=3, basalt=1))
            pool = min(math.hypot(x - px, z - pz) - size for px, pz, size in pools) + random.random() * 0.8
            if pool < 0 and r < 20.5:
                put(x, FLOOR - 2, z, pick(blackstone=1))
                put(x, FLOOR - 1, z, block('lava', level='0'))
            elif pool < 1.2 and r > 6:
                put(x, FLOOR - 1, z, pick(magma_block=3, blackstone=2, netherrack=2))
            elif r < 13:
                put(x, FLOOR - 1, z, pick(soul_soil=16, smooth_basalt=1, blackstone=1, magma_block=0.4 if r > 4 else 0))
            else:
                put(x, FLOOR - 1, z, pick(soul_soil=6, netherrack=5, blackstone=4, crimson_nylium=1, magma_block=0.6))
            # Steps up to the edge.
            for step in range(3):
                if r > 20.3 + step * 1.1 + random.random() * 0.4:
                    put(x, FLOOR + step, z, pick(netherrack=6, blackstone=5, polished_blackstone_bricks=2, cracked_polished_blackstone_bricks=2, magma_block=0.8))


def pillars():
    for angle, distance, height in PILLARS:
        px, pz = spot(angle, distance)
        for dx in range(2):
            for dz in range(2):
                top = height - (random.randrange(3) if dx or dz else 0)
                for y in range(-1, top):
                    put(px + dx, FLOOR + y, pz + dz, pick(basalt=5, polished_basalt=2, blackstone=1))
                if not dx and not dz:
                    put(px, FLOOR + top, pz, block('soul_soil'))
                    put(px, FLOOR + top + 1, pz, block('soul_fire'))
        for _ in range(4):
            x, z = px + random.randint(-2, 3), pz + random.randint(-2, 3)
            if (x + MIDDLE, FLOOR, z + MIDDLE) not in blocks and blocks.get((x + MIDDLE, FLOOR - 1, z + MIDDLE), ('lava',))[0].rpartition(':')[2] not in ('lava',):
                put(x, FLOOR, z, pick(blackstone_slab=2, polished_blackstone_brick_slab=1))


def middle():
    put(0, FLOOR - 1, 0, block('antha:slayed_seal'))
    # The plates his chains are fixed to; SlayedRenderer draws the chains.
    for side in (-4, 4):
        put(side, FLOOR - 1, 2, block('polished_blackstone'))
        put(side, FLOOR, 2, block('polished_blackstone_pressure_plate', powered='false'))


def finish():
    for place, (name, properties) in list(blocks.items()):
        if name.endswith('_slab'):
            blocks[place] = block(name, type='bottom', waterlogged='false')
        elif name.endswith('nylium') and (place[0], place[1] + 1, place[2]) in blocks:
            blocks[place] = block('netherrack')


ground()
pillars()
middle()
finish()
structure_file.save(OUTPUT, (WIDTH, HEIGHT, WIDTH), blocks)
