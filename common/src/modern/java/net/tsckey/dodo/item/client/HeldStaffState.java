package net.tsckey.dodo.item.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.tsckey.dodo.mixin.client.ItemLayerAccessor;
import net.tsckey.dodo.mixin.client.ItemStateAccessor;
import org.joml.Vector3fc;

/** What has to be known about someone with a staff, or in the hands of al-jathoom, when they are drawn. */
public interface HeldStaffState {
    /** Whether they launch with a staff, so that only the staff spins. */
    boolean antha$isSteady();

    void antha$setSteady(boolean steady);

    /** Whether they can't be seen at all. */
    boolean antha$isHidden();

    void antha$setHidden(boolean hidden);

    /** Whether what they hold would be in the way: their body lies in front of the camera. */
    boolean antha$isEmptyHanded();

    void antha$setEmptyHanded(boolean emptyHanded);

    /** In degrees. */
    float antha$getTwirl(HumanoidArm arm);

    void antha$setTwirl(float right, float left);

    /** Draws an item turned around the grip: the middle of the model, which its display translation moves off the hand's origin. */
    static void draw(ItemStackRenderState item, float angle, boolean leftHanded, boolean firstPerson, PoseStack matrices, Runnable original) {
        if (angle == 0.0F || item.isEmpty()) {
            original.run();
            return;
        }
        Vector3fc grip = ((ItemLayerAccessor) ((ItemStateAccessor) item).antha$getLayers()[0]).antha$getTransform().translation();
        float gripX = leftHanded ? -grip.x() : grip.x();
        matrices.pushPose();
        matrices.translate(gripX, grip.y(), grip.z());
        // Wheels forward beside the player. In first person, forward is the other way around the x axis.
        matrices.mulPose(Axis.XP.rotationDegrees(firstPerson ? -angle : angle));
        matrices.translate(-gripX, -grip.y(), -grip.z());
        original.run();
        matrices.popPose();
    }
}
