package net.tsckey.dodo.iram.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.NasnasArmGoal;
import net.tsckey.dodo.entity.ai.NasnasEnterGoal;
import net.tsckey.dodo.entity.ai.NasnasFuseGoal;
import net.tsckey.dodo.entity.ai.NasnasHuntGoal;
import net.tsckey.dodo.entity.ai.NasnasJathoomGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;

/** The Nasnas, or his shadow in his shape. Both halves are always posed, but which of them can be seen is up to the renderer. */
public class NasnasModel<T extends LivingEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Antha.id("nasnas"), "main");
    private static final float MILLIS_PER_TICK = 50.0F;
    private static final int FINGERS = 4;
    /** Half of him stands on its one leg, which has to be in the middle of where he is. */
    private static final float HALF_OFFSET = -2.4F;
    private static final float LEG = 8.0F;
    private static final float FOOT = 1.5F;
    private static final float SHOULDER_X = 6.5F;
    private static final float SHOULDER_Y = -13.4F;
    private static final float UPPER_ARM = 12.0F;
    private static final float LOWER_ARM = 13.0F;
    private static final float PALM = 4.0F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    /** Pixels in a block, for reaching a place in the world. */
    private float pixels = 16.0F;

    public NasnasModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = body.getChild("head");
    }

    public static LayerDefinition getTexturedModelData() {
        return NasnasGeometry.create();
    }

    @Override
    public ModelPart root() {
        return root;
    }

    void setScale(float scale) {
        pixels = 16.0F / scale;
    }

    void show(boolean flesh, boolean shade) {
        for (String part : new String[]{"flesh_trunk", "rag_front", "rag_back", "rag_side", "left_arm"}) {
            body.getChild(part).visible = flesh;
        }
        head.getChild("flesh_head").visible = flesh;
        root.getChild("left_thigh").visible = flesh;
        body.getChild("shade_trunk").visible = shade;
        body.getChild("right_arm").visible = shade;
        head.getChild("shade_head").visible = shade;
        root.getChild("right_thigh").visible = shade;
        body.getChild("seam_trunk").visible = flesh && shade;
        head.getChild("seam_head").visible = flesh && shade;
    }

    static float getTicks(NasnasEntity nasnas, float time) {
        AnimationState state = nasnas.getAnimation(nasnas.getAction());
        state.updateTime(time, 1.0F);
        return state.getAccumulatedTime() / MILLIS_PER_TICK;
    }

    @Override
    public void setupAnim(T entity, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        AnthaAction action = AnthaAction.IDLE;
        float ticks = 0.0F;
        boolean fused = false;
        if (entity instanceof NasnasEntity nasnas) {
            action = nasnas.getAction();
            ticks = getTicks(nasnas, time);
            fused = nasnas.isFused();
        } else if (entity instanceof NasnasShadowEntity shadow) {
            action = shadow.getAction();
            ticks = shadow.getActionTicks() + time - (int) time;
        }
        root.x = fused ? 0.0F : HALF_OFFSET;
        float breath = Mth.sin(time * 0.11F);
        // The shadow is always a moment late.
        float late = Mth.sin(time * 0.11F - 0.9F);
        body.xRot = 0.17F + 0.02F * breath;
        body.zRot = fused ? 0.0F : 0.05F + 0.03F * Mth.sin(time * 0.17F);
        head.xRot = 0.05F - 0.03F * breath;
        head.zRot = 0.06F * Mth.sin(time * 0.07F) + twitch(time);
        body.getChild("rag_front").xRot = -0.08F + 0.06F * breath;
        body.getChild("rag_back").xRot = 0.12F + 0.06F * breath;
        body.getChild("rag_side").zRot = -0.1F + 0.04F * breath;
        arm(Side.LEFT, -0.25F + 0.04F * breath, 0.1F, -0.35F, 0.05F);
        arm(Side.RIGHT, -0.25F + 0.04F * late, 0.1F, -0.35F, 0.12F);
        stand(0.38F + 0.03F * breath, fused);
        if (entity.deathTime > 0) {
            // Which half this is about is up to the renderer.
            die(entity.deathTime + time - (int) time, time, fused);
            return;
        }
        switch (action) {
            case CROUCH -> crouch(Mth.clamp(ticks / 4.0F, 0.0F, 1.0F), fused);
            case HOP -> hop(ticks / 8.0F, fused);
            case SLASH -> slash(ticks, entity instanceof NasnasEntity ? NasnasHuntGoal.SLASH_HIT_TICK : NasnasShadowEntity.SLASH_HIT_TICK);
            case REACH, DRAG -> reach((NasnasEntity) entity, action == AnthaAction.DRAG, ticks, time, fused);
            case TRADE -> call(ticks, time);
            case RISE -> {
                climb(ticks / NasnasEnterGoal.RISE_TICKS);
                if (ticks > NasnasEnterGoal.RISE_TICKS) {
                    laugh(ticks - NasnasEnterGoal.RISE_TICKS, NasnasEnterGoal.ENTER_TICKS - NasnasEnterGoal.RISE_TICKS, time);
                }
            }
            case APPEAR -> climb(ticks / NasnasJathoomGoal.RISE_TICKS);
            case SINK -> climb(1.0F - ticks / NasnasJathoomGoal.SINK_TICKS);
            case PIN -> pin(ticks, time, fused);
            case FUSE -> fuse(ticks, time);
            case SWEEP -> sweep(ticks);
            case ROAR -> laugh(ticks, 40.0F, time);
            case WIND_UP -> crouch(1.0F, fused);
            case CHARGE -> {
                body.xRot = 0.9F;
                head.xRot = -0.8F;
                arm(Side.LEFT, -2.6F, 0.1F, 0.0F, 0.15F);
                arm(Side.RIGHT, -2.6F, 0.1F, 0.0F, 0.15F);
            }
            default -> head.xRot += Mth.clamp(headPitch, -30.0F, 40.0F) * Mth.DEG_TO_RAD * 0.6F;
        }
    }

    /** Now and then his head jerks to the side. */
    private static float twitch(float time) {
        return Math.max(0.0F, Mth.sin(time * 0.083F) - 0.85F) * 4.0F * Mth.sin(time * 1.7F) * 0.35F;
    }

    // Poses

    /** Bends the legs and lowers him, so that his foot stays on the floor. */
    private void stand(float bend, boolean fused) {
        float hips = 24.0F - FOOT - 2.0F * LEG * Mth.cos(bend);
        body.y = hips;
        for (Side side : Side.values()) {
            // One foot in front of the other once he has two.
            float step = fused ? side.sign * 0.14F : 0.0F;
            leg(side, -bend + step, 2.0F * bend);
            root.getChild(side.name + "_thigh").y = hips;
        }
    }

    private void crouch(float progress, boolean fused) {
        stand(Mth.lerp(progress, 0.38F, 0.95F), fused);
        body.xRot += 0.35F * progress;
        head.xRot -= 0.4F * progress;
        for (Side side : Side.values()) {
            arm(side, Mth.lerp(progress, -0.25F, 0.7F), 0.25F, -0.5F, 0.1F);
        }
    }

    private void hop(float progress, boolean fused) {
        float push = smooth(progress / 0.3F);
        float land = smooth((progress - 0.75F) / 0.25F);
        // Stretched when he takes off, tucked in on the way.
        float bend = Mth.lerp(push, 0.95F, 0.15F) + 0.75F * smooth((progress - 0.3F) / 0.3F) - 0.45F * land;
        for (Side side : Side.values()) {
            leg(side, -bend * 1.1F + 0.25F * push * (1.0F - land), 2.0F * bend);
            arm(side, Mth.lerp(push, 0.7F, -0.9F) + 0.5F * land, 0.35F, -0.5F, 0.15F);
        }
        body.xRot = 0.5F - 0.25F * land;
        head.xRot = -0.35F;
    }

    private void slash(float ticks, int hit) {
        float raise = smooth(ticks / (hit - 4.0F));
        float strike = smooth((ticks - hit + 2.5F) / 3.5F);
        float rest = smooth((ticks - hit - 5.0F) / 5.0F);
        body.xRot += (-0.3F * raise + 0.85F * strike) * (1.0F - rest);
        body.yRot = (-0.55F * raise + 1.15F * strike) * (1.0F - rest);
        head.xRot += (0.2F * raise - 0.55F * strike) * (1.0F - rest);
        head.yRot = -body.yRot * 0.7F;
        float forward = Mth.lerp(rest, -2.75F * raise + 2.0F * strike, -0.25F);
        float out = Mth.lerp(rest, 0.6F * raise - 1.0F * strike, 0.1F);
        for (Side side : Side.values()) {
            arm(side, forward, out, Mth.lerp(rest, -0.7F * raise + 0.6F * strike, -0.35F), 0.14F);
        }
    }

    /** Points his arm at someone and stretches it until it gets there. */
    private void reach(NasnasEntity nasnas, boolean dragging, float ticks, float time, boolean fused) {
        if (!dragging && ticks < NasnasArmGoal.THROW_TICK) {
            float back = smooth(ticks / 12.0F);
            body.yRot = -0.6F * back;
            head.yRot = 0.6F * back;
            arm(Side.LEFT, 1.1F * back, 0.35F * back, -1.5F * back, 0.16F);
            hands(Side.LEFT, 0.2F * back * Mth.sin(time * 2.0F));
            return;
        }
        body.xRot = 0.0F;
        body.zRot = 0.0F;
        head.xRot = 0.0F;
        Entity prey = nasnas.getPrey();
        if (prey == null) {
            arm(Side.LEFT, -1.4F, 0.0F, 0.0F, 0.1F);
            return;
        }
        float partial = time - nasnas.tickCount;
        Vec3 way = prey.getPosition(partial).add(0, prey.getBbHeight() * 0.6, 0).subtract(nasnas.getPosition(partial));
        Vec3 front = Vec3.directionFromRotation(0.0F, Mth.rotLerp(partial, nasnas.yBodyRotO, nasnas.yBodyRot));
        float x = (float) (way.x * front.z - way.z * front.x) * pixels - root.x - SHOULDER_X;
        float y = 24.0F - (float) way.y * pixels - body.y - SHOULDER_Y;
        float z = -(float) (way.x * front.x + way.z * front.z) * pixels;
        float length = Mth.sqrt(x * x + y * y + z * z);
        ModelPart arm = body.getChild("left_arm");
        arm.xRot = -(float) Math.acos(Mth.clamp(y / length, -1.0F, 1.0F));
        arm.yRot = (float) Mth.atan2(-x, -z);
        arm.zRot = 0.0F;
        float grown = dragging ? 1.0F : Mth.clamp((ticks - NasnasArmGoal.THROW_TICK) / (NasnasArmGoal.CATCH_TICK - NasnasArmGoal.THROW_TICK), 0.0F, 1.0F);
        float stretch = Math.max(1.0F, Mth.lerp(grown, 1.0F, (length - UPPER_ARM - PALM) / LOWER_ARM));
        ModelPart elbow = arm.getChild("left_elbow");
        elbow.xRot = 0.0F;
        elbow.yScale = stretch;
        elbow.getChild("left_hand").yScale = 1.0F / stretch;
        hands(Side.LEFT, dragging ? -0.6F : 0.1F);
    }

    private void call(float ticks, float time) {
        float up = smooth(ticks / 10.0F);
        float shake = 0.04F * Mth.sin(time * 2.3F) * up;
        body.xRot -= 0.3F * up;
        head.xRot -= 0.45F * up;
        for (Side side : Side.values()) {
            arm(side, -0.25F - 2.6F * up + shake, 0.35F * up, -0.35F + 0.2F * up, 0.05F + 0.2F * up);
        }
    }

    /** Out of the floor, hand first. */
    private void climb(float progress) {
        float down = 1.0F - smooth(progress);
        body.xRot += 0.3F * down;
        head.xRot -= 0.5F * down;
        for (Side side : Side.values()) {
            arm(side, -0.25F - 2.3F * down, 0.1F + 0.25F * down, -0.35F, 0.05F + 0.15F * down);
        }
    }

    private void laugh(float ticks, float length, float time) {
        float amount = smooth(ticks / 6.0F) * (1.0F - smooth((ticks - length + 8.0F) / 8.0F));
        float shake = Mth.sin(time * 1.5F) * 0.06F * amount;
        body.xRot += -0.4F * amount + shake;
        head.xRot += -0.55F * amount + shake * 2.0F;
        for (Side side : Side.values()) {
            arm(side, -0.25F - 0.4F * amount + shake, 0.1F + 1.0F * amount, -0.35F - 0.5F * amount, 0.05F + 0.2F * amount);
        }
    }

    /** Bent over whoever lies in front of him, with his weight on his hand. */
    private void pin(float ticks, float time, boolean fused) {
        float down = smooth(ticks / 4.0F);
        float press = 0.05F * Mth.sin(time * 0.9F);
        stand(Mth.lerp(down, 0.38F, 1.1F), fused);
        body.xRot = Mth.lerp(down, 0.17F, 0.95F) + press;
        head.xRot = 0.1F * down;
        head.zRot = 0.3F * down;
        for (Side side : Side.values()) {
            arm(side, Mth.lerp(down, -2.4F, -1.35F) - press, -0.1F, -0.15F, 0.2F);
        }
    }

    private void fuse(float ticks, float time) {
        float pain = smooth(ticks / 8.0F) * (1.0F - smooth((ticks - NasnasFuseGoal.FUSE_TICK) / 6.0F));
        float power = smooth((ticks - NasnasFuseGoal.FUSE_TICK) / 6.0F) * (1.0F - smooth((ticks - NasnasFuseGoal.FUSE_TICKS + 10.0F) / 10.0F));
        float shake = Mth.sin(time * 2.6F) * 0.05F * (pain + power);
        body.xRot += 0.65F * pain - 0.45F * power + shake;
        head.xRot += 0.5F * pain - 0.7F * power + shake;
        for (Side side : Side.values()) {
            arm(side, -0.25F - 1.1F * pain - 0.7F * power + shake, 0.1F - 0.3F * pain + 1.1F * power, -0.35F - 1.2F * pain - 0.2F * power, 0.05F + 0.2F * power);
        }
    }

    /** He shakes and bends back until the seam bursts. Then his own half hangs limp, and the shadow's is flung away from it. */
    private void die(float ticks, float time, boolean fused) {
        float pain = smooth(ticks / 10.0F);
        float torn = smooth((ticks - NasnasEntity.BURST_TICK) / 6.0F);
        float limp = smooth((ticks - NasnasEntity.BURST_TICK - 6.0F) / 14.0F);
        float shake = Mth.sin(time * 3.1F) * 0.09F * pain * (1.0F - torn);
        body.xRot = 0.17F - 0.5F * pain + 0.65F * limp + shake;
        body.yRot = shake * 1.5F;
        head.xRot = -0.7F * pain + 1.1F * limp;
        head.zRot = shake * 2.0F - 0.35F * limp;
        arm(Side.LEFT, -0.25F - 1.1F * pain + 1.2F * limp + shake, 0.1F + 1.3F * pain - 1.2F * limp, -0.35F - 0.9F * pain + 1.0F * limp, 0.05F + 0.3F * pain * (1.0F - limp));
        arm(Side.RIGHT, -0.25F - 1.1F * pain - 1.5F * torn + shake, 0.1F + 1.3F * pain - 0.6F * torn, -0.35F - 0.9F * pain + 1.1F * torn, 0.05F + 0.35F * pain);
        stand(0.38F + 0.35F * pain - 0.4F * limp, fused);
        if (torn > 0.0F) {
            leg(Side.RIGHT, 0.5F * torn, 0.7F * torn);
        }
    }

    /** First the arm of flesh, then the shadow's. */
    private void sweep(float ticks) {
        float rest = smooth((ticks - NasnasHuntGoal.SWEEP_TICKS + 9.0F) / 9.0F);
        float low = smooth(ticks / 10.0F) * (1.0F - rest);
        stand(0.38F + 0.3F * low, true);
        float first = smooth((ticks - NasnasHuntGoal.FIRST_SWEEP_TICK + 3.5F) / 5.5F);
        float second = smooth((ticks - NasnasHuntGoal.SECOND_SWEEP_TICK + 3.5F) / 5.5F);
        body.xRot = 0.17F + 0.15F * low;
        body.yRot = low * (-0.7F + 1.5F * first - 1.6F * second + 0.8F * rest);
        head.yRot = -body.yRot * 0.7F;
        wide(Side.LEFT, smooth(ticks / 12.0F) * (1.0F - rest), first);
        wide(Side.RIGHT, smooth((ticks - NasnasHuntGoal.FIRST_SWEEP_TICK) / 8.0F) * (1.0F - rest), second);
    }

    /** An arm stretched out level, from behind him to across his front. */
    private void wide(Side side, float raised, float swing) {
        arm(side, Mth.lerp(raised, -0.25F, -1.5F), 0.0F, Mth.lerp(raised, -0.35F, -0.1F), 0.05F + 0.15F * raised);
        body.getChild(side.name + "_arm").yRot = side.sign * raised * Mth.lerp(swing, -1.7F, 0.9F);
    }

    private void arm(Side side, float forward, float out, float elbow, float spread) {
        ModelPart arm = body.getChild(side.name + "_arm");
        arm.xRot = forward;
        arm.zRot = -side.sign * out;
        arm.getChild(side.name + "_elbow").xRot = elbow;
        ModelPart hand = arm.getChild(side.name + "_elbow").getChild(side.name + "_hand");
        for (int i = 0; i < FINGERS; i++) {
            hand.getChild(side.name + "_finger" + i).zRot = -side.sign * (i - 1.5F) * (0.09F + spread);
        }
        hands(side, -0.12F);
    }

    /** Curls the fingers forward, or closes them. */
    private void hands(Side side, float curl) {
        ModelPart hand = body.getChild(side.name + "_arm").getChild(side.name + "_elbow").getChild(side.name + "_hand");
        for (int i = 0; i < FINGERS; i++) {
            hand.getChild(side.name + "_finger" + i).xRot = curl;
        }
    }

    private void leg(Side side, float thigh, float shin) {
        ModelPart upper = root.getChild(side.name + "_thigh");
        upper.xRot = thigh;
        ModelPart lower = upper.getChild(side.name + "_shin");
        lower.xRot = shin;
        lower.getChild(side.name + "_foot").xRot = -thigh - shin;
    }

    private static float smooth(float progress) {
        return JathoomModel.smooth(progress);
    }

    private enum Side {
        RIGHT("right", -1.0F), LEFT("left", 1.0F);

        private final String name;
        private final float sign;

        Side(String name, float sign) {
            this.name = name;
            this.sign = sign;
        }
    }
}
