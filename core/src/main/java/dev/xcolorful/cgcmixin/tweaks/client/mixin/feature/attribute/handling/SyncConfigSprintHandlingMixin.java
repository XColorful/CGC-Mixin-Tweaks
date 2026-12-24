package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.attribute.handling;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.config.SyncConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 冲刺换弹的个体限制由 handling.sprint_while_reloading 属性在冲刺判定中处理，这里禁用 CGC 在尝试冲刺时直接取消换弹的行为
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = SyncConfig.class, remap = false)
public abstract class SyncConfigSprintHandlingMixin {
    @Inject(method = "getEnableSprintWhileReloading", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$getEnableSprintWhileReloading$sprintWhileReloading(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
