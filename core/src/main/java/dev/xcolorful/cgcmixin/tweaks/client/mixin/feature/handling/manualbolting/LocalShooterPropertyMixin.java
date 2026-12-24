package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingData;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 在 CGC 客户端射手属性上记录手动拉栓状态
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterProperty.class, remap = false)
public abstract class LocalShooterPropertyMixin implements ManualBoltingData {
    @Unique
    private boolean cgcmtweaks$boltBeforeReload;

    @Override
    public boolean cgcmtweaks$isBoltBeforeReload() {
        return this.cgcmtweaks$boltBeforeReload;
    }

    @Override
    public void cgcmtweaks$setBoltBeforeReload(boolean boltBeforeReload) {
        this.cgcmtweaks$boltBeforeReload = boltBeforeReload;
    }
}
