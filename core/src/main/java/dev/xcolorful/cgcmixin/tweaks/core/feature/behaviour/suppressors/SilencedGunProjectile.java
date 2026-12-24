package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.suppressors;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 标记枪射物是否由消音/静音枪口发射，用于抑制对应击杀的死亡消息
 */
@NeedHumanReview
@PureAiGenerated
public interface SilencedGunProjectile {
    boolean cgcmtweaks$isSilenced();

    void cgcmtweaks$setSilenced(boolean silenced);
}
