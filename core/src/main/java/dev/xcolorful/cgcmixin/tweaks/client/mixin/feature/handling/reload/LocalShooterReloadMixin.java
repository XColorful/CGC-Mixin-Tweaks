package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.reload;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterPropertyAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterReload.class, remap = false)
public abstract class LocalShooterReloadMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "reload", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;clientStateLock(Ljava/lang/String;)Z"))
    private boolean cgcmtweaks$reload$reloadInterruptsShooting$stateLock(LocalShooterProperty property, String operation) {
        if (TweaksConfig.reloadInterruptsShooting()
                && LocalShooterShoot.SHOOT_STATE.equals(((LocalShooterPropertyAccessor) property).cgcmtweaks$getClientMainState())) {
            return false;
        }
        return property.clientStateLock(operation);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "reload", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;clientShootTimestamp:J"))
    private long cgcmtweaks$reload$reloadInterruptsShooting$shootTimestamp(LocalShooterProperty property) {
        if (TweaksConfig.reloadInterruptsShooting()) return 0L;
        return property.clientShootTimestamp;
    }
}
