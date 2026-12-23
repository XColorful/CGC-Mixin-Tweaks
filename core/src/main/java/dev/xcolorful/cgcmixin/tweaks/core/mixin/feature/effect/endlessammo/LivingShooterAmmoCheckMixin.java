package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.effect.endlessammo;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModStatusEffects;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAmmoCheck;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterAmmoCheck.class, remap = false)
public abstract class LivingShooterAmmoCheckMixin {
    @Inject(method = "hasInfiniteAmmoFeed", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$hasInfiniteAmmoFeed$endlessAmmo(CallbackInfoReturnable<Boolean> cir) {
        if (cgcmtweaks$hasEndlessAmmo()) cir.setReturnValue(true);
    }

    @Inject(method = "bypassGunFireConsumption", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$bypassGunFireConsumption$endlessAmmo(CallbackInfoReturnable<Boolean> cir) {
        if (cgcmtweaks$hasEndlessAmmo()) cir.setReturnValue(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean cgcmtweaks$hasEndlessAmmo() {
        MobEffect effect = ModStatusEffects.endlessAmmo();
        if (effect == null) return false;
        LivingEntity shooter = ((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter();
        return shooter.hasEffect(effect);
    }
}
