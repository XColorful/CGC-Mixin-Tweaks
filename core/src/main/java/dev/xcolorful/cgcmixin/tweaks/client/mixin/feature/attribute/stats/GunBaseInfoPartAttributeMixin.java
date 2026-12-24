package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.attribute.stats;

import dev.xcolorful.cgcmixin.tweaks.client.feature.attribute.GunAttributeTooltip;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.AbstractTooltipPart;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunBaseInfoPart;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 在 CGC 预留的 GunBaseInfoPart 命中注入点渲染枪械伤害与布尔属性提示
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunBaseInfoPart.class, remap = false)
public abstract class GunBaseInfoPartAttributeMixin {
    private static final int _lineHeight = AbstractTooltipPart.textLineSpacing + AbstractTooltipPart.textLineHeight;

    @Inject(method = "build", at = @At("RETURN"))
    private void cgcmtweaks$build$attributes(ClientGunTooltip.Context context, Font font, CallbackInfo ci) {
        if (!context.visibleParts.contains(GunTooltipMask.BASE_INFO)) return;
        for (Component line : GunAttributeTooltip.buildLines(context)) {
            context.widenMaxWidth(font.width(line));
        }
    }

    @Inject(method = "measureHeight", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$measureHeight$attributes(ClientGunTooltip.Context context, CallbackInfoReturnable<Integer> cir) {
        if (!context.visibleParts.contains(GunTooltipMask.BASE_INFO)) {
            cir.setReturnValue(0);
            return;
        }
        List<Component> lines = GunAttributeTooltip.buildLines(context);
        cir.setReturnValue(lines.size() * _lineHeight);
    }

    @Inject(method = "renderText", at = @At("HEAD"))
    private void cgcmtweaks$renderText$attributes(ClientGunTooltip.Context context,
                                                  int startX, int startY, CallbackInfo ci) {
        if (!context.visibleParts.contains(GunTooltipMask.BASE_INFO)) return;
        int currentY = startY;
        for (Component line : GunAttributeTooltip.buildLines(context)) {
            currentY += AbstractTooltipPart.textLineSpacing;
            context.drawText(line, startX, currentY, 0xFFFFFF);
            currentY += AbstractTooltipPart.textLineHeight;
        }
    }
}
