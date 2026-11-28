/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.theme;

import android.graphics.Color;

/** Runtime-selectable Canvas panel tokens; HUD floating controls keep their own palettes. */
public final class MD3Theme {
    public enum PanelTheme { DARK, LIGHT }

    private static PanelTheme currentPanelTheme = PanelTheme.DARK;

    public static int SHADOW = color(0, 0, 0, 96);
    public static int BACKGROUND = color(19, 19, 19, 255);
    public static int SURFACE = color(19, 19, 19, 255);
    public static int SURFACE_DIM = color(19, 19, 19, 255);
    public static int SURFACE_BRIGHT = color(57, 57, 57, 255);
    public static int SURFACE_CONTAINER_LOWEST = color(14, 14, 14, 255);
    public static int SURFACE_CONTAINER_LOW = color(27, 27, 27, 255);
    public static int SURFACE_CONTAINER = color(31, 31, 31, 255);
    public static int SURFACE_CONTAINER_HIGH = color(42, 42, 42, 255);
    public static int SURFACE_CONTAINER_HIGHEST = color(53, 53, 53, 255);
    public static int OUTLINE = color(145, 145, 145, 255);
    public static int OUTLINE_SOFT = color(71, 71, 71, 255);
    public static final int SYSTEM_BLUE = color(0, 122, 255, 255);
    public static final int ON_SYSTEM_BLUE = color(255, 255, 255, 255);
    public static int PRIMARY = color(255, 255, 255, 255);
    public static int ON_PRIMARY = color(27, 27, 27, 255);
    public static int PRIMARY_CONTAINER = color(212, 212, 212, 255);
    public static int ON_PRIMARY_CONTAINER = color(0, 0, 0, 255);
    public static int SECONDARY = color(198, 198, 198, 255);
    public static int ON_SECONDARY = color(27, 27, 27, 255);
    public static int SECONDARY_CONTAINER = color(71, 71, 71, 255);
    public static int ON_SECONDARY_CONTAINER = color(226, 226, 226, 255);
    public static int TERTIARY = color(226, 226, 226, 255);
    public static int ON_TERTIARY = color(27, 27, 27, 255);
    public static int TERTIARY_CONTAINER = color(145, 145, 145, 255);
    public static int ON_TERTIARY_CONTAINER = color(0, 0, 0, 255);
    public static int TEXT_PRIMARY = color(226, 226, 226, 255);
    public static int TEXT_SECONDARY = color(198, 198, 198, 255);
    public static int TEXT_MUTED = color(145, 145, 145, 255);

    public static final float PANEL_RADIUS = 17.0f;
    public static final float SECTION_RADIUS = 13.0f;
    public static final float CARD_RADIUS = 9.0f;
    public static final float PANEL_SHADOW_BLUR = 24.0f;
    public static int PANEL_SHADOW_ALPHA = 96;
    public static final float OUTER_PADDING = 5.0f;
    public static final float SECTION_GAP = 3.0f;
    public static final float INNER_PADDING = 5.0f;
    public static final float ROW_GAP = 3.0f;
    public static final float PANEL_TITLE_INSET = 6.0f;
    public static final float PANEL_VIEWPORT_INSET = 3.0f;
    public static final float ROW_CONTENT_INSET = 5.0f;
    public static final float ROW_TRAILING_INSET = 5.0f;
    public static final float RAIL_COLLAPSED_WIDTH = 42.0f;
    public static final float RAIL_EXPANDED_WIDTH = 120.0f;
    public static final float CONTROL_HEIGHT = 18.0f;
    public static final float CONTROL_RADIUS = 7.0f;
    public static final float COMPACT_CHIP_HEIGHT = 16.0f;
    public static final float SWITCH_WIDTH = 26.0f;
    public static final float SWITCH_HEIGHT = 16.0f;
    public static final float SWITCH_HANDLE_SIZE_OFF = 8.0f;
    public static final float SWITCH_HANDLE_SIZE_ON = 12.0f;
    public static final float SWITCH_HANDLE_INSET_OFF = 4.0f;
    public static final float SWITCH_HANDLE_INSET_ON = 2.0f;
    public static final float SWITCH_STATE_LAYER_SIZE = 20.0f;

    private MD3Theme() {
    }

    /** Applies the persisted panel presentation. Unknown legacy values fall back to Dark. */
    public static void applyPanelTheme(String value) {
        applyPanelTheme("Light".equals(value) ? PanelTheme.LIGHT : PanelTheme.DARK);
    }

    public static void applyPanelTheme(PanelTheme theme) {
        PanelTheme resolvedTheme = theme == null ? PanelTheme.DARK : theme;
        if (currentPanelTheme == resolvedTheme) return;
        currentPanelTheme = resolvedTheme;
        if (resolvedTheme == PanelTheme.LIGHT) {
            applyLightPalette();
        } else {
            applyDarkPalette();
        }
    }

