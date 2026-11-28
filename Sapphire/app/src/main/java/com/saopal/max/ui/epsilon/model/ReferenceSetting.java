/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 仅承载 reference 设置控件所需的 UI 状态，不包含 Minecraft 业务实现。 */
public final class ReferenceSetting {
    public enum Type { BOOL, INT, DOUBLE, ENUM, STRING, KEYBIND, COLOR }

    public final String name;
    public String key;
    public final Type type;
    public Object value;
    private final Object defaultValue;
    public final float min;
    public final float max;
    public final float step;
    public final List<String> options;
    public boolean visible = true;
    public boolean expanded;

    private ReferenceSetting(String name, Type type, Object value, float min, float max,
                             float step, List<String> options) {
        this.name = name;
        this.key = name;
        this.type = type;
        this.value = value;
        this.defaultValue = value;
        this.min = min;
        this.max = max;
        this.step = step;
        this.options = options;
    }

    /** Restores the value declared by the catalog while keeping this setting object alive. */
    public void resetToDefault() {
        value = defaultValue;
        visible = true;
        expanded = false;
    }

    public static ReferenceSetting bool(String name, boolean value) {
        return new ReferenceSetting(name, Type.BOOL, value, 0, 1, 1, Collections.emptyList());
    }

    public static ReferenceSetting integer(String name, int value, int min, int max, int step) {
        return new ReferenceSetting(name, Type.INT, value, min, max, step, Collections.emptyList());
    }

    public static ReferenceSetting decimal(String name, double value, double min, double max, double step) {
        return new ReferenceSetting(name, Type.DOUBLE, value, (float) min, (float) max, (float) step,
                Collections.emptyList());
    }

    public static ReferenceSetting enumeration(String name, String value, String... options) {
        return new ReferenceSetting(name, Type.ENUM, value, 0, 0, 0, Arrays.asList(options));
    }

    public static ReferenceSetting color(String name, int argb) {
        return new ReferenceSetting(name, Type.COLOR, argb, 0, 0, 0, Collections.emptyList());
    }

    public static ReferenceSetting string(String name, String value) {
        return new ReferenceSetting(name, Type.STRING, value, 0, 0, 0, Collections.emptyList());
    }

    public ReferenceSetting withKey(String key) {
        this.key = key;
        return this;
    }
}
