package com.cookie.base;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

/**
 * Color roles for the ClickUI.  Components receive roles instead of keeping
 * hard-coded colors so the three appearance modes move together.
 */
public final class GlassPalette {

    public enum ThemeMode {
        LIGHT("Light"),
        DARK("Dark"),
        ADAPTIVE("System");

        private final String label;

        ThemeMode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static ThemeMode fromStorage(String value) {
            for (ThemeMode mode : values()) {
                if (mode.name().equals(value)) {
                    return mode;
                }
            }
            return ADAPTIVE;
        }
    }

    public final boolean dark;
    public final int canvasTop;
    public final int canvasBottom;
    public final int glassTop;
    public final int glassBottom;
    public final int glassStroke;
    public final int sidebar;
    public final int sidebarTop;
    public final int sidebarBottom;
    public final int sidebarSolid;
    public final int sidebarTextPrimary;
    public final int sidebarTextSecondary;
    public final int sidebarSelection;
    public final int sidebarSelectionStroke;
    public final int sidebarDivider;
    public final int liquidSurfaceTop;
    public final int liquidSurfaceBottom;
    public final int controlSurfaceTop;
    public final int controlSurfaceBottom;
    public final int controlTray;
    public final int controlSelection;
    public final int cardTop;
    public final int cardBottom;
    public final int pressedCard;
    public final int textPrimary;
    public final int textSecondary;
    public final int accent;
    public final int accentSoft;
    public final int switchOff;
    public final int sliderTrack;
    public final int divider;
    public final int shadow;
    public final int orbGlow;
    public final int ambientOne;
    public final int ambientTwo;

    private GlassPalette(
            boolean dark,
            int canvasTop,
            int canvasBottom,
            int glassTop,
            int glassBottom,
            int glassStroke,
            int sidebar,
            int sidebarTop,
            int sidebarBottom,
            int sidebarSolid,
            int sidebarTextPrimary,
            int sidebarTextSecondary,
            int sidebarSelection,
            int sidebarSelectionStroke,
            int sidebarDivider,
            int liquidSurfaceTop,
            int liquidSurfaceBottom,
            int controlSurfaceTop,
            int controlSurfaceBottom,
            int controlTray,
            int controlSelection,
            int cardTop,
            int cardBottom,
            int pressedCard,
            int textPrimary,
            int textSecondary,
            int accent,
            int accentSoft,
            int switchOff,
            int sliderTrack,
            int divider,
            int shadow,
            int orbGlow,
            int ambientOne,
            int ambientTwo
    ) {
        this.dark = dark;
        this.canvasTop = canvasTop;
        this.canvasBottom = canvasBottom;
        this.glassTop = glassTop;
        this.glassBottom = glassBottom;
        this.glassStroke = glassStroke;
        this.sidebar = sidebar;
        this.sidebarTop = sidebarTop;
        this.sidebarBottom = sidebarBottom;
        this.sidebarSolid = sidebarSolid;
        this.sidebarTextPrimary = sidebarTextPrimary;
        this.sidebarTextSecondary = sidebarTextSecondary;
        this.sidebarSelection = sidebarSelection;
        this.sidebarSelectionStroke = sidebarSelectionStroke;
        this.sidebarDivider = sidebarDivider;
        this.liquidSurfaceTop = liquidSurfaceTop;
        this.liquidSurfaceBottom = liquidSurfaceBottom;
        this.controlSurfaceTop = controlSurfaceTop;
        this.controlSurfaceBottom = controlSurfaceBottom;
        this.controlTray = controlTray;
        this.controlSelection = controlSelection;
        this.cardTop = cardTop;
        this.cardBottom = cardBottom;
        this.pressedCard = pressedCard;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
        this.accent = accent;
        this.accentSoft = accentSoft;
        this.switchOff = switchOff;
        this.sliderTrack = sliderTrack;
        this.divider = divider;
        this.shadow = shadow;
        this.orbGlow = orbGlow;
        this.ambientOne = ambientOne;
        this.ambientTwo = ambientTwo;
    }

