/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

/** Stateless, frame-time motion calculations for the TRANS notification presentation. */
final class NotificationMotion {
    private NotificationMotion() {
    }

    static float horizontalProgress(float elapsedSeconds, float visibleSeconds) {
        if (elapsedSeconds < NotificationSpec.ENTER_DURATION_SECONDS) {
            return easeOutCubic(elapsedSeconds / NotificationSpec.ENTER_DURATION_SECONDS);
        }
        if (elapsedSeconds < visibleSeconds) return 1f;
        return 1f - easeInCubic((elapsedSeconds - visibleSeconds)
                / NotificationSpec.EXIT_DURATION_SECONDS);
    }

    /** Applies the animation multiplier to each layer's own base alpha, never to a global HUD alpha. */
    static float layerAlpha(float elapsedSeconds, float visibleSeconds) {
        if (elapsedSeconds < NotificationSpec.ENTER_DURATION_SECONDS) {
            return 0.28f + 0.72f * easeOutCubic(
                    elapsedSeconds / NotificationSpec.ENTER_DURATION_SECONDS);
        }
        if (elapsedSeconds < visibleSeconds) return 1f;
        return 1f - easeInCubic((elapsedSeconds - visibleSeconds)
                / NotificationSpec.EXIT_DURATION_SECONDS);
    }

    static float progressRemaining(float elapsedSeconds) {
        return clamp01(1f - Math.max(0f, elapsedSeconds
                - NotificationSpec.PROGRESS_DELAY_SECONDS)
                / NotificationSpec.PROGRESS_DURATION_SECONDS);
    }

    static float advanceStackOffset(float previous, float target, float deltaSeconds) {
        float amount = 1f - (float) Math.exp(-Math.max(0f, deltaSeconds)
                * NotificationSpec.STACK_RESPONSE_PER_SECOND);
        float value = previous + (target - previous) * amount;
        return Math.abs(value - target) < 0.1f ? target : value;
    }

    private static float easeOutCubic(float value) {
        float progress = clamp01(value) - 1f;
        return 1f + progress * progress * progress;
    }

    private static float easeInCubic(float value) {
        float progress = clamp01(value);
        return progress * progress * progress;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
