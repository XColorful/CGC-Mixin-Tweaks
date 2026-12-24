package dev.xcolorful.cgcmixin.tweaks.forge;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.forge.config.ForgeModConfigSpecBuilder;

/**
 * 复用 CGC 的 Forge 配置构建器注册本模组服务端配置（Forge 会把 SERVER 配置同步到客户端）
 */
@NeedHumanReview(todo = "类位置不对，不跟主类在同一层")
@PureAiGenerated
public final class ForgeTweaksConfig {
    private ForgeTweaksConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        IModConfigSpecBuilder builder = new ForgeModConfigSpecBuilder();
        TweaksConfig.init(builder);
        builder.buildAndRegister(ModConfigType.SERVER);
    }
}
