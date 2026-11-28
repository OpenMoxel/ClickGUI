package com.mcpixel.pro.model;

import android.graphics.Color;

public class ColorSetting extends Setting<Integer> {

    public ColorSetting(String name, String displayName, int defaultValue) {
        super(name, displayName, defaultValue);
        setValueSilently(defaultValue);
    }

    @Override
    protected Integer sanitizeValue(Integer value) {
        return value == null ? Color.WHITE : value;
    }
}
