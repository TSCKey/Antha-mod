package net.tsckey.dodo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/** The advancements the game can't give by itself. Quests in modpacks use their names, so those have to stay the same. */
public final class ModAdvancements {
    /** The only criterion in their files. */
    private static final String BEATEN = "beaten";

    private ModAdvancements() {
    }

    public static void beat(ServerPlayer player, EntityType<?> boss) {
        var advancements = player.level().getServer().getAdvancements();
        var id = Antha.id("beat_" + EntityType.getKey(boss).getPath());
        var advancement = /*? if >=1.21 {*/advancements.get(id)/*?} else {*//*advancements.getAdvancement(id)*//*?}*/;
        // A data pack can take it away.
        if (advancement != null) {
            player.getAdvancements().award(advancement, BEATEN);
        }
    }
}
