package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.handling.refit;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterRefit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterRefit.class, remap = false)
public abstract class LivingShooterRefitAdventureMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isIllegalRefitState", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$isIllegalRefitState$disableRefitOnAdventure(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (TweaksConfig.disableRefitOnAdventure()
                && livingShooter instanceof ServerPlayer player
                && player.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
            cir.setReturnValue(true);
        }
    }
}
