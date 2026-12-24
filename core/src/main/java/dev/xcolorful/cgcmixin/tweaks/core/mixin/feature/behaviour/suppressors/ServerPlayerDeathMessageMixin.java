package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors.SuppressorsDeathMessageManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家被消音枪射物击杀时不广播聊天栏死亡消息（保留个人死亡界面信息）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDeathMessageMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void cgcmtweaks$die$beginSuppression(DamageSource source, CallbackInfo ci) {
        SuppressorsDeathMessageManager.beginDeath(source);
    }

    @Inject(method = "die", at = @At("RETURN"))
    private void cgcmtweaks$die$endSuppression(DamageSource source, CallbackInfo ci) {
        SuppressorsDeathMessageManager.endDeath();
    }

    @Redirect(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private void cgcmtweaks$die$suppressBroadcast(PlayerList playerList, Component message, boolean force) {
        if (SuppressorsDeathMessageManager.isSuppressing()) return;
        playerList.broadcastSystemMessage(message, force);
    }

    @Redirect(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V"))
    private void cgcmtweaks$die$suppressTeamBroadcast(PlayerList playerList, Player player, Component message) {
        if (SuppressorsDeathMessageManager.isSuppressing()) return;
        playerList.broadcastSystemToTeam(player, message);
    }

    @Redirect(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToAllExceptTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V"))
    private void cgcmtweaks$die$suppressAllExceptTeamBroadcast(PlayerList playerList, Player player, Component message) {
        if (SuppressorsDeathMessageManager.isSuppressing()) return;
        playerList.broadcastSystemToAllExceptTeam(player, message);
    }
}
