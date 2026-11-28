package com.mcpixel.pro.theme;

import android.graphics.Color;

/**
 * Dinosaur theme system — dark mode only, matching the existing UI style.
 */
public final class DinosaurTheme {

    private DinosaurTheme() {
    }

    // ---- dimensions (dp) ----
    public static final float SETTING_HEIGHT = 16.0f;
    public static final float SETTING_PADDING_X = 6.0f;
    public static final float SETTING_TEXT_SIZE_SP = 10.0f;
    public static final float SLIDER_HEIGHT = 5.0f;
    public static final float INPUT_HEIGHT = 16.0f;
    public static final float INPUT_RADIUS = 5.0f;

    // ---- animation durations ----
    public static final long ANIM_TOGGLE = 180L;
    public static final long ANIM_HOVER = 120L;

    // ---- dark-theme color palette ----
    private static final int D_SURFACE_CONTAINER_HIGHEST = Color.argb(160, 40, 40, 40);
    private static final int D_OUTLINE = Color.argb(180, 120, 122, 130);
    private static final int D_PRIMARY = Color.argb(255, 193, 193, 193);
    private static final int D_ON_PRIMARY = Color.argb(255, 20, 20, 31);
    private static final int D_TEXT_PRIMARY = Color.argb(255, 255, 255, 255);
    private static final int D_TEXT_SECONDARY = Color.argb(255, 193, 193, 193);
    private static final int D_TEXT_MUTED = Color.argb(255, 140, 144, 158);

    // ---- public colour constants ----
    public static final int TEXT_PRIMARY = D_TEXT_PRIMARY;

    // ---- component-specific colour helpers ----
    public static int settingLabel() {
        return D_TEXT_SECONDARY;
    }

    public static int settingLabelMuted() {
        return D_TEXT_MUTED;
    }

    public static int sliderTrack() {
        return D_SURFACE_CONTAINER_HIGHEST;
    }

    public static int sliderActive() {
        return D_PRIMARY;
    }

    public static int modeSegment() {
        return D_SURFACE_CONTAINER_HIGHEST;
    }

    public static int modeHighlight() {
        return D_TEXT_PRIMARY;
    }

    public static int modeTextSelected() {
        return D_ON_PRIMARY;
    }

    public static int modeTextNormal() {
        return D_TEXT_SECONDARY;
    }

    public static int switchTrack(float toggleProgress) {
        return lerp(D_SURFACE_CONTAINER_HIGHEST, D_PRIMARY, toggleProgress);
    }

    public static int switchKnob(float toggleProgress) {
        return lerp(D_OUTLINE, D_ON_PRIMARY, toggleProgress);
    }

    public static int stateLayer(int color, float progress, int maxAlpha) {
        return withAlpha(color, Math.round(clamp01(progress) * clamp255(maxAlpha)));
    }

    // ---- utility ----
    public static int withAlpha(int color, int alpha) {
        return Color.argb(clamp255(alpha), Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int lerp(int startColor, int endColor, float amount) {
        float t = clamp01(amount);
        int a = Math.round(Color.alpha(startColor) + (Color.alpha(endColor) - Color.alpha(startColor)) * t);
        int r = Math.round(Color.red(startColor) + (Color.red(endColor) - Color.red(startColor)) * t);
        int g = Math.round(Color.green(startColor) + (Color.green(endColor) - Color.green(startColor)) * t);
        int b = Math.round(Color.blue(startColor) + (Color.blue(endColor) - Color.blue(startColor)) * t);
        return Color.argb(a, r, g, b);
    }

    private static float clamp01(float value) {
        if (value < 0.0f) return 0.0f;
        if (value > 1.0f) return 1.0f;
        return value;
    }

    private static int clamp255(int value) {
        if (value < 0) return 0;
        if (value > 255) return 255;
        return value;
    }
}
