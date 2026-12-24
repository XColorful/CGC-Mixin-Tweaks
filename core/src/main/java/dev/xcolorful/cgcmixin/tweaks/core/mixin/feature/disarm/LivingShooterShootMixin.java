package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.disarm.DisarmManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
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
    @NeedHumanReview
    @PureAiGenerated
    private static void cgcmtweaks$isIllegalShootState$disarm(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (DisarmManager.shouldDisarm(livingShooter)) cir.setReturnValue(true);
    }
}
