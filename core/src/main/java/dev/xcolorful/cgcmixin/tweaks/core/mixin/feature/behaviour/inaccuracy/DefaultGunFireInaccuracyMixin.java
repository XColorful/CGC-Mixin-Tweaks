package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.inaccuracy;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.inaccuracy.BehaviourInaccuracyManager;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._HeatData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在 CGC 计算完 {@code context.inaccuracy} 后，按真实化散布与倾斜重做配置重算不准确度（保留过热倍率）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireInaccuracyMixin {
    @Inject(method = "_getGunFireContext", at = @At("RETURN"))
    private static void cgcmtweaks$_getGunFireContext$behaviourInaccuracy(ShooterProperty shooterProperty,
                                                                         IGun iGun, ItemStack gunItem,
                                                                         ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                                         GunData gunData,
                                                                         CallbackInfoReturnable<IGunAttackRuntime.GunFirePropertyCache> cir) {
        boolean realistic = TweaksConfig.realisticInaccuracy();
        boolean tiltRework = TweaksConfig.tiltRework();
        if (!realistic && !tiltRework) return;

        IGunAttackRuntime.GunFirePropertyCache context = cir.getReturnValue();
        if (context == null) return;

        boolean tilting = BehaviourInaccuracyManager.isTiltApplied(livingShooter, gunData);
        if (!realistic) {
            if (!tilting) return;
            if (BehaviourInaccuracyManager.shouldKeepOriginalForTilt(iLivingShooter, livingShooter)) return;
        }

        float rawInaccuracy;
        if (realistic) {
            rawInaccuracy = BehaviourInaccuracyManager.computeRealisticInaccuracy(
                    iGun, gunItem, iLivingShooter, livingShooter, gunData, tilting);
        } else {
            rawInaccuracy = BehaviourInaccuracyManager.getSneakInaccuracy(iLivingShooter, gunData);
        }

        float heatInaccuracy = 1f;
        _HeatData heatData = gunData.getHeatData();
        if (heatData != null) {
            float maxHeat = heatData.getMaxHeat();
            if (maxHeat > 0) {
                float heatPercent = iGun.getHeatCount(gunItem) / maxHeat;
                heatInaccuracy *= Mth.lerp(heatPercent, heatData.getMinInaccuracyByHeat(), heatData.getMaxInaccuracyByHeat());
            }
        }
        context.inaccuracy = rawInaccuracy * heatInaccuracy;
    }
}
