package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors.SilencedGunProjectile;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * 在 CGC 生成枪射物时，把本次射击的消音状态复制到枪射物标记上
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireSilencedMixin {
    @Unique
    private static final ThreadLocal<Boolean> CGCMTWEAKS_SILENCED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Inject(method = "doGunFire", at = @At("HEAD"))
    private static void cgcmtweaks$doGunFire$captureSilence(IGunAttackRuntime.GunFirePropertyCache context,
                                                            IGun iGun, ItemStack gunItem,
                                                            ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                            Supplier<Float> pitch, Supplier<Float> yaw,
                                                            GunData gunData,
                                                            CallbackInfoReturnable<IGunAttackRuntime.GunFireResult> cir) {
        CGCMTWEAKS_SILENCED.set(context != null && context.silenceSound
                && TweaksConfig.suppressorsHideDeathMessages());
    }

    @Inject(method = "doGunFire", at = @At("RETURN"))
    private static void cgcmtweaks$doGunFire$clearSilence(IGunAttackRuntime.GunFirePropertyCache context,
                                                          IGun iGun, ItemStack gunItem,
                                                          ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                          Supplier<Float> pitch, Supplier<Float> yaw,
                                                          GunData gunData,
                                                          CallbackInfoReturnable<IGunAttackRuntime.GunFireResult> cir) {
        CGCMTWEAKS_SILENCED.remove();
    }

    @Redirect(method = "doGunFire", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/entity/projectile/GunProjectile;create(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)Ldev/xcolorful/customgun/core/entity/projectile/GunProjectile;"))
    private static GunProjectile cgcmtweaks$doGunFire$markSilenced(EntityType<? extends Projectile> entityType,
                                                                  Level level, Vec3 spawnPos,
                                                                  LivingEntity livingShooter,
                                                                  ResourceLocation gunLocation,
                                                                  ResourceLocation gunDisplayLocation,
                                                                  ResourceLocation ammoLocation) {
        GunProjectile gunProjectile = GunProjectile.create(entityType, level, spawnPos, livingShooter,
                gunLocation, gunDisplayLocation, ammoLocation);
        if (Boolean.TRUE.equals(CGCMTWEAKS_SILENCED.get())) {
            ((SilencedGunProjectile) gunProjectile).cgcmtweaks$setSilenced(true);
        }
        return gunProjectile;
    }
}
