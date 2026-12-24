package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone.MovingProneStateHolder;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端同步趴下且移动的状态到服务端，用于服务端射击校验
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageMovingProneState(boolean movingProne) implements IMessage<C2SMessageMovingProneState> {
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.movingProne);
    }

    public static C2SMessageMovingProneState decode(FriendlyByteBuf buffer) {
        return new C2SMessageMovingProneState(buffer.readBoolean());
    }

    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;
        C2SMessageMovingProneState message = this;
        handler.accept(() -> {
            if (!(context.sender() instanceof ServerPlayer player)) return;
            MovingProneStateHolder holder = (MovingProneStateHolder) player;
            boolean previous = holder.cgcmtweaks$isMovingProne();
            holder.cgcmtweaks$setMovingProne(message.movingProne());
            if (previous != message.movingProne()) {
                CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Moving-prone state for {}: {}",
                        player.getName().getString(), message.movingProne());
            }
        });
    }
}
