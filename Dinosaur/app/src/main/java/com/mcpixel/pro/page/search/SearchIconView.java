package com.mcpixel.pro.page.search;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import com.mcpixel.pro.library.local;

/** 极简放大镜图标（自绘，避免额外资源）。 */
public class SearchIconView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SearchIconView(Context context) {
        super(context);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
        paint.setColor(local.hexColor("#8a8a8a"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cx = w * 0.42f;
        float cy = h * 0.42f;
        float radius = Math.min(w, h) * 0.28f;
        canvas.drawCircle(cx, cy, radius, paint);
        canvas.drawLine(cx + radius * 0.72f, cy + radius * 0.72f, w * 0.88f, h * 0.88f, paint);
    }
}
