package dev.xcolorful.cgcmixin.tweaks.core.mixin.feature.behaviour.infiniteammo;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.infiniteammo.InfiniteAmmoManager;
import dev.xcolorful.cgcmixin.tweaks.core.mixin.accessor.LivingShooterAspectAccessor;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAmmoCheck;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 玩家背包中有匹配主手枪械的无限供弹弹药盒时，跳过 CGC 射击弹药消耗（服务端与客户端预测一致）
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterAmmoCheck.class, remap = false)
public abstract class LivingShooterAmmoCheckInfiniteAmmoMixin {
    @Inject(method = "bypassGunFireConsumption", at = @At("HEAD"), cancellable = true)
    private void cgcmtweaks$bypassGunFireConsumption$infiniteAmmoBox(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity shooter = ((LivingShooterAspectAccessor) this).cgcmtweaks$getLivingShooter();
        if (!(shooter instanceof Player player)) return;
        ItemStack gunItem = player.getMainHandItem();
        if (InfiniteAmmoManager.disablesConsumptionFor(player, gunItem)) {
            cir.setReturnValue(true);
        }
    }
}
