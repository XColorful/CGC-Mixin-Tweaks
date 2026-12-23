package dev.xcolorful.cgcmixin.tweaks.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.feature.disarm.DisarmManager;
import dev.xcolorful.cgcmixin.tweaks.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterMelee;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterMelee.class, remap = false)
public abstract class LivingShooterMeleeMixin {
    @Inject(method = "prepareMelee", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$prepareMelee$disarm(CallbackInfo ci) {
        if (DisarmManager.shouldDisarm(((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter())) ci.cancel();
    }
    @Inject(method = "scheduleTickMelee", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$scheduleTickMelee$disarm(CallbackInfo ci) {
        if (DisarmManager.shouldDisarm(((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter())) ci.cancel();
    }
}
