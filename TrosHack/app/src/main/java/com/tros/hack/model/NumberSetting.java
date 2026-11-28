/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

public class NumberSetting extends SettingModel {
    private final float min;
    private final float max;
    private final int decimals;
    private float value;

    public NumberSetting(String key, String name, float min, float max, float value, int decimals) {
        super(key, name);
        this.min = min;
        this.max = max;
        this.decimals = decimals;
        setValue(value);
    }

    public float getMin() { return min; }
    public float getMax() { return max; }
    public int getDecimals() { return decimals; }
    public float getValue() { return value; }

    public void setValue(float value) {
        float factor = (float) Math.pow(10, decimals);
        this.value = Math.round(Math.max(min, Math.min(max, value)) * factor) / factor;
    }

    public String getDisplayValue() {
        return decimals == 0 ? Integer.toString(Math.round(value))
                : String.format(java.util.Locale.US, "%." + decimals + "f", value);
    }
}
