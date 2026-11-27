package com.fabric.air;

import android.content.SharedPreferences;

import java.util.List;
import java.util.Locale;

/**
 * A UI-only adjustable value for a module. These values deliberately do not bind to a game,
 * network client, or external service.
 */
public final class ModuleSetting {

    public enum Type {
        BOOLEAN,
        SLIDER,
        ENUM,
        COLOR,
        TEXT,
        ACTION
    }

    private final String key;
    private final String label;
    private final Type type;
    private final float minimum;
    private final float maximum;
    private final float step;
    private final String[] options;
    private final int[] colorOptions;
    private final boolean sensitive;
    private final boolean persistent;

    private boolean booleanValue;
    private float sliderValue;
    private String sliderDisplayValue;
    private int selectedOption;
    private int colorValue;
    private String textValue;
    private long actionGeneration;

    // Captured at construction so a module panel can be restored to its authored defaults.
    private boolean defaultBooleanValue;
    private float defaultSliderValue;
    private String defaultSliderDisplayValue;
    private int defaultSelectedOption;
    private int defaultColorValue;
    private String defaultTextValue;

    // Optional visibility gate: this setting is only shown when the sibling enum setting
    // identified by visibleWhenKey has its selected option equal to visibleWhenOption.
    private String visibleWhenKey;
    private int visibleWhenOption = -1;

