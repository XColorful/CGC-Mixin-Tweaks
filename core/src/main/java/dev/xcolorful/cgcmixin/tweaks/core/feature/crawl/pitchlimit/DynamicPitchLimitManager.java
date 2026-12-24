package dev.xcolorful.cgcmixin.tweaks.core.feature.crawl.pitchlimit;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterProne;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 动态俯仰限制：CGC 趴姿俯仰角限制启用时，从眼位沿视线向前 1.5 格检测方块碰撞，
 * 命中后以 acos(距离) 换算出的角度与 CGC 固定上限取更严值作为可用仰角上限
 */
@NeedHumanReview
@PureAiGenerated
public final class DynamicPitchLimitManager {
    private static final double RAY_DISTANCE = 1.5D;

    private DynamicPitchLimitManager() {
    }

    public static boolean isDynamicLimitActive(LivingEntity shooter) {
        return TweaksConfig.dynamicPitchLimit() && LivingShooterProne.isPronePitchLimited(shooter);
    }

    /**
     * @param fixedMaxUpPitch CGC 固定的最大仰角（度）
     * @return 实际生效的最大仰角（度），不会大于 fixedMaxUpPitch
     */
    public static double getMaxUpPitch(LivingEntity shooter, double fixedMaxUpPitch) {
        BlockHitResult hit = shooter.level().clip(new ClipContext(
                shooter.getEyePosition(),
                shooter.getEyePosition().add(shooter.getLookAngle().scale(RAY_DISTANCE)),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                shooter
        ));
        if (hit.getType() == HitResult.Type.MISS) return fixedMaxUpPitch;

        double distance = hit.getLocation().distanceTo(shooter.getEyePosition());
        // 上游直接 Math.acos(distance) 存在定义域问题（1~1.5 格返回 NaN）且按弧度参与角度计算；
        // 此处夹到 [0,1] 后转为角度，并与 CGC 固定上限取较严值，只收紧仰角上限
        double dynamicLimit = Math.toDegrees(Math.acos(Mth.clamp(distance, 0.0D, 1.0D)));
        return Math.min(fixedMaxUpPitch, dynamicLimit);
    }
}
