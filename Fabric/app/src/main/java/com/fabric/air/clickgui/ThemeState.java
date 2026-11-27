package com.fabric.air;

/** Holds the single palette source for the entire UI-only ClickGUI. */
public final class ThemeState {

    private float hue;
    private boolean dark;
    private boolean blurEnabled;
    private float blurIntensity;
    private ThemePalette stablePalette;
    private ThemePalette transitionFrom;
    private ThemePalette transitionTo;
    private long transitionStartMs;
    private boolean transitionActive;

    public ThemeState(float hue, boolean dark, boolean blurEnabled, float blurIntensity) {
        this.hue = normalizeHue(hue);
        this.dark = dark;
        this.blurEnabled = blurEnabled;
        this.blurIntensity = clamp(blurIntensity);
        this.stablePalette = ThemePalette.create(this.hue, this.dark);
        this.transitionFrom = stablePalette;
        this.transitionTo = stablePalette;
    }

    public float getHue() {
        return hue;
    }

    public boolean isDark() {
        return dark;
    }

    public boolean isBlurEnabled() {
        return blurEnabled;
    }

    public float getBlurIntensity() {
        return blurIntensity;
    }

    public void setHue(float hue, long nowMs, boolean animate) {
        this.hue = normalizeHue(hue);
        beginPaletteTransition(ThemePalette.create(this.hue, dark), nowMs, animate);
    }

    public void setDark(boolean dark, long nowMs, boolean animate) {
        if (this.dark == dark) {
            return;
        }
        this.dark = dark;
        beginPaletteTransition(ThemePalette.create(hue, dark), nowMs, animate);
    }

    public void setBlurEnabled(boolean blurEnabled) {
        this.blurEnabled = blurEnabled;
    }

    public void setBlurIntensity(float blurIntensity) {
        this.blurIntensity = clamp(blurIntensity);
    }

    /** Re-reads all theme values without animation; used after an external config import. */
    public void reload(float hue, boolean dark, boolean blurEnabled, float blurIntensity) {
        this.hue = normalizeHue(hue);
        this.dark = dark;
        this.blurEnabled = blurEnabled;
        this.blurIntensity = clamp(blurIntensity);
        this.stablePalette = ThemePalette.create(this.hue, this.dark);
        this.transitionFrom = stablePalette;
        this.transitionTo = stablePalette;
        this.transitionActive = false;
    }

    public ThemePalette paletteAt(long nowMs) {
        if (!transitionActive) {
            return stablePalette;
        }
        float amount = (nowMs - transitionStartMs) / (float) ReferenceMetrics.THEME_TRANSITION_MS;
        if (amount >= 1f) {
            stablePalette = transitionTo;
            transitionActive = false;
            return stablePalette;
        }
        return ThemePalette.lerp(transitionFrom, transitionTo, easeOut(amount));
    }

    public boolean isAnimating(long nowMs) {
        return transitionActive && nowMs - transitionStartMs < ReferenceMetrics.THEME_TRANSITION_MS;
    }

    private void beginPaletteTransition(ThemePalette target, long nowMs, boolean animate) {
        ThemePalette current = paletteAt(nowMs);
        transitionFrom = current;
        transitionTo = target;
        stablePalette = target;
        transitionStartMs = nowMs;
        transitionActive = animate;
        if (!animate) {
            transitionFrom = target;
        }
    }

    private static float normalizeHue(float hue) {
        float normalized = hue % 360f;
        return normalized < 0f ? normalized + 360f : normalized;
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float easeOut(float amount) {
        float inverted = 1f - Math.max(0f, Math.min(1f, amount));
        return 1f - inverted * inverted * inverted;
    }
}
