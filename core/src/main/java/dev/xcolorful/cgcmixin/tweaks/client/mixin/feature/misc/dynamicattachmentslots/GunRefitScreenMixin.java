package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.misc.dynamicattachmentslots;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.client.gui.screen.NoBackgroundScreen;
import dev.xcolorful.customgun.client.gui.screen.refit.AttachmentCategorySlot;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenMixin extends NoBackgroundScreen {
    protected GunRefitScreenMixin() {
        super(Component.empty());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_addAttachmentCategoryButtons", at = @At("RETURN"))
    private void cgcmtweaks$_addAttachmentCategoryButtons$dynamicAttachmentSlots(
            LocalPlayer localPlayer, IGun iGun, ItemStack gunItem, CallbackInfo ci) {
        if (!TweaksConfig.dynamicAttachmentSlots()) return;

        // 类别槽位按 ordinal 排布并与背包配件列表对齐，这里只移除按钮本身，保留原有坐标占位
        for (Object child : new ArrayList<>(this.children())) {
            if (child instanceof AttachmentCategorySlot slot && !slot.isCategoryEnabled()) {
                this.removeWidget(slot);
            }
        }
    }
}
