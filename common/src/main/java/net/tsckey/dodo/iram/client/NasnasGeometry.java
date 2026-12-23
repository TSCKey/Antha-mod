package net.tsckey.dodo.iram.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Nasnas' shape. Written by tools/build_nasnas.py together with the texture: edit that instead. */
final class NasnasGeometry {
    private NasnasGeometry() {
    }

    static LayerDefinition create() {
        MeshDefinition model = new MeshDefinition();
        PartDefinition root = model.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("flesh_trunk", CubeListBuilder.create()
                .texOffs(72, 45).addBox(0.0F, -1.5F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(66, 58).addBox(0.0F, -6.0F, -2.5F, 4.5F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(28, 28).addBox(0.0F, -14.5F, -3.0F, 5.5F, 8.5F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(102, 69).addBox(0.0F, -16.5F, -2.0F, 2.5F, 3.0F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("rag_front", CubeListBuilder.create()
                .texOffs(110, 79).addBox(0.0F, 0.0F, -0.1F, 5.0F, 4.5F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 3.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("rag_back", CubeListBuilder.create()
                .texOffs(92, 79).addBox(0.0F, 0.0F, 0.1F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 3.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("rag_side", CubeListBuilder.create()
                .texOffs(85, 58).addBox(0.1F, 0.0F, -3.0F, 0.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition flesh_head = head.addOrReplaceChild("flesh_head", CubeListBuilder.create()
                .texOffs(37, 0).addBox(0.0F, -9.0F, -4.5F, 5.0F, 9.5F, 8.5F, new CubeDeformation(0.0F))
                .texOffs(24, 85).addBox(5.0F, -5.5F, -1.0F, 0.5F, 2.5F, 1.5F, new CubeDeformation(0.0F))
                .texOffs(0, 58).addBox(0.0F, -10.0F, -4.5F, 5.5F, 1.5F, 9.0F, new CubeDeformation(0.02F))
                .texOffs(97, 58).addBox(0.0F, -9.0F, 4.0F, 5.5F, 9.0F, 1.0F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        flesh_head.addOrReplaceChild("flesh_strand0", CubeListBuilder.create()
                .texOffs(86, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, -4.0F, -0.12F, 0.0F, -0.0712F));
        flesh_head.addOrReplaceChild("flesh_strand1", CubeListBuilder.create()
                .texOffs(36, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, -3.0F, -0.09F, 0.0F, -0.071F));
        flesh_head.addOrReplaceChild("flesh_strand2", CubeListBuilder.create()
                .texOffs(90, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, -2.0F, -0.06F, 0.0F, -0.0693F));
        flesh_head.addOrReplaceChild("flesh_strand3", CubeListBuilder.create()
                .texOffs(12, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 15.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, -1.0F, -0.03F, 0.0F, -0.0699F));
        flesh_head.addOrReplaceChild("flesh_strand4", CubeListBuilder.create()
                .texOffs(106, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, 0.0F, -0.0F, 0.0F, -0.072F));
        flesh_head.addOrReplaceChild("flesh_strand5", CubeListBuilder.create()
                .texOffs(82, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, 1.0F, 0.03F, 0.0F, -0.0733F));
        flesh_head.addOrReplaceChild("flesh_strand6", CubeListBuilder.create()
                .texOffs(20, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 14.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, 2.0F, 0.06F, 0.0F, -0.0747F));
        flesh_head.addOrReplaceChild("flesh_strand7", CubeListBuilder.create()
                .texOffs(51, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, 3.0F, 0.09F, 0.0F, -0.0737F));
        flesh_head.addOrReplaceChild("flesh_strand8", CubeListBuilder.create()
                .texOffs(110, 58).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(5.2F, -9.5F, 4.0F, 0.12F, 0.0F, -0.0666F));
        flesh_head.addOrReplaceChild("flesh_tuft0", CubeListBuilder.create()
                .texOffs(24, 79).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3.4056F, -9.8F, -4.0F, 0.4766F, 0.0F, 0.5292F));
        flesh_head.addOrReplaceChild("flesh_tuft1", CubeListBuilder.create()
                .texOffs(40, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.766F, -9.8F, -3.15F, -0.3522F, 0.0F, -0.0515F));
        flesh_head.addOrReplaceChild("flesh_tuft2", CubeListBuilder.create()
                .texOffs(28, 79).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(1.5755F, -9.8F, -2.3F, 0.4592F, 0.0F, 0.1266F));
        flesh_head.addOrReplaceChild("flesh_tuft3", CubeListBuilder.create()
                .texOffs(44, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3.1279F, -9.8F, -1.45F, -0.3362F, 0.0F, 0.4681F));
        flesh_head.addOrReplaceChild("flesh_tuft4", CubeListBuilder.create()
                .texOffs(0, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(2.1029F, -9.8F, -0.6F, 0.442F, 0.0F, 0.2426F));
        flesh_head.addOrReplaceChild("flesh_tuft5", CubeListBuilder.create()
                .texOffs(48, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(4.8176F, -9.8F, 0.25F, -0.3183F, 0.0F, 0.8399F));
        flesh_head.addOrReplaceChild("flesh_tuft6", CubeListBuilder.create()
                .texOffs(4, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3.9867F, -9.8F, 1.1F, 0.4307F, 0.0F, 0.6571F));
        flesh_head.addOrReplaceChild("flesh_tuft7", CubeListBuilder.create()
                .texOffs(52, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(2.3677F, -9.8F, 1.95F, -0.3067F, 0.0F, 0.3009F));
        flesh_head.addOrReplaceChild("flesh_tuft8", CubeListBuilder.create()
                .texOffs(8, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3.1621F, -9.8F, 2.8F, 0.5335F, 0.0F, 0.4757F));
        flesh_head.addOrReplaceChild("flesh_tuft9", CubeListBuilder.create()
                .texOffs(28, 85).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(1.5413F, -9.8F, 3.65F, -0.2971F, 0.0F, 0.1191F));
        flesh_head.addOrReplaceChild("flesh_mane0", CubeListBuilder.create()
                .texOffs(86, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.6F, -9.0F, 4.8F, 0.1991F, 0.0F, 0.0F));
        flesh_head.addOrReplaceChild("flesh_mane1", CubeListBuilder.create()
                .texOffs(98, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(1.6F, -9.0F, 4.8F, 0.1497F, 0.0F, 0.0F));
        flesh_head.addOrReplaceChild("flesh_mane2", CubeListBuilder.create()
                .texOffs(40, 45).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 11.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(2.6F, -9.0F, 4.8F, 0.1973F, 0.0F, 0.0F));
        flesh_head.addOrReplaceChild("flesh_mane3", CubeListBuilder.create()
                .texOffs(110, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(3.6F, -9.0F, 4.8F, 0.1515F, 0.0F, 0.0F));
        flesh_head.addOrReplaceChild("flesh_mane4", CubeListBuilder.create()
                .texOffs(29, 58).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(4.6F, -9.0F, 4.8F, 0.2032F, 0.0F, 0.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(115, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.5F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6.5F, -13.4F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create()
                .texOffs(91, 0).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_hand = left_elbow.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(32, 79).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 3.5F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_finger0 = left_hand.addOrReplaceChild("left_finger0", CubeListBuilder.create()
                .texOffs(42, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-1.3F, 3.2F, 0.0F, 0.0F, 0.0F, 0.135F));
        left_finger0.addOrReplaceChild("left_claw0", CubeListBuilder.create()
                .texOffs(120, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition left_finger1 = left_hand.addOrReplaceChild("left_finger1", CubeListBuilder.create()
                .texOffs(46, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-0.45F, 3.2F, 0.0F, 0.0F, 0.0F, 0.045F));
        left_finger1.addOrReplaceChild("left_claw1", CubeListBuilder.create()
                .texOffs(124, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition left_finger2 = left_hand.addOrReplaceChild("left_finger2", CubeListBuilder.create()
                .texOffs(50, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(0.4F, 3.2F, 0.0F, 0.0F, 0.0F, -0.045F));
        left_finger2.addOrReplaceChild("left_claw2", CubeListBuilder.create()
                .texOffs(0, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition left_finger3 = left_hand.addOrReplaceChild("left_finger3", CubeListBuilder.create()
                .texOffs(54, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(1.25F, 3.2F, 0.0F, 0.0F, 0.0F, -0.135F));
        left_finger3.addOrReplaceChild("left_claw3", CubeListBuilder.create()
                .texOffs(4, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        left_hand.addOrReplaceChild("left_thumb", CubeListBuilder.create()
                .texOffs(102, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-1.4F, 0.8F, 0.0F, 0.0F, 0.0F, 0.45F));
        PartDefinition left_thigh = root.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.4F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(48, 45).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(40, 69).addBox(-2.0F, 0.0F, -4.5F, 4.0F, 1.5F, 6.5F, new CubeDeformation(0.0F))
                .texOffs(72, 85).addBox(-2.0F, 0.5F, -6.0F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(77, 85).addBox(-1.0F, 0.5F, -5.75F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(82, 85).addBox(0.0F, 0.5F, -5.5F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(87, 85).addBox(1.0F, 0.5F, -5.25F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("shade_trunk", CubeListBuilder.create()
                .texOffs(94, 45).addBox(-5.0F, -1.5F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 69).addBox(-4.5F, -6.0F, -2.5F, 4.5F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(55, 28).addBox(-5.5F, -14.5F, -3.0F, 5.5F, 8.5F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(114, 69).addBox(-2.5F, -16.5F, -2.0F, 2.5F, 3.0F, 3.5F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition shade_head = head.addOrReplaceChild("shade_head", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-5.0F, -9.0F, -4.5F, 5.0F, 9.5F, 8.5F, new CubeDeformation(0.0F))
                .texOffs(32, 85).addBox(-5.5F, -5.5F, -1.0F, 0.5F, 2.5F, 1.5F, new CubeDeformation(0.0F))
                .texOffs(33, 58).addBox(-5.5F, -10.0F, -4.5F, 5.5F, 1.5F, 9.0F, new CubeDeformation(0.02F))
                .texOffs(19, 69).addBox(-5.5F, -9.0F, 4.0F, 5.5F, 9.0F, 1.0F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        shade_head.addOrReplaceChild("shade_strand0", CubeListBuilder.create()
                .texOffs(94, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, -4.0F, -0.12F, 0.0F, 0.0712F));
        shade_head.addOrReplaceChild("shade_strand1", CubeListBuilder.create()
                .texOffs(61, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, -3.0F, -0.09F, 0.0F, 0.071F));
        shade_head.addOrReplaceChild("shade_strand2", CubeListBuilder.create()
                .texOffs(98, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, -2.0F, -0.06F, 0.0F, 0.0693F));
        shade_head.addOrReplaceChild("shade_strand3", CubeListBuilder.create()
                .texOffs(16, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 15.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, -1.0F, -0.03F, 0.0F, 0.0699F));
        shade_head.addOrReplaceChild("shade_strand4", CubeListBuilder.create()
                .texOffs(16, 45).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, 0.0F, -0.0F, 0.0F, 0.072F));
        shade_head.addOrReplaceChild("shade_strand5", CubeListBuilder.create()
                .texOffs(90, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, 1.0F, 0.03F, 0.0F, 0.0733F));
        shade_head.addOrReplaceChild("shade_strand6", CubeListBuilder.create()
                .texOffs(24, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 14.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, 2.0F, 0.06F, 0.0F, 0.0747F));
        shade_head.addOrReplaceChild("shade_strand7", CubeListBuilder.create()
                .texOffs(78, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, 3.0F, 0.09F, 0.0F, 0.0737F));
        shade_head.addOrReplaceChild("shade_strand8", CubeListBuilder.create()
                .texOffs(32, 69).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-5.2F, -9.5F, 4.0F, 0.12F, 0.0F, 0.0666F));
        shade_head.addOrReplaceChild("shade_tuft0", CubeListBuilder.create()
                .texOffs(58, 79).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-3.4056F, -9.8F, -4.0F, 0.4766F, 0.0F, -0.5292F));
        shade_head.addOrReplaceChild("shade_tuft1", CubeListBuilder.create()
                .texOffs(56, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-0.766F, -9.8F, -3.15F, -0.3522F, 0.0F, 0.0515F));
        shade_head.addOrReplaceChild("shade_tuft2", CubeListBuilder.create()
                .texOffs(62, 79).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-1.5755F, -9.8F, -2.3F, 0.4592F, 0.0F, -0.1266F));
        shade_head.addOrReplaceChild("shade_tuft3", CubeListBuilder.create()
                .texOffs(60, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-3.1279F, -9.8F, -1.45F, -0.3362F, 0.0F, -0.4681F));
        shade_head.addOrReplaceChild("shade_tuft4", CubeListBuilder.create()
                .texOffs(12, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-2.1029F, -9.8F, -0.6F, 0.442F, 0.0F, -0.2426F));
        shade_head.addOrReplaceChild("shade_tuft5", CubeListBuilder.create()
                .texOffs(64, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-4.8176F, -9.8F, 0.25F, -0.3183F, 0.0F, -0.8399F));
        shade_head.addOrReplaceChild("shade_tuft6", CubeListBuilder.create()
                .texOffs(16, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-3.9867F, -9.8F, 1.1F, 0.4307F, 0.0F, -0.6571F));
        shade_head.addOrReplaceChild("shade_tuft7", CubeListBuilder.create()
                .texOffs(68, 85).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 2.5F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-2.3677F, -9.8F, 1.95F, -0.3067F, 0.0F, -0.3009F));
        shade_head.addOrReplaceChild("shade_tuft8", CubeListBuilder.create()
                .texOffs(20, 79).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-3.1621F, -9.8F, 2.8F, 0.5335F, 0.0F, -0.4757F));
        shade_head.addOrReplaceChild("shade_tuft9", CubeListBuilder.create()
                .texOffs(36, 85).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-1.5413F, -9.8F, 3.65F, -0.2971F, 0.0F, -0.1191F));
        shade_head.addOrReplaceChild("shade_mane0", CubeListBuilder.create()
                .texOffs(94, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-0.6F, -9.0F, 4.8F, 0.1991F, 0.0F, 0.0F));
        shade_head.addOrReplaceChild("shade_mane1", CubeListBuilder.create()
                .texOffs(102, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-1.6F, -9.0F, 4.8F, 0.1497F, 0.0F, 0.0F));
        shade_head.addOrReplaceChild("shade_mane2", CubeListBuilder.create()
                .texOffs(44, 45).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 11.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2.6F, -9.0F, 4.8F, 0.1973F, 0.0F, 0.0F));
        shade_head.addOrReplaceChild("shade_mane3", CubeListBuilder.create()
                .texOffs(20, 45).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-3.6F, -9.0F, 4.8F, 0.1515F, 0.0F, 0.0F));
        shade_head.addOrReplaceChild("shade_mane4", CubeListBuilder.create()
                .texOffs(62, 58).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.5F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-4.6F, -9.0F, 4.8F, 0.2032F, 0.0F, 0.0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.5F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6.5F, -13.4F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create()
                .texOffs(103, 0).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_hand = right_elbow.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(66, 79).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 3.5F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_finger0 = right_hand.addOrReplaceChild("right_finger0", CubeListBuilder.create()
                .texOffs(76, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(1.3F, 3.2F, 0.0F, 0.0F, 0.0F, -0.135F));
        right_finger0.addOrReplaceChild("right_claw0", CubeListBuilder.create()
                .texOffs(8, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition right_finger1 = right_hand.addOrReplaceChild("right_finger1", CubeListBuilder.create()
                .texOffs(80, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(0.45F, 3.2F, 0.0F, 0.0F, 0.0F, -0.045F));
        right_finger1.addOrReplaceChild("right_claw1", CubeListBuilder.create()
                .texOffs(12, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition right_finger2 = right_hand.addOrReplaceChild("right_finger2", CubeListBuilder.create()
                .texOffs(84, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-0.4F, 3.2F, 0.0F, 0.0F, 0.0F, 0.045F));
        right_finger2.addOrReplaceChild("right_claw2", CubeListBuilder.create()
                .texOffs(16, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        PartDefinition right_finger3 = right_hand.addOrReplaceChild("right_finger3", CubeListBuilder.create()
                .texOffs(88, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.5F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-1.25F, 3.2F, 0.0F, 0.0F, 0.0F, 0.135F));
        right_finger3.addOrReplaceChild("right_claw3", CubeListBuilder.create()
                .texOffs(20, 85).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.5F, 1.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, -0.45F, 0.0F, 0.0F));
        right_hand.addOrReplaceChild("right_thumb", CubeListBuilder.create()
                .texOffs(106, 79).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(1.4F, 0.8F, 0.0F, 0.0F, 0.0F, -0.45F));
        PartDefinition right_thigh = root.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(24, 45).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.4F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(60, 45).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(65, 69).addBox(-2.0F, 0.0F, -4.5F, 4.0F, 1.5F, 6.5F, new CubeDeformation(0.0F))
                .texOffs(92, 85).addBox(1.0F, 0.5F, -6.0F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(97, 85).addBox(0.0F, 0.5F, -5.75F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(102, 85).addBox(-1.0F, 0.5F, -5.5F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F))
                .texOffs(107, 85).addBox(-2.0F, 0.5F, -5.25F, 1.0F, 1.0F, 1.5F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("seam_trunk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -17.0F, -3.2F, 1.0F, 21.0F, 6.5F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("seam_head", CubeListBuilder.create()
                .texOffs(15, 0).addBox(-0.5F, -10.2F, -4.8F, 1.0F, 11.0F, 10.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(model, 128, 128);
    }
}
