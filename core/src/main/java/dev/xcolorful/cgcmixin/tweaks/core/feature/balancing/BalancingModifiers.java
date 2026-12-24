package dev.xcolorful.cgcmixin.tweaks.core.feature.balancing;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.BalancingModifierConfig;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfig;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet.damage._DistanceDamageData;
import dev.xcolorful.customgun.core.resource.data.data.gun.recoil._RecoilEntryData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 全局属性修正器的取值与作用入口，配置位于 {@code balancing.<key>}
 */
@NeedHumanReview
@PureAiGenerated
public final class BalancingModifiers {
    public static final String DAMAGE = "damage";
    public static final String PLAYER_DAMAGE = "playerDamage";
    public static final String EXPLOSION_DAMAGE = "explosionDamage";
    public static final String PLAYER_EXPLOSION_DAMAGE = "playerExplosionDamage";
    public static final String HEADSHOT = "headshot";
    public static final String PLAYER_HEADSHOT = "playerHeadshot";
    public static final String ARMOR_IGNORE = "armorIgnore";
    public static final String RPM = "rpm";
    public static final String CAPACITY = "capacity";
    public static final String WEIGHT = "weight";
    public static final String SPEED = "speed";
    public static final String GRAVITY = "gravity";
    public static final String FRICTION = "friction";
    public static final String AIM_TIME = "aimTime";
    public static final String INACCURACY = "inaccuracy";
    public static final String STAND_INACCURACY = "standInaccuracy";
    public static final String AIM_INACCURACY = "aimInaccuracy";
    public static final String MOVE_INACCURACY = "moveInaccuracy";
    public static final String SNEAK_INACCURACY = "sneakInaccuracy";
    public static final String CRAWL_INACCURACY = "crawlInaccuracy";
    public static final String VERTICAL_RECOIL = "verticalRecoil";
    public static final String HORIZONTAL_RECOIL = "horizontalRecoil";
    public static final String AIM_VERTICAL_RECOIL = "aimVerticalRecoil";
    public static final String AIM_HORIZONTAL_RECOIL = "aimHorizontalRecoil";
    public static final String CRAWL_VERTICAL_RECOIL = "crawlVerticalRecoil";
    public static final String CRAWL_HORIZONTAL_RECOIL = "crawlHorizontalRecoil";

    private BalancingModifiers() {
    }

    public static boolean isActive(String key) {
        BalancingModifierConfig config = TweaksConfig.balancingModifier(key);
        return config != null && !config.isDefault();
    }

    public static double eval(String key, double value) {
        BalancingModifierConfig config = TweaksConfig.balancingModifier(key);
        return config != null ? config.eval(value) : value;
    }

    public static float evalFloat(String key, float value) {
        BalancingModifierConfig config = TweaksConfig.balancingModifier(key);
        return config != null ? config.evalFloat(value) : value;
    }

    public static int evalInt(String key, int value) {
        BalancingModifierConfig config = TweaksConfig.balancingModifier(key);
        return config != null ? config.evalInt(value) : value;
    }

    public static int evalCapacity(int capacity) {
        return Math.max(0, evalInt(CAPACITY, capacity));
    }

    public static void applyProjectileState(GunProjectile projectile) {
        if (isActive(DAMAGE)) {
            @Nullable List<_DistanceDamageData> damageCalculation = projectile.getDamageCalculation(projectile);
            if (damageCalculation != null) {
                List<_DistanceDamageData> modified = new ArrayList<>(damageCalculation.size());
                for (_DistanceDamageData entry : damageCalculation) {
                    _DistanceDamageData copy = entry.copy();
                    copy.setDamage(evalFloat(DAMAGE, entry.getDamage()));
                    modified.add(copy);
                }
                projectile.setDamageCalculation(projectile, modified);
            }
        }
        if (isActive(ARMOR_IGNORE)) {
            projectile.setArmorIgnorePercent(projectile,
                    evalFloat(ARMOR_IGNORE, projectile.getArmorIgnorePercent(projectile)));
        }
        if (isActive(HEADSHOT)) {
            projectile.setHeadshotMultiplier(projectile,
                    evalFloat(HEADSHOT, projectile.getHeadshotMultiplier(projectile)));
        }
        if (isActive(GRAVITY)) {
            projectile.setGravity(projectile, evalFloat(GRAVITY, projectile.getGravity(projectile)));
        }
        if (isActive(FRICTION)) {
            projectile.setFriction(projectile, evalFloat(FRICTION, projectile.getFriction(projectile)));
        }
    }

    public static @Nullable List<_RecoilEntryData> applyRecoilModifiers(@Nullable List<_RecoilEntryData> entries,
                                                                        String baseKey, String crawlKey, String aimKey,
                                                                        boolean prone, float aimingProgress) {
        if (entries == null) return null;

        boolean anyActive = isActive(baseKey)
                || (prone && isActive(crawlKey))
                || (aimingProgress > 0.0F && isActive(aimKey));
        if (!anyActive) return entries;

        List<_RecoilEntryData> result = new ArrayList<>(entries.size());
        for (_RecoilEntryData entry : entries) {
            _RecoilEntryData copy = entry.copy();
            float[] range = entry.getRange();
            if (range != null && range.length >= 2) {
                float[] modifiedRange = range.clone();
                modifiedRange[0] = (float) applyRecoilValue(range[0], baseKey, crawlKey, aimKey, prone, aimingProgress);
                modifiedRange[1] = (float) applyRecoilValue(range[1], baseKey, crawlKey, aimKey, prone, aimingProgress);
                copy.setRange(modifiedRange);
            }
            result.add(copy);
        }
        return result;
    }

    private static double applyRecoilValue(double value, String baseKey, String crawlKey, String aimKey,
                                           boolean prone, float aimingProgress) {
        boolean negative = value < 0.0;
        double result = eval(baseKey, Math.abs(value));
        if (prone) result = eval(crawlKey, result);
        if (aimingProgress > 0.0F) {
            double aimed = eval(aimKey, result);
            result += (aimed - result) * aimingProgress;
        }
        return negative ? -result : result;
    }
}
