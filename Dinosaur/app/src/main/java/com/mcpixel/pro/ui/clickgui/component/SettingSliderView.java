package com.mcpixel.pro.ui.clickgui.component;

import android.content.Context;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;

import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.SliderSetting;
import com.mcpixel.pro.ui.clickgui.widget.SliderWidget;
import com.mcpixel.pro.util.RenderHelper;

/**
 * Pure-Canvas host for a single {@link SliderWidget}.
 *
 * <p>Bridges the ClickGUI widget system into classic view hierarchies:
 * this view has no children and uses no platform widgets (no SeekBar) —
 * label, value and track are all drawn by the widget on this canvas.
 * The value itself lives in the bound {@link SliderSetting}.
 */
public class SettingSliderView extends View {

    private final RenderHelper renderer = new RenderHelper();
    private final SliderWidget widget;

    private float touchX = -1.0f;
    private float touchY = -1.0f;

    public SettingSliderView(Context context, SliderSetting setting) {
        super(context);
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        renderer.setDensity(metrics.density, metrics.scaledDensity);
        widget = new SliderWidget(setting);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
        int height = (int) Math.ceil(widget.getHeight(renderer));
        setMeasuredDimension(width, resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        widget.draw(canvas, renderer, 0.0f, 0.0f, getWidth(), touchX, touchY);
        AnimationManager.getInstance().invalidateIfNeeded(this);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchX = x;
                touchY = y;
                if (widget.handleTap(x, y, renderer)) {
                    ViewParent parent = getParent();
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                touchX = x;
                touchY = y;
                if (widget.handleDrag(x, y, renderer)) {
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                touchX = -1.0f;
                touchY = -1.0f;
                boolean handled = widget.handleRelease(renderer);
                invalidate();
                return handled || super.onTouchEvent(event);
            default:
                return super.onTouchEvent(event);
        }
    }
}
