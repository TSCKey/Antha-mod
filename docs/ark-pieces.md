# Changing the ark

`tools/build_ark.py` sculpts the ark and writes both of its structure files. To change the ship, edit the script
and run `python tools/build_ark.py preview.png` in the project folder; the picture shows it from three sides.
`gradlew :fabric:1.21.1:runClientCheck -Pcheck=ark` then takes photos of it in the game.

You can also overwrite the two files with a build of your own:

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

Air is skipped when the ark is placed. The ship is 23 × 24 blocks, 40 long for the bow and 32 for the stern, with
the deck on layer 10 and the spawn block on top of it, at the first layer of the stern.

Everything inside the two boxes is protected, including the air: survival players can't place or break blocks there,
and explosions, fire and snow don't affect it. Creative players can still change it. The game only knows about arks
that generated with the world, so one placed with `/place` isn't protected.
