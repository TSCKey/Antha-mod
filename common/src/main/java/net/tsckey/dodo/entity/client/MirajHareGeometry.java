package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The hare's shape. Written by tools/build_miraj.py together with the texture: edit that instead. */
final class MirajHareGeometry {
    private MirajHareGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition torso = body.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.0F, 3.0F, -0.42F, 0.0F, 0.0F));
        torso.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(16, 25).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, 2.5F, 0.5F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -8.0F, -2.6F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(38, 25).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, -1.6F, -5.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(26, 25).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, -4.0F, -3.6F, 0.5F, 0.0F, 0.0F));
        PartDefinition horn_middle = horn.addOrReplaceChild("horn_middle", CubeListBuilder.create()
                .texOffs(30, 25).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.7F, 0.0F));
        horn_middle.addOrReplaceChild("horn_tip", CubeListBuilder.create()
                .texOffs(34, 25).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, -1.9F, 0.0F, 0.0F, 0.7F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.0F, -6.0F, -0.5F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.2F, -3.8F, -0.6F, -0.15F, 0.2F, -0.08F));
        body.addOrReplaceChild("right_haunch", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.6F, -3.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(42, 16).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.6F, -1.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_paw", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.6F, -6.0F, -3.0F, -0.05F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(58, 16).addBox(-1.0F, -6.0F, -0.5F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.2F, -3.8F, -0.6F, -0.15F, -0.2F, 0.08F));
        body.addOrReplaceChild("left_haunch", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.6F, -3.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.6F, -1.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("left_paw", CubeListBuilder.create()
                .texOffs(28, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.6F, -6.0F, -3.0F, -0.05F, 0.0F, 0.0F));
        return LayerDefinition.create(model, 64, 64);
    }
}
