package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 本模组配置定义，复用 CGC 的配置构建器接口，由 core 模组初始化阶段注册（Forge 会把 SERVER 配置同步到客户端）
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfig {
    private static final List<String> DEFAULT_MAGAZINE_STYLE_RELOADING_EXCLUSIONS =
            List.of("tacz:m870", "tacz:db_short", "tacz:db_long");
    private static final Map<String, BalancingModifierConfig> BALANCING_MODIFIERS = new HashMap<>();
    public static IModConfigSpec<Boolean> REALISTIC_INACCURACY;
    public static IModConfigSpec<Boolean> TILT_REWORK;
    public static IModConfigSpec<Boolean> MAGAZINE_STYLE_RELOADING;
    public static IModConfigSpec<List<String>> MAGAZINE_STYLE_RELOADING_EXCLUSIONS;
    public static IModConfigSpec<Boolean> SUPPRESSORS_HIDE_DEATH_MESSAGES;
    public static IModConfigSpec<Boolean> BULLET_PROTECTION;
    public static IModConfigSpec<Boolean> ENDERMEN_EVADE_BULLETS;
    public static IModConfigSpec<Boolean> INFINITE_AMMO_DISABLES_CONSUMPTION;
    public static IModConfigSpec<Boolean> DYNAMIC_PITCH_LIMIT;
    public static IModConfigSpec<Boolean> RELOAD_INTERRUPTS_SHOOTING;
    public static IModConfigSpec<Boolean> FIRE_SELECT_INTERRUPTS_SHOOTING;
    public static IModConfigSpec<Boolean> DISABLE_UNDERWATER;
    public static IModConfigSpec<Boolean> DISABLE_WHILE_ROWING;
    public static IModConfigSpec<Boolean> SHOOT_WHILE_SPRINTING;
    public static IModConfigSpec<Boolean> RELOAD_WHILE_SPRINTING;
    public static IModConfigSpec<Boolean> DISABLE_REFIT_ON_ADVENTURE;
    public static IModConfigSpec<Boolean> DISABLE_WHILE_MOVING_PRONE;
    public static IModConfigSpec<ManualBoltingType> MANUAL_BOLTING;
    public static IModConfigSpec<Boolean> STOP_AIMING_WHILE_RELOADING;
    public static IModConfigSpec<Boolean> STOP_AIMING_WHILE_BOLTING;
    public static IModConfigSpec<Boolean> CANCEL_INSPECTION;
    public static IModConfigSpec<Boolean> DISABLE_BULLET_CULLING;
    public static IModConfigSpec<Boolean> MIX_TO_MONO;
    public static IModConfigSpec<Boolean> BROADCAST_FIRST_PERSON_GUN_SOUNDS;
    public static IModConfigSpec<Boolean> FORCE_FIRST_PERSON_SHOOTING_SOUND;
    public static IModConfigSpec<Boolean> FORCE_DEFAULT_HIT_AND_KILL_SOUNDS;
    public static IModConfigSpec<Boolean> SUPPRESS_HEADSHOT_SOUNDS;
    public static IModConfigSpec<Boolean> SUPPRESS_HIT_SOUNDS;
    public static IModConfigSpec<Boolean> SUPPRESS_KILL_SOUNDS;
    public static IModConfigSpec<Boolean> DYNAMIC_ATTACHMENT_SLOTS;
    public static IModConfigSpec<Boolean> SMOOTHER_CRAWL_ANIMATION;
    public static IModConfigSpec<Boolean> HIDE_HIT_MARKERS;
    public static IModConfigSpec<Boolean> UNLOAD_ENABLED;
    public static IModConfigSpec<Boolean> UNLOAD_ROUND_IN_CHAMBER;
    public static IModConfigSpec<KeyActionType> REDUCE_SENSITIVITY_TYPE;
    public static IModConfigSpec<Double> REDUCE_SENSITIVITY_MULTIPLIER;
    public static IModConfigSpec<Boolean> REDUCE_SENSITIVITY_DISABLE_WHILE_AIMING;
    public static IModConfigSpec<KeyActionType> TILT_GUN_TYPE;
    public static IModConfigSpec<Boolean> TILT_GUN_CANCEL_SPRINT;
    public static IModConfigSpec<Boolean> TILT_GUN_REDUCE_SENSITIVITY;
    public static IModConfigSpec<Boolean> CUFFED_COMPAT;

    private TweaksConfig() {
    }

    public static void init() {
        IModConfigSpecBuilder builder = TweaksConfigStore.get().newBuilder();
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

        builder.addComment("Allow shooting while sprinting (default value of the " + CgcmTweaks.MOD_ID + ":handling.shoot_while_sprinting attribute)");
        SHOOT_WHILE_SPRINTING = builder.addConfig("shootWhileSprinting", true);

        builder.addComment("Allow sprinting while reloading (default value of the " + CgcmTweaks.MOD_ID + ":handling.sprint_while_reloading attribute)");
        RELOAD_WHILE_SPRINTING = builder.addConfig("reloadWhileSprinting", true);

        builder.addComment("Disable gun refitting in Adventure mode");
        DISABLE_REFIT_ON_ADVENTURE = builder.addConfig("disableRefitOnAdventure", false);

        builder.addComment("Disable shooting while prone and moving");
        DISABLE_WHILE_MOVING_PRONE = builder.addConfig("disableWhileMovingProne", false);

        builder.addComment("Manual bolting mode (DISABLED, ENABLED, ENABLED_KEY_ONLY)");
        MANUAL_BOLTING = builder.addConfig("manualBolting", ManualBoltingType.DISABLED);

        builder.finishBuild();

        builder.startBuild("behaviour");

        builder.addComment("Combine all active movement, stance and aiming states when calculating gun inaccuracy");
        REALISTIC_INACCURACY = builder.addConfig("realisticInaccuracy", false);

        builder.addComment("Crouching no longer triggers gun tilting; tilting is triggered by the Tilt Gun key and uses sneak inaccuracy");
        TILT_REWORK = builder.addConfig("tiltRework", false);

        builder.addComment("Discard remaining rounds in the magazine when reloading so a full magazine is consumed");
        MAGAZINE_STYLE_RELOADING = builder.addConfig("magazineStyleReloading", false);

        builder.addComment("Gun IDs excluded from magazine-style reloading");
        MAGAZINE_STYLE_RELOADING_EXCLUSIONS = builder.addConfig("magazineStyleReloadingExclusions",
                new java.util.ArrayList<>(DEFAULT_MAGAZINE_STYLE_RELOADING_EXCLUSIONS));

        builder.addComment("Do not broadcast death messages for kills caused by silenced gun projectiles");
        SUPPRESSORS_HIDE_DEATH_MESSAGES = builder.addConfig("suppressorsHideDeathMessages", false);

        builder.addComment("Make the Projectile Protection enchantment reduce gun bullet damage");
        BULLET_PROTECTION = builder.addConfig("bulletProtection", false);

        builder.addComment("Make endermen teleport away from incoming gun bullets");
        ENDERMEN_EVADE_BULLETS = builder.addConfig("endermenEvadeBullets", false);

        builder.addComment("Do not consume ammo when the player has an infinite-feed ammo box for the held gun");
        INFINITE_AMMO_DISABLES_CONSUMPTION = builder.addConfig("infiniteAmmoDisablesConsumption", false);

        builder.finishBuild();

        builder.startBuild("crawl");

        builder.addComment("Restrict prone upward pitch dynamically based on block collisions ahead");
        DYNAMIC_PITCH_LIMIT = builder.addConfig("dynamicPitchLimit", false);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("audioAndVisuals");
        builder.startBuild("system");

        builder.addComment("Average stereo gun-pack resource sounds into mono instead of discarding a channel");
        MIX_TO_MONO = builder.addConfig("mixToMono", true);

        builder.finishBuild();

        builder.startBuild("audio");

        builder.addComment("Broadcast locally played first-person gun sounds to nearby players");
        BROADCAST_FIRST_PERSON_GUN_SOUNDS = builder.addConfig("broadcastFirstPersonGunSounds", false);

        builder.addComment("Make other players' gun shots use the first-person shooting sound instead of the third-person sound");
        FORCE_FIRST_PERSON_SHOOTING_SOUND = builder.addConfig("forceFirstPersonShootingSound", false);

        builder.addComment("Force the default hit, headshot and kill sounds instead of the gun display's custom sounds");
        FORCE_DEFAULT_HIT_AND_KILL_SOUNDS = builder.addConfig("forceDefaultHitAndKillSounds", false);

        builder.addComment("Suppress the headshot hit sound");
        SUPPRESS_HEADSHOT_SOUNDS = builder.addConfig("suppressHeadshotSounds", false);

        builder.addComment("Suppress the normal hit sound");
        SUPPRESS_HIT_SOUNDS = builder.addConfig("suppressHitSounds", false);

        builder.addComment("Suppress the kill sound");
        SUPPRESS_KILL_SOUNDS = builder.addConfig("suppressKillSounds", false);

        builder.finishBuild();

        builder.startBuild("visuals");

        builder.addComment("Stop aiming while reloading and restore aiming near the end of reload");
        STOP_AIMING_WHILE_RELOADING = builder.addConfig("stopAimingWhileReloading", false);

        builder.addComment("Stop aiming while bolting and restore aiming after bolting");
        STOP_AIMING_WHILE_BOLTING = builder.addConfig("stopAimingWhileBolting", false);

        builder.addComment("Allow cancelling the inspect animation by pressing the inspect key again within 3 seconds");
        CANCEL_INSPECTION = builder.addConfig("cancelInspection", true);

        builder.addComment("Smooth the translation transition when entering or leaving swimming/prone poses");
        SMOOTHER_CRAWL_ANIMATION = builder.addConfig("smootherCrawlAnimation", true);

        builder.addComment("Hide hit and kill markers");
        HIDE_HIT_MARKERS = builder.addConfig("hideHitMarkers", false);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("keyActions");

        builder.startBuild("unload");

        builder.addComment("Allow unloading the held gun with the unload key");
        UNLOAD_ENABLED = builder.addConfig("enabled", true);

        builder.addComment("Also unload the round in the chamber when unloading a gun");
        UNLOAD_ROUND_IN_CHAMBER = builder.addConfig("unloadRoundInChamber", true);

        builder.finishBuild();

        builder.startBuild("reduceSensitivity");

        builder.addComment("Trigger mode of the reduce sensitivity key (HOLD or TOGGLE)");
        REDUCE_SENSITIVITY_TYPE = builder.addConfig("type", KeyActionType.HOLD);

        builder.addComment("Mouse sensitivity multiplier while reducing sensitivity");
        REDUCE_SENSITIVITY_MULTIPLIER = builder.addConfig("sensitivityMultiplier", 0.5, 0.0, 1.0);

        builder.addComment("Restore sensitivity progressively while aiming");
        REDUCE_SENSITIVITY_DISABLE_WHILE_AIMING = builder.addConfig("disableWhileAiming", false);

        builder.finishBuild();

        builder.startBuild("tiltGun");

        builder.addComment("Trigger mode of the tilt gun key (HOLD or TOGGLE)");
        TILT_GUN_TYPE = builder.addConfig("type", KeyActionType.HOLD);

        builder.addComment("Cancel sprinting while tilting the gun");
        TILT_GUN_CANCEL_SPRINT = builder.addConfig("cancelSprint", true);

        builder.addComment("Trigger sensitivity reduction while tilting the gun");
        TILT_GUN_REDUCE_SENSITIVITY = builder.addConfig("reduceSensitivity", true);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("general");
        builder.startBuild("fixes");

        builder.addComment("Disable frustum culling of bullet entities so bullets are always rendered");
        DISABLE_BULLET_CULLING = builder.addConfig("disableBulletCulling", true);

        builder.finishBuild();

        builder.startBuild("miscellaneous");

        builder.addComment("Hide attachment category slots that are not allowed by the held gun in the refit screen");
        DYNAMIC_ATTACHMENT_SLOTS = builder.addConfig("dynamicAttachmentSlots", false);

        builder.finishBuild();

        builder.startBuild("compatibility");

        builder.addComment("Disable gun handling while restrained by the Cuffed mod and item use is disabled");
        CUFFED_COMPAT = builder.addConfig("cuffedCompat", true);

        builder.finishBuild();
        builder.finishBuild();

        builder.startBuild("balancing");
        BALANCING_MODIFIERS.clear();
        for (String key : BalancingModifierConfig.KEYS) {
            builder.startBuild(key);

            builder.addComment("Addend for the global " + key + " modifier");
            IModConfigSpec<Double> addend = builder.addConfig("addend", 0.0);

            builder.addComment("Multiplier for the global " + key + " modifier");
            IModConfigSpec<Double> multiplier = builder.addConfig("multiplier", 1.0);

            builder.addComment("Lua function for the global " + key + " modifier (x: modified value, r: raw value, y: result)");
            IModConfigSpec<String> function = builder.addConfig("function", "");

            builder.finishBuild();
            BALANCING_MODIFIERS.put(key, new BalancingModifierConfig(addend, multiplier, function));
        }
        builder.finishBuild();

        builder.buildAndRegister(ModConfigType.SERVER);
    }

    public static void setConfigDirectory(Path configDirectory) {
        TweaksConfigStore.get().setConfigDirectory(configDirectory);
    }

    public static boolean realisticInaccuracy() {
        return REALISTIC_INACCURACY != null && REALISTIC_INACCURACY.get();
    }

    public static boolean tiltRework() {
        return TILT_REWORK != null && TILT_REWORK.get();
    }

    public static boolean magazineStyleReloading() {
        return MAGAZINE_STYLE_RELOADING != null && MAGAZINE_STYLE_RELOADING.get();
    }

    public static List<String> magazineStyleReloadingExclusions() {
        List<String> exclusions = MAGAZINE_STYLE_RELOADING_EXCLUSIONS != null
                ? MAGAZINE_STYLE_RELOADING_EXCLUSIONS.get() : null;
        if (exclusions != null) return exclusions;
        return DEFAULT_MAGAZINE_STYLE_RELOADING_EXCLUSIONS;
    }

    public static boolean suppressorsHideDeathMessages() {
        return SUPPRESSORS_HIDE_DEATH_MESSAGES != null && SUPPRESSORS_HIDE_DEATH_MESSAGES.get();
    }

    public static boolean bulletProtection() {
        return BULLET_PROTECTION != null && BULLET_PROTECTION.get();
    }

    public static boolean endermenEvadeBullets() {
        return ENDERMEN_EVADE_BULLETS != null && ENDERMEN_EVADE_BULLETS.get();
    }

    public static boolean infiniteAmmoDisablesConsumption() {
        return INFINITE_AMMO_DISABLES_CONSUMPTION != null && INFINITE_AMMO_DISABLES_CONSUMPTION.get();
    }

    public static boolean dynamicPitchLimit() {
        return DYNAMIC_PITCH_LIMIT != null && DYNAMIC_PITCH_LIMIT.get();
    }

    public static boolean reloadInterruptsShooting() {
        return RELOAD_INTERRUPTS_SHOOTING != null && RELOAD_INTERRUPTS_SHOOTING.get();
    }

    public static boolean fireSelectInterruptsShooting() {
        return FIRE_SELECT_INTERRUPTS_SHOOTING != null && FIRE_SELECT_INTERRUPTS_SHOOTING.get();
    }

    public static boolean disableUnderwater() {
        return DISABLE_UNDERWATER != null && DISABLE_UNDERWATER.get();
    }

    public static boolean disableWhileRowing() {
        return DISABLE_WHILE_ROWING != null && DISABLE_WHILE_ROWING.get();
    }

    public static boolean shootWhileSprinting() {
        return SHOOT_WHILE_SPRINTING != null && SHOOT_WHILE_SPRINTING.get();
    }

    public static boolean reloadWhileSprinting() {
        return RELOAD_WHILE_SPRINTING != null && RELOAD_WHILE_SPRINTING.get();
    }

    public static boolean disableRefitOnAdventure() {
        return DISABLE_REFIT_ON_ADVENTURE != null && DISABLE_REFIT_ON_ADVENTURE.get();
    }

    public static boolean disableWhileMovingProne() {
        return DISABLE_WHILE_MOVING_PRONE != null && DISABLE_WHILE_MOVING_PRONE.get();
    }

    public static ManualBoltingType manualBolting() {
        ManualBoltingType type = MANUAL_BOLTING != null ? MANUAL_BOLTING.get() : null;
        return type != null ? type : ManualBoltingType.DISABLED;
    }

    public static boolean stopAimingWhileReloading() {
        return STOP_AIMING_WHILE_RELOADING != null && STOP_AIMING_WHILE_RELOADING.get();
    }

    public static boolean stopAimingWhileBolting() {
        return STOP_AIMING_WHILE_BOLTING != null && STOP_AIMING_WHILE_BOLTING.get();
    }

    public static boolean cancelInspection() {
        return CANCEL_INSPECTION != null && CANCEL_INSPECTION.get();
    }

    public static boolean disableBulletCulling() {
        return DISABLE_BULLET_CULLING != null && DISABLE_BULLET_CULLING.get();
    }

    public static boolean mixToMono() {
        return MIX_TO_MONO != null && MIX_TO_MONO.get();
    }

    public static boolean broadcastFirstPersonGunSounds() {
        return BROADCAST_FIRST_PERSON_GUN_SOUNDS != null && BROADCAST_FIRST_PERSON_GUN_SOUNDS.get();
    }

    public static boolean forceFirstPersonShootingSound() {
        return FORCE_FIRST_PERSON_SHOOTING_SOUND != null && FORCE_FIRST_PERSON_SHOOTING_SOUND.get();
    }

    public static boolean forceDefaultHitAndKillSounds() {
        return FORCE_DEFAULT_HIT_AND_KILL_SOUNDS != null && FORCE_DEFAULT_HIT_AND_KILL_SOUNDS.get();
    }

    public static boolean suppressHeadshotSounds() {
        return SUPPRESS_HEADSHOT_SOUNDS != null && SUPPRESS_HEADSHOT_SOUNDS.get();
    }

    public static boolean suppressHitSounds() {
        return SUPPRESS_HIT_SOUNDS != null && SUPPRESS_HIT_SOUNDS.get();
    }

    public static boolean suppressKillSounds() {
        return SUPPRESS_KILL_SOUNDS != null && SUPPRESS_KILL_SOUNDS.get();
    }

    public static boolean dynamicAttachmentSlots() {
        return DYNAMIC_ATTACHMENT_SLOTS != null && DYNAMIC_ATTACHMENT_SLOTS.get();
    }

    public static boolean smootherCrawlAnimation() {
        return SMOOTHER_CRAWL_ANIMATION != null && SMOOTHER_CRAWL_ANIMATION.get();
    }

    public static boolean hideHitMarkers() {
        return HIDE_HIT_MARKERS != null && HIDE_HIT_MARKERS.get();
    }

    public static BalancingModifierConfig balancingModifier(String key) {
        return BALANCING_MODIFIERS.get(key);
    }

    public static boolean unloadEnabled() {
        return UNLOAD_ENABLED != null && UNLOAD_ENABLED.get();
    }

    public static boolean unloadRoundInChamber() {
        return UNLOAD_ROUND_IN_CHAMBER != null && UNLOAD_ROUND_IN_CHAMBER.get();
    }

    public static KeyActionType reduceSensitivityType() {
        KeyActionType type = REDUCE_SENSITIVITY_TYPE != null ? REDUCE_SENSITIVITY_TYPE.get() : null;
        return type != null ? type : KeyActionType.HOLD;
    }

    public static double reduceSensitivityMultiplier() {
        double value = REDUCE_SENSITIVITY_MULTIPLIER != null ? REDUCE_SENSITIVITY_MULTIPLIER.get() : 0.5;
        return Math.max(0.0, Math.min(1.0, value));
    }

    public static boolean reduceSensitivityDisableWhileAiming() {
        return REDUCE_SENSITIVITY_DISABLE_WHILE_AIMING != null && REDUCE_SENSITIVITY_DISABLE_WHILE_AIMING.get();
    }

    public static KeyActionType tiltGunType() {
        KeyActionType type = TILT_GUN_TYPE != null ? TILT_GUN_TYPE.get() : null;
        return type != null ? type : KeyActionType.HOLD;
    }

    public static boolean tiltGunCancelSprint() {
        return TILT_GUN_CANCEL_SPRINT != null && TILT_GUN_CANCEL_SPRINT.get();
    }

    public static boolean tiltGunReduceSensitivity() {
        return TILT_GUN_REDUCE_SENSITIVITY != null && TILT_GUN_REDUCE_SENSITIVITY.get();
    }

    public static boolean cuffedCompat() {
        return CUFFED_COMPAT != null && CUFFED_COMPAT.get();
    }
}
