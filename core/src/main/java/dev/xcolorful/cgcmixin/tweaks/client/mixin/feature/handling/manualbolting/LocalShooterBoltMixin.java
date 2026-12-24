package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingData;
import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingManager;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.ManualBoltingType;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterBolt;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterBolt.class, remap = false)
public abstract class LocalShooterBoltMixin {
    @Inject(method = "canAutoBolt", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$canAutoBolt$manualBolting(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksConfig.manualBolting().isEnabled()) return;
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        if (!ManualBoltingManager.isManualActionGun(player)) return;
        cir.setReturnValue(false);
    }

    @Inject(method = "tickAutoBolt", at = @At("TAIL"))
    private void cgcmtweaks$tickAutoBolt$manualBolting(CallbackInfo ci) {
        if (TweaksConfig.manualBolting() != ManualBoltingType.ENABLED) return;
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooterProperty();
        if (!(property instanceof ManualBoltingData data) || !data.cgcmtweaks$isBoltBeforeReload()) return;
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        ((LocalShooterBolt) (Object) this).bolt();
        if (!property.isBolting && !property.clientStateLock()) {
            data.cgcmtweaks$setBoltBeforeReload(false);
            ILocalShooterGetter.fromLocalPlayer(player).cgc$reload();
        }
    }
}
