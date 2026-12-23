"""Writes the structure file of Iram, and paints the blocks that only exist there: the burning crack and the flames.

Run it from the project folder after changing something:  python tools/build_iram.py
The place is the same as in Iram.java: FLOOR, MIDDLE and the pillars have to agree with it.
x runs to the pale side and z towards the players.
"""
import json
import math
from pathlib import Path

import structure_file
from model_maker import mix, noise, png, shade

ASSETS = Path('common/src/main/resources/assets/antha')
OUTPUT = Path('common/src/main/resources/data/antha/structure/iram.nbt')
RADIUS = 23.5
LAST_RADIUS = 15.5  # What is left in the last phase.
MIDDLE = 34  # Room for what floats around it.
WIDTH = MIDDLE * 2 + 1
FLOOR = 22  # The first layer of air.
HEIGHT = FLOOR + 27
PILLARS = ((9, 9, 6), (16, 2, 9), (9, -8, 4), (17, -9, 7), (17, 11, 3))
SHADOW_HEIGHT = 13
GATE = -19
FRAMES = 8

blocks = {}


def block(name, **properties):
    return name if ':' in name else 'minecraft:' + name, tuple(sorted(properties.items()))


def pick(options, *key):
    """Options are (weight, block)."""
    at = noise(*key) * sum(weight for weight, _ in options)
    for weight, made in options:
        at -= weight
        if at <= 0:
            return made
    return options[-1][1]


SANDSTONE = block('sandstone')
SMOOTH = block('smooth_sandstone')
CUT = block('cut_sandstone')
CHISELED = block('chiseled_sandstone')
BONE = block('bone_block', axis='y')
BLACKSTONE = block('blackstone')
POLISHED = block('polished_blackstone')
BRICKS = block('polished_blackstone_bricks')
CRACKED = block('cracked_polished_blackstone_bricks')
CRYING = block('crying_obsidian')
AMETHYST = block('amethyst_block')
CRACK = block('antha:burning_crack')

PALE_FLOOR = ((5, SMOOTH), (4, SANDSTONE), (3, CUT), (1, BONE))
BLACK_FLOOR = ((5, BRICKS), (3, CRACKED), (3, POLISHED), (2, BLACKSTONE), (0.7, CRYING))
PALE_ROCK = ((5, SANDSTONE), (2, SMOOTH), (1, BONE))
BLACK_ROCK = ((6, BLACKSTONE), (1, block('basalt', axis='y')), (0.5, CRYING))
PALE_PILLAR = ((3, CUT), (2, SMOOTH), (2, BONE), (1, SANDSTONE))


def put(x, y, z, made):
    blocks[x + MIDDLE, y + FLOOR, z + MIDDLE] = made


def crack(z):
    """Where the crack is, as x. It never jumps by more than one step to the side without being joined up."""
    return round(1.5 * math.sin(z * 0.37 + 0.9) + 0.9 * math.sin(z * 0.83 + 2.0))


def edge(x, z):
    """How far the island reaches in this direction."""
    angle = math.atan2(z, x)
    return RADIUS - 0.55 - 0.45 * math.sin(angle * 9 + 1) - 0.4 * math.sin(angle * 23)


def on_island(x, z):
    return math.hypot(x, z) <= edge(x, z)


def is_crack(x, z):
    here, after = crack(z), crack(z + 1)
    return min(here, after) <= x <= max(here, after)


