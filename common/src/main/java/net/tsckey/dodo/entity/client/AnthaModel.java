package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Model in Blockbench's "Modded Entity" export format. */
public class AnthaModel extends HierarchicalModel<AnthaEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("antha"), "main");

    private final ModelPart root;
    private final ModelPart head;

    public AnthaModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("antha").getChild("torso").getChild("head");
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition root = modelData.getRoot();
        PartDefinition antha = root.addOrReplaceChild("antha", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition torso = antha.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-5.0F, -8.0F, -3.5F, 10.0F, 9.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-7.0F, -17.0F, -4.5F, 14.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(72, 19).addBox(-4.0F, -16.5F, -5.5F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -18.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-4.0F, -11.0F, -5.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(98, 35).addBox(-4.5F, -11.5F, -6.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(68, 35).addBox(-2.0F, -9.0F, -5.75F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(102, 19).addBox(-2.5F, -3.75F, -9.0F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -17.0F, -1.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(78, 35).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 35).addBox(-1.5F, 1.0F, -3.5F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.75F, -4.5F, 0.3F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(4, 42).addBox(-5.0F, -1.0F, -0.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, -6.0F, -1.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition right_horn = head.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.5F, -10.5F, -1.5F, -0.4F, 0.0F, -0.35F));
        PartDefinition right_horn_middle = right_horn.addOrReplaceChild("right_horn_middle", CubeListBuilder.create()
                .texOffs(10, 35).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        right_horn_middle.addOrReplaceChild("right_horn_tip", CubeListBuilder.create()
                .texOffs(94, 35).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.1F));
        PartDefinition right_arm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(22, 19).addBox(-4.0F, -2.0F, -2.5F, 4.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-7.0F, -14.5F, 0.0F, 0.0F, 0.0F, 0.08F));
        PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(40, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 7.5F, 0.0F, -0.15F, 0.0F, 0.0F));
        right_forearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(30, 35).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(16, 42).addBox(-2.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(120, 35).addBox(-1.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(124, 35).addBox(0.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 42).addBox(1.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 42).addBox(2.0F, 0.5F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition right_leg = antha.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.0F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        PartDefinition right_shin = right_leg.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(56, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(18, 35).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(44, 35).addBox(-2.0F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(56, 35).addBox(0.02F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.5F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(4, 42).mirror().addBox(0.0F, -1.0F, -0.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(4.0F, -6.0F, -1.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition left_horn = head.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .texOffs(90, 19).mirror().addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(2.5F, -10.5F, -1.5F, -0.4F, 0.0F, 0.35F));
        PartDefinition left_horn_middle = left_horn.addOrReplaceChild("left_horn_middle", CubeListBuilder.create()
                .texOffs(10, 35).mirror().addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        left_horn_middle.addOrReplaceChild("left_horn_tip", CubeListBuilder.create()
                .texOffs(94, 35).mirror().addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.75F, 0.0F, -0.1F));
        PartDefinition left_arm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(22, 19).mirror().addBox(0.0F, -2.0F, -2.5F, 4.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(7.0F, -14.5F, 0.0F, 0.0F, 0.0F, -0.08F));
        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(40, 19).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(2.0F, 7.5F, 0.0F, -0.15F, 0.0F, 0.0F));
        left_forearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(30, 35).mirror().addBox(-2.0F, 0.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(16, 42).mirror().addBox(1.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(120, 35).mirror().addBox(0.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(124, 35).mirror().addBox(-1.0F, 3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(20, 42).mirror().addBox(-2.0F, 3.0F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 42).mirror().addBox(-3.0F, 0.5F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition left_leg = antha.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 19).mirror().addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(3.0F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        PartDefinition left_shin = left_leg.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(56, 19).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(18, 35).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(44, 35).mirror().addBox(0.0F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(56, 35).mirror().addBox(-2.02F, 3.25F, -2.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(AnthaEntity antha, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        AnthaAction action = antha.getAction();
        boolean headHeld = action == AnthaAction.WIND_UP || action == AnthaAction.CHARGE || action == AnthaAction.RISE;
        if (!headHeld) {
            head.yRot = Mth.clamp(headYaw, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
            head.xRot = Mth.clamp(headPitch, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        }
        if (action == AnthaAction.IDLE) {
            animateWalk(AnthaAnimations.WALK, limbAngle, limbDistance, 1.6F, 2.0F);
        }

        animate(antha.getAnimation(AnthaAction.IDLE), AnthaAnimations.IDLE, animationProgress);
        animate(antha.getAnimation(AnthaAction.RISE), AnthaAnimations.RISE, animationProgress);
        animate(antha.getAnimation(AnthaAction.HOVER), AnthaAnimations.HOVER, animationProgress);
        animate(antha.getAnimation(AnthaAction.LAND), AnthaAnimations.LAND, animationProgress);
        animate(antha.getAnimation(AnthaAction.PUNCH), AnthaAnimations.PUNCH, animationProgress);
        animate(antha.getAnimation(AnthaAction.KICK), AnthaAnimations.KICK, animationProgress);
        animate(antha.getAnimation(AnthaAction.WIND_UP), AnthaAnimations.WIND_UP, animationProgress);
        animate(antha.getAnimation(AnthaAction.CHARGE), AnthaAnimations.CHARGE, animationProgress);
        animate(antha.getAnimation(AnthaAction.ROAR), AnthaAnimations.ROAR, animationProgress);
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
