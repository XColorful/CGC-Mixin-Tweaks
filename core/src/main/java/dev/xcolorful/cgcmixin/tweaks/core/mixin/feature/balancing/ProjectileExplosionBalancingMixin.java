package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 子弹爆炸命中玩家时叠加玩家爆炸伤害修正
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(targets = "dev.xcolorful.customgun.core.projectile.impact._TempExplode$ProjectileExplosion", remap = false)
public abstract class ProjectileExplosionBalancingMixin {
    @Redirect(method = "m_46061_", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean cgcmtweaks$explode$playerExplosionDamage(Entity entity, DamageSource source, float amount) {
        if (entity instanceof Player) {
            amount = BalancingModifiers.evalFloat(BalancingModifiers.PLAYER_EXPLOSION_DAMAGE, amount);
        }
        return EntityUtils.hurt(entity, source, amount);
    }
}
