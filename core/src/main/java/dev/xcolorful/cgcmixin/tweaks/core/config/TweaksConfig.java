package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * 本模组配置定义，复用 CGC 的配置构建器接口，由平台层在模组构造阶段注册
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfig {
    public static IModConfigSpec<Boolean> RELOAD_INTERRUPTS_SHOOTING;
    public static IModConfigSpec<Boolean> FIRE_SELECT_INTERRUPTS_SHOOTING;
    public static IModConfigSpec<Boolean> DISABLE_UNDERWATER;
    public static IModConfigSpec<Boolean> DISABLE_WHILE_ROWING;
    public static IModConfigSpec<Boolean> DISABLE_REFIT_ON_ADVENTURE;
    public static IModConfigSpec<Boolean> STOP_AIMING_WHILE_RELOADING;
    public static IModConfigSpec<Boolean> STOP_AIMING_WHILE_BOLTING;
    public static IModConfigSpec<Boolean> CANCEL_INSPECTION;
    public static IModConfigSpec<Boolean> DISABLE_BULLET_CULLING;

    private TweaksConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.startBuild("gameplay");
        builder.startBuild("handling");

        builder.addComment("Allow reloading to start while shooting or during the shoot cooldown");
        RELOAD_INTERRUPTS_SHOOTING = builder.addConfig("reloadInterruptsShooting", true);

        builder.addComment("Allow switching fire mode while shooting");
        FIRE_SELECT_INTERRUPTS_SHOOTING = builder.addConfig("fireSelectInterruptsShooting", true);

        builder.addComment("Disable shooting while the shooter is underwater");
        DISABLE_UNDERWATER = builder.addConfig("disableUnderwater", false);

        builder.addComment("Disable gun handling while rowing a boat");
        DISABLE_WHILE_ROWING = builder.addConfig("disableWhileRowing", false);

        builder.addComment("Disable gun refitting in Adventure mode");
        DISABLE_REFIT_ON_ADVENTURE = builder.addConfig("disableRefitOnAdventure", false);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("audioAndVisuals");
        builder.startBuild("visuals");

        builder.addComment("Stop aiming while reloading and restore aiming near the end of reload");
        STOP_AIMING_WHILE_RELOADING = builder.addConfig("stopAimingWhileReloading", false);

        builder.addComment("Stop aiming while bolting and restore aiming after bolting");
        STOP_AIMING_WHILE_BOLTING = builder.addConfig("stopAimingWhileBolting", false);

        builder.addComment("Allow cancelling the inspect animation by pressing the inspect key again within 3 seconds");
        CANCEL_INSPECTION = builder.addConfig("cancelInspection", true);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("general");
        builder.startBuild("fixes");

        builder.addComment("Disable frustum culling of bullet entities so bullets are always rendered");
        DISABLE_BULLET_CULLING = builder.addConfig("disableBulletCulling", true);

        builder.finishBuild();
        builder.finishBuild();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean reloadInterruptsShooting() {
        return RELOAD_INTERRUPTS_SHOOTING != null && RELOAD_INTERRUPTS_SHOOTING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean fireSelectInterruptsShooting() {
        return FIRE_SELECT_INTERRUPTS_SHOOTING != null && FIRE_SELECT_INTERRUPTS_SHOOTING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean disableUnderwater() {
        return DISABLE_UNDERWATER != null && DISABLE_UNDERWATER.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean disableWhileRowing() {
        return DISABLE_WHILE_ROWING != null && DISABLE_WHILE_ROWING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean disableRefitOnAdventure() {
        return DISABLE_REFIT_ON_ADVENTURE != null && DISABLE_REFIT_ON_ADVENTURE.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean stopAimingWhileReloading() {
        return STOP_AIMING_WHILE_RELOADING != null && STOP_AIMING_WHILE_RELOADING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean stopAimingWhileBolting() {
        return STOP_AIMING_WHILE_BOLTING != null && STOP_AIMING_WHILE_BOLTING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean cancelInspection() {
        return CANCEL_INSPECTION != null && CANCEL_INSPECTION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean disableBulletCulling() {
        return DISABLE_BULLET_CULLING != null && DISABLE_BULLET_CULLING.get();
    }
}
