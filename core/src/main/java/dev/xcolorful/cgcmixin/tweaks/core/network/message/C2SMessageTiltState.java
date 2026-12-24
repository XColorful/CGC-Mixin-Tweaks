package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.tiltrework.TiltStateHolder;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端同步倾斜按键生效状态到服务端，用于倾斜重做下的散布计算
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageTiltState(boolean tilting) implements IMessage<C2SMessageTiltState> {
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.tilting);
    }

    public static C2SMessageTiltState decode(FriendlyByteBuf buffer) {
        return new C2SMessageTiltState(buffer.readBoolean());
    }

    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;
        C2SMessageTiltState message = this;
        handler.accept(() -> {
            if (!(context.sender() instanceof ServerPlayer player)) return;
            TiltStateHolder holder = (TiltStateHolder) player;
            boolean previous = holder.cgcmtweaks$isTilting();
            holder.cgcmtweaks$setTilting(message.tilting());
            if (previous != message.tilting()) {
                CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Tilt state for {}: {}",
                        player.getName().getString(), message.tilting());
            }
        });
    }
}
