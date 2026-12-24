package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.fixes.disablebulletculling;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.renderer.entity.GunProjectileRenderer;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectileRenderer.class, remap = false)
public abstract class GunProjectileRendererMixin {
    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$shouldRender$disableBulletCulling(GunProjectile gunProjectile,
                                                              Frustum frustum,
                                                              double camX, double camY, double camZ,
                                                              CallbackInfoReturnable<Boolean> cir) {
        // CGC 只跳过渲染距离限制，仍做视锥体剔除；开启后始终渲染避免曳光弹/弹丸被视锥剔除
        if (TweaksConfig.disableBulletCulling()) {
            cir.setReturnValue(true);
        }
    }
}
