package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.attribute.capability;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterReload.class, remap = false)
public abstract class LocalShooterReloadCapabilityMixin {
    @Inject(method = "reload", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$reload$capabilityReloading(CallbackInfo ci) {
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        if (!AttributeManager.capabilityReloading(player)) ci.cancel();
    }
}
