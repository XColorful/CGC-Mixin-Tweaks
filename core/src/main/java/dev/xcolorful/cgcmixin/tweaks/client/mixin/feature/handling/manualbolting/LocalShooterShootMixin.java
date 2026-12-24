package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.ManualBoltingType;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.ILocalShooter;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootMixin {
    @Redirect(method = "_onShooterFireFailed", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/entity/ILocalShooter;cgc$bolt()V"))
    private void cgcmtweaks$_onShooterFireFailed$manualBolting(ILocalShooter localShooter) {
        if (TweaksConfig.manualBolting() == ManualBoltingType.ENABLED_KEY_ONLY) return;
        localShooter.cgc$bolt();
    }
}
