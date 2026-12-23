package dev.xcolorful.cgcmixin.tweaks.client;

public class CgcmTweaks {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
