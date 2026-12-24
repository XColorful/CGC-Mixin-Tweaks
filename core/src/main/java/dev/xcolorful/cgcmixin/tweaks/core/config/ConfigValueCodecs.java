package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/**
 * 本模组配置项使用的基础类型编解码器（布尔 / 整数 / 浮点 / 字符串 / 枚举 / 字符串列表）
 */
@NeedHumanReview
@PureAiGenerated
public final class ConfigValueCodecs {

    private static final int NETWORK_ID_BOOLEAN = 0;
    private static final int NETWORK_ID_INTEGER = 1;
    private static final int NETWORK_ID_DOUBLE = 2;
    private static final int NETWORK_ID_STRING = 3;
    private static final int NETWORK_ID_ENUM = 4;
    private static final int NETWORK_ID_STRING_LIST = 5;
    private static final int MAX_LIST_SIZE = 4096;

    private ConfigValueCodecs() {
    }

    public static ConfigValueCodec<Boolean> bool() {
        return BooleanCodec.INSTANCE;
    }

    public static ConfigValueCodec<Integer> integer(int min, int max) {
        return new IntegerCodec(min, max);
    }

    public static ConfigValueCodec<Double> floating(double min, double max) {
        return new DoubleCodec(min, max);
    }

    public static ConfigValueCodec<String> string() {
        return StringCodec.INSTANCE;
    }

    public static <E extends Enum<E>> ConfigValueCodec<E> enumeration(Class<E> type) {
        return new EnumCodec<>(type);
    }

    public static ConfigValueCodec<List<String>> stringList() {
        return StringListCodec.INSTANCE;
    }

    public static void skip(FriendlyByteBuf buffer, int networkId) {
        switch (networkId) {
            case NETWORK_ID_BOOLEAN -> buffer.readBoolean();
            case NETWORK_ID_INTEGER -> buffer.readVarInt();
            case NETWORK_ID_DOUBLE -> buffer.readDouble();
            case NETWORK_ID_STRING, NETWORK_ID_ENUM -> buffer.readUtf();
            case NETWORK_ID_STRING_LIST -> {
                int size = buffer.readVarInt();
                if (size < 0 || size > MAX_LIST_SIZE) {
                    throw new IllegalArgumentException("Invalid config list size: " + size);
                }
                for (int i = 0; i < size; i++) buffer.readUtf();
            }
            default -> throw new IllegalArgumentException("Unknown config network type: " + networkId);
        }
    }

    private static final class BooleanCodec implements ConfigValueCodec<Boolean> {
        private static final BooleanCodec INSTANCE = new BooleanCodec();

        @Override
        public int networkId() {
            return NETWORK_ID_BOOLEAN;
        }

        @Override
        public JsonElement toJson(Boolean value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Boolean fromJson(JsonElement element) {
            if (!element.isJsonPrimitive()) throw new IllegalArgumentException("Expected boolean");
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) return primitive.getAsBoolean();
            if (primitive.isString()) return parse(primitive.getAsString());
            throw new IllegalArgumentException("Expected boolean");
        }

        @Override
        public void write(FriendlyByteBuf buffer, Boolean value) {
            buffer.writeBoolean(value);
        }

        @Override
        public Boolean read(FriendlyByteBuf buffer) {
            return buffer.readBoolean();
        }

        @Override
        public Boolean parse(String raw) {
            String value = raw.trim();
            if ("true".equalsIgnoreCase(value)) return true;
            if ("false".equalsIgnoreCase(value)) return false;
            throw new IllegalArgumentException("Expected true or false: " + raw);
        }

        @Override
        public String format(Boolean value) {
            return value.toString();
        }
    }

    private static final class IntegerCodec implements ConfigValueCodec<Integer> {
        private final int min;
        private final int max;

