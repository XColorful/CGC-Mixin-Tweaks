package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.tiltrework;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 服务端玩家倾斜状态标记（由客户端倾斜按键同步）
 */
@NeedHumanReview
@PureAiGenerated
public interface TiltStateHolder {
    boolean cgcmtweaks$isTilting();

    void cgcmtweaks$setTilting(boolean tilting);
}
