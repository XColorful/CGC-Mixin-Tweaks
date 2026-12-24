package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 完成枪射物初值与脚本修改后，叠加全局属性修正器（伤害、爆头倍率、穿甲、重力、摩擦）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectile.class, remap = false)
public abstract class GunProjectileBalancingMixin {
    @Inject(method = "constructInitData", at = @At("RETURN"))
    private void cgcmtweaks$constructInitData$balancing(ShooterGunModifierCache shooterGunModifierCache, CallbackInfo ci) {
        BalancingModifiers.applyProjectileState((GunProjectile) (Object) this);
    }
}
