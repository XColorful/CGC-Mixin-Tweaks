package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingData;
import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingManager;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.ManualBoltingType;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterReload.class, remap = false)
public abstract class LocalShooterReloadMixin {
    @Inject(method = "reload", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;lockState(Ljava/lang/String;Ljava/util/function/Predicate;)V"),
            cancellable = true)
    private void cgcmtweaks$reload$manualBolting(CallbackInfo ci) {
        ManualBoltingType type = TweaksConfig.manualBolting();
        if (!type.isEnabled()) return;
        LocalShooterAspectAccessor accessor = (LocalShooterAspectAccessor) this;
        LocalPlayer player = accessor.cgcmtweaks$getLocalShooter();
        LocalShooterProperty property = accessor.cgcmtweaks$getLocalShooterProperty();
        if (!ManualBoltingManager.shouldBoltBeforeReload(player, player.getMainHandItem())) return;
        if (type == ManualBoltingType.ENABLED) {
            ((ManualBoltingData) property).cgcmtweaks$setBoltBeforeReload(true);
        }
        ci.cancel();
    }
}
