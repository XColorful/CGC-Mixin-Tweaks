package dev.xcolorful.cgcmixin.tweaks.forge;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.forgeclient.CgcmTweaksForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CgcmTweaks.MOD_ID)
public class CgcmTweaksForge {

    public CgcmTweaksForge() {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        ForgeStatusEffects.register(FMLJavaModLoadingContext.get().getModEventBus());
        CgcmTweaks.init();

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
