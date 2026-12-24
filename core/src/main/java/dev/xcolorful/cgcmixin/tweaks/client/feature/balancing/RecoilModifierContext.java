package dev.xcolorful.cgcmixin.tweaks.client.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.resource.data.data.gun.recoil._RecoilEntryData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 在 CGC 初始化摄像机后坐力样条期间传递姿态与瞄准进度，并区分俯仰 / 偏航轴
 */
@NeedHumanReview
@PureAiGenerated
public final class RecoilModifierContext {
    private static final ThreadLocal<State> STATE = new ThreadLocal<>();

    private RecoilModifierContext() {
    }

    public static void begin(boolean prone, float aimingProgress) {
        STATE.set(new State(prone, aimingProgress));
    }

    public static void end() {
        STATE.remove();
    }

    public static @Nullable List<_RecoilEntryData> transformNext(@Nullable List<_RecoilEntryData> entries) {
        State state = STATE.get();
        if (state == null) return entries;

        if (!state.consumedPitch) {
            state.consumedPitch = true;
            return BalancingModifiers.applyRecoilModifiers(entries,
                    BalancingModifiers.VERTICAL_RECOIL,
                    BalancingModifiers.CRAWL_VERTICAL_RECOIL,
                    BalancingModifiers.AIM_VERTICAL_RECOIL,
                    state.prone, state.aimingProgress);
        }
        return BalancingModifiers.applyRecoilModifiers(entries,
                BalancingModifiers.HORIZONTAL_RECOIL,
                BalancingModifiers.CRAWL_HORIZONTAL_RECOIL,
                BalancingModifiers.AIM_HORIZONTAL_RECOIL,
                state.prone, state.aimingProgress);
    }

    private static final class State {
        private final boolean prone;
        private final float aimingProgress;
        private boolean consumedPitch;

        private State(boolean prone, float aimingProgress) {
            this.prone = prone;
            this.aimingProgress = aimingProgress;
        }
    }
}
