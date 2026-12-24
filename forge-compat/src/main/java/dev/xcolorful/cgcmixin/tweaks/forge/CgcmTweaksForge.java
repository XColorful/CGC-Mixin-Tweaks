package dev.xcolorful.cgcmixin.tweaks.forge;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.command.RefillAmmoCommand;
import dev.xcolorful.cgcmixin.tweaks.forgeclient.CgcmTweaksForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CgcmTweaks.MOD_ID)
public class CgcmTweaksForge {

    public CgcmTweaksForge() {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        ForgeTweaksConfig.register();
        ForgeStatusEffects.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.addListener(CgcmTweaksForge::onRegisterCommands);
        CgcmTweaks.init();

        if (mcSide == McSide.CLIENT) {
            _CgcmTweaksForgeClient.init();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRegisterCommands(RegisterCommandsEvent event) {
        RefillAmmoCommand.register(event.getDispatcher());
    }

    private static class _CgcmTweaksForgeClient {
        public static void init() {
            CgcmTweaksForgeClient.init();
        }
    }
}
