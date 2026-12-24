package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.keyactions.tiltgun;

import dev.xcolorful.cgcmixin.tweaks.client.input.TiltGunKey;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.config.RenderConfig;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 扩展 CGC Lua 上下文倾斜谓词：保持原蹲伏侧倾，并允许倾斜枪械按键触发
 * <p>
 * 旧脚本调用的 {@code shouldSlide()} 默认委托给 {@code shouldTilting()}，同时受本扩展影响
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunAnimStateContext.class, remap = false)
public abstract class GunAnimStateContextMixin {
    public boolean shouldTilting() {
        GunAnimStateContext context = (GunAnimStateContext) (Object) this;
        // CGC 的 DisableGunTilting 仅作用于蹲伏倾斜；倾斜键是独立的主动触发来源
        // 倾斜重做开启后蹲下不再触发倾斜，仅由倾斜键触发
        boolean crouchTilting = !TweaksConfig.tiltRework()
                && context.isCrouching() && !RenderConfig.DISABLE_GUN_TILTING.get();
        boolean tiltKeyActive = TiltGunKey.get().isKeyActive();
        if (tiltKeyActive && !TweaksConfig.tiltGunCancelSprint()) {
            Entity cameraShooter = context.getCameraShooter();
            if (cameraShooter != null && cameraShooter.isSprinting()) tiltKeyActive = false;
        }
        if (!crouchTilting && !tiltKeyActive) return false;
        GunIndexInstance gunIndexInstance = context.getGunIndexInstance();
        if (gunIndexInstance == null) return false;
        GunData gunData = gunIndexInstance.getGunData();
        return gunData != null && gunData.getEnableTilting();
    }
}
