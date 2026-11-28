/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.animation;

/** 与 reference Animation 相同的毫秒动画状态机。 */
public final class Animation {
    public enum Easing {
        EASE_OUT_CUBIC,
        EASE_IN_OUT_CUBIC,
        EASE_OUT_SINE,
        EASE_OUT_BACK,
        EASE_OUT_ELASTIC
    }

    private final Easing easing;
    private final long duration;
    private float startValue;
    private float endValue;
    private float value;
    private long startTime;

    public Animation(Easing easing, long duration, float initialValue) {
        this.easing = easing;
        this.duration = duration;
        this.startValue = initialValue;
        this.endValue = initialValue;
        this.value = initialValue;
        this.startTime = android.os.SystemClock.uptimeMillis();
    }

    public void setStartValue(float startValue) {
        this.startValue = startValue;
        this.endValue = startValue;
        this.value = startValue;
        this.startTime = android.os.SystemClock.uptimeMillis();
    }

    public float run(float target) {
        long now = android.os.SystemClock.uptimeMillis();
        update(now);
        if (Float.compare(target, endValue) != 0) {
            startValue = value;
            endValue = target;
            startTime = now;
        }
        update(now);
        return value;
    }

    public boolean isRunning() {
        return android.os.SystemClock.uptimeMillis() - startTime < duration
                && Math.abs(value - endValue) > 0.0001f;
    }

    private void update(long now) {
        float progress = duration <= 0L ? 1.0f : Math.min(1.0f, (now - startTime) / (float) duration);
        float eased = ease(progress);
        value = startValue + (endValue - startValue) * eased;
        if (progress >= 1.0f) {
            value = endValue;
        }
    }

    private float ease(float progress) {
        switch (easing) {
            case EASE_IN_OUT_CUBIC:
                return progress < 0.5f
                        ? 4.0f * progress * progress * progress
                        : 1.0f - (float) Math.pow(-2.0f * progress + 2.0f, 3.0) / 2.0f;
            case EASE_OUT_SINE:
                return (float) Math.sin(progress * Math.PI * 0.5);
            case EASE_OUT_BACK:
                float c1 = 1.70158f;
                float c3 = c1 + 1.0f;
                float p = progress - 1.0f;
                return 1.0f + c3 * p * p * p + c1 * p * p;
            case EASE_OUT_ELASTIC:
                if (progress == 0.0f || progress == 1.0f) return progress;
                float c4 = (float) (2.0 * Math.PI / 3.0);
                return (float) (Math.pow(2.0, -10.0 * progress)
                        * Math.sin((progress * 10.0 - 0.75) * c4) + 1.0);
            case EASE_OUT_CUBIC:
            default:
                return 1.0f - (float) Math.pow(1.0f - progress, 3.0);
        }
    }
}
