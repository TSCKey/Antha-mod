package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Kalkabot's shape. Written by tools/build_kalkabot.py together with the texture: edit that instead. */
final class KalkabotGeometry {
    private KalkabotGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-6.0F, -6.0F, -8.0F, 12.0F, 11.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        chest.addOrReplaceChild("chest_hair", CubeListBuilder.create()
                .texOffs(28, 104).addBox(-4.5F, -4.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(200, 69).addBox(-1.5F, -6.0F, 1.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(250, 96).addBox(1.5F, -5.0F, 0.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(32, 104).addBox(3.5F, -4.0F, 2.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.0F, -4.0F, -0.45F, 0.0F, 0.0F));
        chest.addOrReplaceChild("chest_hair_back", CubeListBuilder.create()
                .texOffs(0, 104).addBox(-4.5F, -5.0F, 1.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(204, 69).addBox(-2.5F, -6.0F, -1.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(150, 69).addBox(0.5F, -7.0F, 1.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(4, 104).addBox(3.5F, -5.0F, 0.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition abdomen = chest.addOrReplaceChild("abdomen", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 13.0F, 13.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 5.0F, 0.32F, 0.0F, 0.0F));
        abdomen.addOrReplaceChild("abdomen_hair", CubeListBuilder.create()
                .texOffs(36, 104).addBox(-5.5F, -4.0F, -1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(208, 69).addBox(-2.5F, -6.0F, 1.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(154, 69).addBox(0.5F, -7.0F, -1.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(8, 104).addBox(3.5F, -5.0F, 1.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -7.0F, 5.0F, -0.55F, 0.0F, 0.0F));
        PartDefinition rear = abdomen.addOrReplaceChild("rear", CubeListBuilder.create()
                .texOffs(0, 69).addBox(-5.5F, -6.0F, 0.0F, 11.0F, 11.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, 12.0F, 0.2F, 0.0F, 0.0F));
        rear.addOrReplaceChild("rear_hair", CubeListBuilder.create()
                .texOffs(12, 104).addBox(-4.5F, -5.0F, 0.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(158, 69).addBox(-1.5F, -7.0F, 2.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(212, 69).addBox(1.5F, -6.0F, 0.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 104).addBox(3.5F, -5.0F, 2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.0F, 3.0F, -0.7F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 69).addBox(-5.0F, -6.0F, -8.0F, 10.0F, 9.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(162, 69).addBox(-3.0F, -1.0F, -13.0F, 6.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(88, 123).addBox(-3.0F, 3.0F, -13.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(92, 123).addBox(2.0F, 3.0F, -13.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(128, 123).addBox(-1.0F, 3.0F, -13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(104, 123).addBox(0.0F, 3.0F, -13.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(108, 123).addBox(-3.0F, 3.0F, -11.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(112, 123).addBox(2.0F, 3.0F, -11.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(132, 123).addBox(-3.0F, 3.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(136, 123).addBox(2.0F, 3.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, -7.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(122, 69).addBox(-3.0F, 0.0F, -8.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(116, 123).addBox(-3.0F, -2.0F, -8.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(96, 123).addBox(2.0F, -3.0F, -8.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(140, 123).addBox(-1.0F, -1.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(144, 123).addBox(1.0F, -1.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(120, 123).addBox(-3.0F, -2.0F, -6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(148, 123).addBox(2.0F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(152, 123).addBox(-3.0F, -1.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(124, 123).addBox(2.0F, -2.0F, -4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F))
                .texOffs(40, 104).addBox(-2.5F, 2.0F, -7.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.2F))
                .texOffs(100, 123).addBox(0.5F, 2.0F, -8.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F))
                .texOffs(216, 69).addBox(1.8F, 2.0F, -6.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.0F, -4.0F, 0.62F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(44, 104).addBox(-2.5F, -4.0F, -1.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.2F, -5.5F, -3.0F, 0.0F, 0.25F, -0.3F));
        PartDefinition right_pincer = head.addOrReplaceChild("right_pincer", CubeListBuilder.create()
                .texOffs(184, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.6F, 2.0F, -6.0F, -0.5F, 0.0F, 0.5F));
        right_pincer.addOrReplaceChild("right_pincer_tip", CubeListBuilder.create()
                .texOffs(20, 104).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, -0.35F, 0.0F, -0.95F));
        PartDefinition right_hip0 = chest.addOrReplaceChild("right_hip0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 1.0F, -6.0F, 0.0F, -0.75F, 0.0F));
        PartDefinition right_thigh0 = right_hip0.addOrReplaceChild("right_thigh0", CubeListBuilder.create()
                .texOffs(0, 88).addBox(-15.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.62F));
        PartDefinition right_shin0 = right_thigh0.addOrReplaceChild("right_shin0", CubeListBuilder.create()
                .texOffs(54, 104).addBox(-24.0F, -1.5F, -1.5F, 25.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6091F));
        right_shin0.addOrReplaceChild("right_paw0", CubeListBuilder.create()
                .texOffs(40, 88).addBox(-3.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(110, 104).addBox(1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(120, 104).addBox(-1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(130, 104).addBox(-3.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-23.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9891F));
        PartDefinition right_hip1 = chest.addOrReplaceChild("right_hip1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 1.0F, -2.5F, 0.0F, -0.28F, 0.0F));
        PartDefinition right_thigh1 = right_hip1.addOrReplaceChild("right_thigh1", CubeListBuilder.create()
                .texOffs(60, 88).addBox(-17.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.62F));
        PartDefinition right_shin1 = right_thigh1.addOrReplaceChild("right_shin1", CubeListBuilder.create()
                .texOffs(140, 104).addBox(-26.0F, -1.5F, -1.5F, 27.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-16.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5737F));
        right_shin1.addOrReplaceChild("right_paw1", CubeListBuilder.create()
                .texOffs(104, 88).addBox(-3.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(200, 104).addBox(1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(210, 104).addBox(-1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(220, 104).addBox(-3.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-25.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9537F));
        PartDefinition right_hip2 = chest.addOrReplaceChild("right_hip2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 1.0F, 1.0F, 0.0F, 0.2F, 0.0F));
        PartDefinition right_thigh2 = right_hip2.addOrReplaceChild("right_thigh2", CubeListBuilder.create()
                .texOffs(124, 88).addBox(-17.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.62F));
        PartDefinition right_shin2 = right_thigh2.addOrReplaceChild("right_shin2", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-26.0F, -1.5F, -1.5F, 27.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-16.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5737F));
        right_shin2.addOrReplaceChild("right_paw2", CubeListBuilder.create()
                .texOffs(168, 88).addBox(-3.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(60, 111).addBox(1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(70, 111).addBox(-1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(80, 111).addBox(-3.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-25.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9537F));
        PartDefinition right_hip3 = chest.addOrReplaceChild("right_hip3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 1.0F, 4.0F, 0.0F, 0.7F, 0.0F));
        PartDefinition right_thigh3 = right_hip3.addOrReplaceChild("right_thigh3", CubeListBuilder.create()
                .texOffs(188, 88).addBox(-16.0F, -2.0F, -2.0F, 17.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.62F));
        PartDefinition right_shin3 = right_thigh3.addOrReplaceChild("right_shin3", CubeListBuilder.create()
                .texOffs(90, 111).addBox(-25.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-15.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5904F));
        right_shin3.addOrReplaceChild("right_paw3", CubeListBuilder.create()
                .texOffs(230, 88).addBox(-3.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(148, 111).addBox(1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(158, 111).addBox(-1.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(168, 111).addBox(-3.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-24.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9704F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(178, 111).addBox(-1.5F, -4.0F, -1.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.2F, -5.5F, -3.0F, 0.0F, -0.25F, 0.3F));
        PartDefinition left_pincer = head.addOrReplaceChild("left_pincer", CubeListBuilder.create()
                .texOffs(192, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.6F, 2.0F, -6.0F, -0.5F, 0.0F, -0.5F));
        left_pincer.addOrReplaceChild("left_pincer_tip", CubeListBuilder.create()
                .texOffs(24, 104).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, -0.35F, 0.0F, 0.95F));
        PartDefinition left_hip0 = chest.addOrReplaceChild("left_hip0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 1.0F, -6.0F, 0.0F, 0.75F, 0.0F));
        PartDefinition left_thigh0 = left_hip0.addOrReplaceChild("left_thigh0", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-1.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.62F));
        PartDefinition left_shin0 = left_thigh0.addOrReplaceChild("left_shin0", CubeListBuilder.create()
                .texOffs(188, 111).addBox(-1.0F, -1.5F, -1.5F, 25.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6091F));
        left_shin0.addOrReplaceChild("left_paw0", CubeListBuilder.create()
                .texOffs(40, 96).addBox(-2.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(244, 111).addBox(-2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(0, 117).addBox(0.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(10, 117).addBox(2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(23.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9891F));
        PartDefinition left_hip1 = chest.addOrReplaceChild("left_hip1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 1.0F, -2.5F, 0.0F, 0.28F, 0.0F));
        PartDefinition left_thigh1 = left_hip1.addOrReplaceChild("left_thigh1", CubeListBuilder.create()
                .texOffs(60, 96).addBox(-1.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.62F));
        PartDefinition left_shin1 = left_thigh1.addOrReplaceChild("left_shin1", CubeListBuilder.create()
                .texOffs(20, 117).addBox(-1.0F, -1.5F, -1.5F, 27.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(16.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5737F));
        left_shin1.addOrReplaceChild("left_paw1", CubeListBuilder.create()
                .texOffs(104, 96).addBox(-2.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(80, 117).addBox(-2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(90, 117).addBox(0.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(100, 117).addBox(2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(25.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9537F));
        PartDefinition left_hip2 = chest.addOrReplaceChild("left_hip2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 1.0F, 1.0F, 0.0F, -0.2F, 0.0F));
        PartDefinition left_thigh2 = left_hip2.addOrReplaceChild("left_thigh2", CubeListBuilder.create()
                .texOffs(124, 96).addBox(-1.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.62F));
        PartDefinition left_shin2 = left_thigh2.addOrReplaceChild("left_shin2", CubeListBuilder.create()
                .texOffs(110, 117).addBox(-1.0F, -1.5F, -1.5F, 27.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(16.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5737F));
        left_shin2.addOrReplaceChild("left_paw2", CubeListBuilder.create()
                .texOffs(168, 96).addBox(-2.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(170, 117).addBox(-2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(180, 117).addBox(0.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(190, 117).addBox(2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(25.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9537F));
        PartDefinition left_hip3 = chest.addOrReplaceChild("left_hip3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 1.0F, 4.0F, 0.0F, -0.7F, 0.0F));
        PartDefinition left_thigh3 = left_hip3.addOrReplaceChild("left_thigh3", CubeListBuilder.create()
                .texOffs(188, 96).addBox(-1.0F, -2.0F, -2.0F, 17.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.62F));
        PartDefinition left_shin3 = left_thigh3.addOrReplaceChild("left_shin3", CubeListBuilder.create()
                .texOffs(0, 123).addBox(-1.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(15.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5904F));
        left_shin3.addOrReplaceChild("left_paw3", CubeListBuilder.create()
                .texOffs(230, 96).addBox(-2.0F, -1.5F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(58, 123).addBox(-2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(68, 123).addBox(0.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(78, 123).addBox(2.0F, -0.5F, -6.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(24.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9704F));
        PartDefinition shell_front = root.addOrReplaceChild("shell_front", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, -15.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition shell_front_side = shell_front.addOrReplaceChild("shell_front_side", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-15.0F, -18.0F, 0.0F, 30.0F, 19.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F));
        shell_front_side.addOrReplaceChild("shell_front_top", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-12.5F, -15.0F, 0.0F, 25.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.42F, 0.0F, 0.0F));
        PartDefinition shell_back = root.addOrReplaceChild("shell_back", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 15.0F, 0.0F, 3.1416F, 0.0F));
        PartDefinition shell_back_side = shell_back.addOrReplaceChild("shell_back_side", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-15.0F, -18.0F, 0.0F, 30.0F, 19.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F));
        shell_back_side.addOrReplaceChild("shell_back_top", CubeListBuilder.create()
                .texOffs(58, 49).addBox(-12.5F, -15.0F, 0.0F, 25.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.42F, 0.0F, 0.0F));
        PartDefinition shell_right = root.addOrReplaceChild("shell_right", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-15.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition shell_right_side = shell_right.addOrReplaceChild("shell_right_side", CubeListBuilder.create()
                .texOffs(68, 26).addBox(-15.0F, -18.0F, 0.0F, 30.0F, 19.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F));
        shell_right_side.addOrReplaceChild("shell_right_top", CubeListBuilder.create()
                .texOffs(116, 49).addBox(-12.5F, -15.0F, 0.0F, 25.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.42F, 0.0F, 0.0F));
        PartDefinition shell_left = root.addOrReplaceChild("shell_left", CubeListBuilder.create(),
                PartPose.offsetAndRotation(15.0F, 24.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition shell_left_side = shell_left.addOrReplaceChild("shell_left_side", CubeListBuilder.create()
                .texOffs(136, 26).addBox(-15.0F, -18.0F, 0.0F, 30.0F, 19.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F));
        shell_left_side.addOrReplaceChild("shell_left_top", CubeListBuilder.create()
                .texOffs(174, 49).addBox(-12.5F, -15.0F, 0.0F, 25.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.42F, 0.0F, 0.0F));
        root.addOrReplaceChild("shell_lid", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-10.0F, -4.0F, -10.0F, 20.0F, 5.0F, 20.0F, new CubeDeformation(0.0F))
                .texOffs(74, 69).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(model, 256, 256);
    }
}
