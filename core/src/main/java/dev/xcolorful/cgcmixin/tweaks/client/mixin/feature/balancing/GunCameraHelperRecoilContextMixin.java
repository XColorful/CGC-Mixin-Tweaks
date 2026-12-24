package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.client.feature.balancing.RecoilModifierContext;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.renderer.item.gun.GunCameraHelper;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 生成射击后坐力样条前记录爬行/瞄准状态，供后坐力全局修正器使用
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunCameraHelper.Addon.class, remap = false)
public abstract class GunCameraHelperRecoilContextMixin {
    @Inject(method = "_initCameraRecoil", at = @At("HEAD"))
    private void cgcmtweaks$_initCameraRecoil$begin(ShooterGunModifierCache shooterGunModifierCache,
                                                    ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                    IGun iGun, ItemStack gunItem, LocalPlayer localPlayer,
                                                    GunData gunData, CallbackInfo ci) {
        ShootState shootState = ShootState.fromLivingShooter(iLivingShooter, livingShooter);
        float aimingProgress = ILocalShooterGetter.fromLocalPlayer(localPlayer)
                .cgc$getRenderAimingProgress(Minecraft.getInstance().getFrameTime());
        RecoilModifierContext.begin(shootState == ShootState.PRONE, aimingProgress);
    }

    @Inject(method = "_initCameraRecoil", at = @At("RETURN"))
    private void cgcmtweaks$_initCameraRecoil$end(ShooterGunModifierCache shooterGunModifierCache,
                                                  ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                  IGun iGun, ItemStack gunItem, LocalPlayer localPlayer,
                                                  GunData gunData, CallbackInfo ci) {
        RecoilModifierContext.end();
    }
}
