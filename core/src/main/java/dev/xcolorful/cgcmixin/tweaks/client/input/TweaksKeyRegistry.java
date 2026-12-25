package dev.xcolorful.cgcmixin.tweaks.client.input;

import dev.xcolorful.cgcmixin.tweaks.CgcmTweaks;
import dev.xcolorful.cgcmixin.tweaks.client.feature.handling.movingprone.MovingProneClientManager;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 注册本模组客户端按键与客户端 tick 维护（复用 CGC 事件注册）
 */
@NeedHumanReview
@PureAiGenerated
public final class TweaksKeyRegistry {
    private static boolean registered;
    private static final TweaksKeyTicker TICKER = new TweaksKeyTicker();

    private TweaksKeyRegistry() {
    }

    public static void registerKeyMappings(Consumer<KeyMapping> register) {
        register.accept(UnloadKey.get().getKeyMapping().get());
        register.accept(ReduceSensitivityKey.get().getKeyMapping().get());
        register.accept(TiltGunKey.get().getKeyMapping().get());
        register.accept(BoltKey.get().getKeyMapping().get());
        if (registered) return;
        registered = CustomGun.getEventRegister().register(TICKER, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
    }

    private static final class TweaksKeyTicker implements IEventHandler {
        @Override
        public String getEventHandlerName() {
            return CgcmTweaks.MOD_ID + ":TweaksKeyTicker";
        }

        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType != EventType.CLIENT_TICK_EVENT) {
                this.onReceiveWrongEvent(eventType);
                return;
            }
            LocalPlayer player = Minecraft.getInstance().player;
            boolean gameplayFocused = player != null && ClientInputUtils.isGameplayFocused();
            UnloadKey.get().onClientTick(gameplayFocused, player);
            ReduceSensitivityKey.get().onClientTick(gameplayFocused, player);
            TiltGunKey.get().onClientTick(gameplayFocused, player);
            if (player != null) {
                MovingProneClientManager.tick(player);
            }
        }
    }
}
