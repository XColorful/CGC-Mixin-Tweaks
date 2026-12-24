package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors.SuppressorsDeathMessageManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.TamableAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 可驯服动物被消音枪射物击杀时不向主人发送死亡消息
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(TamableAnimal.class)
public abstract class TamableAnimalDeathMessageMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void cgcmtweaks$die$beginSuppression(DamageSource source, CallbackInfo ci) {
        SuppressorsDeathMessageManager.beginDeath(source);
    }

    @Inject(method = "die", at = @At("RETURN"))
    private void cgcmtweaks$die$endSuppression(DamageSource source, CallbackInfo ci) {
        SuppressorsDeathMessageManager.endDeath();
    }

    @Redirect(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;sendSystemMessage(Lnet/minecraft/network/chat/Component;)V"))
    private void cgcmtweaks$die$suppressOwnerMessage(ServerPlayer owner, Component message) {
        if (SuppressorsDeathMessageManager.isSuppressing()) return;
        owner.sendSystemMessage(message);
    }
}