    private static void applyDarkPalette() {
        SHADOW = color(0, 0, 0, 96);
        BACKGROUND = color(19, 19, 19, 255);
        SURFACE = color(19, 19, 19, 255);
        SURFACE_DIM = color(19, 19, 19, 255);
        SURFACE_BRIGHT = color(57, 57, 57, 255);
        SURFACE_CONTAINER_LOWEST = color(14, 14, 14, 255);
        SURFACE_CONTAINER_LOW = color(27, 27, 27, 255);
        SURFACE_CONTAINER = color(31, 31, 31, 255);
        SURFACE_CONTAINER_HIGH = color(42, 42, 42, 255);
        SURFACE_CONTAINER_HIGHEST = color(53, 53, 53, 255);
        OUTLINE = color(145, 145, 145, 255);
        OUTLINE_SOFT = color(71, 71, 71, 255);
        PRIMARY = color(255, 255, 255, 255);
        ON_PRIMARY = color(27, 27, 27, 255);
        PRIMARY_CONTAINER = color(212, 212, 212, 255);
        ON_PRIMARY_CONTAINER = color(0, 0, 0, 255);
        SECONDARY = color(198, 198, 198, 255);
        ON_SECONDARY = color(27, 27, 27, 255);
        SECONDARY_CONTAINER = color(71, 71, 71, 255);
        ON_SECONDARY_CONTAINER = color(226, 226, 226, 255);
        TERTIARY = color(226, 226, 226, 255);
        ON_TERTIARY = color(27, 27, 27, 255);
        TERTIARY_CONTAINER = color(145, 145, 145, 255);
        ON_TERTIARY_CONTAINER = color(0, 0, 0, 255);
        TEXT_PRIMARY = color(226, 226, 226, 255);
        TEXT_SECONDARY = color(198, 198, 198, 255);
        TEXT_MUTED = color(145, 145, 145, 255);
        PANEL_SHADOW_ALPHA = 96;
    }

    private static void applyLightPalette() {
        SHADOW = color(21, 38, 64, 255);
        BACKGROUND = color(246, 249, 253, 255);
        SURFACE = color(249, 251, 254, 255);
        SURFACE_DIM = color(245, 248, 252, 255);
        SURFACE_BRIGHT = color(251, 253, 255, 255);
        SURFACE_CONTAINER_LOWEST = color(243, 247, 251, 255);
        SURFACE_CONTAINER_LOW = color(243, 247, 252, 255);
        SURFACE_CONTAINER = color(248, 250, 254, 255);
        SURFACE_CONTAINER_HIGH = color(251, 253, 255, 255);
        SURFACE_CONTAINER_HIGHEST = color(255, 255, 255, 255);
        OUTLINE = color(148, 161, 181, 255);
        OUTLINE_SOFT = color(213, 222, 233, 255);
        PRIMARY = color(10, 104, 238, 255);
        ON_PRIMARY = color(255, 255, 255, 255);
        PRIMARY_CONTAINER = color(215, 231, 255, 255);
        ON_PRIMARY_CONTAINER = color(0, 61, 145, 255);
        SECONDARY = color(54, 102, 160, 255);
        ON_SECONDARY = color(255, 255, 255, 255);
        SECONDARY_CONTAINER = color(220, 233, 250, 255);
        ON_SECONDARY_CONTAINER = color(11, 62, 121, 255);
        TERTIARY = color(68, 91, 130, 255);
        ON_TERTIARY = color(255, 255, 255, 255);
        TERTIARY_CONTAINER = color(221, 231, 247, 255);
        ON_TERTIARY_CONTAINER = color(29, 53, 91, 255);
        TEXT_PRIMARY = color(22, 32, 49, 255);
        TEXT_SECONDARY = color(68, 84, 106, 255);
        TEXT_MUTED = color(111, 128, 150, 255);
        PANEL_SHADOW_ALPHA = 52;
    }

    public static int color(int red, int green, int blue, int alpha) {
        return ((alpha & 0xff) << 24)
                | ((red & 0xff) << 16)
                | ((green & 0xff) << 8)
                | (blue & 0xff);
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(clamp255(alpha), Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int lerp(int from, int to, float progress) {
        float t = clamp(progress, 0.0f, 1.0f);
        return Color.argb(
                Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t),
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t));
    }

    public static int rowSurface(float hoverProgress) {
        return lerp(SURFACE_CONTAINER, SURFACE_CONTAINER_HIGH, hoverProgress);
    }

    public static int switchTrack(float progress) {
        return lerp(SURFACE_CONTAINER_HIGHEST, PRIMARY, progress);
    }

    public static int switchKnob(float progress) {
        return lerp(OUTLINE, ON_PRIMARY, progress);
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clamp255(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
