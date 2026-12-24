package dev.xcolorful.cgcmixin.tweaks.client.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunStateInfoPart;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 枪械提示框弹药上限显示叠加全局容量修正
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunStateInfoPart.class, remap = false)
public abstract class GunStateInfoPartCapacityMixin {
    @Redirect(method = "_buildAmmoCount", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/item/IGun;getMagAmmoLimit(Lnet/minecraft/world/item/ItemStack;)I"))
    private static int cgcmtweaks$_buildAmmoCount$capacity(IGun iGun, ItemStack gunItem) {
        return BalancingModifiers.evalCapacity(iGun.getMagAmmoLimit(gunItem));
    }
}
