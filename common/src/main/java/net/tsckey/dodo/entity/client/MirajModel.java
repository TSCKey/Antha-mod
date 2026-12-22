package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.MirajBurrowGoal;
import net.tsckey.dodo.entity.ai.MirajDiveGoal;
import net.tsckey.dodo.entity.ai.MirajHuntGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajBodyEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;

import java.util.EnumMap;
import java.util.Map;

/** Al-Mi'raj as the beast, the ground he breaks open, and what is left of him. Moved by formulas like Kalkabot. */
public class MirajModel extends HierarchicalModel<MirajEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("miraj"), "main");
    private static final float MILLIS_PER_TICK = 50.0F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart waist;
    private final ModelPart haunch;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart mound;
    private final Leg rightArm;
    private final Leg leftArm;
    private final Leg rightLeg;
    private final Leg leftLeg;
    private final Map<MirajBodyEntity.Part, ModelPart> loose = new EnumMap<>(MirajBodyEntity.Part.class);

    public MirajModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        chest = body.getChild("chest");
        waist = chest.getChild("waist");
        haunch = waist.getChild("haunch");
        neck = chest.getChild("neck");
        head = neck.getChild("head");
        jaw = head.getChild("jaw");
        rightEar = head.getChild("right_ear");
        leftEar = head.getChild("left_ear");
        mound = root.getChild("mound");
        rightArm = Leg.of(chest, "right_arm", "right_wrist", "right_paw");
        leftArm = Leg.of(chest, "left_arm", "left_wrist", "left_paw");
        rightLeg = Leg.of(haunch, "right_thigh", "right_shin", "right_foot");
        leftLeg = Leg.of(haunch, "left_thigh", "left_shin", "left_foot");
        for (MirajBodyEntity.Part part : MirajBodyEntity.Part.values()) {
            loose.put(part, root.getChild(switch (part) {
                case HIDE -> "loose_hide";
                case EYE -> "loose_eye";
                case RIBS -> "loose_ribs";
                case RIGHT_EAR, LEFT_EAR -> "loose_ear";
                case RIGHT_LEG, LEFT_LEG -> "loose_leg";
                case HORN -> "loose_horn";
            }));
        }
    }

    public static LayerDefinition getTexturedModelData() {
        return MirajGeometry.create();
    }

    /** How long he has been doing this, in ticks. */
    static float getTicks(MirajEntity miraj, AnthaAction action, float time) {
        AnimationState state = miraj.getAnimation(action);
        state.updateTime(time, 1.0F);
        return state.getAccumulatedTime() / MILLIS_PER_TICK;
    }

    private void reset() {
        root.getAllParts().forEach(ModelPart::resetPose);
        loose.values().forEach(part -> part.visible = false);
        mound.visible = false;
        body.visible = true;
    }

    @Override
    public void setupAnim(MirajEntity miraj, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
        reset();
        AnthaAction action = miraj.getAction();
        float ticks = getTicks(miraj, action, time);
        chest.y += Mth.sin(time * 0.1F) * 0.3F;
        waist.xRot += Mth.sin(time * 0.1F + 1) * 0.02F;
        jaw.xRot += Mth.sin(time * 0.13F) * 0.05F;
        float twitch = Math.max(0.0F, Mth.sin(time * 0.09F) - 0.8F) * 5.0F * Mth.sin(time * 1.4F) * 0.15F;
        rightEar.zRot += twitch;
        leftEar.zRot += twitch;
        if (action == AnthaAction.IDLE || action == AnthaAction.PERCH) {
            neck.yRot += Mth.clamp(headYaw, -60.0F, 60.0F) * Mth.DEG_TO_RAD * 0.6F;
            head.xRot += Mth.clamp(headPitch, -30.0F, 40.0F) * Mth.DEG_TO_RAD;
        }
        switch (action) {
            case IDLE -> gallop(limbAngle * 0.9F, Math.min(1.0F, limbDistance));
            case CHANGE -> convulse(ticks);
            case CROUCH -> crouch(Math.min(1.0F, ticks / 4.0F));
            case PERCH -> perch(ticks);
            case HOP, LEAP -> stretch(Math.min(1.0F, ticks / 2.0F));
            case TURN -> lookBack(Math.min(1.0F, ticks / 5.0F), ticks);
            case KICK -> kick(ticks);
            case WIND_UP -> lowerHorn(Math.min(1.0F, ticks / 8.0F), ticks);
            case CHARGE -> {
                lowerHorn(1.0F, 0.0F);
                gallop(ticks * 1.1F, 1.0F);
            }
            case STUCK -> pull(ticks);
            case DIG -> dig(ticks);
            case BURROW -> {
                body.visible = false;
                mound.visible = true;
                mound.xRot = Mth.sin(time * 1.7F) * 0.05F;
                mound.zRot = Mth.sin(time * 2.1F) * 0.05F;
                mound.y += Mth.sin(time * 1.3F) * 0.5F;
            }
            case BURST -> burst(ticks);
            case SCREAM -> scream(ticks, MirajDiveGoal.SCREAM_TICKS);
            case ROAR -> scream(ticks, AnthaRoarGoal.ROAR_TICKS);
            case DIVE -> dive(Math.min(1.0F, ticks / 2.0F));
            case DAZED -> daze(ticks);
            default -> {
            }
        }
    }

    /** Both front legs after both hind legs, like a hare. */
    private void gallop(float step, float amount) {
        float front = Mth.cos(step);
        float back = Mth.cos(step + 2.4F);
        rightArm.swing(front * 0.8F * amount, Math.max(0.0F, -Mth.sin(step)) * 0.8F * amount);
        leftArm.swing(Mth.cos(step + 0.35F) * 0.8F * amount, Math.max(0.0F, -Mth.sin(step + 0.35F)) * 0.8F * amount);
        rightLeg.swing(back * 0.6F * amount, back * -0.35F * amount);
        leftLeg.swing(Mth.cos(step + 2.7F) * 0.6F * amount, Mth.cos(step + 2.7F) * -0.35F * amount);
        body.y -= Math.max(0.0F, Mth.sin(step)) * 3.0F * amount;
        body.xRot += Mth.cos(step + 0.8F) * 0.09F * amount;
        waist.xRot += Mth.sin(step) * 0.14F * amount;
        neck.xRot -= Mth.cos(step + 0.8F) * 0.1F * amount;
    }

    private void crouch(float amount) {
        body.y += amount * 4.0F;
        neck.xRot += amount * 0.25F;
        rightEar.xRot -= amount * 0.2F;
        leftEar.xRot -= amount * 0.2F;
        for (Leg arm : new Leg[]{rightArm, leftArm}) {
            arm.upper.xRot += amount * 0.5F;
            arm.lower.xRot -= amount * 0.85F;
            arm.end.xRot += amount * 0.35F;
        }
        for (Leg leg : new Leg[]{rightLeg, leftLeg}) {
            leg.upper.xRot -= amount * 0.35F;
            leg.lower.xRot += amount * 0.5F;
            leg.end.xRot -= amount * 0.15F;
        }
    }

    /** Everything he has on top of a rib. */
    private void perch(float ticks) {
        crouch(Math.min(1.0F, ticks / 3.0F));
        rightArm.upper.zRot -= 0.1F;
        leftArm.upper.zRot += 0.1F;
        haunch.xRot += Mth.sin(ticks * 0.9F) * 0.04F;
    }

    /** In the air. */
    private void stretch(float amount) {
        chest.xRot -= amount * 0.2F;
        waist.xRot += amount * 0.1F;
        rightArm.swing(-1.2F * amount, 0.1F);
        leftArm.swing(-1.05F * amount, 0.1F);
        kickLegs(amount * 0.8F);
        jaw.xRot += amount * 0.35F;
        neck.xRot += amount * 0.25F;
    }

    private void kickLegs(float amount) {
        for (Leg leg : new Leg[]{rightLeg, leftLeg}) {
            leg.upper.xRot += amount * 1.35F;
            leg.lower.xRot -= amount * 0.85F;
            leg.end.xRot += amount * 1.1F;
        }
    }

    /** Over his shoulder at whoever he is about to kick. */
    private void lookBack(float amount, float ticks) {
        neck.yRot += amount * 1.1F;
        head.yRot += amount * 0.7F;
        crouch(amount * 0.6F);
        haunch.xRot -= amount * 0.15F;
        haunch.zRot += Mth.sin(ticks * 1.1F) * 0.05F * amount;
    }

    private void kick(float ticks) {
        float out = ticks < 3 ? ticks / 3 : Math.max(0.0F, 1.0F - (ticks - 5) / (MirajHuntGoal.KICK_TICKS - 6));
        out = Math.min(1.0F, out);
        body.xRot += out * 0.5F;
        body.y -= out * 3.0F;
        kickLegs(out * 1.15F);
        rightArm.swing(-0.5F * out, 0.0F);
        leftArm.swing(-0.5F * out, 0.0F);
        neck.xRot -= out * 0.3F;
    }

    /** Until the horn points straight ahead. */
    private void lowerHorn(float amount, float ticks) {
        neck.xRot += amount * 0.75F;
        head.xRot += amount * 0.25F;
        body.y += amount;
        rightEar.xRot -= amount * 0.25F;
        leftEar.xRot -= amount * 0.25F;
        if (ticks > 0) {
            // He paws the ground.
            rightArm.swing(Mth.sin(ticks * 0.9F) * 0.45F * amount, Math.max(0.0F, Mth.cos(ticks * 0.9F)) * 0.6F * amount);
        }
    }

    private void pull(float ticks) {
        lowerHorn(1.0F, 0.0F);
        float effort = Math.max(0.0F, Mth.sin(ticks * 0.45F));
        head.yRot += Mth.sin(ticks * 1.7F) * 0.12F;
        neck.zRot += Mth.sin(ticks * 1.1F) * 0.1F;
        body.z += effort * 2.0F;
        body.y += effort * 1.5F;
        rightArm.swing(-0.45F * effort - 0.2F, 0.0F);
        leftArm.swing(-0.45F * effort - 0.2F, 0.0F);
        rightEar.zRot += Mth.sin(ticks * 1.3F) * 0.2F;
        leftEar.zRot += Mth.sin(ticks * 1.3F + 1) * 0.2F;
        jaw.xRot += effort * 0.3F;
    }

    private void dig(float ticks) {
        float sunk = Mth.clamp((ticks - 4) / (MirajBurrowGoal.DIG_TICKS - 4), 0.0F, 1.0F);
        neck.xRot += 0.6F;
        rightArm.swing(Mth.sin(ticks * 1.8F) * 0.8F - 0.4F, 0.3F);
        leftArm.swing(-Mth.sin(ticks * 1.8F) * 0.8F - 0.4F, 0.3F);
        body.xRot += Math.min(1.0F, ticks / 6.0F) * 0.5F;
        body.y += sunk * sunk * 46.0F;
        mound.visible = ticks > 6;
        mound.y += (1.0F - sunk) * 6.0F;
    }

    private void burst(float ticks) {
        float out = Math.min(1.0F, ticks / 3.0F);
        float up = out * Mth.clamp((MirajBurrowGoal.BURST_TICKS - ticks) / 8.0F, 0.0F, 1.0F);
        body.y += (1.0F - out) * 46.0F;
        rear(up);
        jaw.xRot += up * 0.6F;
        mound.visible = ticks < 8;
        mound.y += ticks;
    }

    /** Up on his hind legs. */
    private void rear(float amount) {
        chest.xRot -= amount * 0.55F;
        chest.y -= amount * 5.0F;
        waist.xRot += amount * 0.2F;
        haunch.xRot += amount * 0.35F;
        rightArm.swing(-0.7F * amount, 0.7F * amount);
        leftArm.swing(-0.55F * amount, 0.8F * amount);
        neck.xRot += amount * 0.1F;
    }

    private void scream(float ticks, float length) {
        float amount = Mth.clamp(Math.min(ticks / 7.0F, (length - ticks) / 7.0F), 0.0F, 1.0F);
        rear(amount);
        head.xRot -= amount * 0.25F;
        head.zRot += Mth.sin(ticks * 2.1F) * 0.07F * amount;
        jaw.xRot += amount * 0.85F;
        rightEar.xRot += amount * 0.9F;
        leftEar.xRot += amount * 0.9F;
    }

    /** Horn first. */
    private void dive(float amount) {
        body.xRot += amount * 0.75F;
        body.y -= amount * 8.0F;
        neck.xRot += amount * 0.7F;
        rightArm.swing(1.0F * amount, 0.2F);
        leftArm.swing(1.0F * amount, 0.2F);
        kickLegs(amount);
    }

    private void daze(float ticks) {
        float amount = Math.min(1.0F, ticks / 3.0F);
        crouch(amount);
        neck.xRot += amount * 0.35F;
        neck.yRot += Mth.sin(ticks * 0.35F) * 0.4F * amount;
        head.zRot += Mth.cos(ticks * 0.35F) * 0.35F * amount;
        jaw.xRot += amount * 0.35F;
        rightEar.zRot += Mth.sin(ticks * 0.35F) * 0.3F;
        leftEar.zRot += Mth.sin(ticks * 0.35F) * 0.3F;
    }

    /** He grows by jerks, and no part of him keeps still. */
    private void convulse(float ticks) {
        float wild = 1.0F - Mth.clamp((ticks - 45) / 15.0F, 0.0F, 1.0F);
        crouch(wild);
        neck.zRot += Mth.sin(ticks * 1.9F) * 0.3F * wild;
        neck.xRot += Mth.sin(ticks * 1.3F) * 0.35F * wild;
        waist.yRot += Mth.sin(ticks * 1.1F) * 0.25F * wild;
        rightArm.swing(Mth.sin(ticks * 1.5F) * 0.4F * wild, 0.2F * wild);
        leftArm.swing(Mth.sin(ticks * 1.7F + 2) * 0.4F * wild, 0.2F * wild);
        jaw.xRot += 0.4F * wild + (1 - wild) * 0.5F;
    }

    // What is left of him

    /** He rears up and screams without a sound. */
    void showDeath(float ticks) {
        reset();
        float amount = Mth.clamp(ticks / 12.0F, 0.0F, 1.0F);
        float shake = ticks / MirajBodyEntity.BURST_TICK;
        rear(amount * 1.15F);
        head.xRot -= amount * 0.6F;
        jaw.xRot += amount * 0.95F;
        rightEar.xRot += amount;
        leftEar.xRot += amount;
        body.zRot += Mth.sin(ticks * 2.3F) * 0.04F * shake;
        neck.yRot += Mth.sin(ticks * 1.9F) * 0.15F * shake;
    }

    /** One part that lies on the ground, with its lower side at the model's feet. */
    void drawPart(MirajBodyEntity.Part part, PoseStack matrices, VertexConsumer vertices, int light) {
        ModelPart model = loose.get(part);
        model.resetPose();
        model.visible = true;
        model.render(matrices, vertices, light, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    private record Leg(ModelPart upper, ModelPart lower, ModelPart end) {
        static Leg of(ModelPart parent, String upper, String lower, String end) {
            ModelPart top = parent.getChild(upper);
            ModelPart middle = top.getChild(lower);
            return new Leg(top, middle, middle.getChild(end));
        }

        /** Backwards for positive angles, while the joint bends. */
        void swing(float angle, float bend) {
            upper.xRot += angle;
            lower.xRot -= bend;
        }
    }
}
