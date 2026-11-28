package com.mcpixel.pro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EnumSetting extends Setting<String> {

    private final List<String> values;

    public EnumSetting(String name, String displayName, String defaultValue, List<String> values) {
        super(name, displayName, defaultValue);
        this.values = values == null ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(values));
        setValueSilently(defaultValue);
    }

    public int getSelectedIndex() { return values.indexOf(getValue()); }

    @Override
    protected String sanitizeValue(String value) {
        if (values.isEmpty()) return value == null ? "" : value;
        return values.contains(value) ? value : values.get(0);
    }
}
