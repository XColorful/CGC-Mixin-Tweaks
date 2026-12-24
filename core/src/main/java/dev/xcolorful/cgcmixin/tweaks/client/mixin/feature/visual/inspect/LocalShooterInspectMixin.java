package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.visual.inspect;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.AnimControllerAccessor;
import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterInspect;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterInspect.class, remap = false)
public abstract class LocalShooterInspectMixin {
    @Unique
    private static final long CGC_MT_INSPECT_CANCEL_WINDOW_TICKS = 3L * 20L;
    @Unique
    private static final String CGC_MT_INSPECT_RETREAT_INPUT = "inspect_retreat";
    @Unique
    private static final String CGC_MT_INSPECT_ANIMATION_PREFIX = "inspect";

    @Unique
    private long cgcmtweaks$lastInspectGameTime = -1L;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_doInspect", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$_doInspect$cancelInspection(IGun iGun, ItemStack gunItem, CallbackInfo ci) {
        if (!TweaksConfig.cancelInspection()) return;

        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        long now = player.level().getGameTime();
        GunDisplayInstance gunDisplayInstance = ClientResourceApi.getGunDisplayInstance(gunItem);
        LuaAnimStateMachine<GunAnimStateContext> animStateMachine =
                gunDisplayInstance != null ? gunDisplayInstance.getAnimStateMachine() : null;

        // 仅在检视动画仍在播放且处于 3 秒窗口内时视为取消；动画已自然结束或超出窗口时按开始新检视处理
        boolean inWindow = this.cgcmtweaks$lastInspectGameTime >= 0
                && now - this.cgcmtweaks$lastInspectGameTime <= CGC_MT_INSPECT_CANCEL_WINDOW_TICKS;
        if (!inWindow || animStateMachine == null || cgcmtweaks$isInspectAnimationInactive(animStateMachine)) {
            this.cgcmtweaks$lastInspectGameTime = now;
            return;
        }

        // 默认 TaCZ 脚本在 inspect 状态识别 "inspect_retreat" 并退出检视态；自定义脚本可能不响应
        animStateMachine.trigger(CGC_MT_INSPECT_RETREAT_INPUT);
        // 部分脚本（如 CBR 默认脚本）的 inspect.exit 不停止主动画，仅靠自然播完后的退出信号；这里强制停止检视动画
        cgcmtweaks$stopInspectAnimations(animStateMachine);
        GunAnimStateContext animContext = animStateMachine.getContext();
        if (animContext != null) {
            animContext.setShouldHideCrossHair(false);
        }
        SoundPlayManager.get().stopMainTrackSound();
        this.cgcmtweaks$lastInspectGameTime = -1L;
        ci.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private static boolean cgcmtweaks$isInspectAnimationInactive(LuaAnimStateMachine<GunAnimStateContext> animStateMachine) {
        boolean foundInspectRunner = false;
        for (ObjectAnimationRunner runner : ((AnimControllerAccessor) animStateMachine.getAnimationController()).cgcmtweaks$getCurrentRunners()) {
            if (runner == null) continue;
            ObjectAnimationRunner transitionTo = runner.getTransitionTo();
            if (cgcmtweaks$isInspectAnimation(transitionTo)) {
                foundInspectRunner = true;
                if (!transitionTo.isStopped()) return false;
            }
            if (cgcmtweaks$isInspectAnimation(runner)) {
                foundInspectRunner = true;
                if (!runner.isStopped()) return false;
            }
        }
        // 未找到 inspect 命名的动画时无法判断，按仍在检视处理以兼容自定义命名/脚本
        return foundInspectRunner;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private static void cgcmtweaks$stopInspectAnimations(LuaAnimStateMachine<GunAnimStateContext> animStateMachine) {
        AnimController animController = animStateMachine.getAnimationController();
        List<ObjectAnimationRunner> runners = ((AnimControllerAccessor) animController).cgcmtweaks$getCurrentRunners();
        for (int track = 0; track < runners.size(); track++) {
            ObjectAnimationRunner runner = runners.get(track);
            if (runner == null) continue;
            if (cgcmtweaks$isInspectAnimation(runner) || cgcmtweaks$isInspectAnimation(runner.getTransitionTo())) {
                animController.removeAnimation(track);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private static boolean cgcmtweaks$isInspectAnimation(ObjectAnimationRunner runner) {
        return runner != null && runner.getAnimation().name.startsWith(CGC_MT_INSPECT_ANIMATION_PREFIX);
    }
}
