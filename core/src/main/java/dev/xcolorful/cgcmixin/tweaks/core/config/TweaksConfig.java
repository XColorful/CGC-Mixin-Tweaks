package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * 本模组配置定义，复用 CGC 的配置构建器接口，由平台层在模组构造阶段注册
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfig {
    public static IModConfigSpec<Boolean> RELOAD_INTERRUPTS_SHOOTING;

    private TweaksConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.startBuild("gameplay");
        builder.startBuild("handling");

        builder.addComment("Allow reloading to start while shooting or during the shoot cooldown");
        RELOAD_INTERRUPTS_SHOOTING = builder.addConfig("reloadInterruptsShooting", true);

        builder.finishBuild();
        builder.finishBuild();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean reloadInterruptsShooting() {
        return RELOAD_INTERRUPTS_SHOOTING != null && RELOAD_INTERRUPTS_SHOOTING.get();
    }
}
