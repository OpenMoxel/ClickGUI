package com.mcpixel.pro.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Simplified Module — only the parts needed by ArrayList HUD.
 */
public class Module {

    public interface EnabledStateListener {
        void onEnabledStateChanged(Module module, boolean enabled);
    }

    private final String name;
    private final String displayName;
    private boolean enabled;
    private boolean visibleInArrayList = true;
    private String displayText = "";
    private final List<EnabledStateListener> enabledStateListeners = new ArrayList<>();

    public Module(String name, String displayName) {
        this.name = name;
        this.displayName = displayName != null && !displayName.isEmpty() ? displayName : name;
    }

    public String getName() { return name; }
    public String getDisplayName() { return displayName; }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            for (EnabledStateListener l : new ArrayList<>(enabledStateListeners)) {
                l.onEnabledStateChanged(this, enabled);
            }
        }
    }

    public boolean isVisibleInArrayList() { return visibleInArrayList; }

    public void setVisibleInArrayList(boolean visible) { this.visibleInArrayList = visible; }

    public void addEnabledStateListener(EnabledStateListener listener) {
        if (listener != null && !enabledStateListeners.contains(listener)) {
            enabledStateListeners.add(listener);
        }
    }

    public String getSettingDisplayText() { return displayText; }

    public void setDisplayText(String text) { this.displayText = text != null ? text : ""; }
}
