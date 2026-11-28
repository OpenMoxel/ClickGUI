package com.mcpixel.pro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Multi-mode selection setting (e.g. KillAura target mode: 全部目标 / 玩家 / 实体).
 *
 * <p>Holds an immutable list of mode names plus the currently selected mode.
 * The current mode is guaranteed to always be one of {@code modes}; invalid
 * values are sanitized back to the first mode. Rendering is done by the
 * ClickGUI {@code ModeWidget} — this class only manages the data.
 */
public class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(String name, String displayName, String defaultMode, List<String> modes) {
        super(name, displayName, defaultMode);
        List<String> safe = modes == null || modes.isEmpty()
                ? Collections.singletonList(defaultMode == null ? "" : defaultMode)
                : new ArrayList<>(modes);
        this.modes = Collections.unmodifiableList(safe);
        setValueSilently(defaultMode);
    }

    public List<String> getModes() { return modes; }

    public int getSelectedIndex() {
        int index = modes.indexOf(getValue());
        return index < 0 ? 0 : index;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < modes.size()) {
            setValue(modes.get(index));
        }
    }

    @Override
    protected String sanitizeValue(String value) {
        return modes.contains(value) ? value : modes.get(0);
    }
}
