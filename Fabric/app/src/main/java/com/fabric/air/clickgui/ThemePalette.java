package com.fabric.air;

import android.graphics.Color;

/** Immutable render tokens. The state object is the only place that creates palettes. */
public final class ThemePalette {

    public final int root;
    public final int sidebar;
    public final int panelShadow;
    public final int cardBody;
    public final int input;
    public final int text;
    public final int mutedText;
    public final int disabledModuleStrip;
    public final int accent;
    public final int selectedBackground;
    public final int categoryBar;
    public final int categorySelected;
    public final int categoryIndicator;
    public final int controlTrack;
    public final int inactiveTrack;
    public final int controlThumb;
    public final int divider;
    public final int pressOverlay;

    public ThemePalette(
            int root,
            int sidebar,
            int panelShadow,
            int cardBody,
            int input,
            int text,
            int mutedText,
            int disabledModuleStrip,
            int accent,
            int selectedBackground,
            int categoryBar,
            int categorySelected,
            int categoryIndicator,
            int controlTrack,
            int inactiveTrack,
            int controlThumb,
            int divider,
            int pressOverlay) {
        this.root = root;
        this.sidebar = sidebar;
        this.panelShadow = panelShadow;
        this.cardBody = cardBody;
        this.input = input;
        this.text = text;
        this.mutedText = mutedText;
        this.disabledModuleStrip = disabledModuleStrip;
        this.accent = accent;
        this.selectedBackground = selectedBackground;
        this.categoryBar = categoryBar;
        this.categorySelected = categorySelected;
        this.categoryIndicator = categoryIndicator;
        this.controlTrack = controlTrack;
        this.inactiveTrack = inactiveTrack;
        this.controlThumb = controlThumb;
        this.divider = divider;
        this.pressOverlay = pressOverlay;
    }

    public static ThemePalette create(float hue, boolean dark) {
        float safeHue = ((hue % 360f) + 360f) % 360f;
        int accent = Color.HSVToColor(new float[]{safeHue, dark ? 0.31f : 0.34f, dark ? 0.84f : 0.99f});
        int selected = Color.HSVToColor(new float[]{safeHue, dark ? 0.94f : 0.25f, dark ? 0.33f : 0.98f});
        int categorySelected = Color.HSVToColor(new float[]{safeHue,
                dark ? 0.29f : 0.16f, dark ? 0.30f : 0.99f});
        int categoryIndicator = Color.HSVToColor(new float[]{safeHue,
                dark ? 0.49f : 0.38f, dark ? 0.92f : 0.82f});
        int controlTrack = Color.HSVToColor(new float[]{safeHue, dark ? 0.55f : 0.45f, dark ? 0.41f : 0.55f});
        if (dark) {
            return new ThemePalette(
                    Color.rgb(17, 19, 20),
                    Color.rgb(28, 31, 32),
                    Color.argb(56, 0, 0, 0),
                    Color.rgb(28, 31, 32),
                    Color.rgb(25, 27, 29),
                    Color.rgb(244, 247, 248),
                    Color.rgb(172, 181, 184),
                    Color.rgb(95, 97, 98),
                    accent,
                    selected,
                    Color.rgb(31, 34, 36),
                    categorySelected,
                    categoryIndicator,
                    controlTrack,
                    Color.rgb(74, 78, 80),
                    Color.rgb(255, 253, 255),
                    Color.rgb(51, 55, 57),
                    Color.argb(44, 255, 255, 255));
        }
        return new ThemePalette(
                Color.rgb(248, 250, 255),
                Color.rgb(237, 239, 245),
                Color.argb(40, 11, 20, 34),
                Color.rgb(242, 246, 250),
                Color.rgb(242, 246, 250),
                Color.rgb(40, 47, 57),
                Color.rgb(106, 116, 129),
                Color.rgb(237, 239, 245),
                accent,
                selected,
                Color.rgb(241, 244, 249),
                categorySelected,
                categoryIndicator,
                controlTrack,
                Color.rgb(211, 216, 224),
                Color.WHITE,
                Color.rgb(226, 230, 236),
                Color.argb(28, 24, 34, 48));
    }

    public static ThemePalette lerp(ThemePalette from, ThemePalette to, float amount) {
        float t = clamp(amount);
        return new ThemePalette(
                colorLerp(from.root, to.root, t),
                colorLerp(from.sidebar, to.sidebar, t),
                colorLerp(from.panelShadow, to.panelShadow, t),
                colorLerp(from.cardBody, to.cardBody, t),
                colorLerp(from.input, to.input, t),
                colorLerp(from.text, to.text, t),
                colorLerp(from.mutedText, to.mutedText, t),
                colorLerp(from.disabledModuleStrip, to.disabledModuleStrip, t),
                colorLerp(from.accent, to.accent, t),
                colorLerp(from.selectedBackground, to.selectedBackground, t),
                colorLerp(from.categoryBar, to.categoryBar, t),
                colorLerp(from.categorySelected, to.categorySelected, t),
                colorLerp(from.categoryIndicator, to.categoryIndicator, t),
                colorLerp(from.controlTrack, to.controlTrack, t),
                colorLerp(from.inactiveTrack, to.inactiveTrack, t),
                colorLerp(from.controlThumb, to.controlThumb, t),
                colorLerp(from.divider, to.divider, t),
                colorLerp(from.pressOverlay, to.pressOverlay, t));
    }

    public static int colorLerp(int from, int to, float amount) {
        float t = clamp(amount);
        return Color.argb(
                Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t),
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t));
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
