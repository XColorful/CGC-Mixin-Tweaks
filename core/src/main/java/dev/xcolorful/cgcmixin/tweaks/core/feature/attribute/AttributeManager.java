package dev.xcolorful.cgcmixin.tweaks.core.feature.attribute;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.cgcmixin.tweaks.core.registry.ModAttributes;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IDamageCalculationModifier;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet.damage._DistanceDamageData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义属性语义入口：能力开关、操作默认值、伤害属性（随枪械修饰缓存更新并缩放子弹伤害）
 */
@NeedHumanReview
@PureAiGenerated
public final class AttributeManager {
    private AttributeManager() {
    }

    public static AttributeSupplier.Builder addAttributes(AttributeSupplier.Builder builder) {
        for (var attributeRef : List.of(
                ModAttributes.STATS_DAMAGE,
                ModAttributes.CAPABILITY_ENABLED,
                ModAttributes.CAPABILITY_SHOOTING,
                ModAttributes.CAPABILITY_RELOADING,
                ModAttributes.CAPABILITY_REFITTING,
                ModAttributes.HANDLING_SHOOT_WHILE_SPRINTING,
                ModAttributes.HANDLING_SPRINT_WHILE_RELOADING)) {
            Attribute attribute = attributeRef.get();
            if (attribute != null && !builder.hasAttribute(attribute)) {
                builder.add(attribute);
            }
        }
        return builder;
    }

    public static boolean capabilityEnabled(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.CAPABILITY_ENABLED, () -> true);
    }

    public static boolean capabilityShooting(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.CAPABILITY_SHOOTING, () -> true);
    }

    public static boolean capabilityReloading(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.CAPABILITY_RELOADING, () -> true);
    }

    public static boolean capabilityRefitting(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.CAPABILITY_REFITTING, () -> true);
    }

    public static boolean shootWhileSprinting(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.HANDLING_SHOOT_WHILE_SPRINTING,
                TweaksConfig::shootWhileSprinting);
    }

    public static boolean sprintWhileReloading(LivingEntity entity) {
        return BooleanAttribute.get(entity, ModAttributes.HANDLING_SPRINT_WHILE_RELOADING,
                TweaksConfig::reloadWhileSprinting);
    }

    /**
     * 以枪械修饰缓存中的伤害数值同步宿主的 stats.damage 基础值，外部属性 modifier 再叠加在其上
     */
    public static void updateGunDamage(LivingEntity shooter, @Nullable ShooterGunModifierCache cache) {
        if (cache == null) return;
        @Nullable List<_DistanceDamageData> damageCalculation =
                IDamageCalculationModifier.getValue(cache, AttachmentModifierType.DAMAGE_CALCULATION);
        if (damageCalculation == null || damageCalculation.isEmpty()) return;

        double damage = getMaxDamage(damageCalculation);
        Attribute attribute = ModAttributes.STATS_DAMAGE.get();
        if (attribute == null) return;
        AttributeInstance instance = shooter.getAttribute(attribute);
        if (instance == null) return;
        double clamped = attribute.sanitizeValue(damage);
        if (instance.getBaseValue() != clamped) {
            instance.setBaseValue(clamped);
        }
    }

    /**
     * 以 stats.damage 当前值相对基础值的倍率缩放子弹距离伤害表；无外部属性修改时倍率为 1
     */
    public static void applyDamageAttribute(LivingEntity shooter, GunProjectile projectile) {
        Attribute attribute = ModAttributes.STATS_DAMAGE.get();
        if (attribute == null) return;
        AttributeInstance instance = shooter.getAttribute(attribute);
        if (instance == null) return;
        double baseValue = instance.getBaseValue();
        if (baseValue <= 0.0D || Double.isNaN(baseValue)) return;
        double currentValue = instance.getValue();
        if (Double.isNaN(currentValue)) return;

        double multiplier = currentValue / baseValue;
        if (multiplier == 1.0D) return;

        @Nullable List<_DistanceDamageData> damageCalculation = projectile.getDamageCalculation(projectile);
        if (damageCalculation == null || damageCalculation.isEmpty()) return;

        List<_DistanceDamageData> scaled = new ArrayList<>(damageCalculation.size());
        for (_DistanceDamageData entry : damageCalculation) {
            _DistanceDamageData copy = entry.copy();
            copy.setDamage((float) (entry.getDamage() * multiplier));
            scaled.add(copy);
        }
        projectile.setDamageCalculation(projectile, scaled);
    }

    public static double getGunDataDamage(GunData gunData) {
        _BulletData bulletData = gunData.getBulletData();
        List<_DistanceDamageData> damageCalculation = bulletData.getBulletSkillData().getDamageCalculation();
        double baseMultiplier = SyncConfig.DAMAGE_BASE_MULTIPLIER.get();
        if (damageCalculation != null && !damageCalculation.isEmpty()) {
            return getMaxDamage(damageCalculation) * baseMultiplier;
        }
        return bulletData.getDisplayDamage() * baseMultiplier;
    }

    private static double getMaxDamage(List<_DistanceDamageData> damageCalculation) {
        double max = Double.NaN;
        for (_DistanceDamageData entry : damageCalculation) {
            if (entry == null) continue;
            float damage = entry.getDamage();
            if (Float.isNaN(damage)) continue;
            max = Double.isNaN(max) ? damage : Math.max(max, damage);
        }
        return Double.isNaN(max) ? 0.0D : max;
    }
}
