package net.tsckey.dodo.iram.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.JathoomEntity;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;

/** Al-jathoom, at the bed and as the Nasnas' shadow in the fight. */
public class JathoomModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("jathoom"), "main");
    private static final int FINGERS = 4;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;

    public JathoomModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
        body = root.getChild("body");
        head = body.getChild("head");
    }

    public static LayerDefinition getTexturedModelData() {
        return JathoomGeometry.create();
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float breath = Mth.sin(time * 0.11F);
        body.xRot = 0.16F + 0.02F * breath;
        head.xRot = 0.14F - 0.03F * breath;
        for (Side side : Side.values()) {
            arm(side, -0.25F + 0.03F * breath, 0.12F, -0.35F, 0.12F);
            leg(side, -0.4F, 0.6F);
        }
        if (entity instanceof NasnasShadowEntity shadow) {
            float ticks = shadow.getActionTicks() + time - (int) time;
            switch (shadow.getAction()) {
                case SLASH -> slash(ticks);
                case APPEAR -> {
                    float progress = smooth(ticks / NasnasShadowEntity.RISE_TICKS);
                    arm(Side.RIGHT, Mth.lerp(progress, -2.6F, -0.9F), 0.3F, -0.4F, 0.1F);
                    arm(Side.LEFT, Mth.lerp(progress, -2.4F, -0.7F), 0.3F, -0.4F, 0.1F);
                }
                default -> {
                }
            }
        }
        if (entity instanceof JathoomEntity jathoom) {
            float ticks = jathoom.getSceneTicks() + time - (int) time;
            switch (jathoom.getScene()) {
                case STAND, LEAVE -> lean(1.0F, breath);
                case HAND -> {
                    lean(1.0F, breath);
                    float close = smooth(ticks / 14.0F);
                    arm(Side.RIGHT, Mth.lerp(close, -0.95F, -1.45F), 0.05F, -0.25F, 0.12F + 0.1F * close);
                }
                case SINK -> {
                    float progress = smooth(ticks / 20.0F);
                    lean(1.0F, breath);
                    head.xRot = Mth.lerp(progress, 0.4F, -0.5F);
                    arm(Side.RIGHT, Mth.lerp(progress, -1.45F, -2.4F), 0.15F, -0.3F, -0.1F);
                    arm(Side.LEFT, Mth.lerp(progress, -0.5F, -2.1F), 0.35F, -0.4F, -0.1F);
                }
                case FALL -> {
                    // He looks up at the one he holds.
                    float wave = Mth.sin(time * 0.35F);
                    body.xRot = -0.12F + 0.04F * wave;
                    head.xRot = -1.15F;
                    arm(Side.RIGHT, -2.75F + 0.05F * wave, 0.2F, -0.15F, -0.15F);
                    arm(Side.LEFT, -2.6F - 0.05F * wave, 0.28F, -0.2F, -0.15F);
                    leg(Side.RIGHT, 0.25F + 0.12F * wave, 0.5F);
                    leg(Side.LEFT, 0.05F - 0.12F * wave, 0.8F);
                }
                default -> {
                }
            }
        }
    }

    /** Bent over the bed, with one hand already on its way. */
    private void lean(float amount, float breath) {
        body.xRot += 0.34F * amount;
        head.xRot += 0.3F * amount;
        arm(Side.RIGHT, -0.95F + 0.05F * breath, 0.05F, -0.45F, 0.1F);
        arm(Side.LEFT, -0.55F - 0.04F * breath, 0.2F, -0.5F, 0.15F);
        for (Side side : Side.values()) {
            leg(side, -0.45F, 0.7F);
        }
    }

    /** With the hand he doesn't have himself. */
    private void slash(float ticks) {
        float raise = smooth(ticks / 7.0F);
        float strike = smooth((ticks - NasnasShadowEntity.SLASH_HIT_TICK + 2.5F) / 3.5F);
        body.xRot += -0.25F * raise + 0.7F * strike;
        body.yRot = -0.5F * raise + 1.0F * strike;
        head.xRot -= 0.3F * strike;
        arm(Side.RIGHT, -2.7F * raise + 2.0F * strike, 0.45F * raise - 0.7F * strike, -0.6F * raise + 0.5F * strike, 0.12F);
        arm(Side.LEFT, 0.4F * strike - 0.3F, 0.4F, -0.4F, 0.1F);
        leg(Side.RIGHT, 0.3F * strike - 0.4F, 0.6F);
        leg(Side.LEFT, -0.4F * strike - 0.4F, 0.7F);
    }

    private void arm(Side side, float forward, float out, float elbow, float spread) {
        ModelPart arm = body.getChild(side.name + "_arm");
        arm.xRot = forward;
        arm.zRot = -side.sign * out;
        ModelPart lower = arm.getChild(side.name + "_elbow");
        lower.xRot = elbow;
        ModelPart hand = lower.getChild(side.name + "_hand");
        for (int i = 0; i < FINGERS; i++) {
            ModelPart finger = hand.getChild(side.name + "_finger" + i);
            finger.xRot = -0.15F;
            finger.zRot = -side.sign * (i - 1.5F) * (0.12F + spread);
        }
    }

    private void leg(Side side, float thigh, float shin) {
        ModelPart upper = root.getChild(side.name + "_thigh");
        upper.xRot = thigh;
        ModelPart lower = upper.getChild(side.name + "_shin");
        lower.xRot = shin;
        lower.getChild(side.name + "_foot").xRot = -thigh - shin;
    }

    static float smooth(float progress) {
        float t = Mth.clamp(progress, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private enum Side {
        RIGHT("right", -1.0F), LEFT("left", 1.0F);

        private final String name;
        private final float sign;

        Side(String name, float sign) {
            this.name = name;
            this.sign = sign;
        }
    }
}
