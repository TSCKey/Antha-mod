package net.tsckey.dodo.forge.test;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.tsckey.dodo.test.AnthaGameTests;

@Mod("antha_gametest")
public class AnthaForgeGameTests {
    public AnthaForgeGameTests() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(
                (RegisterGameTestsEvent event) -> event.register(AnthaGameTests.class));
    }
}
