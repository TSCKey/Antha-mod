package net.tsckey.dodo.item.custom;

import com.google.common.collect.MapMaker;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * Which keys of their own a player has chosen for their staffs. Without one, sneaking does it. Only their own game knows the keys,
 * so it tells the server (see StaffKeyMappings).
 */
public record StaffKeys(boolean switchKey, boolean diveKey) {
    public static final StaffKeys NONE = new StaffKeys(false, false);

    /** Compares players by identity: in singleplayer, the client's and the server's version of a player are equal. */
    private static final Map<Player, StaffKeys> KEYS = new MapMaker().weakKeys().makeMap();
    /** Those of whoever plays on this computer, for texts. */
    private static StaffKeys own = NONE;

    public enum Press {
        /** They only changed their keys. */
        NOTHING,
        SWITCH_MODE,
        DIVE
    }

    public static StaffKeys of(Player player) {
        return KEYS.getOrDefault(player, NONE);
    }

    public static StaffKeys getOwn() {
        return own;
    }

    /** For the player on this computer. */
    public static void setOwn(Player player, StaffKeys keys) {
        own = keys;
        KEYS.put(player, keys);
    }

    /** What a player's game has told the server. */
    public static void receive(Player player, StaffKeys keys, Press press) {
        KEYS.put(player, keys);
        if (press == Press.SWITCH_MODE) {
            switchMode(player);
        } else if (press == Press.DIVE) {
            StaffDive.request(player);
        }
    }

    /** Whether someone could switch the mode of a staff right now. */
    public static boolean canSwitchMode(Player player) {
        return player.isAlive() && !player.isSpectator() && !player.isUsingItem() && !findStaff(player).isEmpty();
    }

    private static void switchMode(Player player) {
        if (canSwitchMode(player)) {
            AnthaStaff.switchMode(findStaff(player), player);
        }
    }

    private static ItemStack findStaff(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof AnthaStaff) {
                return player.getItemInHand(hand);
            }
        }
        return ItemStack.EMPTY;
    }
}
