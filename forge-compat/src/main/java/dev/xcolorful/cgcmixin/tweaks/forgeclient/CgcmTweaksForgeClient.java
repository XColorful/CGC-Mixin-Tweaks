package dev.xcolorful.cgcmixin.tweaks.forgeclient;

import dev.xcolorful.cgcmixin.tweaks.client.CgcmTweaks;

public class CgcmTweaksForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcmTweaks.init();
        ForgeClientKeyMappings.init();
        initialized = true;
    }
}
