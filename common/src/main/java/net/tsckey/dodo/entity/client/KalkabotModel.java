package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Mob;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.KalkabotHatchGoal;
import net.tsckey.dodo.entity.ai.KalkabotPounceGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.BossBodyEntity;
import net.tsckey.dodo.entity.custom.KalkabotEntity;

/** Kalkabot, his shell and his spawn. With eight legs, moving them with formulas is shorter than with keyframes. */
public class KalkabotModel<T extends Mob> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("kalkabot"), "main");
    private static final int LEGS = 4;
    private static final float MILLIS_PER_TICK = 50.0F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart abdomen;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightPincer;
    private final ModelPart leftPincer;
    private final ModelPart[] shell;
    private final ModelPart lid;
    /** Right ones first, each from front to back. */
    private final Leg[] legs = new Leg[LEGS * 2];

    public KalkabotModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        chest = body.getChild("chest");
        abdomen = chest.getChild("abdomen");
        head = chest.getChild("head");
        jaw = head.getChild("jaw");
        rightPincer = head.getChild("right_pincer");
        leftPincer = head.getChild("left_pincer");
        shell = new ModelPart[]{root.getChild("shell_front"), root.getChild("shell_back"), root.getChild("shell_right"), root.getChild("shell_left")};
        lid = root.getChild("shell_lid");
        for (int i = 0; i < legs.length; i++) {
            boolean right = i < LEGS;
            String side = right ? "right_" : "left_";
            ModelPart hip = chest.getChild(side + "hip" + i % LEGS);
            ModelPart thigh = hip.getChild(side + "thigh" + i % LEGS);
            legs[i] = new Leg(hip, thigh, thigh.getChild(side + "shin" + i % LEGS), right ? -1 : 1, i % LEGS);
        }
    }

    public static LayerDefinition getTexturedModelData() {
        return KalkabotGeometry.create();
    }

    private void reset() {
        root.getAllParts().forEach(ModelPart::resetPose);
        showShell(false);
        body.visible = true;
    }

    private void showShell(boolean visible) {
        for (ModelPart side : shell) {
            side.visible = visible;
        }
        lid.visible = visible;
    }

    @Override
    public void setupAnim(T mob, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
        reset();
        KalkabotEntity kalkabot = mob instanceof KalkabotEntity boss ? boss : null;
        AnthaAction action = kalkabot == null ? AnthaAction.IDLE : kalkabot.getAction();
        if (kalkabot != null && kalkabot.getSurface() != Direction.UP) {
            head.xRot -= Mth.clamp(kalkabot.getLookAway(), -0.3F, 1.1F);
        } else if (action != AnthaAction.HOLD && action != AnthaAction.HATCH) {
            head.yRot += Mth.clamp(headYaw, -50.0F, 50.0F) * Mth.DEG_TO_RAD;
            head.xRot += Mth.clamp(headPitch, -30.0F, 30.0F) * Mth.DEG_TO_RAD;
        }
        breathe(time);
        walk(limbAngle, Math.min(1.0F, limbDistance));
        if (kalkabot == null) {
            return;
        }
        AnimationState state = kalkabot.getAnimation(action);
        state.updateTime(time, 1.0F);
        float ticks = state.getAccumulatedTime() / MILLIS_PER_TICK;
        switch (action) {
            case SHELLED -> {
                showShell(true);
                body.visible = false;
                lid.y += Mth.sin(time * 0.06F) * 0.3F;
            }
            case HATCH -> hatch(ticks);
            case WIND_UP -> crouch(Math.min(1.0F, ticks / KalkabotPounceGoal.CROUCH_TICKS * 1.5F), ticks);
            case LEAP, CHARGE -> stretch(Math.min(1.0F, ticks / 3.0F));
            case HOLD -> gnaw(ticks);
            case PUNCH -> bite(ticks);
            case ROAR -> roar(ticks);
            case SPIT -> spit(ticks);
            default -> {
            }
        }
    }

    private void breathe(float time) {
        chest.y += Mth.sin(time * 0.09F) * 0.35F;
        abdomen.xRot += Mth.sin(time * 0.09F + 1.0F) * 0.03F;
        jaw.xRot += Mth.sin(time * 0.13F) * 0.06F;
        openPincers(Mth.sin(time * 0.21F) * 0.08F);
    }

    private void openPincers(float angle) {
        rightPincer.zRot += angle;
        leftPincer.zRot -= angle;
    }

    private void walk(float limbAngle, float limbDistance) {
        for (Leg leg : legs) {
            // Neighbouring and opposite legs take turns.
            boolean second = (leg.index + (leg.side > 0 ? 1 : 0)) % 2 == 1;
            float step = limbAngle * 1.1F + (second ? Mth.PI : 0.0F) + leg.index * 0.35F;
            leg.move(Mth.cos(step) * 0.4F * limbDistance, Math.max(0.0F, Mth.sin(step)) * 0.4F * limbDistance, 0.0F);
        }
    }

    /** It shakes until it breaks. Then its sides fall over, the lid flies off, and he unfolds his legs. */
    private void hatch(float ticks) {
        float broken = ticks - KalkabotHatchGoal.BREAK_TICK;
        showShell(true);
        body.visible = broken >= 0;
        if (broken < 0) {
            float shake = Mth.sin(ticks * 1.9F) * 0.05F * ticks / KalkabotHatchGoal.BREAK_TICK;
            for (ModelPart side : shell) {
                side.zRot += shake;
            }
            lid.zRot += shake * 2;
            return;
        }
        float fallen = Math.min(1.0F, broken / 10.0F);
        float sunk = Math.max(0.0F, broken - 18.0F);
        for (ModelPart side : shell) {
            side.xRot += fallen * fallen * 1.5F;
            side.y += sunk;
        }
        lid.y += broken * broken * 0.12F - broken * 4.0F;
        lid.z += broken * 2.5F;
        lid.xRot -= broken * 0.2F;
        fold(1.0F - Math.min(1.0F, broken / 16.0F));
        float scream = Mth.sin(Math.min(1.0F, broken / 28.0F) * Mth.PI);
        head.xRot -= scream * 0.5F;
        jaw.xRot += scream * 0.5F;
    }

    /** Pulls his legs in, like a dead spider. */
    private void fold(float amount) {
        for (Leg leg : legs) {
            leg.move(-leg.hip.yRot * leg.side * amount * 0.4F, amount * 0.6F, amount * 0.7F);
        }
        body.y += amount * 5.0F;
    }

    /** His feet stay where they are while the rest of him goes down. */
    private void crouch(float amount, float ticks) {
        body.y += amount * 5.0F;
        chest.xRot += amount * 0.12F;
        head.xRot -= amount * 0.15F;
        jaw.xRot += amount * 0.25F;
        abdomen.xRot += amount * (0.2F + Mth.sin(ticks * 1.5F) * 0.06F);
        for (Leg leg : legs) {
            leg.move(0.0F, amount * 0.34F, 0.0F);
        }
        openPincers(amount * 0.35F);
    }

    /** In the air: front legs ahead, the others trailing. */
    private void stretch(float amount) {
        for (Leg leg : legs) {
            boolean front = leg.index < 2;
            leg.move(amount * (front ? 0.45F : -0.4F), amount * (front ? 0.5F : 0.1F), amount * (front ? -0.7F : -0.5F));
        }
        jaw.xRot += amount * 0.45F;
        openPincers(amount * 0.5F);
        chest.xRot -= amount * 0.15F;
    }

    private void gnaw(float ticks) {
        float chew = Mth.sin(ticks * Mth.TWO_PI / KalkabotPounceGoal.BITE_INTERVAL);
        chest.xRot += 0.18F;
        head.xRot += 0.45F + chew * 0.22F;
        jaw.xRot += chew * 0.35F;
        openPincers(-0.25F + chew * 0.2F);
        for (Leg leg : legs) {
            if (leg.index == 0) {
                leg.move(0.5F, 0.25F, 0.35F);
            }
        }
    }

    private void bite(float ticks) {
        float lunge = ticks < 6 ? ticks / 6 : Math.max(0.0F, 1.0F - (ticks - 6) / 8);
        float open = ticks < 5 ? ticks / 5 : 0.0F;
        body.z -= lunge * lunge * 6.0F;
        head.xRot -= open * 0.35F - lunge * 0.1F;
        jaw.xRot += open * 0.6F - (1.0F - open) * lunge * 0.5F;
        openPincers(open * 0.6F - lunge * 0.3F);
    }

    /** Rears up and shows his fangs. */
    private void roar(float ticks) {
        float up = Mth.clamp(Math.min(ticks / 6.0F, (AnthaRoarGoal.ROAR_TICKS - ticks) / 8.0F), 0.0F, 1.0F);
        chest.xRot -= up * 0.4F;
        head.xRot -= up * 0.15F;
        head.zRot += Mth.sin(ticks * 1.3F) * 0.08F * up;
        jaw.xRot += up * 0.55F;
        openPincers(up * 0.6F);
        for (Leg leg : legs) {
            if (leg.index < 2) {
                leg.move(up * 0.3F, up * (0.7F + Mth.sin(ticks * 0.9F + leg.index) * 0.12F), -up * 0.5F);
            } else {
                leg.move(0.0F, -up * 0.2F, 0.0F);
            }
        }
    }

    /** His head goes back, then forward as the toxin leaves his mouth after eight ticks. */
    private void spit(float ticks) {
        float back = ticks < 7 ? ticks / 7 : Math.max(0.0F, 1.0F - (ticks - 7) / 2);
        float out = ticks < 7 ? 0.0F : Math.max(0.0F, 1.0F - Math.abs(ticks - 9) / 5);
        head.xRot -= back * 0.45F - out * 0.2F;
        head.z += back * 2.0F - out * 3.0F;
        jaw.xRot += Math.max(back * 0.2F, out * 0.6F);
        abdomen.xRot += back * 0.15F;
    }

    /** For his body, which isn't a mob: he rolls on his back and curls up. */
    void showFall(float ticks) {
        reset();
        float curled = Mth.clamp((ticks - 4) / (BossBodyEntity.FALL_TICKS - 8.0F), 0.0F, 1.0F);
        float rolled = Mth.clamp(ticks / 20.0F, 0.0F, 1.0F);
        rolled = rolled * rolled * (3 - 2 * rolled);
        fold(curled);
        // Half a turn about his feet, so his back has to come down to the ground meanwhile.
        body.y = 24.0F - 22.0F * rolled - Mth.sin(rolled * Mth.PI) * 6.0F;
        body.zRot = Mth.PI * rolled;
        head.xRot += curled * 0.4F;
        jaw.xRot += curled * 0.2F;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    /** @param side 1 on his left and -1 on his right, where angles are mirrored */
    private record Leg(ModelPart hip, ModelPart thigh, ModelPart shin, int side, int index) {
        void move(float forward, float lift, float bend) {
            hip.yRot += side * forward;
            thigh.zRot -= side * lift;
            shin.zRot += side * (bend + lift * 0.5F);
        }
    }
}
