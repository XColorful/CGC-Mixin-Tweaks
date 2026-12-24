package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute.handling;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterShoot.class, remap = false)
public abstract class LivingShooterShootHandlingMixin {
    @Redirect(method = "_shouldForceDisableShoot", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/config/IModConfigSpec;get()Ljava/lang/Object;"))
    private Object cgcmtweaks$_shouldForceDisableShoot$shootWhileSprinting(IModConfigSpec spec) {
        if (spec != SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING) return spec.get();
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter();
        return AttributeManager.shootWhileSprinting(livingShooter);
    }
}
