/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

public final class OverlayDrawUtils {
    private static final int NOTIFICATION_SHADOW_STEPS = 5;
    private static final ThreadLocal<RectF> SHADOW_LAYER_BOUNDS = new ThreadLocal<RectF>() {
        @Override
        protected RectF initialValue() {
            return new RectF();
        }
    };

    private OverlayDrawUtils() {
    }

    /** Lower-overdraw original shadow path used only by transient notification HUD cards. */
    public static void drawNotificationOriginalShadowRect(
            Canvas canvas, RectF bounds, float radius, int color,
            float alpha, float strength, Paint paint) {
        drawOriginalRoundRectShadow(canvas, bounds, radius, color, alpha, strength, paint,
                NOTIFICATION_SHADOW_STEPS);
    }

    private static void drawOriginalRoundRectShadow(
            Canvas canvas, RectF bounds, float radius, int color,
            float alpha, float strength, Paint paint, int steps) {
        float spreadLimit = Math.min(Math.max(0f, strength), 48f);
        RectF layer = SHADOW_LAYER_BOUNDS.get();
        for (int index = steps; index >= 1; index--) {
            float fraction = index / (float) steps;
            float spread = spreadLimit * fraction;
            float layerAlpha = alpha
                    * (1f - fraction * 0.82f)
                    / steps;
            layer.set(bounds.left - spread, bounds.top - spread,
                    bounds.right + spread, bounds.bottom + spread);
            drawRoundRect(canvas, layer, radius + spread,
                    ClickGuiPalette.withAlpha(color, layerAlpha), paint);
        }
    }

    private static void drawRoundRect(Canvas canvas, RectF bounds, float radius,
                                      int color, Paint paint) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(bounds, radius, radius, paint);
    }
}
