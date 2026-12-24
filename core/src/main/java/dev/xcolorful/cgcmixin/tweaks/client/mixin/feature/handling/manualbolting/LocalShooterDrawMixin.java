package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting.ManualBoltingData;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterDraw;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterDraw.class, remap = false)
public abstract class LocalShooterDrawMixin {
    @Inject(method = "draw", at = @At("HEAD"))
    private void cgcmtweaks$draw$manualBolting(ItemStack lastItem, CallbackInfo ci) {
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooterProperty();
        ((ManualBoltingData) property).cgcmtweaks$setBoltBeforeReload(false);
    }
}
