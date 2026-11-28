package com.mcpixel.pro.ui.clickgui.component;

import android.content.Context;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;

import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.ModeSetting;
import com.mcpixel.pro.ui.clickgui.widget.ModeWidget;
import com.mcpixel.pro.util.RenderHelper;

/**
 * Pure-Canvas host for a single {@link ModeWidget}.
 *
 * <p>Bridges the ClickGUI widget system into classic view hierarchies:
 * this view has no children and uses no platform widgets (no Spinner,
 * no RadioButton) — label and mode segments are all drawn by the widget
 * on this canvas. The selected mode lives in the bound {@link ModeSetting}.
 */
public class ModeSettingView extends View {

    private final RenderHelper renderer = new RenderHelper();
    private final ModeWidget widget;

    private float touchX = -1.0f;
    private float touchY = -1.0f;

    public ModeSettingView(Context context, ModeSetting setting) {
        super(context);
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        renderer.setDensity(metrics.density, metrics.scaledDensity);
        widget = new ModeWidget(setting);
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
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchX = event.getX();
                touchY = event.getY();
                if (widget.handleTap(touchX, touchY, renderer)) {
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                touchX = -1.0f;
                touchY = -1.0f;
                invalidate();
                return super.onTouchEvent(event);
            default:
                return super.onTouchEvent(event);
        }
    }
}
