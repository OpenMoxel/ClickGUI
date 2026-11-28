package com.mcpixel.pro.model;

public class BoolSetting extends Setting<Boolean> {

    public BoolSetting(String name, String displayName, boolean defaultValue) {
        super(name, displayName, defaultValue);
    }

    public void toggle() {
        setValue(!getValue());
    }
}
