package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 手动拉栓模式
 */
@NeedHumanReview
@PureAiGenerated
public enum ManualBoltingType {
    /**
     * 保持 CGC 默认自动拉栓
     */
    DISABLED,
    /**
     * 禁用自动拉栓，可由开火或换弹流程手动触发拉栓
     */
    ENABLED,
    /**
     * 禁用自动拉栓，仅 Bolt 键可触发拉栓
     */
    ENABLED_KEY_ONLY;

    public boolean isEnabled() {
        return this != DISABLED;
    }
}
