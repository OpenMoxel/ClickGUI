/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.util;

import android.graphics.drawable.GradientDrawable;

public final class GradientDrawableFactory {
    private GradientDrawableFactory() {}

    public static GradientDrawable solid(int color, float radius, int strokeWidth, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) drawable.setStroke(strokeWidth, strokeColor);
        return drawable;
    }

    public static GradientDrawable gradient(int[] colors, float radius) {
        return gradient(colors, radius, GradientDrawable.Orientation.LEFT_RIGHT);
    }

    public static GradientDrawable gradient(int[] colors, float radius,
                                             GradientDrawable.Orientation orientation) {
        GradientDrawable drawable = new GradientDrawable(orientation, colors);
        drawable.setCornerRadius(radius);
        return drawable;
    }
}
