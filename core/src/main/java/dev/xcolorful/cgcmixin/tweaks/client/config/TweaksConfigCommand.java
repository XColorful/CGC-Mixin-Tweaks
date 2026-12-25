package dev.xcolorful.cgcmixin.tweaks.client.config;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfigEntry;
import dev.xcolorful.cgcmixin.tweaks.core.config.TweaksConfigStore;
import dev.xcolorful.cgcmixin.tweaks.core.network.message.C2SMessageSyncConfig;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 客户端配置指令（临时替代 YACL 图形配置界面）：本机编辑本地配置；已同步服务端且权限等级 2 时提交服务端配置
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksConfigCommand {

    private TweaksConfigCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(CgcmTweaks.MOD_ID)
                .then(Commands.literal("config")
                        .then(Commands.literal("get")
                                .then(Commands.argument("path", StringArgumentType.word())
                                        .executes(TweaksConfigCommand::get)))
                        .then(Commands.literal("set")
                                .then(Commands.argument("path", StringArgumentType.word())
                                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                                .executes(TweaksConfigCommand::set))))));
    }

    private static int get(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String path = StringArgumentType.getString(context, "path");
        TweaksConfigEntry<?> entry = TweaksConfigStore.get().entry(path);
        if (entry == null) {
            source.sendFailure(Component.literal("Unknown config path: " + path));
            return 0;
        }
        String message = path + " = " + formatEntry(entry, true)
                + " (local=" + formatEntry(entry, false)
                + ", " + (entry.hasOverride() ? "synced" : "local") + ")";
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String path = StringArgumentType.getString(context, "path");
        String raw = StringArgumentType.getString(context, "value");
        TweaksConfigStore store = TweaksConfigStore.get();
        TweaksConfigEntry<?> entry = store.entry(path);
        if (entry == null) {
            source.sendFailure(Component.literal("Unknown config path: " + path));
            return 0;
        }

        boolean synced = store.isSyncedWithServer();
        if (synced && !ClientConfigSync.canEditSyncedConfig()) {
            source.sendFailure(Component.literal("Permission level 2 is required to modify the synced server config"));
            return 0;
        }

        String formatted;
        try {
            formatted = applyEntry(entry, raw, synced);
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("Invalid value for " + path + ": " + e.getMessage()));
            return 0;
        }

        if (synced) {
            SendUtils.sendMessageToServer(C2SMessageSyncConfig.current());
            String message = "Sent config update to server: " + path + "=" + formatted;
            CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] {}", message);
            source.sendSuccess(() -> Component.literal(message), false);
            return 1;
        }

        store.save();
        String message = "Updated local config: " + path + "=" + formatted;
        CgcmTweaks.LOGGER.info("[cgcmtweaks-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    private static <T> String applyEntry(TweaksConfigEntry<T> entry, String raw, boolean override) {
        T value = entry.parse(raw);
        if (override) {
            entry.setOverrideValue(value);
        } else {
            entry.set(value);
        }
        return entry.format(value);
    }

    private static <T> String formatEntry(TweaksConfigEntry<T> entry, boolean effective) {
        return entry.format(effective ? entry.get() : entry.localValue());
    }
}
