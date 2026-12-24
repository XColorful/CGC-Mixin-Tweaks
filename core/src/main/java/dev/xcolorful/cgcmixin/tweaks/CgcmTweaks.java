package dev.xcolorful.cgcmixin.tweaks;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import org.slf4j.Logger;

public class CgcmTweaks {
    public static final String MOD_ID = "cgcmtweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        TweaksConfig.init();
        initialized = true;
    }
}
