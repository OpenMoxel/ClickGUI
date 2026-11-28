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
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import com.tros.hack.util.UiUtils;

/** A small two-stroke arrow matching the original compact ClickGUI controls. */
public class ChevronView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private boolean expanded;
    private float scale = 1f;

    public ChevronView(Context context, float scale) {
        super(context);
        this.scale = scale;
        setClickable(true);
        paint.setColor(0xFFF4F6F8);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(UiUtils.dp(context, 1.7f * scale));
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setStrokeJoin(Paint.Join.MITER);
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
        invalidate();
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int preferredWidth = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.ARROW_TOUCH_WIDTH, scale);
        int preferredHeight = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.MODULE_ROW_HEIGHT, scale);
        setMeasuredDimension(resolveSize(preferredWidth, widthMeasureSpec),
                resolveSize(preferredHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float size = ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.ARROW_SIZE, scale);
        path.reset();
        if (expanded) {
            path.moveTo(centerX - size, centerY + size * 0.42f);
            path.lineTo(centerX, centerY - size * 0.42f);
            path.lineTo(centerX + size, centerY + size * 0.42f);
        } else {
            path.moveTo(centerX - size * 0.42f, centerY - size);
            path.lineTo(centerX + size * 0.42f, centerY);
            path.lineTo(centerX - size * 0.42f, centerY + size);
        }
        canvas.drawPath(path, paint);
    }
}
