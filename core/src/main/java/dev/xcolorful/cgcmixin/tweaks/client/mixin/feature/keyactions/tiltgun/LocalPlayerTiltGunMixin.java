package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.keyactions.tiltgun;

import dev.xcolorful.cgcmixin.tweaks.client.input.TiltGunKey;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 倾斜枪械激活时禁止开始冲刺（cancelSprint）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerTiltGunMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "canStartSprinting", at = @At("RETURN"), cancellable = true)
    private void cgcmtweaks$canStartSprinting$tiltGun(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksConfig.tiltGunCancelSprint()) return;
        if (!cir.getReturnValueZ()) return;
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (TiltGunKey.get().isActive(player)) {
            cir.setReturnValue(false);
        }
    }
}
