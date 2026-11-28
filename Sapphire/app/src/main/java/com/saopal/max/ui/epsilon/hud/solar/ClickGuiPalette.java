/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import android.graphics.Color;

public final class ClickGuiPalette {
    public static int LETTERBOX = Color.rgb(8, 8, 8);
    public static int BACKGROUND = Color.rgb(12, 12, 12);
    public static int OVERLAY = Color.argb(97, 0, 0, 0);
    public static int CATEGORY = Color.rgb(24, 24, 24);
    public static int ROW = Color.rgb(30, 30, 30);
    public static int ENUM_ROW = Color.rgb(20, 20, 20);
    public static int MODULE_OVERLAY = Color.rgb(40, 40, 40);
    public static int TEXT = Color.WHITE;
    public static int TEXT_MODE = Color.rgb(230, 230, 230);
    public static int TEXT_DISABLED = Color.rgb(180, 180, 180);
    public static int TEXT_SECONDARY = Color.rgb(170, 170, 170);
    public static int TOOLTIP = Color.rgb(20, 20, 20);
    public static final int BLACK = Color.BLACK;

    private static final int[] TRANS_THEME = {
            Color.rgb(91, 206, 250),
            Color.rgb(245, 169, 184),
            Color.WHITE,
            Color.rgb(245, 169, 184)
    };

    private ClickGuiPalette() {
    }

    public static int themed(float index, long nowMillis) {
        float cycle = 10000f / 3f;
        float angle = ((nowMillis + (long) index) % (long) cycle + cycle) % cycle;
        float segment = cycle / TRANS_THEME.length;
        int startIndex = (int) (angle / segment) % TRANS_THEME.length;
        float amount = (angle / segment) - (int) (angle / segment);
        return blend(TRANS_THEME[startIndex],
                TRANS_THEME[(startIndex + 1) % TRANS_THEME.length], amount);
    }

    public static int withAlpha(int color, float alpha) {
        return Color.argb(Math.round(255f * Math.max(0f, Math.min(1f, alpha))),
                Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int blend(int first, int second, float amount) {
        float value = Math.max(0f, Math.min(1f, amount));
        return Color.argb(
                Math.round(Color.alpha(first) + (Color.alpha(second) - Color.alpha(first)) * value),
                Math.round(Color.red(first) + (Color.red(second) - Color.red(first)) * value),
                Math.round(Color.green(first) + (Color.green(second) - Color.green(first)) * value),
                Math.round(Color.blue(first) + (Color.blue(second) - Color.blue(first)) * value));
    }
}
