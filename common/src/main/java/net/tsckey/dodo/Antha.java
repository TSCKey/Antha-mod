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
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
