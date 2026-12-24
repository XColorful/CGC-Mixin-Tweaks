package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.projectile.physics.IProjectilePhysicsRuntime;
import dev.xcolorful.customgun.core.projectile.impact._ProjectileHit;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 直接命中实体时叠加玩家特化修正器（玩家爆头倍率与玩家伤害）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _ProjectileHit.class, remap = false)
public abstract class ProjectileHitBalancingMixin {
    @Inject(method = "_executeProjectileHitEntity", at = @At("HEAD"))
    private static void cgcmtweaks$_executeProjectileHitEntity$playerHeadshot(
            IProjectilePhysicsRuntime.EntityHitResult entityHitResult,
            IGunProjectile iGunProjectile, Entity gunProjectile,
            ProjectileHitEntityEvent hitEvent, CallbackInfoReturnable<Boolean> cir) {
        if (!(hitEvent.context.getVictimEntity() instanceof Player)) return;
        if (!hitEvent.context.isHeadshot()) return;
        if (!BalancingModifiers.isActive(BalancingModifiers.PLAYER_HEADSHOT)) return;
        hitEvent.context.setHeadshotMultiplier(
                BalancingModifiers.evalFloat(BalancingModifiers.PLAYER_HEADSHOT, hitEvent.context.getHeadshotMultiplier()));
    }

    @Redirect(method = "_executeProjectileHitEntity", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            ordinal = 0))
    private static boolean cgcmtweaks$_executeProjectileHitEntity$playerDamageBullet(
            Entity entity, DamageSource source, float amount) {
        if (entity instanceof Player) {
            amount = BalancingModifiers.evalFloat(BalancingModifiers.PLAYER_DAMAGE, amount);
        }
        return EntityUtils.hurt(entity, source, amount);
    }

    @Redirect(method = "_executeProjectileHitEntity", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            ordinal = 1))
    private static boolean cgcmtweaks$_executeProjectileHitEntity$playerDamagePiercer(
            Entity entity, DamageSource source, float amount) {
        if (entity instanceof Player) {
            amount = BalancingModifiers.evalFloat(BalancingModifiers.PLAYER_DAMAGE, amount);
        }
        return EntityUtils.hurt(entity, source, amount);
    }
}
