package dev.xcolorful.cgcmixin.tweaks.core.config;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * 复用 CGC 的 {@link IModConfigSpecBuilder} 构建接口，把配置项注册到 JSON 载体而不是 ForgeConfigSpec
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigBuilder implements IModConfigSpecBuilder {
    private final TweaksConfigStore store;
    private final Deque<String> pathStack = new ArrayDeque<>();

    public TweaksConfigBuilder(TweaksConfigStore store) {
        this.store = store;
    }

    @Override
    public void startBuild(String path) {
        pathStack.addLast(path);
    }

    @Override
    public void finishBuild() {
        if (pathStack.isEmpty()) throw new IllegalStateException("Config builder path stack is empty");
        pathStack.removeLast();
    }

    @Override
    public void addComment(String comment) {
        // JSON 载体不持久化注释文本，保留接口调用以兼容现有配置定义
    }

    @Override
    public void addComments(String... comments) {
        // JSON 载体不持久化注释文本，保留接口调用以兼容现有配置定义
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> IModConfigSpec<T> addConfig(String path, T defaultValue) {
        ConfigValueCodec<T> codec;
        if (defaultValue instanceof Boolean) {
            codec = (ConfigValueCodec<T>) ConfigValueCodecs.bool();
        } else if (defaultValue instanceof Integer) {
            codec = (ConfigValueCodec<T>) ConfigValueCodecs.integer(Integer.MIN_VALUE, Integer.MAX_VALUE);
        } else if (defaultValue instanceof Double) {
            codec = (ConfigValueCodec<T>) ConfigValueCodecs.floating(-Double.MAX_VALUE, Double.MAX_VALUE);
        } else if (defaultValue instanceof String) {
            codec = (ConfigValueCodec<T>) ConfigValueCodecs.string();
        } else if (defaultValue instanceof Enum<?> enumValue) {
            codec = (ConfigValueCodec<T>) ConfigValueCodecs.enumeration(enumValue.getDeclaringClass());
        } else {
            throw new IllegalArgumentException("Unsupported config value type for " + path + ": " + defaultValue);
        }
        return register(path, defaultValue, codec);
    }

    @Override
    public IModConfigSpec<Integer> addConfig(String path, int defaultValue, int min, int max) {
        return register(path, clamp(defaultValue, min, max), ConfigValueCodecs.integer(min, max));
    }

    @Override
    public IModConfigSpec<Double> addConfig(String path, double defaultValue, double min, double max) {
        return register(path, clamp(defaultValue, min, max), ConfigValueCodecs.floating(min, max));
    }

    @Override
    public <E extends Enum<E>> IModConfigSpec<E> addConfig(String path, E defaultValue) {
        return register(path, defaultValue, ConfigValueCodecs.enumeration(defaultValue.getDeclaringClass()));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> IModConfigSpec<List<T>> addConfig(String path, List<T> defaultValue) {
        List<String> defaults = new ArrayList<>(defaultValue.size());
        for (T element : defaultValue) {
            if (!(element instanceof String string)) {
                throw new IllegalArgumentException("Only string lists are supported for " + path);
            }
            defaults.add(string);
        }
        TweaksConfigEntry<List<String>> entry = register(path, List.copyOf(defaults), ConfigValueCodecs.stringList());
        return (IModConfigSpec<List<T>>) (IModConfigSpec<?>) entry;
    }

    @Override
    public void buildAndRegister(ModConfigType type) {
        if (!pathStack.isEmpty()) {
            throw new IllegalStateException("Unclosed config builder path: " + pathStack);
        }
        store.onConfigBuilt(type);
    }

    private <T> TweaksConfigEntry<T> register(String path, T defaultValue, ConfigValueCodec<T> codec) {
        String fullPath = pathStack.isEmpty() ? path : String.join(".", pathStack) + "." + path;
        TweaksConfigEntry<T> entry = new TweaksConfigEntry<>(fullPath, defaultValue, codec);
        store.register(entry);
        return entry;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
