package dev.xcolorful.cgcmixin.tweaks.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.event.IMouseButtonEvent;
import dev.xcolorful.customgun.client.api.input.IInputKeyManager;
import dev.xcolorful.customgun.client.api.input.IKeyConflictContext;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.IKeyModifier;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputKey;
import dev.xcolorful.customgun.client.init.registry.ClientInputCategory;
import dev.xcolorful.customgun.client.input.InputKey;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * 本模组客户端按键基类：复用 CGC 的 InputKey / InputKeyManager，支持 HOLD / TOGGLE 两种触发方式
 */
@NeedHumanReview
@PureAiGenerated
public abstract class TweaksKey extends InputKey {
    private static final String MANAGER_NAME_PREFIX = "cgcmtweaks:";

    private boolean toggled;

    protected TweaksKey(ICustomInputKey key) {
        super(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected IKeyMapping createKeyMapping(IKeyMapping.Creator creator) {
        // 默认不绑定任何按键，由玩家在控制设置中自行配置以避免默认键冲突
        return creator.create(this.key.getCategoryLang().getString(),
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                InputConstants.UNKNOWN.getValue(),
                ClientInputCategory.SHOOTER);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getManagerName() {
        return MANAGER_NAME_PREFIX + this.getClass().getSimpleName();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean registerEventHandler() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean unregisterEventHandler() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    protected abstract boolean isToggleMode();

    @NeedHumanReview
    @PureAiGenerated
    public boolean isKeyActive() {
        if (this.isToggleMode()) return this.toggled;
        return this.keyMapping.get().isDown();
    }

    @NeedHumanReview
    @PureAiGenerated
    protected void onPress() {
    }

    @NeedHumanReview
    @PureAiGenerated
    protected void onRelease() {
    }

    @NeedHumanReview
    @PureAiGenerated
    protected void tick(LocalPlayer player) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public void onClientTick(boolean gameplayFocused, @Nullable LocalPlayer player) {
        // 切换模式在离开世界或配置改回按住模式时复位；打开界面等失焦状态保留当前开关
        if (!this.isToggleMode() || player == null) {
            this.toggled = false;
        }
        if (!gameplayFocused || player == null) return;
        this.tick(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onKeyInput(IInputKeyManager inputKeyManager, IInputKeyEvent event) {
        this.cgcmtweaks$handleInputAction(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onMouseInput(IInputKeyManager inputKeyManager, IMouseButtonEvent event) {
        this.cgcmtweaks$handleInputAction(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    private void cgcmtweaks$handleInputAction(int action) {
        InputAction inputAction;
        try {
            inputAction = InputAction.of(action);
        } catch (IllegalArgumentException ignored) {
            return;
        }
        if (inputAction == InputAction.RELEASE) {
            this.onRelease();
            return;
        }
        if (inputAction != InputAction.PRESS) return;
        if (!ClientInputUtils.isGameplayFocused()) return;
        if (this.isToggleMode()) {
            this.toggled = !this.toggled;
        }
        this.onPress();
    }
}
