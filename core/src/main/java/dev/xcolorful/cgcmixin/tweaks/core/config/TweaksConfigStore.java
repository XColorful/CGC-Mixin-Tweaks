package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 本模组 JSON 配置载体（config/tacztweaks.json，version=1）与配置同步负载编解码
 * <p>
 * 服务端本地值写入文件并下发；客户端保留本地值与服务端覆盖值两套值，断线仅丢弃覆盖值
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigStore {
    public static final int CURRENT_VERSION = 1;
    private static final String FILE_NAME = "tacztweaks.json";
    private static final int MAX_SYNC_ENTRIES = 1024;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final TweaksConfigStore INSTANCE = new TweaksConfigStore();

    private final Map<String, TweaksConfigEntry<?>> entries = new LinkedHashMap<>();
    private Path configDirectory = Paths.get("config");
    private boolean built;
    private boolean syncedWithServer;

    private TweaksConfigStore() {
    }

    public static TweaksConfigStore get() {
        return INSTANCE;
    }

    public void setConfigDirectory(Path configDirectory) {
        this.configDirectory = configDirectory;
    }

    public TweaksConfigBuilder newBuilder() {
        return new TweaksConfigBuilder(this);
    }

    public void register(TweaksConfigEntry<?> entry) {
        if (entries.putIfAbsent(entry.path(), entry) != null) {
            throw new IllegalStateException("Duplicate config path: " + entry.path());
        }
    }

    public @Nullable TweaksConfigEntry<?> entry(String path) {
        return entries.get(path);
    }

    public Collection<TweaksConfigEntry<?>> entries() {
        return Collections.unmodifiableCollection(entries.values());
    }

    public void onConfigBuilt(ModConfigType type) {
        if (built) return;
        if (type != ModConfigType.SERVER) {
            CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Unsupported config type {}, loading as server config", type);
        }
        built = true;
        load();
    }

    public boolean isSyncedWithServer() {
        return syncedWithServer;
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("version", CURRENT_VERSION);
        for (TweaksConfigEntry<?> entry : entries.values()) {
            insertPath(root, entry.path(), entry.toJson());
        }
        Path file = configFile();
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Failed to write config file {}", file, e);
        }
    }

    public Map<String, Object> snapshotValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        for (TweaksConfigEntry<?> entry : entries.values()) {
            values.put(entry.path(), entry.get());
        }
        return values;
    }

    public void encodeValues(FriendlyByteBuf buffer, Map<String, Object> values) {
        List<Map.Entry<String, TweaksConfigEntry<?>>> known = new ArrayList<>();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            TweaksConfigEntry<?> configEntry = entries.get(entry.getKey());
            if (configEntry != null) known.add(Map.entry(entry.getKey(), configEntry));
        }
        buffer.writeVarInt(known.size());
        for (Map.Entry<String, TweaksConfigEntry<?>> entry : known) {
            entry.getValue().writeValue(buffer, values.get(entry.getKey()));
        }
    }

    public Map<String, Object> decodeValues(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_SYNC_ENTRIES) {
            throw new IllegalArgumentException("Invalid config sync entry count: " + count);
        }
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            String path = buffer.readUtf();
            int typeId = buffer.readUnsignedByte();
            TweaksConfigEntry<?> entry = entries.get(path);
            if (entry != null && entry.codec().networkId() == typeId) {
                values.put(path, entry.readValue(buffer));
            } else {
                ConfigValueCodecs.skip(buffer, typeId);
            }
        }
        return values;
    }

    public int applyPayloadToLocal(Map<String, Object> values) {
        int applied = 0;
        for (Map.Entry<String, Object> value : values.entrySet()) {
            TweaksConfigEntry<?> entry = entries.get(value.getKey());
            if (entry == null) continue;
            entry.setLocalValueUnchecked(value.getValue());
            applied++;
        }
        save();
        return applied;
    }

    public void applyPayloadToOverrides(Map<String, Object> values) {
        for (TweaksConfigEntry<?> entry : entries.values()) {
            entry.clearOverride();
        }
        for (Map.Entry<String, Object> value : values.entrySet()) {
            TweaksConfigEntry<?> entry = entries.get(value.getKey());
            if (entry != null) entry.setOverrideValueUnchecked(value.getValue());
        }
        syncedWithServer = true;
    }

    public void resetClientOverrides() {
        for (TweaksConfigEntry<?> entry : entries.values()) {
            entry.clearOverride();
        }
        syncedWithServer = false;
    }

    private void load() {
        Path file = configFile();
        boolean exists = Files.exists(file);
        boolean parsed = true;
        JsonObject root = null;
        if (exists) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                if (element.isJsonObject()) {
                    root = element.getAsJsonObject();
                } else {
                    parsed = false;
                    CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Config file {} is not a JSON object; using defaults", file);
                }
            } catch (Exception e) {
                parsed = false;
                CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Failed to read config file {}; using defaults", file, e);
            }
        }
        if (!parsed) return;

        int version = readVersion(root);
        int migrated = 0;
        JsonObject source = root != null ? root : new JsonObject();
        for (TweaksConfigEntry<?> entry : entries.values()) {
            JsonElement value = findPath(source, entry.path());
            if (value != null) {
                if (!entry.loadJson(value)) {
                    CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Invalid config value for {}; using default", entry.path());
                }
                continue;
            }
            if (version < CURRENT_VERSION) {
                JsonElement legacy = TweaksConfigMigration.resolveLegacy(source, entry.path());
                if (legacy != null) {
                    if (entry.loadJson(legacy)) {
                        migrated++;
                    } else {
                        CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Invalid legacy config value for {}; using default", entry.path());
                    }
                }
            }
        }

        if (version > CURRENT_VERSION) {
            CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Config file {} has newer version {} (supported {}); not overwriting",
                    file, version, CURRENT_VERSION);
            return;
        }

        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] Loaded config {} (version {}, migrated {} legacy entries)",
                file, CURRENT_VERSION, migrated);
        save();
    }

    private Path configFile() {
        Path directory = configDirectory != null ? configDirectory : Paths.get("config");
        return directory.resolve(FILE_NAME);
    }

    private static int readVersion(@Nullable JsonObject root) {
        if (root == null || !root.has("version")) return 0;
        JsonElement version = root.get("version");
        if (version.isJsonPrimitive() && version.getAsJsonPrimitive().isNumber()) {
            return version.getAsInt();
        }
        return 0;
    }

    static @Nullable JsonElement findPath(JsonObject root, String path) {
        JsonElement flat = root.get(path);
        if (flat != null) return flat.isJsonNull() ? null : flat;

        String[] parts = path.split("\\.");
        JsonObject current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            JsonElement next = current.get(parts[i]);
            if (!(next instanceof JsonObject child)) return null;
            current = child;
        }
        JsonElement value = current.get(parts[parts.length - 1]);
        return value == null || value.isJsonNull() ? null : value;
    }

    private static void insertPath(JsonObject root, String path, JsonElement value) {
        String[] parts = path.split("\\.");
        JsonObject current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            JsonElement existing = current.get(parts[i]);
            JsonObject child;
            if (existing instanceof JsonObject object) {
                child = object;
            } else {
                child = new JsonObject();
                current.add(parts[i], child);
            }
            current = child;
        }
        current.add(parts[parts.length - 1], value);
    }
}
