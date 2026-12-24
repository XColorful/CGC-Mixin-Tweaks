package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;

/**
 * TaCZ Tweaks V2 JSON 旧键名到当前配置路径的迁移映射（version=1 之前的文件）
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigMigration {

    private record LegacyKey(String oldPath, @Nullable Function<JsonElement, JsonElement> converter) {
    }

    private static final String BALANCING_PREFIX = "balancing.";
    private static final String LEGACY_MODIFIERS_PREFIX = "modifiers.";

    private static final Map<String, LegacyKey> LEGACY_KEYS = Map.ofEntries(
            Map.entry("gameplay.handling.reloadInterruptsShooting", direct("gun.reloadWhileShooting")),
            Map.entry("gameplay.handling.fireSelectInterruptsShooting", direct("gun.fireSelectWhileShooting")),
            Map.entry("gameplay.handling.disableUnderwater", direct("gun.disableUnderwater")),
            Map.entry("gameplay.handling.shootWhileSprinting", direct("gun.shootWhileSprinting")),
            Map.entry("gameplay.handling.reloadWhileSprinting", direct("gun.sprintWhileReloading")),
            Map.entry("gameplay.handling.disableRefitOnAdventure", direct("tweaks.disableRefitOnAdventure")),
            Map.entry("gameplay.handling.manualBolting", new LegacyKey("gun.manualBolting",
                    TweaksConfigMigration::convertManualBolting)),
            Map.entry("gameplay.behaviour.realisticInaccuracy", direct("tweaks.betterInaccuracy")),
            Map.entry("gameplay.behaviour.tiltRework", direct("tweaks.betterGunTilt")),
            Map.entry("gameplay.behaviour.magazineStyleReloading", direct("gun.reloadDiscardsMagazine")),
            Map.entry("gameplay.behaviour.magazineStyleReloadingExclusions", direct("gun.reloadDiscardsMagazineExclusions")),
            Map.entry("gameplay.behaviour.bulletProtection", direct("tweaks.bulletProtection")),
            Map.entry("gameplay.behaviour.endermenEvadeBullets", direct("tweaks.endermenEvadeBullets")),
            Map.entry("gameplay.behaviour.infiniteAmmoDisablesConsumption", direct("tweaks.infiniteAmmoDisablesConsumption")),
            Map.entry("gameplay.crawl.dynamicPitchLimit", direct("crawl.dynamicPitchLimit")),
            Map.entry("audioAndVisuals.system.mixToMono", direct("tweaks.betterMonoConversion")),
            Map.entry("audioAndVisuals.audio.broadcastFirstPersonGunSounds", direct("tweaks.audibleFirstPersonGunSounds")),
            Map.entry("audioAndVisuals.audio.forceFirstPersonShootingSound", direct("tweaks.forceFirstPersonShootingSound")),
            Map.entry("audioAndVisuals.audio.forceDefaultHitAndKillSounds", direct("tweaks.forceDefaultHitAndKillSounds")),
            Map.entry("audioAndVisuals.audio.suppressHeadshotSounds", direct("tweaks.suppressHeadHitSounds")),
            Map.entry("audioAndVisuals.audio.suppressHitSounds", direct("tweaks.suppressFleshHitSounds")),
            Map.entry("audioAndVisuals.audio.suppressKillSounds", direct("tweaks.suppressKillSounds")),
            Map.entry("audioAndVisuals.visuals.cancelInspection", direct("gun.cancelInspection")),
            Map.entry("audioAndVisuals.visuals.smootherCrawlAnimation", direct("crawl.visualTweak")),
            Map.entry("audioAndVisuals.visuals.hideHitMarkers", direct("tweaks.hideHitMarkers")),
            Map.entry("keyActions.unload.enabled", direct("gun.allowUnload")),
            Map.entry("keyActions.unload.unloadRoundInChamber", direct("gun.unloadBulletInBarrel")),
            Map.entry("keyActions.reduceSensitivity.sensitivityMultiplier", direct("gun.reduceSensitivityKeyMultiplier")),
            Map.entry("keyActions.reduceSensitivity.disableWhileAiming", direct("gun.disableReduceSensitivityKeyWhileAiming")),
            Map.entry("keyActions.tiltGun.cancelSprint", direct("gun.tiltGunKeyCancelsSprint")),
            Map.entry("keyActions.tiltGun.reduceSensitivity", direct("gun.tiltGunKeyTriggersReduceSensitivity")),
            Map.entry("general.fixes.disableBulletCulling", direct("gun.disableBulletCulling"))
    );

    private TweaksConfigMigration() {
    }

    public static @Nullable JsonElement resolveLegacy(JsonObject root, String newPath) {
        LegacyKey key = LEGACY_KEYS.get(newPath);
        if (key == null && newPath.startsWith(BALANCING_PREFIX)) {
            key = direct(LEGACY_MODIFIERS_PREFIX + newPath.substring(BALANCING_PREFIX.length()));
        }
        if (key == null) return null;

        JsonElement value = TweaksConfigStore.findPath(root, key.oldPath());
        if (value == null) return null;
        return key.converter() != null ? key.converter().apply(value) : value;
    }

    private static LegacyKey direct(String oldPath) {
        return new LegacyKey(oldPath, null);
    }

    private static JsonElement convertManualBolting(JsonElement element) {
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) return element;
        return new JsonPrimitive(element.getAsBoolean() ? "ENABLED" : "DISABLED");
    }
}
