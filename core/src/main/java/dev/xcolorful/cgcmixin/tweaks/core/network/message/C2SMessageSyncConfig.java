package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfigStore;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.function.Consumer;

/**
 * 权限等级 2 的客户端提交配置快照，服务端应用并保存后广播给所有客户端
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageSyncConfig(Map<String, Object> values) implements IMessage<C2SMessageSyncConfig> {

    public static C2SMessageSyncConfig current() {
        return new C2SMessageSyncConfig(TweaksConfigStore.get().snapshotValues());
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        TweaksConfigStore.get().encodeValues(buffer, values);
    }

    public static C2SMessageSyncConfig decode(FriendlyByteBuf buffer) {
        return new C2SMessageSyncConfig(TweaksConfigStore.get().decodeValues(buffer));
    }

    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;

        C2SMessageSyncConfig message = this;
        handler.accept(() -> {
            if (!(context.sender() instanceof ServerPlayer player)) return;
            if (!player.hasPermissions(2)) {
                CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Rejected config sync from {}: permission level 2 required",
                        player.getGameProfile().getName());
                return;
            }
            try {
                int applied = TweaksConfigStore.get().applyPayloadToLocal(message.values());
                CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Applied config sync from {} ({} entries)",
                        player.getGameProfile().getName(), applied);
            } catch (Exception e) {
                CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Failed to apply config sync from {}",
                        player.getGameProfile().getName(), e);
                return;
            }
            SendUtils.sendMessageToAllPlayers(S2CMessageSyncConfig.current());
        });
    }
}
