package dev.xcolorful.cgcmixin.tweaks.core.init;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeCacheEventHandler;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingCacheEventHandler;
import dev.xcolorful.cgcmixin.tweaks.core.network.TweaksNetwork;

@NeedHumanReview
@PureAiGenerated
public class CommonSetup {

    private static final CommonSetup INSTANCE = new CommonSetup();

    public static CommonSetup get() {
        return INSTANCE;
    }

    private CommonSetup() {
    }

    public void onCommonSetup() {
        TweaksNetwork.register();
        BalancingCacheEventHandler.register();
        AttributeCacheEventHandler.register();
    }
}
