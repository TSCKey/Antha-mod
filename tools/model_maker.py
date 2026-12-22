"""What the scripts that build models share: painting boxes, packing them on a texture and writing both down.

Model coordinates: x to the left of the mob, y down, z to its back.
"""
import math
import struct
import zlib

CLEAR = (0, 0, 0, 0)


def noise(*key):
    """The same random number from 0 to 1 for the same place every time."""
    return zlib.crc32(repr(key).encode()) / 0xFFFFFFFF


def shade(color, amount):
    return tuple(max(0, min(255, round(c * amount))) for c in color[:3])


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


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


def pack(boxes, size_limit):
    """Finds room on the texture, tallest boxes first."""
    x = y = row = 0
    for box in sorted(boxes, key=lambda b: -(b['size'][1] + b['size'][2])):
        w, h, d = box['size']
        if x + 2 * (w + d) > size_limit:
            x, y, row = 0, y + row, 0
        box['uv'] = x, y
        x, row = x + 2 * (w + d), max(row, h + d)
        assert y + row <= size_limit, 'the texture is full'


def java(parts, size, name, whose, script):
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

/** ''' + whose + ''' shape. Written by tools/''' + script + ''' together with the texture: edit that instead. */
final class ''' + name + ''' {
    private ''' + name + '''() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
''' + '\n'.join(lines) + f'''
        return LayerDefinition.create(model, {size}, {size});
    }}
}}
'''
