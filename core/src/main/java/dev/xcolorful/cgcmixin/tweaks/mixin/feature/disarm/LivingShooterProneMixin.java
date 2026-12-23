package dev.xcolorful.cgcmixin.tweaks.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.feature.disarm.DisarmManager;
import dev.xcolorful.cgcmixin.tweaks.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterProne;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterProne.class, remap = false)
public abstract class LivingShooterProneMixin {
    @Inject(method = "isIllegalProneState", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private static void cgcmtweaks$isIllegalProneState$disarm(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (DisarmManager.shouldDisarm(livingShooter)) cir.setReturnValue(true);
    }
}
