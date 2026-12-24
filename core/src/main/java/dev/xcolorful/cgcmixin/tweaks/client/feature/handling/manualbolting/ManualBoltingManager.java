package dev.xcolorful.cgcmixin.tweaks.client.feature.handling.manualbolting;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 手动拉栓判定，作用于 CGC 的 {@link BoltType#MANUAL_ACTION} 拉栓式枪械
 */
@NeedHumanReview
@PureAiGenerated
public final class ManualBoltingManager {
    private ManualBoltingManager() {
    }

    public static boolean isManualActionGun(LocalPlayer player) {
        return isManualActionGun(player.getMainHandItem());
    }

    public static boolean isManualActionGun(ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) return false;
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(iGun.getGunLocation(gunItem));
        if (gunIndexInstance == null) return false;
        return gunIndexInstance.getGunData().getBoltType() == BoltType.MANUAL_ACTION;
    }

    /**
     * 换弹前是否需要先拉栓：手动上膛枪械膛内无弹但仍有可供拉栓的弹药（含背包直读/虚拟备弹/弹匣）
     */
    public static boolean shouldBoltBeforeReload(LocalPlayer player, ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) return false;
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(iGun.getGunLocation(gunItem));
        if (gunIndexInstance == null) return false;
        BoltType boltType = gunIndexInstance.getGunData().getBoltType();
        if (boltType != BoltType.MANUAL_ACTION) return false;
        if (iGun.hasBarrelAmmo(gunItem)) return false;
        return iGun.getConsumableAmmoCount(player, gunItem, boltType) > 0;
    }
}
