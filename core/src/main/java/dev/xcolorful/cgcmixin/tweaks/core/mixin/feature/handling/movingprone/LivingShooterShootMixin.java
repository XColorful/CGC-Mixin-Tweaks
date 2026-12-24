package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone.MovingProneManager;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterShoot.class, remap = false)
public abstract class LivingShooterShootMixin {
    @Inject(method = "isIllegalShootState", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$isIllegalShootState$disableWhileMovingProne(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (MovingProneManager.shouldDisableShoot(livingShooter)) cir.setReturnValue(true);
    }
}
