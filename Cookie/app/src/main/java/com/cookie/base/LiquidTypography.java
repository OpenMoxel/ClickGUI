package com.cookie.base;

import android.content.Context;
import android.graphics.Typeface;

/**
 * A single typography entry point. Add licensed font files at
 * assets/fonts/CookieSans-*.ttf to replace the system fallbacks without
 * changing any control code.
 */
public final class LiquidTypography {
    private static boolean initialized;
    private static Typeface regular;
    private static Typeface medium;
    private static Typeface semibold;

    private LiquidTypography() {
    }

    public static Typeface regular(Context context) {
        initialize(context);
        return regular;
    }

    public static Typeface medium(Context context) {
        initialize(context);
        return medium;
    }

    public static Typeface semibold(Context context) {
        initialize(context);
        return semibold;
    }

    private static synchronized void initialize(Context context) {
        if (initialized) {
            return;
        }
        regular = load(context, "fonts/CookieSans-Regular.ttf", "sans-serif");
        medium = load(context, "fonts/CookieSans-Medium.ttf", "sans-serif-medium");
        semibold = load(context, "fonts/CookieSans-Semibold.ttf", "sans-serif", Typeface.BOLD);
        initialized = true;
    }

    private static Typeface load(Context context, String assetPath, String fallback) {
        return load(context, assetPath, fallback, Typeface.NORMAL);
    }

    private static Typeface load(Context context, String assetPath, String fallback, int style) {
        try {
            return Typeface.createFromAsset(context.getAssets(), assetPath);
        } catch (RuntimeException ignored) {
            return Typeface.create(fallback, style);
        }
    }
}
