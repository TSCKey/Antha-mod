package net.tsckey.dodo.neoforge.check;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.tsckey.dodo.check.ClientCheck;

@Mod(value = "antha_check", dist = Dist.CLIENT)
public class NeoForgeClientCheck {
    public NeoForgeClientCheck() {
        ClientCheck check = new ClientCheck();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> check.endTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientChatReceivedEvent.System event) -> check.message(event.getMessage(), event.isOverlay()));
    }
}
