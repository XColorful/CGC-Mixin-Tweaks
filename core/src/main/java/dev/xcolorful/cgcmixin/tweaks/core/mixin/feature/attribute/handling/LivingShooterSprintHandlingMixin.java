package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.attribute.handling;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.attribute.AttributeManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterSprint;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterSprint.class, remap = false)
public abstract class LivingShooterSprintHandlingMixin {
    @Inject(method = "isIllegalSprintState", at = @At("HEAD"), cancellable = true)
    private static void cgcmtweaks$isIllegalSprintState$sprintWhileReloading(ILivingShooter iLivingShooter,
                                                                             CallbackInfoReturnable<Boolean> cir) {
        boolean aimingBlocked = !SyncConfig.ENABLE_SPRINT_WHILE_AIMING.get()
                && iLivingShooter.cgc$getSynIsAiming();
        boolean reloadBlocked = false;
        LivingEntity livingShooter = (LivingEntity) iLivingShooter;
        if (!AttributeManager.sprintWhileReloading(livingShooter)) {
            ReloadState.StateType reloadStateType = iLivingShooter.cgc$getSynReloadState().getStateType();
            reloadBlocked = reloadStateType.isReloading() && !reloadStateType.isReloadFinishing();
        }
        cir.setReturnValue(aimingBlocked || reloadBlocked);
    }

    @Redirect(method = "_doTickSprint", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/config/IModConfigSpec;get()Ljava/lang/Object;", ordinal = 1))
    private Object cgcmtweaks$_doTickSprint$sprintWhileReloading(IModConfigSpec spec) {
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter();
        return AttributeManager.sprintWhileReloading(livingShooter);
    }
}
