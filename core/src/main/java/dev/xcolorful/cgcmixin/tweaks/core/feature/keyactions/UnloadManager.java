package dev.xcolorful.cgcmixin.tweaks.core.feature.keyactions;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.feature.disarm.DisarmManager;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 卸弹动作：复用 CGC 的 {@link IGun#unloadAmmo} 退弹能力，并补齐按键状态校验与膛内弹处理
 */
@NeedHumanReview
@PureAiGenerated
public final class UnloadManager {
    private UnloadManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canUnload(@Nullable Player player, @Nullable ItemStack gunItem) {
        if (!TweaksConfig.unloadEnabled()) return false;
        if (player == null || !player.isAlive() || player.isSpectator()) return false;

        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) return false;

        if (DisarmManager.shouldDisarm(player)) return false;
        if (player.isSprinting()) return false;

        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ShooterProperty property = shooter.cgc$getShooterProperty();
        if (property.isBolting || property.isAiming || property.aimingProgress > 0F
                || property.meleePreparationTick >= 0 || property.reloadStateType.isReloading()) {
            return false;
        }
        if (shooter.cgc$getSynReloadState().getStateType().isReloading()
                || shooter.cgc$getSynIsBolting()
                || shooter.cgc$getSynIsAiming()
                || shooter.cgc$getSynAimingProgress() > 0F
                || shooter.cgc$getSynShootCooldown() > 0
                || shooter.cgc$getSynDrawCooldown() > 0
                || shooter.cgc$getSynMeleeCooldown() > 0
                || shooter.cgc$getSynSprintTime() > 0F) {
            return false;
        }

        boolean hasMagazineAmmo = iGun.getMagAmmoCount(gunItem) > 0;
        boolean hasChamberAmmo = TweaksConfig.unloadRoundInChamber() && iGun.getBarrelAmmoCount(gunItem) > 0;
        return hasMagazineAmmo || hasChamberAmmo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unload(Player player, IGun iGun, ItemStack gunItem) {
        int magazineBefore = iGun.getMagAmmoCount(gunItem);
        int chamberBefore = iGun.getBarrelAmmoCount(gunItem);
        boolean unloadRoundInChamber = TweaksConfig.unloadRoundInChamber();

        // 复用 CGC 既有退弹：弹匣退至背包，放不下则掉落
        iGun.unloadAmmo(player, gunItem);

        if (chamberBefore > 0) {
            if (!unloadRoundInChamber) {
                // 保留膛内弹（CGC 当前不处理枪管子弹，这里兜底防止后续实现改动误清）
                if (iGun.getBarrelAmmoCount(gunItem) != chamberBefore) {
                    iGun.setBarrelAmmoCount(gunItem, chamberBefore);
                }
            } else {
                iGun.setBarrelAmmoCount(gunItem, 0);
                // 可返还的供弹类型临时并入弹匣，再次走 CGC 退弹流程返还膛内弹
                if (!iGun.useDummyAmmo(gunItem) && canRetrieveAmmo(iGun, gunItem)) {
                    iGun.setMagAmmoCount(gunItem, iGun.getMagAmmoCount(gunItem) + chamberBefore);
                    iGun.unloadAmmo(player, gunItem);
                }
            }
        }

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Unloaded gun for {}: mag {}->{}, barrel {}->{}",
                player.getName().getString(), magazineBefore, iGun.getMagAmmoCount(gunItem),
                chamberBefore, iGun.getBarrelAmmoCount(gunItem));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean canRetrieveAmmo(IGun iGun, ItemStack gunItem) {
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(iGun.getGunLocation(gunItem));
        if (gunIndexInstance == null) return false;
        GunData gunData = gunIndexInstance.getGunData();
        if (gunData == null || gunData.getReloadData() == null || gunData.getReloadData().getAmmoFeedType() == null) {
            return false;
        }
        return gunData.getReloadData().getAmmoFeedType().canRetrieveAmmo();
    }
}
