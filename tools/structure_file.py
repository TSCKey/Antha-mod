"""Writes Minecraft structure files for the other scripts."""
import gzip
import struct

DATA_VERSION = 3953  # Minecraft 1.21


def nbt(kind, value):
    if kind == 3:
        return struct.pack('>i', value)
    if kind == 8:
        return struct.pack('>H', len(value.encode())) + value.encode()
    if kind == 9:
        inner, values = value
        return struct.pack('>bi', inner, len(values)) + b''.join(nbt(inner, v) for v in values)
    return b''.join(struct.pack('>b', k) + nbt(8, name) + nbt(k, v) for name, (k, v) in value.items()) + b'\0'


def save(path, size, blocks):
    """Blocks are {(x, y, z): (name, ((property, value), ...))}. Places that are left out keep what the world has there."""
    chosen = sorted((y, z, x, made) for (x, y, z), made in blocks.items())
    palette = sorted(set(blocks.values()))
    states = []
    for block_name, properties in palette:
        state = {'Name': (8, block_name)}
        if properties:
            state['Properties'] = (10, {key: (8, value) for key, value in properties})
        states.append(state)
    data = {'DataVersion': (3, DATA_VERSION), 'size': (9, (3, list(size))), 'palette': (9, (10, states)),
            'blocks': (9, (10, [{'pos': (9, (3, [x, y, z])), 'state': (3, palette.index(made))} for y, z, x, made in chosen])),
            'entities': (9, (10, []))}
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(b'\x0a\0\0' + nbt(10, data), mtime=0))
    print(path.stem, size, len(chosen), 'blocks')
