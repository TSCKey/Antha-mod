package net.tsckey.dodo.forge.check;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.tsckey.dodo.check.ClientCheck;

@Mod("antha_check")
public class ForgeClientCheck {
    public ForgeClientCheck() {
        ClientCheck check = new ClientCheck();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                check.endTick(Minecraft.getInstance());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent.System event) -> check.message(event.getMessage(), event.isOverlay()));
    }
}
