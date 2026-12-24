package dev.xcolorful.cgcmixin.tweaks.forgeclient.init;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.client.input.TweaksKeyRegistry;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmTweaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeClientKeyMappingRegistry {

    @SubscribeEvent
    public static void onClientKeyMappingRegister(RegisterKeyMappingsEvent event) {
        TweaksKeyRegistry.registerKeyMappings(event::register);
    }
}
