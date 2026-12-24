package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.fireselect;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterPropertyAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterSwitchFireMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterSwitchFireMode.class, remap = false)
public abstract class LocalShooterSwitchFireModeMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "switchFireMode", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;clientStateLock(Ljava/lang/String;)Z"))
    private boolean cgcmtweaks$switchFireMode$fireSelectInterruptsShooting(LocalShooterProperty property, String operation) {
        if (TweaksConfig.fireSelectInterruptsShooting()
                && LocalShooterShoot.SHOOT_STATE.equals(((LocalShooterPropertyAccessor) property).cgcmtweaks$getClientMainState())) {
            return false;
        }
        return property.clientStateLock(operation);
    }
}
