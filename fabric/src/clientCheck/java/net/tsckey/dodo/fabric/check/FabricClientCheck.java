package net.tsckey.dodo.fabric.check;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.tsckey.dodo.check.ClientCheck;

public class FabricClientCheck implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCheck check = new ClientCheck();
        ClientTickEvents.END_CLIENT_TICK.register(check::endTick);
        ClientReceiveMessageEvents.GAME.register(check::message);
    }
}
