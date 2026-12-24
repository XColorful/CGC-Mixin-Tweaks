package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute.capability;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterRefit;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterRefit.class, remap = false)
public abstract class LivingShooterRefitCapabilityMixin {
    @Inject(method = "isIllegalRefitState", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$isIllegalRefitState$capabilityRefitting(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (!AttributeManager.capabilityRefitting(livingShooter)) cir.setReturnValue(true);
    }
}
