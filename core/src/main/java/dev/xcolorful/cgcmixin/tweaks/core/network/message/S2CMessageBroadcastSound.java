package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.client.network.message._S2CMessageBroadcastSound;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

/**
 * 服务端转发附近玩家的第一人称枪声/动作音效，客户端按资源声音路径播放
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageBroadcastSound(int entityId, ResourceLocation soundLocation, float volume, float pitch, int distance)
        implements IMessage<S2CMessageBroadcastSound> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        NetworkUtils.writeResourceLocation(buffer, this.soundLocation);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
        buffer.writeInt(this.distance);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageBroadcastSound decode(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        ResourceLocation soundLocation = NetworkUtils.readResourceLocation(buffer);
        float volume = buffer.readFloat();
        float pitch = buffer.readFloat();
        int distance = buffer.readInt();
        return new S2CMessageBroadcastSound(entityId, soundLocation, volume, pitch, distance);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.SERVER_TO_CLIENT) return;

        S2CMessageBroadcastSound message = this;
        handler.accept(() -> CustomGun.getSideExecutor().executeOn(McSide.CLIENT,
                () -> () -> _S2CMessageBroadcastSound.playSound(message)));
    }
}
