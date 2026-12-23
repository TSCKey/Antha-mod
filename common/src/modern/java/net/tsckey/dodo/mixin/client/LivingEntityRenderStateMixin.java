package net.tsckey.dodo.mixin.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.tsckey.dodo.item.client.HeldStaffState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements HeldStaffState {
    @Unique
    private boolean antha$steady;
    @Unique
    private boolean antha$hidden;
    @Unique
    private boolean antha$emptyHanded;
    @Unique
    private float antha$rightTwirl;
    @Unique
    private float antha$leftTwirl;

    @Override
    public boolean antha$isSteady() {
        return antha$steady;
    }

    @Override
    public void antha$setSteady(boolean steady) {
        antha$steady = steady;
    }

    @Override
    public boolean antha$isHidden() {
        return antha$hidden;
    }

    @Override
    public void antha$setHidden(boolean hidden) {
        antha$hidden = hidden;
    }

    @Override
    public boolean antha$isEmptyHanded() {
        return antha$emptyHanded;
    }

    @Override
    public void antha$setEmptyHanded(boolean emptyHanded) {
        antha$emptyHanded = emptyHanded;
    }

    @Override
    public float antha$getTwirl(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? antha$rightTwirl : antha$leftTwirl;
    }

    @Override
    public void antha$setTwirl(float right, float left) {
        antha$rightTwirl = right;
        antha$leftTwirl = left;
    }
}
