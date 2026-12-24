package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.magazine;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.magazine.MagazineReloadManager;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterReload;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 服务端换弹开始成功时丢弃旧弹匣余弹（兼容默认装弹流程与 Lua 脚本换弹流程）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterReload.class, remap = false)
public abstract class LivingShooterReloadMagazineMixin {
    @Redirect(method = "reload", at = @At(value = "INVOKE",
            target = "Ldev/xcolorful/customgun/core/api/item/IGun;startReload(Ldev/xcolorful/customgun/core/api/entity/ShooterProperty;Ldev/xcolorful/customgun/core/api/item/IGun;Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/entity/ILivingShooter;Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean cgcmtweaks$reload$magazineStyleReloading(IGun iGun,
                                                              ShooterProperty shooterProperty,
                                                              IGun iGunArg,
                                                              ItemStack gunItem,
                                                              ILivingShooter iLivingShooter,
                                                              LivingEntity livingShooter) {
        boolean reloading = iGun.startReload(shooterProperty, iGunArg, gunItem, iLivingShooter, livingShooter);
        if (reloading) {
            MagazineReloadManager.discardMagazineIfNeeded(iGun, gunItem, livingShooter);
        }
        return reloading;
    }
}
