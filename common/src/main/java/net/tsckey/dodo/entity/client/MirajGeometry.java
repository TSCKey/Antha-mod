package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Al-Mi'raj's shape. Written by tools/build_miraj.py together with the texture: edit that instead. */
final class MirajGeometry {
    private MirajGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -7.0F, -7.0F, 9.0F, 14.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(192, 65).addBox(-1.0F, -8.0F, -5.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(200, 65).addBox(-1.0F, -8.0F, -2.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(208, 65).addBox(-1.0F, -8.0F, 0.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(216, 65).addBox(-1.0F, -8.0F, 3.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -21.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        chest.addOrReplaceChild("spine0", CubeListBuilder.create()
                .texOffs(16, 65).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.5F, -5.0F, -0.5F, 0.0F, 0.0F));
        chest.addOrReplaceChild("spine1", CubeListBuilder.create()
                .texOffs(20, 65).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.5F, -2.0F, -0.5F, 0.0F, 0.0F));
        chest.addOrReplaceChild("spine2", CubeListBuilder.create()
                .texOffs(24, 65).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.5F, 1.0F, -0.5F, 0.0F, 0.0F));
        chest.addOrReplaceChild("spine3", CubeListBuilder.create()
                .texOffs(28, 65).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.5F, 4.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition waist = chest.addOrReplaceChild("waist", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 8.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(224, 65).addBox(-1.0F, -4.0F, 2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(232, 65).addBox(-1.0F, -4.0F, 5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 5.0F, 0.2F, 0.0F, 0.0F));
        PartDefinition haunch = waist.addOrReplaceChild("haunch", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-4.5F, -4.0F, -1.0F, 9.0F, 12.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, -0.45F, 0.0F, 0.0F));
        haunch.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(154, 43).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, 9.5F, 0.7F, 0.0F, 0.0F));
        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-2.5F, -3.5F, -8.0F, 5.0F, 7.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.5F, -5.5F, -0.55F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane0", CubeListBuilder.create()
                .texOffs(32, 65).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, -6.0F, -0.6F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane1", CubeListBuilder.create()
                .texOffs(38, 65).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, -3.5F, -0.6F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane2", CubeListBuilder.create()
                .texOffs(44, 65).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -3.0F, -1.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(124, 27).addBox(-3.5F, -5.0F, -7.0F, 7.0F, 7.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(172, 43).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(106, 65).addBox(-1.0F, 1.7F, -11.8F, 2.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(240, 65).addBox(-2.0F, 1.8F, -9.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F))
                .texOffs(244, 65).addBox(1.0F, 1.8F, -9.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, -7.0F, 0.8F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(128, 43).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(248, 65).addBox(-1.0F, -2.0F, -9.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, 2.0F, -2.0F, 0.12F, 0.0F, 0.0F));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(102, 56).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, -4.6F, -4.0F, 0.55F, 0.0F, 0.0F));
        PartDefinition horn0 = horn.addOrReplaceChild("horn0", CubeListBuilder.create()
                .texOffs(122, 56).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition horn1 = horn0.addOrReplaceChild("horn1", CubeListBuilder.create()
                .texOffs(138, 56).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(-0.35F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition horn2 = horn1.addOrReplaceChild("horn2", CubeListBuilder.create()
                .texOffs(50, 65).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition horn3 = horn2.addOrReplaceChild("horn3", CubeListBuilder.create()
                .texOffs(62, 65).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.35F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition horn4 = horn3.addOrReplaceChild("horn4", CubeListBuilder.create()
                .texOffs(112, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition horn5 = horn4.addOrReplaceChild("horn5", CubeListBuilder.create()
                .texOffs(120, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        horn5.addOrReplaceChild("horn6", CubeListBuilder.create()
                .texOffs(152, 65).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(154, 27).addBox(-1.5F, -14.0F, -0.5F, 3.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, -4.2F, -0.2F, -1.6F, -0.2F, -0.22F));
        PartDefinition right_thigh = haunch.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 14.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.4F, 4.6F, 4.0F, -0.3F, 0.0F, 0.0F));
        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 16.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-0.2F, 9.5F, -2.0F, 1.15F, 0.0F, 0.0F));
        right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(28, 27).addBox(-1.5F, -1.5F, -11.0F, 3.0F, 3.0F, 13.0F, new CubeDeformation(-0.05F))
                .texOffs(156, 65).addBox(0.4F, 0.0F, -13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(164, 65).addBox(-1.4F, 0.0F, -13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.8F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition right_arm = chest.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(162, 27).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, 3.5F, -4.0F, 0.35F, 0.0F, 0.0F));
        PartDefinition right_wrist = right_arm.addOrReplaceChild("right_wrist", CubeListBuilder.create()
                .texOffs(234, 27).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 11.0F, 3.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.65F, 0.0F, 0.0F));
        right_wrist.addOrReplaceChild("right_paw", CubeListBuilder.create()
                .texOffs(154, 56).addBox(-1.5F, -1.0F, -4.0F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 72).addBox(0.4F, 0.0F, -5.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(6, 72).addBox(-1.4F, 0.0F, -5.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.3F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(176, 27).addBox(-1.5F, -14.0F, -0.5F, 3.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, -4.2F, -0.2F, -1.6F, 0.2F, 0.22F));
        PartDefinition left_thigh = haunch.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 14.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.4F, 4.6F, 4.0F, -0.3F, 0.0F, 0.0F));
        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(148, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 16.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.2F, 9.5F, -2.0F, 1.15F, 0.0F, 0.0F));
        left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(60, 27).addBox(-1.5F, -1.5F, -11.0F, 3.0F, 3.0F, 13.0F, new CubeDeformation(-0.05F))
                .texOffs(172, 65).addBox(-1.4F, 0.0F, -13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(180, 65).addBox(0.4F, 0.0F, -13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.8F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition left_arm = chest.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(184, 27).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.0F, 3.5F, -4.0F, 0.35F, 0.0F, 0.0F));
        PartDefinition left_wrist = left_arm.addOrReplaceChild("left_wrist", CubeListBuilder.create()
                .texOffs(244, 27).addBox(-1.0F, -1.0F, -1.5F, 2.0F, 11.0F, 3.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.65F, 0.0F, 0.0F));
        left_wrist.addOrReplaceChild("left_paw", CubeListBuilder.create()
                .texOffs(170, 56).addBox(-1.5F, -1.0F, -4.0F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(12, 72).addBox(-1.4F, 0.0F, -5.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(18, 72).addBox(0.4F, 0.0F, -5.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.3F, 0.0F, 0.0F));
        PartDefinition mound = root.addOrReplaceChild("mound", CubeListBuilder.create()
                .texOffs(160, 0).addBox(-8.0F, -2.0F, -8.0F, 16.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 43).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        mound.addOrReplaceChild("shard0", CubeListBuilder.create()
                .texOffs(190, 43).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.0F, -2.0F, -4.0F, 0.5F, 0.6F, 0.2F));
        mound.addOrReplaceChild("shard1", CubeListBuilder.create()
                .texOffs(208, 43).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.0F, -2.0F, -6.0F, 0.6F, -0.4F, 0.2F));
        mound.addOrReplaceChild("shard2", CubeListBuilder.create()
                .texOffs(226, 43).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.0F, -2.0F, 4.0F, -0.5F, 0.5F, 0.2F));
        mound.addOrReplaceChild("shard3", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, -2.0F, 5.0F, -0.6F, -0.7F, 0.2F));
        mound.addOrReplaceChild("shard4", CubeListBuilder.create()
                .texOffs(18, 56).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.2F, 0.3F, 0.2F));
        root.addOrReplaceChild("loose_hide", CubeListBuilder.create()
                .texOffs(40, 43).addBox(-7.0F, -1.0F, -6.0F, 14.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(36, 56).addBox(-4.0F, -2.0F, -4.0F, 9.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(186, 56).addBox(-6.0F, -3.0F, -5.0F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("loose_ribs", CubeListBuilder.create()
                .texOffs(92, 27).addBox(-1.0F, -2.0F, -7.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(24, 72).addBox(-5.0F, -2.0F, -6.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(34, 72).addBox(1.0F, -2.0F, -6.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(74, 65).addBox(-6.0F, -6.0F, -6.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(78, 65).addBox(5.0F, -6.0F, -6.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(44, 72).addBox(-5.0F, -6.5F, -6.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(50, 72).addBox(3.0F, -6.5F, -6.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(56, 72).addBox(-5.0F, -2.0F, -3.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(66, 72).addBox(1.0F, -2.0F, -3.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(70, 56).addBox(-6.0F, -8.0F, -3.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(74, 56).addBox(5.0F, -8.0F, -3.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(76, 72).addBox(-5.0F, -8.5F, -3.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(82, 72).addBox(3.0F, -8.5F, -3.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(88, 72).addBox(-5.0F, -2.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(98, 72).addBox(1.0F, -2.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(78, 56).addBox(-6.0F, -8.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(82, 56).addBox(5.0F, -8.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(108, 72).addBox(-5.0F, -8.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(114, 72).addBox(3.0F, -8.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(120, 72).addBox(-5.0F, -2.0F, 2.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(130, 72).addBox(1.0F, -2.0F, 2.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(206, 56).addBox(-6.0F, -7.0F, 2.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(210, 56).addBox(5.0F, -7.0F, 2.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(140, 72).addBox(-5.0F, -7.5F, 2.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(146, 72).addBox(3.0F, -7.5F, 2.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(152, 72).addBox(-5.0F, -2.0F, 5.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(162, 72).addBox(1.0F, -2.0F, 5.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(128, 65).addBox(-6.0F, -5.0F, 5.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(132, 65).addBox(5.0F, -5.0F, 5.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(172, 72).addBox(-5.0F, -5.5F, 5.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(178, 72).addBox(3.0F, -5.5F, 5.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("loose_eye", CubeListBuilder.create()
                .texOffs(86, 56).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("loose_ear", CubeListBuilder.create()
                .texOffs(198, 27).addBox(-1.5F, -14.0F, -0.5F, 3.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("loose_leg", CubeListBuilder.create()
                .texOffs(206, 27).addBox(-2.0F, -5.0F, -9.0F, 4.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(92, 43).addBox(-1.5F, -4.0F, 0.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(116, 43).addBox(-1.5F, -9.0F, 7.0F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition loose_horn = root.addOrReplaceChild("loose_horn", CubeListBuilder.create()
                .texOffs(214, 56).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.12F, 0.0F, 0.1F));
        PartDefinition loose_horn0 = loose_horn.addOrReplaceChild("loose_horn0", CubeListBuilder.create()
                .texOffs(234, 56).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition loose_horn1 = loose_horn0.addOrReplaceChild("loose_horn1", CubeListBuilder.create()
                .texOffs(0, 65).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(-0.35F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition loose_horn2 = loose_horn1.addOrReplaceChild("loose_horn2", CubeListBuilder.create()
                .texOffs(82, 65).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition loose_horn3 = loose_horn2.addOrReplaceChild("loose_horn3", CubeListBuilder.create()
                .texOffs(94, 65).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.35F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition loose_horn4 = loose_horn3.addOrReplaceChild("loose_horn4", CubeListBuilder.create()
                .texOffs(136, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        PartDefinition loose_horn5 = loose_horn4.addOrReplaceChild("loose_horn5", CubeListBuilder.create()
                .texOffs(144, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        loose_horn5.addOrReplaceChild("loose_horn6", CubeListBuilder.create()
                .texOffs(188, 65).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.0F, 0.42F, 0.0F));
        return LayerDefinition.create(model, 256, 256);
    }
}