        private IntegerCodec(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public int networkId() {
            return NETWORK_ID_INTEGER;
        }

        @Override
        public JsonElement toJson(Integer value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Integer fromJson(JsonElement element) {
            if (!element.isJsonPrimitive()) throw new IllegalArgumentException("Expected integer");
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isNumber()) return clamp(primitive.getAsInt());
            if (primitive.isString()) return parse(primitive.getAsString());
            throw new IllegalArgumentException("Expected integer");
        }

        @Override
        public void write(FriendlyByteBuf buffer, Integer value) {
            buffer.writeVarInt(value);
        }

        @Override
        public Integer read(FriendlyByteBuf buffer) {
            return buffer.readVarInt();
        }

        @Override
        public Integer parse(String raw) {
            try {
                return clamp(Integer.parseInt(raw.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Expected integer: " + raw, e);
            }
        }

        @Override
        public String format(Integer value) {
            return value.toString();
        }

        private int clamp(int value) {
            return Math.max(min, Math.min(max, value));
        }
    }

    private static final class DoubleCodec implements ConfigValueCodec<Double> {
        private final double min;
        private final double max;

        private DoubleCodec(double min, double max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public int networkId() {
            return NETWORK_ID_DOUBLE;
        }

        @Override
        public JsonElement toJson(Double value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Double fromJson(JsonElement element) {
            if (!element.isJsonPrimitive()) throw new IllegalArgumentException("Expected number");
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isNumber()) return clamp(primitive.getAsDouble());
            if (primitive.isString()) return parse(primitive.getAsString());
            throw new IllegalArgumentException("Expected number");
        }

        @Override
        public void write(FriendlyByteBuf buffer, Double value) {
            buffer.writeDouble(value);
        }

        @Override
        public Double read(FriendlyByteBuf buffer) {
            return buffer.readDouble();
        }

        @Override
        public Double parse(String raw) {
            try {
                double value = Double.parseDouble(raw.trim());
                if (!Double.isFinite(value)) throw new NumberFormatException("Non-finite number");
                return clamp(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Expected number: " + raw, e);
            }
        }

        @Override
        public String format(Double value) {
            return value.toString();
        }

        private double clamp(double value) {
            return Math.max(min, Math.min(max, value));
        }
    }

    private static final class StringCodec implements ConfigValueCodec<String> {
        private static final StringCodec INSTANCE = new StringCodec();

        @Override
        public int networkId() {
            return NETWORK_ID_STRING;
        }

        @Override
        public JsonElement toJson(String value) {
            return new JsonPrimitive(value);
        }

        @Override
        public String fromJson(JsonElement element) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected string");
            }
            return element.getAsString();
        }

        @Override
        public void write(FriendlyByteBuf buffer, String value) {
            buffer.writeUtf(value);
        }

        @Override
        public String read(FriendlyByteBuf buffer) {
            return buffer.readUtf();
        }

        @Override
        public String parse(String raw) {
            return raw;
        }

        @Override
        public String format(String value) {
            return value;
        }
    }

    private static final class EnumCodec<E extends Enum<E>> implements ConfigValueCodec<E> {
        private final Class<E> type;

        private EnumCodec(Class<E> type) {
            this.type = type;
        }

        @Override
        public int networkId() {
            return NETWORK_ID_ENUM;
        }

        @Override
        public JsonElement toJson(E value) {
            return new JsonPrimitive(value.name());
        }

        @Override
        public E fromJson(JsonElement element) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected enum name for " + type.getSimpleName());
            }
            return parse(element.getAsString());
        }

        @Override
        public void write(FriendlyByteBuf buffer, E value) {
            buffer.writeUtf(value.name());
        }

        @Override
        public E read(FriendlyByteBuf buffer) {
            return parse(buffer.readUtf());
        }

        @Override
        public E parse(String raw) {
            String name = raw.trim();
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(name)) return constant;
            }
            throw new IllegalArgumentException("Unknown " + type.getSimpleName() + " value: " + raw);
        }

        @Override
        public String format(E value) {
            return value.name();
        }
    }

    private static final class StringListCodec implements ConfigValueCodec<List<String>> {
        private static final StringListCodec INSTANCE = new StringListCodec();

        @Override
        public int networkId() {
            return NETWORK_ID_STRING_LIST;
        }

        @Override
        public JsonElement toJson(List<String> value) {
            JsonArray array = new JsonArray();
            for (String element : value) array.add(element);
            return array;
        }

        @Override
        public List<String> fromJson(JsonElement element) {
            if (!element.isJsonArray()) throw new IllegalArgumentException("Expected string list");
            List<String> values = new ArrayList<>();
            for (JsonElement child : element.getAsJsonArray()) {
                if (!child.isJsonPrimitive() || !child.getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Expected string list element");
                }
                values.add(child.getAsString());
            }
            return values;
        }

        @Override
        public void write(FriendlyByteBuf buffer, List<String> value) {
            if (value.size() > MAX_LIST_SIZE) throw new IllegalArgumentException("Config list too large");
            buffer.writeVarInt(value.size());
            for (String element : value) buffer.writeUtf(element);
        }

        @Override
        public List<String> read(FriendlyByteBuf buffer) {
            int size = buffer.readVarInt();
            if (size < 0 || size > MAX_LIST_SIZE) {
                throw new IllegalArgumentException("Invalid config list size: " + size);
            }
            List<String> values = new ArrayList<>(size);
            for (int i = 0; i < size; i++) values.add(buffer.readUtf());
            return values;
        }

        @Override
        public List<String> parse(String raw) {
            List<String> values = new ArrayList<>();
            if (raw.trim().isEmpty()) return values;
            for (String part : raw.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) values.add(trimmed);
            }
            return values;
        }

        @Override
        public String format(List<String> value) {
            return String.join(",", value);
        }
    }
}
