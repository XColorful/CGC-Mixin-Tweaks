package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.client.feature.balancing.RecoilModifierContext;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.renderer.item.gun.GunRecoilCalculator;
import dev.xcolorful.customgun.core.resource.data.data.gun.recoil._RecoilEntryData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * 在 CGC 采样后坐力关键帧前应用全局后坐力修正器（含瞄准与爬行变体）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunRecoilCalculator.class, remap = false)
public abstract class GunRecoilCalculatorMixin {
    @ModifyVariable(method = "getSplineFunction", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<_RecoilEntryData> cgcmtweaks$getSplineFunction$applyRecoilModifiers(
            List<_RecoilEntryData> keyFrames) {
        return RecoilModifierContext.transformNext(keyFrames);
    }
}
