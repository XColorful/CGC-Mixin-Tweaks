package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.crawl.dynamicpitchlimit;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.crawl.pitchlimit.DynamicPitchLimitManager;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 双端射击角度校验：开启动态俯仰限制时用动态仰角上限替换 CGC 固定上限
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterShoot.class, remap = false)
public abstract class LivingShooterShootPitchLimitMixin {
    @Inject(method = "isIllegalShootState", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$isIllegalShootState$dynamicPitchLimit(LivingEntity livingShooter, CallbackInfoReturnable<Boolean> cir) {
        if (!DynamicPitchLimitManager.isDynamicLimitActive(livingShooter)) return;

        double maxUpPitch = DynamicPitchLimitManager.getMaxUpPitch(livingShooter, SyncConfig.MAX_PRONE_PITCH.get());
        float upPitch = -livingShooter.getXRot();
        if (upPitch > maxUpPitch + LivingShooterAspect.PRONE_PITCH_UPPER_TOLERANCE
                || upPitch < SyncConfig.MIN_PRONE_PITCH.get() - LivingShooterAspect.PRONE_PITCH_LOWER_TOLERANCE) {
            cir.setReturnValue(true);
        }
    }
}
