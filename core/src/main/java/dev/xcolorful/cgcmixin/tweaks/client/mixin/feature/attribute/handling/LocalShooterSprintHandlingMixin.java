package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.attribute.handling;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterSprint;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.config.SyncConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterSprint.class, remap = false)
public abstract class LocalShooterSprintHandlingMixin {
    @Redirect(method = "_shouldForceDisableSprint", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/config/IModConfigSpec;get()Ljava/lang/Object;"))
    private Object cgcmtweaks$_shouldForceDisableSprint$shootWhileSprinting(IModConfigSpec spec) {
        if (spec != SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING) return spec.get();
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        return AttributeManager.shootWhileSprinting(player);
    }
}
