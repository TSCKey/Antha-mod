package net.tsckey.dodo.platform;

import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Entities no longer save themselves into a tag directly. This finds the tag behind it, which the shared code works with. */
public final class SaveData {
    private static final MapCodec<CompoundTag> EVERYTHING = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    private SaveData() {
    }

    /** Whatever is put into it gets saved. */
    public static CompoundTag of(ValueOutput output) {
        if (output instanceof TagValueOutput tag) {
            return tag.buildResult();
        }
        // Something only looks at what would be saved.
        return new CompoundTag();
    }

    public static CompoundTag of(ValueInput input) {
        return input.read(EVERYTHING).orElseGet(CompoundTag::new);
    }
}
