package net.tsckey.dodo.iram.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Al-jathoom's shape. Written by tools/build_nasnas.py together with the texture: edit that instead. */
final class JathoomGeometry {
    private JathoomGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-5.0F, -1.0F, -3.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(48, 35).addBox(-5.0F, -6.0F, -3.0F, 10.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 20).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(52, 46).addBox(-2.0F, -17.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(6, 0).addBox(-6.0F, -11.2738F, 3.0F, 2.0F, 18.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(50, 0).addBox(-3.4F, -11.4538F, 3.0F, 2.0F, 17.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(56, 0).addBox(-0.8F, -11.1346F, 3.0F, 2.0F, 17.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(62, 0).addBox(1.8F, -11.0635F, 3.0F, 2.0F, 17.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(4.4F, -11.5576F, 3.0F, 2.0F, 19.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(78, 35).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 1.0F, 9.0F, new CubeDeformation(0.3F))
                .texOffs(36, 20).addBox(-5.4F, -10.0F, 3.8F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(40, 20).addBox(-4.05F, -10.0F, 3.8F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(84, 20).addBox(-2.7F, -10.0F, 3.8F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(88, 20).addBox(-1.35F, -10.0F, 3.8F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(116, 35).addBox(0.0F, -10.0F, 3.8F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(120, 35).addBox(1.35F, -10.0F, 3.8F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(32, 35).addBox(2.7F, -10.0F, 3.8F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(36, 35).addBox(4.05F, -10.0F, 3.8F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(44, 20).addBox(-5.7F, -10.0F, -3.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(48, 20).addBox(-5.7F, -10.0F, -1.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(40, 35).addBox(-5.7F, -10.0F, 0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(92, 20).addBox(-5.7F, -10.0F, 2.5F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(44, 35).addBox(4.7F, -10.0F, -3.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(124, 35).addBox(4.7F, -10.0F, -1.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 46).addBox(4.7F, -10.0F, 0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(4, 46).addBox(4.7F, -10.0F, 2.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("tuft0", CubeListBuilder.create()
                .texOffs(68, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, -10.0F, 1.9613F, 0.2295F, 0.0F, -0.48F));
        head.addOrReplaceChild("tuft1", CubeListBuilder.create()
                .texOffs(72, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.65F, -10.0F, 1.751F, 0.1392F, 0.0F, -0.32F));
        head.addOrReplaceChild("tuft2", CubeListBuilder.create()
                .texOffs(76, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.3F, -10.0F, 2.2874F, 0.0333F, 0.0F, -0.16F));
        head.addOrReplaceChild("tuft3", CubeListBuilder.create()
                .texOffs(80, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.05F, -10.0F, 2.8246F, 0.0686F, 0.0F, 0.0F));
        head.addOrReplaceChild("tuft4", CubeListBuilder.create()
                .texOffs(112, 46).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.4F, -10.0F, 1.3068F, 0.3704F, 0.0F, 0.16F));
        head.addOrReplaceChild("tuft5", CubeListBuilder.create()
                .texOffs(116, 46).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.75F, -10.0F, 1.098F, 0.2804F, 0.0F, 0.32F));
        head.addOrReplaceChild("tuft6", CubeListBuilder.create()
                .texOffs(84, 46).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.1F, -10.0F, 0.1395F, 0.4254F, 0.0F, 0.48F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-7.0F, -13.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_hand = right_elbow.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(88, 46).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_finger0 = right_hand.addOrReplaceChild("right_finger0", CubeListBuilder.create()
                .texOffs(120, 46).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(1.6F, 4.0F, 0.0F, 0.0F, 0.0F, -0.18F));
        right_finger0.addOrReplaceChild("right_claw0", CubeListBuilder.create()
                .texOffs(124, 46).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition right_finger1 = right_hand.addOrReplaceChild("right_finger1", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.55F, 4.0F, 0.0F, 0.0F, 0.0F, -0.06F));
        right_finger1.addOrReplaceChild("right_claw1", CubeListBuilder.create()
                .texOffs(4, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition right_finger2 = right_hand.addOrReplaceChild("right_finger2", CubeListBuilder.create()
                .texOffs(8, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-0.5F, 4.0F, 0.0F, 0.0F, 0.0F, 0.06F));
        right_finger2.addOrReplaceChild("right_claw2", CubeListBuilder.create()
                .texOffs(12, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition right_finger3 = right_hand.addOrReplaceChild("right_finger3", CubeListBuilder.create()
                .texOffs(16, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-1.55F, 4.0F, 0.0F, 0.0F, 0.0F, 0.18F));
        right_finger3.addOrReplaceChild("right_claw3", CubeListBuilder.create()
                .texOffs(20, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        right_hand.addOrReplaceChild("right_thumb", CubeListBuilder.create()
                .texOffs(24, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition right_thigh = root.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(52, 20).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.8F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(96, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(8, 46).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(7.0F, -13.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_hand = left_elbow.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(100, 46).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_finger0 = left_hand.addOrReplaceChild("left_finger0", CubeListBuilder.create()
                .texOffs(28, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-1.6F, 4.0F, 0.0F, 0.0F, 0.0F, 0.18F));
        left_finger0.addOrReplaceChild("left_claw0", CubeListBuilder.create()
                .texOffs(32, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition left_finger1 = left_hand.addOrReplaceChild("left_finger1", CubeListBuilder.create()
                .texOffs(36, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-0.55F, 4.0F, 0.0F, 0.0F, 0.0F, 0.06F));
        left_finger1.addOrReplaceChild("left_claw1", CubeListBuilder.create()
                .texOffs(40, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition left_finger2 = left_hand.addOrReplaceChild("left_finger2", CubeListBuilder.create()
                .texOffs(44, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.5F, 4.0F, 0.0F, 0.0F, 0.0F, -0.06F));
        left_finger2.addOrReplaceChild("left_claw2", CubeListBuilder.create()
                .texOffs(48, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        PartDefinition left_finger3 = left_hand.addOrReplaceChild("left_finger3", CubeListBuilder.create()
                .texOffs(52, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(1.55F, 4.0F, 0.0F, 0.0F, 0.0F, -0.18F));
        left_finger3.addOrReplaceChild("left_claw3", CubeListBuilder.create()
                .texOffs(56, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.8F, 0.0F, -0.4F, 0.0F, 0.0F));
        left_hand.addOrReplaceChild("left_thumb", CubeListBuilder.create()
                .texOffs(60, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition left_thigh = root.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(68, 20).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.8F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(108, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(30, 46).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(model, 128, 128);
    }
}
