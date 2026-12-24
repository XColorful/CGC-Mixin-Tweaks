package dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterProne;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * 趴下移动禁用射击判定：使用 CGC Prone 的 forced pose 标记识别趴姿，服务端读取客户端同步的移动状态
 */
@NeedHumanReview
@PureAiGenerated
public final class MovingProneManager {
    private MovingProneManager() {
    }

    public static boolean isProne(@Nullable Entity entity) {
        return entity instanceof Player player && player.getForcedPose() == LivingShooterProne.PRONE_POSE;
    }

    public static boolean shouldDisableShoot(LivingEntity livingShooter) {
        if (!TweaksConfig.disableWhileMovingProne()) return false;
        if (!isProne(livingShooter)) return false;
        if (!(livingShooter instanceof MovingProneStateHolder holder)) return false;
        return holder.cgcmtweaks$isMovingProne();
    }
}
