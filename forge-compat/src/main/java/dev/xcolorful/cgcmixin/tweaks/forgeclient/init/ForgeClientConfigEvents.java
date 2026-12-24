package dev.xcolorful.cgcmixin.tweaks.forgeclient.init;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.client.config.ClientConfigSync;
import dev.xcolorful.cgcmixin.tweaks.client.config.TweaksConfigCommand;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端配置事件：断线恢复本地配置，并注册本地配置指令
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmTweaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeClientConfigEvents {

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientConfigSync.onLoggingOut();
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        TweaksConfigCommand.register(event.getDispatcher());
    }
}
