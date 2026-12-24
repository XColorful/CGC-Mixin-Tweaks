package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 判定消音枪射物击杀并在线程内标记当前死亡处理是否抑制死亡消息
 */
@NeedHumanReview
@PureAiGenerated
public final class SuppressorsDeathMessageManager {
    private static final ThreadLocal<Boolean> SUPPRESSING = new ThreadLocal<>();

    private SuppressorsDeathMessageManager() {
    }

    public static boolean shouldSuppressDeathMessage(@Nullable DamageSource source) {
        if (!TweaksConfig.suppressorsHideDeathMessages()) return false;
        if (source == null) return false;
        Entity directEntity = source.getDirectEntity();
        return directEntity instanceof SilencedGunProjectile projectile && projectile.cgcmtweaks$isSilenced();
    }

    public static void beginDeath(@Nullable DamageSource source) {
        SUPPRESSING.set(shouldSuppressDeathMessage(source));
    }

    public static void endDeath() {
        SUPPRESSING.remove();
    }

    public static boolean isSuppressing() {
        return Boolean.TRUE.equals(SUPPRESSING.get());
    }
}
