package dev.xcolorful.cgcmixin.tweaks.forge;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModAttributes;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import dev.xcolorful.cgcmixin.tweaks.forgeclient.CgcmTweaksForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.forge.CustomGunForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(CgcmTweaks.MOD_ID)
public class CgcmTweaksForge {

    public CgcmTweaksForge() {
        Dist dist = CustomGunForge.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        TweaksConfig.setConfigDirectory(FMLPaths.CONFIGDIR.get());
        CgcmTweaks.init();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModStatusEffects.EFFECTS.registerAll(modEventBus);
        ModAttributes.ATTRIBUTES.registerAll(modEventBus);

        if (mcSide == McSide.CLIENT) {
            _CgcmTweaksForgeClient.init();
        }
    }

    private static class _CgcmTweaksForgeClient {
        public static void init() {
            CgcmTweaksForgeClient.init();
        }
    }
}
