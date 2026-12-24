package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.action._DefaultGunAction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 换弹容量查询叠加全局容量修正
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunAction.class, remap = false)
public abstract class DefaultGunActionCapacityMixin {
    @Redirect(method = {"canReload", "_defaultReloadFeed"}, at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/item/IGun;getMagAmmoLimit(Lnet/minecraft/world/item/ItemStack;)I"))
    private static int cgcmtweaks$getMagAmmoLimit$capacity(IGun iGun, ItemStack gunItem) {
        return BalancingModifiers.evalCapacity(iGun.getMagAmmoLimit(gunItem));
    }
}
