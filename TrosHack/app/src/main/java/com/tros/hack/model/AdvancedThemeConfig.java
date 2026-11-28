/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

/** Immutable configuration for the advanced theme branch only. */
public final class AdvancedThemeConfig {
    public static final int DEFAULT_PALETTE_INDEX = 1;
    public static final float DEFAULT_BACKGROUND_ALPHA = 0.55f;
    public static final float DEFAULT_BACKGROUND_BLEND = 7f;
    public static final float DEFAULT_BACKGROUND_OUTLINE = 1.2f;
    public static final float DEFAULT_BACKGROUND_GLOW = 0.25f;

    private final boolean enabled;
    private final int colorModeIndex;
    private final float backgroundAlpha;
    private final float backgroundBlend;
    private final float backgroundOutline;
    private final float backgroundGlow;

    public AdvancedThemeConfig(boolean enabled, int colorModeIndex,
                               float backgroundAlpha, float backgroundBlend,
                               float backgroundOutline, float backgroundGlow) {
        this.enabled = enabled;
        this.colorModeIndex = colorModeIndex >= 1 && colorModeIndex <= 50
                ? colorModeIndex : DEFAULT_PALETTE_INDEX;
        this.backgroundAlpha = clamp(backgroundAlpha, 0f, 1f);
        this.backgroundBlend = clamp(backgroundBlend, 0f, 10f);
        this.backgroundOutline = clamp(backgroundOutline, 0f, 3f);
        this.backgroundGlow = clamp(backgroundGlow, 0f, 1f);
    }

    public static AdvancedThemeConfig defaults() {
        return new AdvancedThemeConfig(false, DEFAULT_PALETTE_INDEX, DEFAULT_BACKGROUND_ALPHA,
                DEFAULT_BACKGROUND_BLEND, DEFAULT_BACKGROUND_OUTLINE, DEFAULT_BACKGROUND_GLOW);
    }

    public boolean isEnabled() { return enabled; }
    public int getColorModeIndex() { return colorModeIndex; }
    public float getBackgroundAlpha() { return backgroundAlpha; }
    public float getBackgroundBlend() { return backgroundBlend; }
    public float getBackgroundOutline() { return backgroundOutline; }
    public float getBackgroundGlow() { return backgroundGlow; }
    /** Five fixed positions make palette-to-palette crossfades allocation-free per frame. */
    public int[] createClosedGradientColors() {
        AdvancedPalette palette = AdvancedPaletteRegistry.get(colorModeIndex);
        int count = palette.size();
        return new int[]{palette.colorAt(0), palette.colorAt(count / 3),
                palette.colorAt((count * 2) / 3), palette.colorAt(count - 1), palette.colorAt(0)};
    }

    public static int interpolateArgb(int from, int to, float amount) {
        float value = clamp(amount, 0f, 1f);
        int a = Math.round(channel(from, 24) + (channel(to, 24) - channel(from, 24)) * value);
        int r = Math.round(channel(from, 16) + (channel(to, 16) - channel(from, 16)) * value);
        int g = Math.round(channel(from, 8) + (channel(to, 8) - channel(from, 8)) * value);
        int b = Math.round(channel(from, 0) + (channel(to, 0) - channel(from, 0)) * value);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int channel(int color, int shift) { return (color >>> shift) & 0xFF; }

    private static float clamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
