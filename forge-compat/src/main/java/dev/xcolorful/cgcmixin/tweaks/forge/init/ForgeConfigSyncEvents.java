package dev.xcolorful.cgcmixin.tweaks.forge.init;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.S2CMessageSyncConfig;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 玩家登录后立即下发服务端配置快照（CGC 握手通道已被占用，配置同步走普通消息通道）
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmTweaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeConfigSyncEvents {

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SendUtils.sendMessageToPlayer(player, S2CMessageSyncConfig.current());
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Sent config sync to {}", player.getGameProfile().getName());
    }
}
