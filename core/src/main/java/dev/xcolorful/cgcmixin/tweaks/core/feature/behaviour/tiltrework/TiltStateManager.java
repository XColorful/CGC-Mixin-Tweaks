package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.tiltrework;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 读取服务端同步的倾斜状态
 */
@NeedHumanReview
@PureAiGenerated
public final class TiltStateManager {
    private TiltStateManager() {
    }

    public static boolean isTilting(@Nullable Entity shooter, @Nullable GunData gunData) {
        if (!TweaksConfig.tiltRework()) return false;
        if (shooter == null || gunData == null || !gunData.getEnableTilting()) return false;
        if (!(shooter instanceof TiltStateHolder holder)) return false;
        return holder.cgcmtweaks$isTilting();
    }
}
