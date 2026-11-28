/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.render;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.saopal.max.R;

/** 将 reference 的 UiTree 基础图元映射到 Android Canvas。 */
public final class CanvasUiRenderer {
    private static final float BASE_TEXT_SIZE = 16.8f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Typeface defaultTypeface;
    private final Typeface iconTypeface;

    public CanvasUiRenderer(Context context) {
        defaultTypeface = context.getResources().getFont(R.font.epsilon_font);
        iconTypeface = context.getResources().getFont(R.font.epsilon_icons);
        paint.setDither(true);
    }

    public void rect(Canvas canvas, float x, float y, float width, float height, int color) {
        prepareFill(color);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    public void roundRect(Canvas canvas, float x, float y, float width, float height, float radius, int color) {
        prepareFill(color);
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), radius, radius, paint);
    }

    public void horizontalGradient(Canvas canvas, float x, float y, float width, float height,
                                   float radius, int fromColor, int toColor) {
        prepareFill(fromColor);
        paint.setShader(new LinearGradient(x, y, x + width, y, fromColor, toColor,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), radius, radius, paint);
        paint.setShader(null);
    }

    public void verticalGradient(Canvas canvas, float x, float y, float width, float height,
                                 float radius, int fromColor, int toColor) {
        prepareFill(fromColor);
        paint.setShader(new LinearGradient(x, y, x, y + height, fromColor, toColor,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), radius, radius, paint);
        paint.setShader(null);
    }

    public void outline(Canvas canvas, float x, float y, float width, float height, float radius,
                        float strokeWidth, int color) {
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setColor(color);
        canvas.drawRoundRect(new RectF(x + strokeWidth * 0.5f, y + strokeWidth * 0.5f,
                x + width - strokeWidth * 0.5f, y + height - strokeWidth * 0.5f), radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    public void shadow(Canvas canvas, float x, float y, float width, float height, float radius,
                       float blurRadius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setShadowLayer(blurRadius, 0.0f, 0.0f, color);
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), radius, radius, paint);
        paint.clearShadowLayer();
    }

    public float textWidth(String text, float scale) {
        prepareText(scale, false, 0xffffffff);
        return paint.measureText(text == null ? "" : text);
    }

    public float iconWidth(String text, float scale) {
        prepareText(scale, true, 0xffffffff);
        return paint.measureText(text == null ? "" : text);
    }

    public float textHeight(float scale) {
        return BASE_TEXT_SIZE * scale;
    }

    public void text(Canvas canvas, String text, float x, float y, float scale, int color) {
        prepareText(scale, false, color);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float measuredHeight = metrics.descent - metrics.ascent;
        float referenceHeight = textHeight(scale);
        float baseline = y - metrics.ascent - (measuredHeight - referenceHeight) * 0.5f;
        canvas.drawText(text, x, baseline, paint);
    }

    public void icon(Canvas canvas, String text, float x, float y, float scale, int color) {
        prepareText(scale, true, color);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float measuredHeight = metrics.descent - metrics.ascent;
        float referenceHeight = textHeight(scale);
        float baseline = y - metrics.ascent - (measuredHeight - referenceHeight) * 0.5f;
        canvas.drawText(text, x, baseline, paint);
    }

    public void triangle(Canvas canvas, float centerX, float centerY, float size, float progress, int color) {
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        android.graphics.Path path = new android.graphics.Path();
        float angle = progress * 90.0f;
        canvas.save();
        canvas.rotate(angle, centerX, centerY);
        path.moveTo(centerX - size * 0.55f, centerY - size);
        path.lineTo(centerX + size * 0.75f, centerY);
        path.lineTo(centerX - size * 0.55f, centerY + size);
        path.close();
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    private void prepareFill(int color) {
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setAlpha(android.graphics.Color.alpha(color));
    }

    private void prepareText(float scale, boolean icon, int color) {
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(icon ? iconTypeface : defaultTypeface);
        paint.setTextSize(BASE_TEXT_SIZE * scale);
        paint.setColor(color);
        paint.setAlpha(android.graphics.Color.alpha(color));
    }
}
