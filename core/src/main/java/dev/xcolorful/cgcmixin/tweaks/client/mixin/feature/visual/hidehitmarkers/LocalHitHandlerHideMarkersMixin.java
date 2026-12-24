package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.visual.hidehitmarkers;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.api.gui.overlay.OverlayStateAccessor;
import dev.xcolorful.customgun.client.entity.shooter.player._LocalHitHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * CGC core1.20.1 仅记录命中 / 爆头 / 击杀标记时间戳，尚无标记渲染器；开启配置时跳过时间戳写入
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _LocalHitHandler.class, remap = false)
public abstract class LocalHitHandlerHideMarkersMixin {
    @Redirect(method = "onProjectileHitEntityFinish", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/gui/overlay/OverlayStateAccessor;setHitTimestamp(J)V"))
    private static void cgcmtweaks$onProjectileHitEntityFinish$hideHitMarker(OverlayStateAccessor state, long timestamp) {
        if (!TweaksConfig.hideHitMarkers()) state.setHitTimestamp(timestamp);
    }

    @Redirect(method = "onProjectileHitEntityFinish", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/gui/overlay/OverlayStateAccessor;setHeadshotTimestamp(J)V"))
    private static void cgcmtweaks$onProjectileHitEntityFinish$hideHeadshotMarker(OverlayStateAccessor state, long timestamp) {
        if (!TweaksConfig.hideHitMarkers()) state.setHeadshotTimestamp(timestamp);
    }

    @Redirect(method = "onProjectileKillEntity", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/client/api/gui/overlay/OverlayStateAccessor;setKillTimestamp(J)V"))
    private static void cgcmtweaks$onProjectileKillEntity$hideKillMarker(OverlayStateAccessor state, long timestamp) {
        if (!TweaksConfig.hideHitMarkers()) state.setKillTimestamp(timestamp);
    }
}
