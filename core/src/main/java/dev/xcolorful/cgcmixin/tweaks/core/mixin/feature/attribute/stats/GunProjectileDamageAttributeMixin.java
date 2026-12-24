package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute.stats;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 初始化子弹伤害后叠加宿主 stats.damage 属性相对基础值的倍率
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectile.class, remap = false)
public abstract class GunProjectileDamageAttributeMixin {
    @Inject(method = "constructInitData", at = @At("RETURN"))
    private void cgcmtweaks$constructInitData$damageAttribute(ShooterGunModifierCache shooterGunModifierCache, CallbackInfo ci) {
        GunProjectile projectile = (GunProjectile) (Object) this;
        if (projectile.getOwner() instanceof LivingEntity shooter) {
            AttributeManager.applyDamageAttribute(shooter, projectile);
        }
    }
}
