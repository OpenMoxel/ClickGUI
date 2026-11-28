/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

/** Compact ARGB preview with a checkerboard behind transparent colors. */
public final class ColorSwatchView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int color;

    public ColorSwatchView(Context context, int color) {
        super(context);
        this.color = color;
    }

    public void setColor(int color) {
        this.color = color;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cell = Math.max(4f, getHeight() / 4f);
        for (int row = 0; row * cell < getHeight(); row++) {
            for (int column = 0; column * cell < getWidth(); column++) {
                paint.setColor(((row + column) & 1) == 0 ? 0xFFE6E6E6 : 0xFF9D9D9D);
                canvas.drawRect(column * cell, row * cell,
                        Math.min(getWidth(), (column + 1) * cell),
                        Math.min(getHeight(), (row + 1) * cell), paint);
            }
        }
        paint.setColor(color);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, getResources().getDisplayMetrics().density));
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
