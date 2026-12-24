package dev.xcolorful.cgcmixin.tweaks.forgeclient;

import dev.xcolorful.cgcmixin.tweaks.client.input.TweaksKeyRegistry;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 在 Forge 模组总线注册本模组客户端按键
 */
@NeedHumanReview(todo = {"类位置不对，不跟主类在同一层", "按键注册方式跟CGC Tactical Addon演示的不一致"})
@PureAiGenerated
public final class ForgeClientKeyMappings {
    private ForgeClientKeyMappings() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ForgeClientKeyMappings::onRegisterKeyMappings);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        TweaksKeyRegistry.registerKeyMappings(event::register);
    }
}