    public static GlassPalette resolve(Context context, ThemeMode mode) {
        boolean dark = mode == ThemeMode.DARK
                || (mode == ThemeMode.ADAPTIVE
                && (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
        return dark ? dark() : light();
    }

    private static GlassPalette light() {
        return new GlassPalette(
                false,
                Color.rgb(244, 247, 252),
                Color.rgb(211, 221, 238),
                Color.argb(232, 255, 255, 255),
                Color.argb(188, 239, 244, 253),
                Color.rgb(136, 151, 176),
                Color.argb(58, 255, 255, 255),
                Color.argb(152, 248, 252, 255),
                Color.argb(120, 219, 231, 249),
                // Keep the sidebar fully opaque, but use a cool off-white so it
                // reads as one quiet navigation surface beside the right workspace.
                Color.rgb(236, 239, 243),
                Color.rgb(28, 28, 30),
                Color.rgb(62, 73, 88),
                Color.rgb(220, 229, 239),
                Color.argb(92, 94, 133, 179),
                Color.rgb(211, 217, 224),
                Color.rgb(244, 246, 248),
                Color.rgb(229, 235, 242),
                Color.rgb(249, 251, 253),
                Color.rgb(238, 242, 246),
                Color.rgb(227, 232, 238),
                Color.rgb(253, 254, 255),
                Color.argb(144, 255, 255, 255),
                Color.argb(88, 236, 242, 251),
                Color.argb(190, 255, 255, 255),
                Color.rgb(31, 39, 52),
                Color.rgb(62, 73, 88),
                Color.rgb(30, 119, 210),
                Color.argb(58, 30, 119, 210),
                Color.argb(150, 123, 137, 156),
                Color.argb(78, 83, 104, 132),
                Color.argb(74, 97, 113, 137),
                Color.argb(72, 20, 31, 50),
                Color.argb(98, 71, 132, 209),
                Color.argb(84, 142, 191, 244),
                Color.argb(78, 194, 171, 242)
        );
    }

    private static GlassPalette dark() {
        return new GlassPalette(
                true,
                Color.rgb(22, 25, 33),
                Color.rgb(43, 50, 65),
                Color.argb(224, 43, 49, 62),
                Color.argb(184, 30, 35, 47),
                Color.rgb(160, 178, 207),
                Color.argb(47, 255, 255, 255),
                Color.argb(164, 57, 64, 79),
                Color.argb(132, 27, 33, 45),
                // The dark theme keeps the requested opaque white sidebar,
                // softened to the same cool off-white used in light mode.
                Color.rgb(236, 239, 243),
                Color.rgb(28, 28, 30),
                Color.rgb(62, 73, 88),
                Color.rgb(220, 229, 239),
                Color.argb(92, 94, 133, 179),
                Color.argb(96, 60, 60, 67),
                Color.rgb(42, 47, 56),
                Color.rgb(28, 33, 41),
                Color.rgb(57, 64, 75),
                Color.rgb(46, 53, 63),
                Color.rgb(42, 48, 57),
                Color.rgb(100, 106, 117),
                Color.argb(95, 76, 85, 104),
                Color.argb(68, 44, 51, 65),
                Color.argb(138, 89, 104, 130),
                Color.rgb(245, 248, 255),
                Color.rgb(208, 217, 232),
                Color.rgb(112, 180, 255),
                Color.argb(74, 112, 180, 255),
                Color.argb(142, 111, 123, 145),
                Color.argb(92, 147, 166, 198),
                Color.argb(74, 206, 217, 240),
                Color.argb(166, 0, 0, 0),
                Color.argb(114, 111, 180, 255),
                Color.argb(58, 86, 134, 214),
                Color.argb(50, 176, 121, 218)
        );
    }

    public static int blend(int start, int end, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int a = Math.round(Color.alpha(start) + (Color.alpha(end) - Color.alpha(start)) * t);
        int r = Math.round(Color.red(start) + (Color.red(end) - Color.red(start)) * t);
        int g = Math.round(Color.green(start) + (Color.green(end) - Color.green(start)) * t);
        int b = Math.round(Color.blue(start) + (Color.blue(end) - Color.blue(start)) * t);
        return Color.argb(a, r, g, b);
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
