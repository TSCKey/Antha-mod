package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import org.joml.Vector3f;

public class SlayedModel extends HierarchicalModel<SlayedEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("slayed"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart torso;
    private final ModelPart head;

    public SlayedModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("antha");
        this.torso = body.getChild("torso");
        this.head = torso.getChild("head");
    }

    public static LayerDefinition getTexturedModelData() {
        return SlayedGeometry.create();
    }

    @Override
    public void setupAnim(SlayedEntity slayed, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        AnthaAction action = slayed.getAction();
        switch (action) {
            case WIND_UP, CHARGE, CHAINED, BREAK_FREE -> {
            }
            default -> {
                head.yRot += Mth.clamp(headYaw, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
                head.xRot += Mth.clamp(headPitch, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
            }
        }
        if (action == AnthaAction.IDLE) {
            animateWalk(AnthaAnimations.WALK, limbAngle, limbDistance, 1.2F, 1.4F);
        }

        animate(slayed.getAnimation(AnthaAction.IDLE), AnthaAnimations.IDLE, animationProgress);
        animate(slayed.getAnimation(AnthaAction.PUNCH), AnthaAnimations.PUNCH, animationProgress);
        animate(slayed.getAnimation(AnthaAction.KICK), AnthaAnimations.KICK, animationProgress);
        animate(slayed.getAnimation(AnthaAction.WIND_UP), AnthaAnimations.WIND_UP, animationProgress);
        animate(slayed.getAnimation(AnthaAction.CHARGE), AnthaAnimations.CHARGE, animationProgress);
        animate(slayed.getAnimation(AnthaAction.ROAR), AnthaAnimations.ROAR, animationProgress);
        animate(slayed.getAnimation(AnthaAction.CHAINED), SlayedAnimations.CHAINED, animationProgress);
        animate(slayed.getAnimation(AnthaAction.BREAK_FREE), SlayedAnimations.BREAK_FREE, animationProgress);
        animate(slayed.getAnimation(AnthaAction.PULL), SlayedAnimations.PULL, animationProgress);
        animate(slayed.getAnimation(AnthaAction.HOLD), SlayedAnimations.HOLD, animationProgress);
        animate(slayed.getAnimation(AnthaAction.AIM), SlayedAnimations.AIM, animationProgress);
        animate(slayed.getAnimation(AnthaAction.LOCK), SlayedAnimations.LOCK, animationProgress);
        animate(slayed.getAnimation(AnthaAction.BEAM), SlayedAnimations.BEAM, animationProgress);
    }

    /** For his body, which isn't a SlayedEntity. */
    void showFall(float ticks) {
        root.getAllParts().forEach(ModelPart::resetPose);
        KeyframeAnimations.animate(this, SlayedAnimations.FALL, (long) (ticks * 50), 1.0F, new Vector3f());
    }

    /** Moves to the middle of his open chest, a little in front of it. */
    public void toChest(PoseStack matrices) {
        follow(matrices, root, body, torso);
        matrices.translate(0, -5 / 16.0F, -1 / 16.0F);
    }

    public void toFoot(PoseStack matrices, boolean right) {
        ModelPart leg = body.getChild(right ? "right_leg" : "left_leg");
        ModelPart shin = leg.getChild(right ? "right_shin" : "left_shin");
        follow(matrices, root, body, leg, shin, shin.getChild(right ? "right_foot" : "left_foot"));
        matrices.translate(0, 5 / 16.0F, 0);
    }

    public void toWrist(PoseStack matrices, boolean right) {
        ModelPart arm = torso.getChild(right ? "right_arm" : "left_arm");
        follow(matrices, root, body, torso, arm, arm.getChild(right ? "right_forearm" : "left_forearm"));
        matrices.translate(0, 7 / 16.0F, 0);
    }

    public void toEye(PoseStack matrices) {
        follow(matrices, root, body, torso, head);
        matrices.translate(0, -10.5F / 16.0F, -5.5F / 16.0F);
    }

    private static void follow(PoseStack matrices, ModelPart... parts) {
        for (ModelPart part : parts) {
            part.translateAndRotate(matrices);
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
