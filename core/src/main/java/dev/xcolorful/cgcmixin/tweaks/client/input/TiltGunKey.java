package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 倾斜枪械按键：HOLD 按住生效，TOGGLE 切换生效；激活时映射到 CGC 的 shouldTilting() 谓词
 */
@NeedHumanReview
@PureAiGenerated
public final class TiltGunKey extends TweaksKey {
    private static final class Holder {
        private static final TiltGunKey INSTANCE = new TiltGunKey();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static TiltGunKey get() {
        return Holder.INSTANCE;
    }

    private TiltGunKey() {
        super(TweaksInputKey.TILT_GUN);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected boolean isToggleMode() {
        return TweaksConfig.tiltGunType().isToggle();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void tick(LocalPlayer player) {
        if (!TweaksConfig.tiltGunCancelSprint()) return;
        if (player.isSprinting() && this.isActive(player)) {
            player.setSprinting(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isActive(@Nullable LocalPlayer player) {
        if (player == null || !this.isKeyActive()) return false;
        ItemStack gunItem = player.getMainHandItem();
        if (IGunGetter.fromItemStack(gunItem) == null) return false;
        @Nullable GunDisplayInstance gunDisplayInstance = ClientResourceApi.getGunDisplayInstance(gunItem);
        if (gunDisplayInstance == null) return false;
        LuaAnimStateMachine<GunAnimStateContext> animStateMachine = gunDisplayInstance.getAnimStateMachine();
        if (animStateMachine == null) return false;
        GunAnimStateContext context = animStateMachine.getContext();
        return context != null && context.shouldTilting();
    }
}
