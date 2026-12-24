package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.customgun.core.util.SendUtils;
import dev.xcolorful.customgun.core.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求向附近玩家广播本地播放的第一人称枪声/动作音效；服务端转发为 {@link S2CMessageBroadcastSound}
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageBroadcastSound(ResourceLocation soundLocation, float volume, float pitch, int distance)
        implements IMessage<C2SMessageBroadcastSound> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        NetworkUtils.writeResourceLocation(buffer, this.soundLocation);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
        buffer.writeInt(this.distance);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageBroadcastSound decode(FriendlyByteBuf buffer) {
        ResourceLocation soundLocation = NetworkUtils.readResourceLocation(buffer);
        float volume = buffer.readFloat();
        float pitch = buffer.readFloat();
        int distance = buffer.readInt();
        return new C2SMessageBroadcastSound(soundLocation, volume, pitch, distance);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;

        C2SMessageBroadcastSound message = this;
        handler.accept(() -> {
            if (!(context.sender() instanceof ServerPlayer player)) return;
            if (!TweaksConfig.broadcastFirstPersonGunSounds()) return;
            if (message.soundLocation() == null || message.distance() <= 0) return;
            if (!Float.isFinite(message.volume()) || !Float.isFinite(message.pitch())) return;
            if (!(player.level() instanceof ServerLevel serverLevel)) return;

            S2CMessageBroadcastSound broadcastMessage = new S2CMessageBroadcastSound(
                    player.getId(), message.soundLocation(), message.volume(), message.pitch(), message.distance());
            BlockPos pos = player.blockPosition();
            serverLevel.getChunkSource().chunkMap.getPlayers(WorldUtils.chunkPos(pos), false).stream()
                    .filter(p -> p.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < message.distance() * message.distance())
                    .filter(p -> p.getId() != player.getId())
                    .forEach(p -> SendUtils.sendMessageToPlayer(p, broadcastMessage));
        });
    }
}
