package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** Al-Mi'raj as a hare. It only sits, twitches its nose and eats. */
public class MirajHareModel extends HierarchicalModel<MirajEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("miraj_hare"), "main");
    private static final float EAT_TICKS = 20.0F;

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart nose;
    private final ModelPart rightEar;
    private final ModelPart leftEar;

    public MirajHareModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        torso = body.getChild("torso");
        head = body.getChild("head");
        nose = head.getChild("nose");
        rightEar = head.getChild("right_ear");
        leftEar = head.getChild("left_ear");
    }

    public static LayerDefinition getTexturedModelData() {
        return MirajHareGeometry.create();
    }

    @Override
    public void setupAnim(MirajEntity miraj, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot += Mth.clamp(headYaw, -75.0F, 75.0F) * Mth.DEG_TO_RAD;
        head.xRot += Mth.clamp(headPitch, -35.0F, 35.0F) * Mth.DEG_TO_RAD;
        torso.xRot += Mth.sin(time * 0.12F) * 0.015F;
        float ticks = miraj.getAnimation(AnthaAction.EAT).isStarted() ? MirajModel.getTicks(miraj, AnthaAction.EAT, time) : -1.0F;
        if (ticks >= EAT_TICKS) {
            // It holds perfectly still.
            rightEar.xRot -= 0.25F;
            leftEar.xRot -= 0.25F;
            return;
        }
        if (ticks >= 0) {
            head.xRot += 0.35F + Mth.sin(ticks * 1.6F) * 0.12F;
        }
        nose.y += Mth.sin(time * 0.9F) * 0.25F * Math.max(0.0F, Mth.sin(time * 0.05F));
        // One ear twitches now and then.
        float twitch = Math.max(0.0F, Mth.sin(time * 0.07F) - 0.9F) * 10.0F;
        leftEar.zRot += twitch * Mth.sin(time * 1.5F) * 0.2F;
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
