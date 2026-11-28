package com.mcpixel.pro.util;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;

public class RenderHelper {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final RectF rect = new RectF();
    private float density = 1.0f;
    private float scaledDensity = 1.0f;

    public void setDensity(float density, float scaledDensity) {
        this.density = density <= 0.0f ? 1.0f : density;
        this.scaledDensity = scaledDensity <= 0.0f ? this.density : scaledDensity;
    }

    public float dp(float value) { return value * density; }
    public float sp(float value) { return value * scaledDensity; }

    public void drawRoundRect(Canvas canvas, float x, float y, float width, float height,
                               float radius, int color) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        rect.set(x, y, x + width, y + height);
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    public void drawRect(Canvas canvas, float x, float y, float width, float height, int color) {
        paint.reset();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    public void drawText(Canvas canvas, String text, float x, float baselineY,
                          float textSizePx, int color) {
        if (text == null || text.isEmpty()) return;
        textPaint.reset();
        textPaint.setAntiAlias(true);
        textPaint.setSubpixelText(true);
        textPaint.setTextSize(textSizePx);
        textPaint.setColor(color);
        canvas.drawText(text, x, baselineY, textPaint);
    }

    public float textWidth(String text, float textSizePx) {
        if (text == null || text.isEmpty()) return 0.0f;
        textPaint.reset();
        textPaint.setAntiAlias(true);
        textPaint.setSubpixelText(true);
        textPaint.setTextSize(textSizePx);
        return textPaint.measureText(text);
    }

    /** 按像素宽度截断文本，超出时追加 "..."。 */
    public String truncateText(String text, float textSizePx, float maxWidth) {
        if (text == null || maxWidth <= 0.0f) return "";
        if (textWidth(text, textSizePx) <= maxWidth) return text;
        String suffix = "...";
        float available = maxWidth - textWidth(suffix, textSizePx);
        if (available <= 0.0f) return suffix;
        String trimmed = text;
        while (trimmed.length() > 1 && textWidth(trimmed, textSizePx) > available) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed + suffix;
    }

    public float textBaselineForCenter(float centerY, float textSizePx) {
        textPaint.reset();
        textPaint.setTextSize(textSizePx);
        Paint.FontMetrics metrics = textPaint.getFontMetrics();
        return centerY - (metrics.ascent + metrics.descent) * 0.5f;
    }
}
