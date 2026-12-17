package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Model in Blockbench's "Modded Entity" export format, for Yarn mappings. */
public class AnthaModel extends SinglePartEntityModel<AnthaEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(Antha.MOD_ID, "antha"), "main");

    private final ModelPart root;
    private final ModelPart head;

    public AnthaModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("antha").getChild("torso").getChild("head");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData antha = root.addChild("antha", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData torso = antha.addChild("torso", ModelPartBuilder.create()
                .uv(78, 0).cuboid(-5.0F, -8.0F, -3.5F, 10.0F, 9.0F, 7.0F, new Dilation(0.0F))
                .uv(0, 0).cuboid(-7.0F, -17.0F, -4.5F, 14.0F, 10.0F, 9.0F, new Dilation(0.0F))
                .uv(72, 19).cuboid(-4.0F, -16.5F, -5.5F, 8.0F, 8.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, -18.0F, 0.0F));
        ModelPartData head = torso.addChild("head", ModelPartBuilder.create()
                .uv(46, 0).cuboid(-4.0F, -11.0F, -5.0F, 8.0F, 11.0F, 8.0F, new Dilation(0.0F))
                .uv(98, 35).cuboid(-4.5F, -11.5F, -6.0F, 9.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(68, 35).cuboid(-2.0F, -9.0F, -5.75F, 4.0F, 4.0F, 1.0F, new Dilation(0.0F))
                .uv(102, 19).cuboid(-2.5F, -3.75F, -9.0F, 5.0F, 3.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, -17.0F, -1.0F));
        head.addChild("jaw", ModelPartBuilder.create()
                .uv(78, 35).cuboid(-2.0F, 0.0F, -4.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 35).cuboid(-1.5F, 1.0F, -3.5F, 3.0F, 5.0F, 2.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, -0.75F, -4.5F, 0.3F, 0.0F, 0.0F));
        head.addChild("right_ear", ModelPartBuilder.create()
                .uv(4, 42).cuboid(-5.0F, -1.0F, -0.5F, 5.0F, 2.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.of(-4.0F, -6.0F, -1.0F, 0.0F, 0.0F, -0.5F));
        ModelPartData right_horn = head.addChild("right_horn", ModelPartBuilder.create()
                .uv(90, 19).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F)),
                ModelTransform.of(-2.5F, -10.5F, -1.5F, -0.4F, 0.0F, -0.35F));
        ModelPartData right_horn_middle = right_horn.addChild("right_horn_middle", ModelPartBuilder.create()
                .uv(10, 35).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        right_horn_middle.addChild("right_horn_tip", ModelPartBuilder.create()
                .uv(94, 35).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.1F));
        ModelPartData right_arm = torso.addChild("right_arm", ModelPartBuilder.create()
                .uv(22, 19).cuboid(-4.0F, -2.0F, -2.5F, 4.0F, 10.0F, 5.0F, new Dilation(0.0F)),
                ModelTransform.of(-7.0F, -14.5F, 0.0F, 0.0F, 0.0F, 0.08F));
        ModelPartData right_forearm = right_arm.addChild("right_forearm", ModelPartBuilder.create()
                .uv(40, 19).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.of(-2.0F, 7.5F, 0.0F, -0.15F, 0.0F, 0.0F));
        right_forearm.addChild("right_hand", ModelPartBuilder.create()
                .uv(30, 35).cuboid(-2.0F, 0.0F, -1.5F, 4.0F, 3.0F, 3.0F, new Dilation(0.0F))
                .uv(16, 42).cuboid(-2.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(120, 35).cuboid(-1.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F))
                .uv(124, 35).cuboid(0.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F))
                .uv(20, 42).cuboid(1.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(0, 42).cuboid(2.0F, 0.5F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 8.0F, 0.0F));
        ModelPartData right_leg = antha.addChild("right_leg", ModelPartBuilder.create()
                .uv(0, 19).cuboid(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new Dilation(0.0F)),
                ModelTransform.of(-3.0F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData right_shin = right_leg.addChild("right_shin", ModelPartBuilder.create()
                .uv(56, 19).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        right_shin.addChild("right_foot", ModelPartBuilder.create()
                .uv(18, 35).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new Dilation(0.0F))
                .uv(44, 35).cuboid(-2.0F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new Dilation(0.0F))
                .uv(56, 35).cuboid(0.02F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, 6.5F, 0.0F, -0.5F, 0.0F, 0.0F));
        head.addChild("left_ear", ModelPartBuilder.create()
                .uv(4, 42).mirrored().cuboid(0.0F, -1.0F, -0.5F, 5.0F, 2.0F, 1.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(4.0F, -6.0F, -1.0F, 0.0F, 0.0F, 0.5F));
        ModelPartData left_horn = head.addChild("left_horn", ModelPartBuilder.create()
                .uv(90, 19).mirrored().cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(2.5F, -10.5F, -1.5F, -0.4F, 0.0F, 0.35F));
        ModelPartData left_horn_middle = left_horn.addChild("left_horn_middle", ModelPartBuilder.create()
                .uv(10, 35).mirrored().cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        left_horn_middle.addChild("left_horn_tip", ModelPartBuilder.create()
                .uv(94, 35).mirrored().cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, -0.1F));
        ModelPartData left_arm = torso.addChild("left_arm", ModelPartBuilder.create()
                .uv(22, 19).mirrored().cuboid(0.0F, -2.0F, -2.5F, 4.0F, 10.0F, 5.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(7.0F, -14.5F, 0.0F, 0.0F, 0.0F, -0.08F));
        ModelPartData left_forearm = left_arm.addChild("left_forearm", ModelPartBuilder.create()
                .uv(40, 19).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(2.0F, 7.5F, 0.0F, -0.15F, 0.0F, 0.0F));
        left_forearm.addChild("left_hand", ModelPartBuilder.create()
                .uv(30, 35).mirrored().cuboid(-2.0F, 0.0F, -1.5F, 4.0F, 3.0F, 3.0F, new Dilation(0.0F)).mirrored(false)
                .uv(16, 42).mirrored().cuboid(1.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new Dilation(0.0F)).mirrored(false)
                .uv(120, 35).mirrored().cuboid(0.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F)).mirrored(false)
                .uv(124, 35).mirrored().cuboid(-1.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F)).mirrored(false)
                .uv(20, 42).mirrored().cuboid(-2.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new Dilation(0.0F)).mirrored(false)
                .uv(0, 42).mirrored().cuboid(-3.0F, 0.5F, -1.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.pivot(0.0F, 8.0F, 0.0F));
        ModelPartData left_leg = antha.addChild("left_leg", ModelPartBuilder.create()
                .uv(0, 19).mirrored().cuboid(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(3.0F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData left_shin = left_leg.addChild("left_shin", ModelPartBuilder.create()
                .uv(56, 19).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        left_shin.addChild("left_foot", ModelPartBuilder.create()
                .uv(18, 35).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new Dilation(0.0F)).mirrored(false)
                .uv(44, 35).mirrored().cuboid(0.0F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new Dilation(0.0F)).mirrored(false)
                .uv(56, 35).mirrored().cuboid(-2.02F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(0.0F, 6.5F, 0.0F, -0.5F, 0.0F, 0.0F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(AnthaEntity antha, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        root.traverse().forEach(ModelPart::resetTransform);

        AnthaAction action = antha.getAction();
        boolean headHeld = action == AnthaAction.WIND_UP || action == AnthaAction.CHARGE || action == AnthaAction.RISE;
        if (!headHeld) {
            head.yaw = MathHelper.clamp(headYaw, -60.0F, 60.0F) * MathHelper.RADIANS_PER_DEGREE;
            head.pitch = MathHelper.clamp(headPitch, -40.0F, 40.0F) * MathHelper.RADIANS_PER_DEGREE;
        }
        if (action == AnthaAction.IDLE) {
            animateMovement(AnthaAnimations.WALK, limbAngle, limbDistance, 1.6F, 2.0F);
        }

        updateAnimation(antha.getAnimation(AnthaAction.IDLE), AnthaAnimations.IDLE, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.RISE), AnthaAnimations.RISE, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.HOVER), AnthaAnimations.HOVER, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.LAND), AnthaAnimations.LAND, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.PUNCH), AnthaAnimations.PUNCH, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.KICK), AnthaAnimations.KICK, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.WIND_UP), AnthaAnimations.WIND_UP, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.CHARGE), AnthaAnimations.CHARGE, animationProgress);
        updateAnimation(antha.getAnimation(AnthaAction.ROAR), AnthaAnimations.ROAR, animationProgress);
    }

    @Override
    public ModelPart getPart() {
        return root;
    }
}
