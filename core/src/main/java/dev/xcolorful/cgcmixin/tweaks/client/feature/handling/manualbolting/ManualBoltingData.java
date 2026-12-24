package dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 客户端手动拉栓状态记录（对应上游 LocalPlayerDataHolder 的 boltBeforeReload）
 */
@NeedHumanReview
@PureAiGenerated
public interface ManualBoltingData {
    boolean cgcmtweaks$isBoltBeforeReload();

    void cgcmtweaks$setBoltBeforeReload(boolean boltBeforeReload);
}
