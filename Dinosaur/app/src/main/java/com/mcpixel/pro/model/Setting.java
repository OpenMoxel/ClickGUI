package com.mcpixel.pro.model;

public abstract class Setting<T> {

    public interface ChangeListener<T> {
        void onValueChanged(Setting<T> setting, T oldValue, T newValue);
    }

    private final String displayName;
    private T value;
    private ChangeListener<T> changeListener;

    protected Setting(String name, String displayName, T defaultValue) {
        this.displayName = displayName == null || displayName.isEmpty() ? name : displayName;
        this.value = defaultValue;
    }

    public String getDisplayName() { return displayName; }

    public T getValue() { return value; }

    public void setValue(T value) {
        T oldValue = this.value;
        T newValue = sanitizeValue(value);
        this.value = newValue;
        if (changeListener != null && !java.util.Objects.equals(oldValue, newValue)) {
            changeListener.onValueChanged(this, oldValue, newValue);
        }
    }

    public void setValueSilently(T value) {
        this.value = sanitizeValue(value);
    }

    public void setChangeListener(ChangeListener<T> listener) {
        this.changeListener = listener;
    }

    protected T sanitizeValue(T value) { return value; }
}
