package net.tsckey.dodo.item.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/** Baton twirl shown while a player launches with the staff. Purely visual and tracked per player on the client. */
public final class StaffTwirl {
    private static final float FULL_ANGLE = 720.0F;
    /** The staff looks the same after half a turn, so an interrupted twirl can settle on any of these. */
    private static final float SETTLE_STEP = 180.0F;
    private static final int MAX_SETTLE_TICKS = 10;
    /** Above this many degrees per tick, the staff needs some extra distance to brake smoothly. */
    private static final float FAST_SPEED = 25.0F;

    private static final Map<PlayerEntity, Twirl> TWIRLS = new WeakHashMap<>();

    private StaffTwirl() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(StaffTwirl::tick);
    }

    /** The hand a player is launching the staff from, or null if they aren't. */
    @Nullable
    public static Hand getLaunchHand(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player) || !player.isUsingRiptide() || player.getWeaponStack().getItem() instanceof TridentItem) {
            return null;
        }
        if (player.getMainHandStack().getItem() instanceof AnthaStaff) {
            return Hand.MAIN_HAND;
        }
        return player.getOffHandStack().getItem() instanceof AnthaStaff ? Hand.OFF_HAND : null;
    }

    /** Degrees to turn the staff held in the given hand; 0 when it isn't twirling. */
    public static float getAngle(LivingEntity entity, Hand hand, float tickDelta) {
        Twirl twirl = entity instanceof PlayerEntity player ? TWIRLS.get(player) : null;
        return twirl == null || twirl.hand != hand ? 0.0F : MathHelper.lerp(tickDelta, twirl.prevAngle, twirl.angle);
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null) {
            TWIRLS.clear();
            return;
        }
        if (client.isPaused()) {
            return;
        }
        for (PlayerEntity player : client.world.getPlayers()) {
            Hand hand = getLaunchHand(player);
            Twirl twirl = TWIRLS.get(player);
            if (hand != null && (twirl == null || twirl.settling || twirl.hand != hand)) {
                twirl = new Twirl(hand);
                TWIRLS.put(player, twirl);
            }
            if (twirl != null && twirl.tick(hand != null)) {
                TWIRLS.remove(player);
            }
        }
    }

    private static final class Twirl {
        final Hand hand;
        float prevAngle;
        float angle;
        boolean settling;
        private int ticks;
        private float settleFrom;
        private float settleTo;
        private int settleTicks;

        Twirl(Hand hand) {
            this.hand = hand;
        }

        /** Returns true once the staff is back in its normal hold. */
        boolean tick(boolean launching) {
            if (!launching && !settling) {
                startSettling();
            }
            prevAngle = angle;
            ticks++;
            if (!settling) {
                // Fast at first and slowing to a stop exactly as a full launch ends.
                float left = 1.0F - Math.min(ticks / (float) AnthaStaff.LAUNCH_TICKS, 1.0F);
                angle = FULL_ANGLE * (1.0F - left * MathHelper.sqrt(left));
                return false;
            }
            if (ticks > settleTicks) {
                return true;
            }
            float left = 1.0F - ticks / (float) settleTicks;
            angle = settleTo - (settleTo - settleFrom) * left * left;
            return false;
        }

        /** Carries on at the current speed and brakes evenly onto the next matching position. */
        private void startSettling() {
            float speed = Math.max(angle - prevAngle, 1.0F);
            settling = true;
            settleFrom = angle;
            float brakingDistance = speed > FAST_SPEED ? speed * 2.0F : 0.0F;
            settleTo = MathHelper.ceil((angle + brakingDistance - 0.5F) / SETTLE_STEP) * SETTLE_STEP;
            settleTicks = MathHelper.clamp(Math.round(2.0F * (settleTo - settleFrom) / speed), 1, MAX_SETTLE_TICKS);
            ticks = 0;
        }
    }
}
