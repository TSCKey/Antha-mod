package net.tsckey.dodo.item.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.tsckey.dodo.item.custom.AnthaStaff;
//? if <1.21 {
/*import net.tsckey.dodo.item.custom.StaffLauncher;
*///?}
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

    private static final Map<Player, Twirl> TWIRLS = new WeakHashMap<>();

    //? if <1.21 {
    /*private static float lastTickDelta;
    *///?}

    private StaffTwirl() {
    }

    /** The hand a player is launching the staff from, or null if they aren't. */
    @Nullable
    public static InteractionHand getLaunchHand(LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.isAutoSpinAttack() || getSpinItem(player).getItem() instanceof TridentItem) {
            return null;
        }
        if (player.getMainHandItem().getItem() instanceof AnthaStaff) {
            return InteractionHand.MAIN_HAND;
        }
        return player.getOffhandItem().getItem() instanceof AnthaStaff ? InteractionHand.OFF_HAND : null;
    }

    private static ItemStack getSpinItem(Player player) {
        //? if >=1.21 {
        return player.getWeaponItem();
        //?} else {
        /*ItemStack staff = ((StaffLauncher) player).antha$getLaunchedStaff();
        return staff != null ? staff : player.getMainHandItem();
        *///?}
    }

    /** How far the game is between two ticks. Stands still while it is paused. */
    public static float getTickDelta() {
        Minecraft client = Minecraft.getInstance();
        //? if >=1.21 {
        return client.getTimer().getGameTimeDeltaPartialTick(false);
        //?} else {
        /*if (!client.isPaused()) {
            lastTickDelta = client.getFrameTime();
        }
        return lastTickDelta;
        *///?}
    }

    /** Degrees to turn the staff held in the given hand; 0 when it isn't twirling. */
    public static float getAngle(LivingEntity entity, InteractionHand hand, float tickDelta) {
        Twirl twirl = entity instanceof Player player ? TWIRLS.get(player) : null;
        return twirl == null || twirl.hand != hand ? 0.0F : Mth.lerp(tickDelta, twirl.prevAngle, twirl.angle);
    }

    public static void tick(Minecraft client) {
        if (client.level == null) {
            TWIRLS.clear();
            return;
        }
        if (client.isPaused()) {
            return;
        }
        for (Player player : client.level.players()) {
            InteractionHand hand = getLaunchHand(player);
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
        final InteractionHand hand;
        float prevAngle;
        float angle;
        boolean settling;
        private int ticks;
        private float settleFrom;
        private float settleTo;
        private int settleTicks;

        Twirl(InteractionHand hand) {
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
                angle = FULL_ANGLE * (1.0F - left * Mth.sqrt(left));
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
            settleTo = Mth.ceil((angle + brakingDistance - 0.5F) / SETTLE_STEP) * SETTLE_STEP;
            settleTicks = Mth.clamp(Math.round(2.0F * (settleTo - settleFrom) / speed), 1, MAX_SETTLE_TICKS);
            ticks = 0;
        }
    }
}
