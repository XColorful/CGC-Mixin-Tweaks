package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 按键动作的触发方式
 */
@NeedHumanReview
@PureAiGenerated
public enum KeyActionType {
    HOLD,
    TOGGLE;

    @NeedHumanReview
    @PureAiGenerated
    public boolean isToggle() {
        return this == TOGGLE;
    }
}
