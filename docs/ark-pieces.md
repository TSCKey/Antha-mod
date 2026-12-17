# Replacing the ark

The ark is two structure files, which you can overwrite with your own build:

- `common/src/main/resources/data/antha/structure/ark/bow.nbt` (front half)
- `common/src/main/resources/data/antha/structure/ark/stern.nbt` (back half)

Rules for both halves:

- Save them with structure blocks, at most 48 blocks per side, with the ship's
  length along Z (north to south) and the bow at the north end.
- Give both the same width (X) and height (Y), starting at the same X and Y.
- The stern is placed directly after the bow's last Z layer, so you can split the
  ship anywhere along its length.
- Include exactly one Antha Spawn Block, standing on the deck, in either half. It
  marks the center of the arena, which reaches 48 blocks in every direction.
- Point its first line (اِبْتَعِدْ...) at the bow. Antha lands 2 blocks in front of
  that side, so leave a free spot there.
- Leave about 10 blocks of open air above the deck, so Antha can fly around it.

Air is skipped when the ark is placed. The placeholder is 15 × 11 × 30 per half,
with the deck on layer 7 and the spawn block on top of it, at the first layer of the stern.
