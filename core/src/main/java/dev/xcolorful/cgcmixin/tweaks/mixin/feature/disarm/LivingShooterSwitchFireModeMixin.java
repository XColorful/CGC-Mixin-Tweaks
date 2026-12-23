package dev.xcolorful.cgcmixin.tweaks.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.feature.disarm.DisarmManager;
import dev.xcolorful.cgcmixin.tweaks.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterSwitchFireMode;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterSwitchFireMode.class, remap = false)
public abstract class LivingShooterSwitchFireModeMixin {
    @Inject(method = "switchFireMode", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$switchFireMode$disarm(CallbackInfo ci) {
        if (DisarmManager.shouldDisarm(((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter())) ci.cancel();
    }
}
