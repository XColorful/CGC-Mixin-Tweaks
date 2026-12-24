package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.client.config.ClientConfigSync;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfigStore;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Map;
import java.util.function.Consumer;

/**
 * 服务端下发配置快照：登录后发送一次，服务端配置被修改后再次广播
 * <p>
 * CGC 握手通道只允许注册一条登录阶段消息且已被 CGC 占用，因此本消息走普通通道并在玩家登录事件中立即发送
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageSyncConfig(Map<String, Object> values) implements IMessage<S2CMessageSyncConfig> {

    public static S2CMessageSyncConfig current() {
        return new S2CMessageSyncConfig(TweaksConfigStore.get().snapshotValues());
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        TweaksConfigStore.get().encodeValues(buffer, values);
    }

    public static S2CMessageSyncConfig decode(FriendlyByteBuf buffer) {
        return new S2CMessageSyncConfig(TweaksConfigStore.get().decodeValues(buffer));
    }

    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.SERVER_TO_CLIENT) return;

        S2CMessageSyncConfig message = this;
        handler.accept(() -> CustomGun.getSideExecutor().executeOn(McSide.CLIENT,
                () -> () -> ClientConfigSync.applyServerConfig(message.values())));
    }
}