    private ModuleSetting(
            String key,
            String label,
            Type type,
            float minimum,
            float maximum,
            float step,
            String[] options,
            int[] colorOptions,
            boolean sensitive,
            boolean persistent) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        this.options = options == null ? new String[0] : options;
        this.colorOptions = colorOptions == null ? new int[0] : colorOptions;
        this.sensitive = sensitive;
        this.persistent = persistent;
    }

    static ModuleSetting bool(String key, String label, boolean defaultValue) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.BOOLEAN,
                0f, 1f, 1f, null, null, false, true);
        setting.booleanValue = defaultValue;
        setting.defaultBooleanValue = defaultValue;
        return setting;
    }

    static ModuleSetting slider(String key, String label, float minimum, float maximum,
                                float step, float defaultValue) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.SLIDER,
                minimum, maximum, Math.max(0.0001f, step), null, null, false, true);
        setting.setSliderValue(defaultValue);
        setting.defaultSliderValue = setting.sliderValue;
        setting.defaultSliderDisplayValue = setting.sliderDisplayValue;
        return setting;
    }

    static ModuleSetting choice(String key, String label, int defaultIndex, String... options) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.ENUM,
                0f, 0f, 0f, options, null, false, true);
        setting.selectedOption = setting.clampOption(defaultIndex);
        setting.defaultSelectedOption = setting.selectedOption;
        return setting;
    }

    static ModuleSetting color(String key, String label, int defaultColor, int... colorOptions) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.COLOR,
                0f, 0f, 0f, null, colorOptions, false, true);
        setting.colorValue = defaultColor;
        setting.defaultColorValue = defaultColor;
        return setting;
    }

    static ModuleSetting text(String key, String label, String defaultValue) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.TEXT,
                0f, 0f, 0f, null, null, false, true);
        setting.textValue = defaultValue == null ? "" : defaultValue;
        setting.defaultTextValue = setting.textValue;
        return setting;
    }

    static ModuleSetting sensitiveText(String key, String label) {
        ModuleSetting setting = new ModuleSetting(key, label, Type.TEXT,
                0f, 0f, 0f, null, null, true, false);
        setting.textValue = "";
        setting.defaultTextValue = "";
        return setting;
    }

    static ModuleSetting action(String key, String label) {
        return new ModuleSetting(key, label, Type.ACTION,
                0f, 0f, 0f, null, null, false, false);
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public Type getType() {
        return type;
    }

    public boolean getBooleanValue() {
        return booleanValue;
    }

    public float getMinimum() {
        return minimum;
    }

    public float getMaximum() {
        return maximum;
    }

    public float getSliderValue() {
        return sliderValue;
    }

    public float getSliderProgress() {
        if (maximum <= minimum) {
            return 0f;
        }
        return clamp((sliderValue - minimum) / (maximum - minimum), 0f, 1f);
    }

    public String[] getOptions() {
        return options;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public int[] getColorOptions() {
        return colorOptions;
    }

    public int getColorValue() {
        return colorValue;
    }

    public String getTextValue() {
        return textValue == null ? "" : textValue;
    }

    /** Shows this setting only when {@code key}'s enum selection equals {@code option}. */
    ModuleSetting visibleWhen(String key, int option) {
        visibleWhenKey = key;
        visibleWhenOption = option;
        return this;
    }

    boolean isVisible(List<ModuleSetting> siblings) {
        if (visibleWhenKey == null || siblings == null) {
            return true;
        }
        for (ModuleSetting other : siblings) {
            if (visibleWhenKey.equals(other.key)) {
                return other.type == Type.ENUM && other.selectedOption == visibleWhenOption;
            }
        }
        return true;
    }

    public boolean isSensitive() {
        return sensitive;
    }

    public long getActionGeneration() {
        return actionGeneration;
    }

    public String getDisplayValue() {
        switch (type) {
            case BOOLEAN:
                return booleanValue ? "On" : "Off";
            case SLIDER:
                return getSliderDisplayValue();
            case ENUM:
                return options.length == 0 ? "" : options[selectedOption];
            case COLOR:
                return String.format(Locale.US, "#%06X", colorValue & 0x00FFFFFF);
            case TEXT:
                if (getTextValue().isEmpty()) {
                    return "Tap to enter";
                }
                return sensitive ? "••••••" : getTextValue();
            case ACTION:
                return actionGeneration == 0L ? "Run" : "Applied";
            default:
                return "";
        }
    }

    void toggleBoolean() {
        booleanValue = !booleanValue;
    }

    void setSliderValue(float value) {
        float quantizedValue = quantize(value);
        if (Float.compare(sliderValue, quantizedValue) == 0 && sliderDisplayValue != null) {
            return;
        }
        sliderValue = quantizedValue;
        sliderDisplayValue = formatSliderValue(quantizedValue);
    }

    void setSelectedOption(int option) {
        selectedOption = clampOption(option);
    }

    void setColorValue(int color) {
        colorValue = color;
    }

    void setTextValue(String value) {
        textValue = value == null ? "" : value.trim();
    }

    void triggerAction() {
        actionGeneration++;
    }

    /** Restores this value to the default it was authored with. */
    void resetToDefault() {
        switch (type) {
            case BOOLEAN:
                booleanValue = defaultBooleanValue;
                break;
            case SLIDER:
                sliderValue = defaultSliderValue;
                sliderDisplayValue = defaultSliderDisplayValue;
                break;
            case ENUM:
                selectedOption = defaultSelectedOption;
                break;
            case COLOR:
                colorValue = defaultColorValue;
                break;
            case TEXT:
                textValue = defaultTextValue;
                break;
            default:
                break;
        }
    }

    void restore(SharedPreferences preferences, String storageKey) {
        if (!persistent || !preferences.contains(storageKey)) {
            return;
        }
        switch (type) {
            case BOOLEAN:
                booleanValue = preferences.getBoolean(storageKey, booleanValue);
                break;
            case SLIDER:
                setSliderValue(preferences.getFloat(storageKey, sliderValue));
                break;
            case ENUM:
                selectedOption = clampOption(preferences.getInt(storageKey, selectedOption));
                break;
            case COLOR:
                colorValue = preferences.getInt(storageKey, colorValue);
                break;
            case TEXT:
                String restoredText = preferences.getString(storageKey, getTextValue());
                textValue = restoredText == null ? "" : restoredText;
                break;
            case ACTION:
                break;
            default:
                break;
        }
    }

    void persist(SharedPreferences.Editor editor, String storageKey) {
        if (!persistent) {
            return;
        }
        switch (type) {
            case BOOLEAN:
                editor.putBoolean(storageKey, booleanValue);
                break;
            case SLIDER:
                editor.putFloat(storageKey, sliderValue);
                break;
            case ENUM:
                editor.putInt(storageKey, selectedOption);
                break;
            case COLOR:
                editor.putInt(storageKey, colorValue);
                break;
            case TEXT:
                editor.putString(storageKey, getTextValue());
                break;
            case ACTION:
                break;
            default:
                break;
        }
    }

    private float quantize(float value) {
        float clamped = clamp(value, minimum, maximum);
        float stepped = Math.round((clamped - minimum) / step) * step + minimum;
        return clamp(stepped, minimum, maximum);
    }

    private String getSliderDisplayValue() {
        if (sliderDisplayValue == null) {
            sliderDisplayValue = formatSliderValue(sliderValue);
        }
        return sliderDisplayValue;
    }

    private String formatSliderValue(float value) {
        if (step >= 1f) {
            return Integer.toString(Math.round(value));
        }
        int scaled = Math.round(value * 10f);
        int magnitude = Math.abs(scaled);
        return (scaled < 0 ? "-" : "") + (magnitude / 10) + "." + (magnitude % 10);
    }

    private int clampOption(int option) {
        if (options.length == 0) {
            return 0;
        }
        return Math.max(0, Math.min(options.length - 1, option));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
