package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.client.renderer.item.gun.GunZeroingAddon;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 归零预览与枪射物实际弹道使用相同的全局重力 / 摩擦修正
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunZeroingAddon.class, remap = false)
public abstract class GunZeroingAddonBalancingMixin {
    @Redirect(method = "onComputeCameraAngles", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/resource/data/data/gun/_BulletData;getGravity()F"))
    private float cgcmtweaks$onComputeCameraAngles$gravity(_BulletData bulletData) {
        return BalancingModifiers.evalFloat(BalancingModifiers.GRAVITY, bulletData.getGravity());
    }

    @Redirect(method = "onComputeCameraAngles", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/resource/data/data/gun/_BulletData;getFriction()F"))
    private float cgcmtweaks$onComputeCameraAngles$friction(_BulletData bulletData) {
        return BalancingModifiers.evalFloat(BalancingModifiers.FRICTION, bulletData.getFriction());
    }
}
