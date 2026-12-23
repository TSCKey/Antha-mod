package net.tsckey.dodo.item.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Which piece of a staff is being drawn. See StaffPieces. */
public record StaffPieceProperty() implements RangeSelectItemModelProperty {
    public static final MapCodec<StaffPieceProperty> CODEC = MapCodec.unit(new StaffPieceProperty());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel world, @Nullable ItemOwner owner, int seed) {
        return StaffPieces.getProperty(seed);
    }

    @Override
    public MapCodec<StaffPieceProperty> type() {
        return CODEC;
    }
}
