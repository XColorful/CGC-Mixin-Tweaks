package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.visual.stopaiming;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterPropertyAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAim;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterAim.class, remap = false)
public abstract class LocalShooterAimMixin {
    private static final long CGC_MT_RELOAD_EARLY_RESTORE_MS = 500L;

    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "aim", at = @At("HEAD"), argsOnly = true)
    private boolean cgcmtweaks$aim$stopAimingWhileAction(boolean isAiming) {
        if (isAiming && this.cgcmtweaks$isActionBlockingAim()) {
            return false;
        }
        return isAiming;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickAimingProgress", at = @At("HEAD"))
    private void cgcmtweaks$tickAimingProgress$stopAimingWhileAction(CallbackInfo ci) {
        if (!this.cgcmtweaks$isActionBlockingAim()) return;
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooterProperty();
        if (property.clientIsAiming) {
            ((LocalShooterAim) (Object) this).aim(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "_aimProgressCalculate", at = @At("HEAD"), argsOnly = true)
    private boolean cgcmtweaks$_aimProgressCalculate$stopAimingWhileAction(boolean isAiming) {
        if (isAiming && this.cgcmtweaks$isActionBlockingAim()) {
            return false;
        }
        return isAiming;
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean cgcmtweaks$isActionBlockingAim() {
        return (TweaksConfig.stopAimingWhileReloading() && this.cgcmtweaks$isReloadingBlockingAim())
                || (TweaksConfig.stopAimingWhileBolting() && this.cgcmtweaks$isBoltingBlockingAim());
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean cgcmtweaks$isBoltingBlockingAim() {
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooterProperty();
        if (property.isBolting) return true;
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        return ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynIsBolting();
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean cgcmtweaks$isReloadingBlockingAim() {
        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        ReloadState reloadState = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynReloadState();
        if (reloadState.getStateType().isReloading()) {
            // 换弹结束前 500ms 提前恢复瞄准
            long countDown = reloadState.getCountDown();
            return countDown < 0 || countDown > CGC_MT_RELOAD_EARLY_RESTORE_MS;
        }
        // 客户端锁在服务端同步换弹状态前即可阻止瞄准
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooterProperty();
        String mainState = ((LocalShooterPropertyAccessor) property).cgcmtweaks$getClientMainState();
        return LocalShooterReload.RELOAD_STATE.equals(mainState);
    }
}
