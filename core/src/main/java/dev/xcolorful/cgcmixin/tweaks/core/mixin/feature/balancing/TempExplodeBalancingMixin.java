package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 子弹爆炸伤害叠加全局爆炸伤害修正
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeBalancingMixin {
    @Redirect(method = "createExplosion", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/resource/data/data/gun/bullet/_ExplosionData;getExplodeDamage()F"))
    private static float cgcmtweaks$createExplosion$explosionDamage(_ExplosionData explosionData) {
        return BalancingModifiers.evalFloat(BalancingModifiers.EXPLOSION_DAMAGE, explosionData.getExplodeDamage());
    }
}
