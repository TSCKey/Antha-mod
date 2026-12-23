package net.tsckey.dodo.item.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? if >=26.1 {
/*import net.tsckey.dodo.Antha;
*///?}
import net.tsckey.dodo.item.custom.StaffDive;
import net.tsckey.dodo.item.custom.StaffKeys;
import net.tsckey.dodo.network.StaffKeysPayload;
import net.tsckey.dodo.platform.AnthaPlatform;
import org.jetbrains.annotations.Nullable;

/** The keys for staffs in the game's Controls menu. They start out unbound, and sneaking does the same until they are set. */
public final class StaffKeyMappings {
    //? if >=26.1 {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Antha.id("staffs"));
    *///?} else {
    private static final String CATEGORY = "key.categories.antha";
    //?}
    public static final KeyMapping SWITCH_MODE = create("key.antha.switch_mode");
    public static final KeyMapping DIVE = create("key.antha.dive");

    /** What the server knows. A player gets a new body on the way to another world, and the server forgets their keys then. */
    @Nullable
    private static LocalPlayer told;
    private static StaffKeys toldKeys = StaffKeys.NONE;

    private StaffKeyMappings() {
    }

    private static KeyMapping create(String name) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY);
    }

    public static void tick(Minecraft client) {
        boolean switches = false;
        while (SWITCH_MODE.consumeClick()) {
            switches = true;
        }
        LocalPlayer player = client.player;
        if (player == null) {
            told = null;
            return;
        }
        StaffKeys keys = new StaffKeys(!SWITCH_MODE.isUnbound(), !DIVE.isUnbound());
        if (player != told || !keys.equals(toldKeys)) {
            StaffKeys.setOwn(player, keys);
            if (send(keys, StaffKeys.Press.NOTHING)) {
                told = player;
                toldKeys = keys;
            }
        }
        if (switches && StaffKeys.canSwitchMode(player)) {
            send(keys, StaffKeys.Press.SWITCH_MODE);
        }
        if (DIVE.isDown() && StaffDive.request(player)) {
            send(keys, StaffKeys.Press.DIVE);
        }
    }

    private static boolean send(StaffKeys keys, StaffKeys.Press press) {
        return AnthaPlatform.INSTANCE.sendToServer(new StaffKeysPayload(keys, press));
    }
}
