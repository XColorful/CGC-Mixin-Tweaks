package dev.xcolorful.cgcmixin.tweaks.core.config;

import com.google.gson.JsonElement;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 单个配置值的 JSON 与网络编码规则
 */
@NeedHumanReview
@PureAiGenerated
public interface ConfigValueCodec<T> {

    int networkId();

    JsonElement toJson(T value);

    T fromJson(JsonElement element);

    void write(FriendlyByteBuf buffer, T value);

    T read(FriendlyByteBuf buffer);

    T parse(String raw);

    String format(T value);
}
