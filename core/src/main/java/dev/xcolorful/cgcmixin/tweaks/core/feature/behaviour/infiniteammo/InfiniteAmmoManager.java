package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.infiniteammo;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 无限弹药底部弹匣：玩家背包中存在与主手枪械匹配的无限供弹弹药盒时，射击不消耗弹药
 */
@NeedHumanReview
@PureAiGenerated
public final class InfiniteAmmoManager {
    private InfiniteAmmoManager() {
    }

    public static boolean disablesConsumptionFor(Player player, @Nullable ItemStack gunItem) {
        if (!TweaksConfig.infiniteAmmoDisablesConsumption()) return false;
        if (gunItem == null || gunItem.isEmpty()) return false;

        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) return false;

        @Nullable IInventoryCapability inventory = CustomGun.getCapabilityProvider().getItemHandler(player, null);
        if (inventory == null) return false;

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItemReadOnly(i);
            @Nullable IAmmoBox ammoBox = IAmmoBoxGetter.fromItemStack(stack);
            if (ammoBox == null) continue;
            if (!ammoBox.hasInfiniteFeed(stack)) continue;
            // isMatchedAmmo 同时处理具体弹种与全能（almighty）弹药盒
            if (iGun.isMatchedAmmo(gunItem, stack)) return true;
        }
        return false;
    }
}
