package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.disarm.DisarmManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterZoom;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterZoom.class, remap = false)
public abstract class LivingShooterZoomMixin {
    @Inject(method = "zoom", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$zoom$disarm(int fromScopeViewIndex, int toScopeViewIndex, CallbackInfo ci) {
        if (DisarmManager.shouldDisarm(((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter())) ci.cancel();
    }
    @Inject(method = "zeroing", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$zeroing$disarm(int fromScopeZeroingIndex, int toScopeZeroingIndex, CallbackInfo ci) {
        if (DisarmManager.shouldDisarm(((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter())) ci.cancel();
    }
}
