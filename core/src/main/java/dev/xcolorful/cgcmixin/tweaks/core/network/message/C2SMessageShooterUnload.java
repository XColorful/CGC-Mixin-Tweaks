package dev.xcolorful.cgcmixin.tweaks.core.network.message;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.keyactions.UnloadManager;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 客户端请求卸下主手枪械弹药；服务端校验状态后调用 CGC 退弹流程
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageShooterUnload() implements IMessage<C2SMessageShooterUnload> {
    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageShooterUnload decode(FriendlyByteBuf buffer) {
        return new C2SMessageShooterUnload();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;
        handler.accept(() -> {
            if (!(context.sender() instanceof ServerPlayer player)) return;
            ItemStack gunItem = player.getMainHandItem();
            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
            if (iGun == null) return;
            if (!UnloadManager.canUnload(player, gunItem)) return;
            UnloadManager.unload(player, iGun, gunItem);
        });
    }
}
