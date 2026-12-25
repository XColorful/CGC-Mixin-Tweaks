package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.stream.JsonWriter;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

/**
 * JSON 载体配置项：本地值与服务端下发覆盖值分离，客户端断线后丢弃覆盖值即恢复本地配置
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigEntry<T> implements IModConfigSpec<T> {
    private final String path;
    private final T defaultValue;
    private final ConfigValueCodec<T> codec;
    private T localValue;
    private @Nullable T overrideValue;

    TweaksConfigEntry(String path, T defaultValue, ConfigValueCodec<T> codec) {
        this.path = path;
        this.defaultValue = defaultValue;
        this.codec = codec;
        this.localValue = defaultValue;
    }

    public String path() {
        return path;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public ConfigValueCodec<T> codec() {
        return codec;
    }

    @Override
    public T get() {
        return overrideValue != null ? overrideValue : localValue;
    }

    @Override
    public void set(T value) {
        localValue = value != null ? value : defaultValue;
    }

    public T localValue() {
        return localValue;
    }

    public void setLocalValue(T value) {
        localValue = value != null ? value : defaultValue;
    }

    @SuppressWarnings("unchecked")
    public void setLocalValueUnchecked(Object value) {
        setLocalValue((T) value);
    }

    public void setOverrideValue(T value) {
        overrideValue = value != null ? value : defaultValue;
    }

    @SuppressWarnings("unchecked")
    public void setOverrideValueUnchecked(Object value) {
        setOverrideValue((T) value);
    }

    public void clearOverride() {
        overrideValue = null;
    }

    public boolean hasOverride() {
        return overrideValue != null;
    }

    void writeJson(JsonWriter writer, String key) throws IOException {
        codec.writeJson(writer, key, localValue);
    }

    public boolean loadValue(Object raw) {
        try {
            localValue = codec.fromRaw(raw);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void writeValue(FriendlyByteBuf buffer, @Nullable Object value) {
        buffer.writeUtf(path);
        buffer.writeByte(codec.networkId());
        codec.write(buffer, value != null ? castValue(value) : defaultValue);
    }

    public Object readValue(FriendlyByteBuf buffer) {
        return codec.read(buffer);
    }

    public T parse(String raw) {
        return codec.parse(raw);
    }

    public String format(T value) {
        return codec.format(value);
    }

    @SuppressWarnings("unchecked")
    private T castValue(Object value) {
        return (T) value;
    }
}
