package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.movingprone.MovingProneClientManager;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootMixin {
    @Inject(method = "_shouldForceDisableShoot", at = @At("RETURN"), cancellable = true)
    private void cgcmtweaks$_shouldForceDisableShoot$disableWhileMovingProne(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        if (MovingProneClientManager.isMovingProne(player)) cir.setReturnValue(true);
    }
}
