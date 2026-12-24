package dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.inaccuracy;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.feature.balancing.BalancingModifiers;
import dev.xcolorful.cgcmixin.tweaks.core.feature.behaviour.tiltrework.TiltStateManager;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.IEntityHitboxHistory;
import dev.xcolorful.customgun.core.api.entity.hitbox.IEntityHitboxHistoryGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAimInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IOtherInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IProneInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.ISneakInaccuracyModifier;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._InaccuracyData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 真实化散布与倾斜散布计算：按当前全部激活状态叠乘（站立散布为 0 时改为相加），倾斜按潜行档位计算
 */
@NeedHumanReview
@PureAiGenerated
public final class BehaviourInaccuracyManager {
    private BehaviourInaccuracyManager() {
    }

    public static float computeRealisticInaccuracy(@NotNull IGun iGun, @NotNull ItemStack gunItem,
                                                   @NotNull ILivingShooter iLivingShooter, @NotNull LivingEntity livingShooter,
                                                   @NotNull GunData gunData, boolean tilting) {
        InaccuracyValues values = getValues(iLivingShooter, gunData);
        boolean move = isMoving(livingShooter);
        boolean sneak = livingShooter.isCrouching();
        boolean prone = livingShooter.isVisuallySwimming() && !livingShooter.isSwimming();
        boolean aim = iLivingShooter.cgc$getSynAimingProgress() >= 1.0F;

        float base = values.stand();
        float inaccuracy = base;
        if (base > 0) {
            if (move) inaccuracy *= values.move() / base;
            if (sneak) inaccuracy *= values.sneak() / base;
            if (prone) inaccuracy *= values.prone() / base;
            if (aim) inaccuracy *= values.aim() / base;
            if (tilting) inaccuracy *= values.sneak() / base;
        } else {
            if (move) inaccuracy += values.move();
            if (sneak) inaccuracy += values.sneak();
            if (prone) inaccuracy += values.prone();
            if (aim) inaccuracy += values.aim();
            if (tilting) inaccuracy += values.sneak();
        }
        return inaccuracy;
    }

    public static float getSneakInaccuracy(@NotNull ILivingShooter iLivingShooter, @NotNull GunData gunData) {
        return getValues(iLivingShooter, gunData).sneak();
    }

    public static boolean isTiltApplied(@Nullable LivingEntity livingShooter, @Nullable GunData gunData) {
        return TiltStateManager.isTilting(livingShooter, gunData);
    }

    public static boolean shouldKeepOriginalForTilt(@NotNull ILivingShooter iLivingShooter, @NotNull LivingEntity livingShooter) {
        // 与 TaCZ 的 InaccuracyType 优先级一致：瞄准优先于姿态/移动，趴姿优先于倾斜
        if (iLivingShooter.cgc$getSynAimingProgress() >= 1.0F) return true;
        return livingShooter.isVisuallySwimming() && !livingShooter.isSwimming();
    }

    private static boolean isMoving(@NotNull LivingEntity livingShooter) {
        @Nullable IEntityHitboxHistory entityHitboxHistory = IEntityHitboxHistoryGetter.cgc$fromEntity(livingShooter);
        @Nullable Vec3 velocity = entityHitboxHistory != null ? entityHitboxHistory.cgc$getHistoryVelocity(0) : null;
        return velocity != null && velocity.length() > 0.05F;
    }

    private static InaccuracyValues getValues(@NotNull ILivingShooter iLivingShooter, @NotNull GunData gunData) {
        @Nullable _InaccuracyData data = gunData.getInaccuracyData();
        float rawStand = data != null ? data.getStand() : 5.0F;
        float rawMove = data != null ? data.getMove() : 5.75F;
        float rawSneak = data != null ? data.getSneak() : 3.5F;
        float rawProne = data != null ? data.getProne() : 2.5F;
        float rawAim = data != null ? data.getAim() : 0.15F;

        @Nullable ShooterGunModifierCache cache = iLivingShooter.cgc$getGunModifierCache();
        @Nullable Float otherValue = cache != null
                ? IOtherInaccuracyModifier.getValue(cache, AttachmentModifierType.OTHER_INACCURACY) : null;
        @Nullable Float sneakValue = cache != null
                ? ISneakInaccuracyModifier.getValue(cache, AttachmentModifierType.SNEAK_INACCURACY) : null;
        @Nullable Float proneValue = cache != null
                ? IProneInaccuracyModifier.getValue(cache, AttachmentModifierType.PRONE_INACCURACY) : null;
        @Nullable Float aimValue = cache != null
                ? IAimInaccuracyModifier.getValue(cache, AttachmentModifierType.AIM_INACCURACY) : null;

        float stand = otherValue != null ? otherValue : rawStand;
        float sneak = sneakValue != null ? sneakValue : rawSneak;
        float prone = proneValue != null ? proneValue : rawProne;
        float aim = aimValue != null ? aimValue : rawAim;
        // CGC 的 OTHER_INACCURACY 修饰以站立值为基值，移动散布按原始比例随该结果缩放
        float move = rawStand > 0 ? rawMove * (stand / rawStand) : rawMove + stand;
        move = BalancingModifiers.evalFloat(BalancingModifiers.MOVE_INACCURACY, move);
        return new InaccuracyValues(stand, move, sneak, prone, aim);
    }

    private record InaccuracyValues(float stand, float move, float sneak, float prone, float aim) {
    }
}
