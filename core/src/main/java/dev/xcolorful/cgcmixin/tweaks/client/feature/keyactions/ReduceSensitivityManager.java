package dev.xcolorful.cgcmixin.tweaks.client.feature.keyactions;

import dev.xcolorful.cgcmixin.tweaks.client.input.ReduceSensitivityKey;
import dev.xcolorful.cgcmixin.tweaks.client.input.TiltGunKey;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * 计算鼠标灵敏度缩放倍率；降低灵敏度按键与倾斜枪械按键（可选）共用
 */
@NeedHumanReview
@PureAiGenerated
public final class ReduceSensitivityManager {
    private ReduceSensitivityManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getSensitivityMultiplier(LocalPlayer player) {
        boolean reduceActive = ReduceSensitivityKey.get().isKeyActive();
        boolean tiltActive = TweaksConfig.tiltGunReduceSensitivity() && TiltGunKey.get().isActive(player);
        if (!reduceActive && !tiltActive) return 1.0;
        if (IGunGetter.fromItemStack(player.getMainHandItem()) == null) return 1.0;

        double multiplier = TweaksConfig.reduceSensitivityMultiplier();
        if (TweaksConfig.reduceSensitivityDisableWhileAiming()) {
            float aimingProgress = Mth.clamp(
                    ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynAimingProgress(), 0.0F, 1.0F);
            multiplier = 1.0 + (multiplier - 1.0) * (1.0 - aimingProgress);
        }
        return multiplier;
    }
}
