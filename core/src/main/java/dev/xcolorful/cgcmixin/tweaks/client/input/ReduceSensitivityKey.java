package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;

/**
 * 降低灵敏度按键：HOLD 按住生效，TOGGLE 切换生效
 */
@NeedHumanReview
@PureAiGenerated
public final class ReduceSensitivityKey extends TweaksKey {
    private static final class Holder {
        private static final ReduceSensitivityKey INSTANCE = new ReduceSensitivityKey();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ReduceSensitivityKey get() {
        return Holder.INSTANCE;
    }

    private ReduceSensitivityKey() {
        super(TweaksInputKey.REDUCE_SENSITIVITY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected boolean isToggleMode() {
        return TweaksConfig.reduceSensitivityType().isToggle();
    }
}
