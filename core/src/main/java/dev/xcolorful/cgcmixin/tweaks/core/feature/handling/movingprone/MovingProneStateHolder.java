package dev.xcolorful.cgcmixin.tweaks.core.feature.handling.movingprone;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 服务端玩家趴下移动状态标记（由客户端同步）
 */
@NeedHumanReview
@PureAiGenerated
public interface MovingProneStateHolder {
    boolean cgcmtweaks$isMovingProne();

    void cgcmtweaks$setMovingProne(boolean movingProne);
}
