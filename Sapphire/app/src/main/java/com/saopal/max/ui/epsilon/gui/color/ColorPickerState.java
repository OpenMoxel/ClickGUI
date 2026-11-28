/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.color;

import android.graphics.Color;

/**
 * Shared HSV state for Canvas color controls. Hue is always stored as a normalized 0–1 fraction;
 * Android's 0–360 degree representation only exists at the Color API boundary.
 */
public final class ColorPickerState {
    private static final float ACHROMATIC_EPSILON = 0.0001f;

    private float hue;
    private float saturation;
    private float brightness;
    private int alpha = 255;
    private final float[] androidHsv = new float[3];

    public void syncFromColor(int color) {
        Color.RGBToHSV(Color.red(color), Color.green(color), Color.blue(color), androidHsv);
        androidHsv[0] /= 360f;
        syncFromNormalizedHsv(androidHsv[0], androidHsv[1], androidHsv[2], Color.alpha(color));
    }

    /** Package-visible for deterministic unit tests without an Android color runtime. */
    void syncFromNormalizedHsv(float normalizedHue, float saturation, float brightness, int alpha) {
        this.saturation = clamp01(saturation);
        this.brightness = clamp01(brightness);
        this.alpha = clampAlpha(alpha);
        // RGB cannot encode hue when saturation is zero. Preserve the last user-selected hue.
        if (this.saturation > ACHROMATIC_EPSILON) {
            this.hue = clamp01(normalizedHue);
        }
    }

    public float getHue() {
        return hue;
    }

    public float getSaturation() {
        return saturation;
    }

    public float getBrightness() {
        return brightness;
    }

    public void setHue(float hue) {
        this.hue = clamp01(hue);
    }

    public void setSaturation(float saturation) {
        this.saturation = clamp01(saturation);
    }

    public void setBrightness(float brightness) {
        this.brightness = clamp01(brightness);
    }

    public int toColor() {
        int rgb = toColor(hue, saturation, brightness);
        return Color.argb(alpha, Color.red(rgb), Color.green(rgb), Color.blue(rgb));
    }

    public static int toColor(float normalizedHue, float saturation, float brightness) {
        return Color.HSVToColor(new float[] {
                clamp01(normalizedHue) * 360f,
                clamp01(saturation),
                clamp01(brightness)
        });
    }

    static float normalizeHueDegrees(float hueDegrees) {
        return clamp01(hueDegrees / 360f);
    }

    static float hueDegrees(float normalizedHue) {
        return clamp01(normalizedHue) * 360f;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static int clampAlpha(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