def ground():
    for x in range(-MIDDLE, MIDDLE + 1):
        for z in range(-MIDDLE, MIDDLE + 1):
            if not on_island(x, z):
                continue
            r = math.hypot(x, z)
            pale = x > crack(z)
            depth = 3 + round((1 - (r / RADIUS) ** 2) * 11 + 3.5 * noise('depth', x // 2, z // 2))
            for down in range(1, depth + 1):
                if is_crack(x, z):
                    made = CRACK
                elif down == 1:
                    ring = abs(max(abs(x), abs(z)) - 14) < 0.5 or abs(max(abs(x), abs(z)) - 6) < 0.5
                    options = PALE_FLOOR if pale else BLACK_FLOOR
                    made = (CHISELED if (x + z) % 4 == 0 else CUT) if pale and ring else POLISHED if ring else pick(options, 'floor', x, z)
                else:
                    made = pick(PALE_ROCK if pale else BLACK_ROCK, 'rock', x, down, z)
                put(x, -down, z, made)


def column(x, z, height, made, cap=None):
    """Three blocks thick. Made takes the place on it."""
    for i in (-1, 0, 1):
        for k in (-1, 0, 1):
            for y in range(height(i, k)):
                put(x + i, y, z + k, made(i, y, k))


def pillars():
    for x, z, height in PILLARS:
        # Broken off at a slant, so no two of the nine end together.
        column(x, z, lambda i, k: max(1, height - round(1.4 * noise('broken', x, z, i, k) + (i + 1) * 0.6 * noise(x, z))),
               lambda i, y, k: CHISELED if y == 0 else pick(PALE_PILLAR, 'pillar', x, z, i, y, k))
        column(-x, z, lambda i, k: SHADOW_HEIGHT, shadow)
        # What fell off lies around it.
        for n in range(4):
            i, k = round(6 * noise('fallen x', x, z, n) - 3), round(6 * noise('fallen z', x, z, n) - 3)
            if max(abs(i), abs(k)) >= 2 and on_island(x + i * 1.15, z + k * 1.15) and x + i > crack(z + k) + 1:
                put(x + i, 0, z + k, pick(PALE_PILLAR, 'fallen', x, z, n))


def shadow(i, y, k):
    if y in (0, SHADOW_HEIGHT - 1) or y in (4, 8) and (i or k):
        return AMETHYST
    return CRACKED if noise('shadow', i, y, k) < 0.16 else CRYING if noise('tear', i, y, k) < 0.05 else BRICKS


def gate():
    """Half of it still stands on the pale side. Its shadow has the whole arch."""
    for i in range(-1, 3):
        for k in (-1, 0, 1):
            for y in range(max(3, 15 - i * 2 - round(3 * noise('gate', i, k)))):
                put(7 + i, y, GATE + k, CHISELED if y % 6 == 0 else pick(PALE_PILLAR, 'gate', i, y, k))
            for y in range(19):
                put(-7 - i, y, GATE + k, AMETHYST if y % 6 == 0 else BRICKS if noise('gate', i, y, k) > 0.15 else CRACKED)
    # The arch: a quarter circle and a bit, that ends where the other half is missing.
    for step in range(0, 101):
        angle = math.radians(180 - step * 1.08)
        for thick in (6.0, 6.8, 7.6, 8.4):
            x, y = round(math.cos(angle) * thick), 15 + round(math.sin(angle) * thick * 1.1)
            if x > crack(GATE) + 1:
                continue
            for k in (-1, 0, 1):
                put(x, y, GATE + k, AMETHYST if thick > 8 else BRICKS)


def floating():
    """Pieces of the city that drifted off."""
    for n in range(26):
        angle, r = noise('around', n) * math.tau, 26.5 + 5.5 * noise('out', n)
        x, y, z = round(math.cos(angle) * r), round(-12 + 32 * noise('up', n)), round(math.sin(angle) * r)
        for i in range(2 + round(noise('long', n))):
            for j in range(1 + round(noise('tall', n, i))):
                for k in range(1 + round(noise('deep', n))):
                    at = x + i, y + j, z + k
                    if max(abs(at[0]), abs(at[2])) <= MIDDLE and not on_island(at[0] * 0.95, at[2] * 0.95):
                        put(*at, pick(PALE_PILLAR if x > 0 else BLACK_ROCK, 'piece', n, i, j, k))


def flames():
    """On the last blocks before the edge, taller at the far end."""
    for x in range(-MIDDLE, MIDDLE + 1):
        for z in range(-MIDDLE, MIDDLE + 1):
            if not on_island(x, z) or all(on_island(x + i, z + k) for i, k in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                continue
            if (x + MIDDLE, FLOOR, z + MIDDLE) in blocks or noise('gap', x, z) < 0.12:
                continue
            wave = 0.5 + 0.5 * math.sin(math.atan2(z, x) * 11) * math.sin(math.atan2(z, x) * 4 + 1)
            tall = 1 + round((1.2 if z > 8 else 3.4) * wave + 1.4 * noise('tall', x, z))
            fire = x > 4 and math.sin(math.atan2(z, x) * 13) > 0.55
            for y in range(tall):
                put(x, y, z, block('antha:iram_flame', fire=str(fire).lower(), part='top' if y == tall - 1 else 'bottom' if y == 0 else 'middle'))


# Textures

def flame(part, fire):
    """Tongues that move up. Every frame is 16 pixels below the last one."""
    deep, middle, light = ((150, 44, 16), (236, 112, 28), (255, 214, 112)) if fire else ((52, 38, 104), (104, 78, 190), (176, 156, 244))
    pixels = {}
    for frame in range(FRAMES):
        for x in range(16):
            for y in range(16):
                up = (15 - y + 0.5) / 16  # Within this block, from 0 to 1.
                sway = round(1.6 * math.sin(math.tau * (frame / FRAMES + up * 0.8)))
                column = (x + sway) // 2 % 8
                reach = {'bottom': 1.2, 'middle': 1.2, 'top': 0.18 + 0.8 * (0.5 + 0.5 * math.sin(column * 2.4 + math.tau * frame / FRAMES)) * (0.55 + 0.45 * noise('tongue', column))}[part]
                if up > reach or noise('hole', column, (y + frame * 2) % 16 // 2, part) < {'bottom': 0.08, 'middle': 0.24, 'top': 0.3}[part]:
                    continue
                heat = {'bottom': 1 - up * 0.55, 'middle': 0.5 - up * 0.2, 'top': 0.34 - up * 0.3}[part] + 0.3 * (noise('heat', column, (y + frame * 2) % 16 // 2) - 0.5)
                color = mix(middle, light, min(1, (heat - 0.55) / 0.45)) if heat > 0.55 else mix(deep, middle, max(0, heat / 0.55))
                pixels[x, y + frame * 16] = (*color, round(110 + 110 * max(0, min(1, heat))))
    return pixels


def burning():
    pixels = {}
    for frame in range(FRAMES):
        for x in range(16):
            for y in range(16):
                vein = math.sin(x * 0.55 + 2.1 * math.sin(y * 0.392699) + math.tau * frame / FRAMES) * math.cos(y * 0.392699 * 2 + x * 0.392699)
                heat = 0.55 + 0.35 * vein + 0.16 * (noise('ember', x // 2, y // 2) - 0.5)
                pixels[x, y + frame * 16] = mix((232, 104, 24), (255, 232, 140), max(0, min(1, heat)))
    return pixels


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8', newline='\n')


def textures():
    animation = {'animation': {'frametime': 3, 'interpolate': True}}
    states = {}
    png(ASSETS / 'textures/block/burning_crack.png', burning(), 16, 16 * FRAMES)
    write(ASSETS / 'textures/block/burning_crack.png.mcmeta', animation)
    write(ASSETS / 'models/block/burning_crack.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'antha:block/burning_crack'}})
    write(ASSETS / 'blockstates/burning_crack.json', {'variants': {'': {'model': 'antha:block/burning_crack'}}})
    for fire in (False, True):
        for part in ('bottom', 'middle', 'top'):
            name = f'iram_flame_{"fire" if fire else "violet"}_{part}'
            png(ASSETS / f'textures/block/{name}.png', flame(part, fire), 16, 16 * FRAMES)
            write(ASSETS / f'textures/block/{name}.png.mcmeta', animation)
            write(ASSETS / f'models/block/{name}.json', {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:translucent',
                                                       'textures': {'cross': f'antha:block/{name}'}})
            states[f'fire={str(fire).lower()},part={part}'] = {'model': f'antha:block/{name}'}
    write(ASSETS / 'blockstates/iram_flame.json', {'variants': states})


if __name__ == '__main__':
    ground()
    pillars()
    gate()
    floating()
    flames()
    structure_file.save(OUTPUT, (WIDTH, HEIGHT, WIDTH), blocks)
    textures()
    print('the crack at the players:', crack(19), 'solid from', min(y for _, y, _ in blocks) - FLOOR, 'to', max(y for _, y, _ in blocks) - FLOOR)
