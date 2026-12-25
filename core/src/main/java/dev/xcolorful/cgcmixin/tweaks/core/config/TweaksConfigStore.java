package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.google.gson.stream.MalformedJsonException;
import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.core.util.JsonUtils;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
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
 * 本模组 JSON 配置载体（config/cgcmtweaks.json，version=1）与配置同步负载编解码
 * <p>
 * 服务端本地值写入文件并下发；客户端保留本地值与服务端覆盖值两套值，断线仅丢弃覆盖值
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigStore {
    public static final int CURRENT_VERSION = 1;
    private static final String FILE_NAME = CgcmTweaks.MOD_ID + ".json";
    private static final String VERSION_KEY = "version";
    private static final Object UNSUPPORTED_VALUE = new Object();
    private static final int MAX_SYNC_ENTRIES = 1024;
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
        Map<String, Object> tree = new LinkedHashMap<>();
        for (TweaksConfigEntry<?> entry : entries.values()) {
            insertPath(tree, entry.path(), entry);
        }
        Path file = configFile();
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
                 JsonWriter writer = new JsonWriter(out)) {
                writer.setIndent("  ");
                writer.beginObject();
                JsonUtils.writeInt(writer, VERSION_KEY, CURRENT_VERSION);
                for (Map.Entry<String, Object> entry : tree.entrySet()) {
                    writeTree(writer, entry.getKey(), entry.getValue());
                }
                writer.endObject();
            }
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
        Source source = null;
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                 JsonReader jsonReader = new JsonReader(reader)) {
                if (jsonReader.peek() != JsonToken.BEGIN_OBJECT) {
                    CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Config file {} is not a JSON object; using defaults", file);
                    return;
                }
                source = readSource(jsonReader);
            } catch (Exception e) {
                CgcmTweaks.LOGGER.error("[cgcmtweaks-debug] Failed to read config file {}; using defaults", file, e);
                return;
            }
        }

        int version = source != null ? source.version : 0;
        int migrated = 0;
        for (TweaksConfigEntry<?> entry : entries.values()) {
            Object value = source != null ? source.value(entry.path()) : null;
            if (value != null) {
                if (!entry.loadValue(value)) {
                    CgcmTweaks.LOGGER.warn("[cgcmtweaks-debug] Invalid config value for {}; using default", entry.path());
                }
                continue;
            }
            if (version < CURRENT_VERSION && source != null) {
                Object legacy = TweaksConfigMigration.resolveLegacy(source::value, entry.path());
                if (legacy != null) {
                    if (entry.loadValue(legacy)) {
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

    private static Source readSource(JsonReader reader) throws IOException {
        Map<String, Object> flatRoot = new LinkedHashMap<>();
        Map<String, Object> nested = new LinkedHashMap<>();
        int version = 0;
        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            if (VERSION_KEY.equals(key) && reader.peek() == JsonToken.NUMBER) {
                version = (int) reader.nextDouble();
                continue;
            }
            if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                readNested(reader, key, nested);
                continue;
            }
            Object value = readFlatValue(reader);
            if (value != null) {
                flatRoot.put(key, value);
            }
        }
        reader.endObject();
        if (reader.peek() != JsonToken.END_DOCUMENT) {
            throw new MalformedJsonException("Unexpected trailing content in config file");
        }
        return new Source(version, flatRoot, nested);
    }

    private static void readNested(JsonReader reader, String prefix, Map<String, Object> target) throws IOException {
        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            String path = prefix + "." + key;
            if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                readNested(reader, path, target);
                continue;
            }
            Object value = readFlatValue(reader);
            if (value != null) {
                target.put(path, value);
            }
        }
        reader.endObject();
    }

    private static @Nullable Object readFlatValue(JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.BEGIN_ARRAY) {
            return readRawArray(reader);
        }
        return JsonUtils.readObject(reader);
    }

    private static List<Object> readRawArray(JsonReader reader) throws IOException {
        List<Object> values = new ArrayList<>();
        reader.beginArray();
        while (reader.hasNext()) {
            if (reader.peek() == JsonToken.STRING) {
                values.add(JsonUtils.readString(reader));
            } else {
                reader.skipValue();
                values.add(UNSUPPORTED_VALUE);
            }
        }
        reader.endArray();
        return values;
    }

    private static void insertPath(Map<String, Object> root, String path, TweaksConfigEntry<?> entry) {
        String[] parts = path.split("\\.");
        Map<String, Object> current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            Object existing = current.get(parts[i]);
            Map<String, Object> child;
            if (existing instanceof Map<?, ?> map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> cast = (Map<String, Object>) map;
                child = cast;
            } else {
                child = new LinkedHashMap<>();
                current.put(parts[i], child);
            }
            current = child;
        }
        current.put(parts[parts.length - 1], entry);
    }

    private static void writeTree(JsonWriter writer, String key, Object node) throws IOException {
        if (node instanceof Map<?, ?> map) {
            writer.name(key);
            writer.beginObject();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                writeTree(writer, String.valueOf(entry.getKey()), entry.getValue());
            }
            writer.endObject();
        } else if (node instanceof TweaksConfigEntry<?> entry) {
            entry.writeJson(writer, key);
        }
    }

    private static final class Source {
        private final int version;
        private final Map<String, Object> flatRoot;
        private final Map<String, Object> nested;

        private Source(int version, Map<String, Object> flatRoot, Map<String, Object> nested) {
            this.version = version;
            this.flatRoot = flatRoot;
            this.nested = nested;
        }

        private @Nullable Object value(String path) {
            if (flatRoot.containsKey(path)) return flatRoot.get(path);
            return nested.get(path);
        }
    }
}
