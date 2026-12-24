package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.magazine;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.AmmoFeedType;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._ReloadData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 弹匣式换弹：换弹开始时丢弃弹匣内剩余子弹，使后续供弹按满弹匣容量消耗
 */
@NeedHumanReview
@PureAiGenerated
public final class MagazineReloadManager {
    private MagazineReloadManager() {
    }

    public static boolean discardMagazineIfNeeded(@Nullable IGun iGun, @Nullable ItemStack gunItem,
                                                  @Nullable LivingEntity shooter) {
        if (!TweaksConfig.magazineStyleReloading()) return false;
        if (iGun == null || gunItem == null || gunItem.isEmpty()) return false;

        ResourceLocation gunLocation = iGun.getGunLocation(gunItem);
        if (gunLocation == null) return false;
        if (TweaksConfig.magazineStyleReloadingExclusions().contains(gunLocation.toString())) return false;

        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) return false;
        GunData gunData = gunIndexInstance.getGunData();
        if (gunData == null) return false;
        _ReloadData reloadData = gunData.getReloadData();
        // 仅弹匣供弹按整匣更换处理；手动逐发/燃料/背包直读不丢弃剩余子弹
        if (reloadData == null || reloadData.getAmmoFeedType() != AmmoFeedType.MAGAZINE) return false;

        int magazineBefore = iGun.getMagAmmoCount(gunItem);
        if (magazineBefore <= 0) return false;
        iGun.setMagAmmoCount(gunItem, 0);
        if (shooter != null) {
            CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Discarded magazine for {} ({}): {}->0",
                    shooter.getName().getString(), gunLocation, magazineBefore);
        }
        return true;
    }
}
