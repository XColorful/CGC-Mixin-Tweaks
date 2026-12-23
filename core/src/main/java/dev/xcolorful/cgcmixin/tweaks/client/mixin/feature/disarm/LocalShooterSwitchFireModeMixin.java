package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.disarm;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.feature.disarm.DisarmManager;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterSwitchFireMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterSwitchFireMode.class, remap = false)
public abstract class LocalShooterSwitchFireModeMixin {
    @Inject(method = "switchFireMode", at = @At("HEAD"), cancellable = true)
    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$switchFireMode$disarm(CallbackInfo ci) {
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        if (DisarmManager.shouldDisarm(player)) ci.cancel();
    }
}
