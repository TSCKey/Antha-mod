package net.tsckey.dodo.neoforge.test;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.tsckey.dodo.test.AnthaGameTests;

@Mod("antha_gametest")
public class AnthaNeoForgeGameTests {
    public AnthaNeoForgeGameTests(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent event) -> event.register(AnthaGameTests.class));
    }
}
