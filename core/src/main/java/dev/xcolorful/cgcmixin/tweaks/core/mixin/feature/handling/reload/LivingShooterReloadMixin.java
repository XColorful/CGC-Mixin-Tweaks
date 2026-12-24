package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.handling.reload;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterReload;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterReload.class, remap = false)
public abstract class LivingShooterReloadMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "reload", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/entity/shooter/LivingShooterShoot;getShootCooldown()J"))
    private long cgcmtweaks$reload$reloadInterruptsShooting$shootCooldown(LivingShooterShoot shoot) {
        if (TweaksConfig.reloadInterruptsShooting()) return 0L;
        return shoot.getShootCooldown();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "reload", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Ldev/xcolorful/customgun/core/api/entity/ShooterProperty;lastShootTimestamp:J"))
    private long cgcmtweaks$reload$reloadInterruptsShooting$lastShootTimestamp(ShooterProperty shooterProperty) {
        if (TweaksConfig.reloadInterruptsShooting()) return 0L;
        return shooterProperty.lastShootTimestamp;
    }
}
