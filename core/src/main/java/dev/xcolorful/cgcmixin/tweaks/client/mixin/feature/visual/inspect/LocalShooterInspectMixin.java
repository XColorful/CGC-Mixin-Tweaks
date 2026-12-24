package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.visual.inspect;

import dev.xcolorful.cgcmixin.tweaks.client.mixin.accessor.LocalShooterAspectAccessor;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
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

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterInspect.class, remap = false)
public abstract class LocalShooterInspectMixin {
    @Unique
    private static final long CGC_MT_INSPECT_CANCEL_WINDOW_TICKS = 3L * 20L;
    @Unique
    private static final String CGC_MT_INSPECT_RETREAT_INPUT = "inspect_retreat";

    @Unique
    private long cgcmtweaks$lastInspectGameTime = -1L;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_doInspect", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$_doInspect$cancelInspection(IGun iGun, ItemStack gunItem, CallbackInfo ci) {
        if (!TweaksConfig.cancelInspection()) return;

        LocalPlayer player = ((LocalShooterAspectAccessor) this).cgcmtweaks$getLocalShooter();
        long now = player.level().getGameTime();
        if (this.cgcmtweaks$lastInspectGameTime < 0
                || now - this.cgcmtweaks$lastInspectGameTime > CGC_MT_INSPECT_CANCEL_WINDOW_TICKS) {
            this.cgcmtweaks$lastInspectGameTime = now;
            return;
        }

        GunDisplayInstance gunDisplayInstance = ClientResourceApi.getGunDisplayInstance(gunItem);
        if (gunDisplayInstance != null) {
            LuaAnimStateMachine<GunAnimStateContext> animStateMachine = gunDisplayInstance.getAnimStateMachine();
            if (animStateMachine != null) {
                // 默认 TaCZ 脚本在 inspect 状态识别 "inspect_retreat" 并退出检视态；自定义脚本可能不响应
                animStateMachine.trigger(CGC_MT_INSPECT_RETREAT_INPUT);
            }
        }
        SoundPlayManager.get().stopMainTrackSound();
        this.cgcmtweaks$lastInspectGameTime = -1L;
        ci.cancel();
    }
}
