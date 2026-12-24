package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.refit;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterRefit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterRefit.class, remap = false)
public abstract class LocalShooterRefitAdventureMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_shouldForceDisableRefit", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$_shouldForceDisableRefit$disableRefitOnAdventure(LocalPlayer localShooter, CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksConfig.disableRefitOnAdventure()) return;
        MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        if (gameMode != null && gameMode.getPlayerMode() == GameType.ADVENTURE) {
            cir.setReturnValue(true);
        }
    }
}
