/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import java.util.HashMap;
import java.util.Map;

public final class OverlayAnimationState {
    private static final float EPSILON = 0.001f;
    private final Map<String, Float> values = new HashMap<>();
    private boolean active;

    public void beginFrame() {
        active = false;
    }

    public float animate(String key, float target, float speed, float deltaSeconds) {
        float current = values.containsKey(key) ? values.get(key) : 0f;
        float factor = Math.max(0f, Math.min(1f, deltaSeconds * speed));
        float next = current + (target - current) * factor;
        if (Math.abs(next - target) < EPSILON) {
            next = target;
        } else {
            active = true;
        }
        values.put(key, next);
        return next;
    }

    public void reset() {
        values.clear();
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public float getValue(String key) {
        Float value = values.get(key);
        return value == null ? 0f : value;
    }
}

