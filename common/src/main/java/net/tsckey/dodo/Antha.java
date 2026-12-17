package net.tsckey.dodo;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Antha {
    public static final String MOD_ID = "antha";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private Antha() {
    }

    public static ResourceLocation id(String path) {
        return id(MOD_ID, path);
    }

    public static ResourceLocation vanillaId(String path) {
        return id("minecraft", path);
    }

    private static ResourceLocation id(String namespace, String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
        //?} else {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }
}
