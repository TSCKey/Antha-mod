package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Slain's shape. Written by tools/build_slayed.py together with his texture: edit that instead. */
final class SlayedGeometry {
    private SlayedGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition antha = root.addOrReplaceChild("antha", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition torso = antha.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-5.5F, -4.0F, -4.0F, 11.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 41).addBox(-5.0F, -12.0F, -3.0F, 10.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(32, 41).addBox(-6.5F, -11.0F, -4.25F, 13.0F, 7.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 25).addBox(-7.5F, -18.0F, -4.5F, 15.0F, 7.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -18.0F, 0.0F, 0.08F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 17.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.5F, -14.0F, 2.5F, 0.75F, -0.45F, 0.0F));
        torso.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(48, 25).addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.5F, -8.0F, -1.5F, -0.25F, 2.3F, 0.2F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -16.0F, -5.5F, 9.0F, 16.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(74, 88).addBox(-4.5F, -16.25F, -6.5F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(110, 56).addBox(-5.0F, -15.25F, -6.4F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(114, 56).addBox(4.0F, -15.25F, -6.4F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(52, 88).addBox(-4.5F, -6.25F, -6.6F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -18.0F, -2.0F, -0.08F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(56, 69).addBox(-3.5F, 0.0F, -5.5F, 7.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(6, 88).addBox(-1.5F, 3.0F, -5.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.75F, -1.5F, 0.2F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(16, 88).addBox(-6.0F, -1.5F, -0.5F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.5F, -10.0F, 0.5F, 0.0F, -0.35F, -0.45F));
        PartDefinition right_horn = head.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(82, 69).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.8F, -15.5F, -0.5F, -0.3F, 0.0F, -0.3F));
        PartDefinition right_horn_middle = right_horn.addOrReplaceChild("right_horn_middle", CubeListBuilder.create()
                .texOffs(22, 79).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, -0.45F, 0.0F, -0.12F));
        PartDefinition right_horn_tip = right_horn_middle.addOrReplaceChild("right_horn_tip", CubeListBuilder.create()
                .texOffs(46, 79).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.7F, 0.0F, -0.1F));
        right_horn_tip.addOrReplaceChild("right_horn_end", CubeListBuilder.create()
                .texOffs(30, 88).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition right_arm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-5.5F, -2.5F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-7.5F, -15.5F, 0.0F, 0.0F, 0.0F, 0.1F));
        PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(74, 41).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 69).addBox(-3.5F, 5.5F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.5F, 8.0F, 0.0F, -0.15F, 0.0F, 0.0F));
        right_forearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(94, 69).addBox(-3.0F, -0.5F, -2.5F, 6.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(62, 79).addBox(-3.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(72, 79).addBox(-1.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(82, 79).addBox(1.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(92, 79).addBox(2.5F, 1.0F, -3.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_leg = antha.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(78, 25).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.25F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        PartDefinition right_shin = right_leg.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(38, 56).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(54, 56).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(34, 88).addBox(0.0F, -1.5F, -0.5F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.5F, -10.0F, 0.5F, 0.0F, 0.35F, 0.45F));
        PartDefinition left_horn = head.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .texOffs(116, 69).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.8F, -15.5F, -0.5F, -0.3F, 0.0F, 0.3F));
        PartDefinition left_horn_middle = left_horn.addOrReplaceChild("left_horn_middle", CubeListBuilder.create()
                .texOffs(34, 79).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, -0.45F, 0.0F, 0.12F));
        PartDefinition left_horn_tip = left_horn_middle.addOrReplaceChild("left_horn_tip", CubeListBuilder.create()
                .texOffs(54, 79).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.5F, 0.0F, -0.7F, 0.0F, 0.1F));
        left_horn_tip.addOrReplaceChild("left_horn_end", CubeListBuilder.create()
                .texOffs(48, 88).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition left_arm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-0.5F, -2.5F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(7.5F, -15.5F, 0.0F, 0.0F, 0.0F, -0.1F));
        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(94, 41).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(28, 69).addBox(-3.5F, 5.5F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.5F, 8.0F, 0.0F, -0.15F, 0.0F, 0.0F));
        left_forearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(0, 79).addBox(-3.0F, -0.5F, -2.5F, 6.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(98, 79).addBox(1.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(108, 79).addBox(-1.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(118, 79).addBox(-3.0F, 3.5F, -2.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 88).addBox(-3.5F, 1.0F, -3.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_leg = antha.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(100, 25).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.25F, -18.0F, 0.0F, -0.35F, 0.0F, 0.0F));
        PartDefinition left_shin = left_leg.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(74, 56).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.85F, 0.0F, 0.0F));
        left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(90, 56).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        return LayerDefinition.create(model, 128, 128);
    }
}
