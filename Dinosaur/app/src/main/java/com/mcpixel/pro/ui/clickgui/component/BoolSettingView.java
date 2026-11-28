package com.mcpixel.pro.ui.clickgui.component;

import android.content.Context;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;

import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.BoolSetting;
import com.mcpixel.pro.ui.clickgui.widget.BoolWidget;
import com.mcpixel.pro.util.RenderHelper;

/**
 * Pure-Canvas host for a single {@link BoolWidget}.
 *
 * <p>Bridges the ClickGUI widget system into classic view hierarchies:
 * this view has no children and uses no platform widgets (no Switch,
 * no CheckBox) — label and the animated switch are drawn by the widget
 * on this canvas. Tapping anywhere on the row toggles the bound
 * {@link BoolSetting}.
 */
public class BoolSettingView extends View {

    private static final float PADDING_Y = 4.0f;

    private final RenderHelper renderer = new RenderHelper();
    private final BoolWidget widget;
    private final BoolSetting setting;

    private float touchX = -1.0f;
    private float touchY = -1.0f;

    public BoolSettingView(Context context, BoolSetting setting) {
        super(context);
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        renderer.setDensity(metrics.density, metrics.scaledDensity);
        this.setting = setting;
        widget = new BoolWidget(setting);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
        int height = (int) Math.ceil(widget.getHeight(renderer)
                + renderer.dp(PADDING_Y) * 2.0f);
        setMeasuredDimension(width, resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        widget.draw(canvas, renderer, 0.0f, renderer.dp(PADDING_Y), getWidth(),
                touchX, touchY);
        AnimationManager.getInstance().invalidateIfNeeded(this);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchX = event.getX();
                touchY = event.getY();
                // Tapping the switch is handled by the widget; anywhere else
                // on the row toggles directly.
                if (!widget.handleTap(touchX, touchY, renderer)) {
                    setting.toggle();
                }
                invalidate();
                return true;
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
