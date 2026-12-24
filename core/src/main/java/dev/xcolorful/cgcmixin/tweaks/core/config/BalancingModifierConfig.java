package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.util.ScriptUtils;

import java.util.List;

/**
 * 单个全局属性修正器配置：先应用 addend 与 multiplier，再用 Lua 函数 f(x, r) 计算 y
 */
@NeedHumanReview
@PureAiGenerated
public final class BalancingModifierConfig {
    public static final List<String> KEYS = List.of(
            "damage", "playerDamage", "explosionDamage", "playerExplosionDamage",
            "headshot", "playerHeadshot", "armorIgnore",
            "rpm", "capacity", "weight", "speed", "gravity", "friction", "aimTime",
            "inaccuracy", "standInaccuracy", "aimInaccuracy", "moveInaccuracy", "sneakInaccuracy", "crawlInaccuracy",
            "verticalRecoil", "horizontalRecoil", "aimVerticalRecoil", "aimHorizontalRecoil",
            "crawlVerticalRecoil", "crawlHorizontalRecoil"
    );

    private final IModConfigSpec<Double> addend;
    private final IModConfigSpec<Double> multiplier;
    private final IModConfigSpec<String> function;

    BalancingModifierConfig(IModConfigSpec<Double> addend,
                            IModConfigSpec<Double> multiplier,
                            IModConfigSpec<String> function) {
        this.addend = addend;
        this.multiplier = multiplier;
        this.function = function;
    }

    public boolean isDefault() {
        if (addend == null || multiplier == null || function == null) return true;
        double addendValue = addend.get();
        double multiplierValue = multiplier.get();
        String functionValue = function.get();
        return addendValue == 0.0 && multiplierValue == 1.0 && (functionValue == null || functionValue.isEmpty());
    }

    public double eval(double value) {
        if (isDefault()) return value;

        double result = (value + addend.get()) * Math.max(multiplier.get(), 0.0);
        String script = function.get();
        if (script != null && !script.isEmpty()) {
            return ScriptUtils.eval((float) value, (float) result, script);
        }
        return result;
    }

    public float evalFloat(float value) {
        return (float) eval(value);
    }

    public int evalInt(int value) {
        return (int) eval(value);
    }
}
