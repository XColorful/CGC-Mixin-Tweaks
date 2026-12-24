package dev.xcolorful.cgcmixin.tweaks.client.audio;

import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.tweaks.core.api.annotation.PureAiGenerated;

/**
 * 在本地播放只应给本机听的反馈音（命中/击杀/实际射击音已由服务端广播）时临时抑制第一人称音效广播
 */
@NeedHumanReview
@PureAiGenerated
public final class SoundBroadcastGuard {
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private SoundBroadcastGuard() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void runSuppressed(Runnable action) {
        enter();
        try {
            action.run();
        } finally {
            exit();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void enter() {
        DEPTH.set(DEPTH.get() + 1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void exit() {
        int depth = DEPTH.get() - 1;
        if (depth <= 0) DEPTH.remove();
        else DEPTH.set(depth);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSuppressed() {
        return DEPTH.get() > 0;
    }
}
