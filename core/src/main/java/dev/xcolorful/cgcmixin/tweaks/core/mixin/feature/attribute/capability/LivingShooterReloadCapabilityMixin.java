package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute.capability;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterReload;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterReload.class, remap = false)
public abstract class LivingShooterReloadCapabilityMixin {
    @Inject(method = "reload", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$reload$capabilityReloading(CallbackInfo ci) {
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter();
        if (!AttributeManager.capabilityReloading(livingShooter)) ci.cancel();
    }
}
