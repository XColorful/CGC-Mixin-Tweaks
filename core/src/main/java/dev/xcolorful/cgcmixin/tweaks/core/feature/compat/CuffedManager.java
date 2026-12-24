package dev.xcolorful.cgcmixin.tweaks.core.feature.compat;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Cuffed 可选兼容：通过反射调用其公开能力接口，不引入编译期依赖
 * <p>
 * 未安装 Cuffed 或 API 结构不符时返回 false，并在首次失败后熔断（不再重试）
 */
@NeedHumanReview
@PureAiGenerated
public final class CuffedManager {
    private static final String CUFFED_MOD_ID = "cuffed";
    private static final String CAPABILITIES_CLASS = "com.lazrproductions.cuffed.api.CuffedAPI$Capabilities";
    private static final String GET_RESTRAINABLE_METHOD = "getRestrainableCapability";
    private static final String RESTRAINTS_DISABLED_METHOD = "restraintsDisabledItemUse";

    private static volatile boolean initialized;
    private static volatile boolean available;
    private static volatile boolean failed;
    private static volatile Object capabilitiesInstance;
    private static volatile Method getRestrainableMethod;
    private static volatile Method restraintsDisabledMethod;

    private CuffedManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isItemUseDisabled(Player player) {
        if (player == null) return false;
        if (!initialize()) return false;
        try {
            Object capability = getRestrainableMethod.invoke(capabilitiesInstance, player);
            if (capability == null) return false;
            Method method = restraintsDisabledMethod;
            if (method == null || method.getDeclaringClass() != capability.getClass()) {
                method = capability.getClass().getMethod(RESTRAINTS_DISABLED_METHOD);
                restraintsDisabledMethod = method;
            }
            Object result = method.invoke(capability);
            return result instanceof Boolean disabled && disabled;
        } catch (Throwable throwable) {
            fail(throwable);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean initialize() {
        if (initialized) return available;
        synchronized (CuffedManager.class) {
            if (initialized) return available;
            initialized = true;
            if (!CustomGun.getMcRegistry().isModLoaded(CUFFED_MOD_ID)) return false;
            try {
                Class<?> capabilitiesClass = Class.forName(CAPABILITIES_CLASS);
                Method target = null;
                for (Method method : capabilitiesClass.getMethods()) {
                    if (!GET_RESTRAINABLE_METHOD.equals(method.getName()) || method.getParameterCount() != 1) continue;
                    if (!method.getParameterTypes()[0].isAssignableFrom(Player.class)) continue;
                    target = method;
                    break;
                }
                if (target == null) {
                    fail(new NoSuchMethodException(CAPABILITIES_CLASS + "#" + GET_RESTRAINABLE_METHOD + "(Player)"));
                    return false;
                }
                Object instance = null;
                if (!Modifier.isStatic(target.getModifiers())) {
                    Field instanceField = capabilitiesClass.getField("INSTANCE");
                    instance = instanceField.get(null);
                }
                getRestrainableMethod = target;
                capabilitiesInstance = instance;
                available = true;
                return true;
            } catch (Throwable throwable) {
                fail(throwable);
                return false;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void fail(Throwable throwable) {
        if (failed) return;
        // 仅首次失败时记录，之后熔断为不可用，避免每 tick 刷屏
        failed = true;
        available = false;
        initialized = true;
        CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Cuffed compatibility disabled: {}", throwable.toString());
    }
}
