package com.mcpixel.pro.model;

public class SliderSetting extends Setting<Float> {

    private final float min;
    private final float max;
    private final float step;

    public SliderSetting(String name, String displayName, float defaultValue,
                         float min, float max, float step) {
        super(name, displayName, defaultValue);
        this.min = Math.min(min, max);
        this.max = Math.max(min, max);
        this.step = step <= 0.0f ? 0.01f : step;
        setValueSilently(defaultValue);
    }

    /** 与 ClickGUI 一致的数值文本：按 step 精度显示整数 / 1 位 / 2 位小数。 */
    public String getDisplayValue() {
        float value = getValue();
        if (step >= 1.0f) return Integer.toString(Math.round(value));
        if (step >= 0.1f) return String.format("%.1f", value);
        return String.format("%.2f", value);
    }

    public float getRatio() {
        float range = max - min;
        if (range <= 0.0f) return 0.0f;
        return (getValue() - min) / range;
    }

    public void setFromRatio(float ratio) {
        float clampedRatio = clamp(ratio, 0.0f, 1.0f);
        setValue(min + (max - min) * clampedRatio);
    }

    @Override
    protected Float sanitizeValue(Float value) {
        float safe = value == null ? min : value;
        float clamped = clamp(safe, min, max);
        float snapped = Math.round((clamped - min) / step) * step + min;
        return clamp(snapped, min, max);
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
