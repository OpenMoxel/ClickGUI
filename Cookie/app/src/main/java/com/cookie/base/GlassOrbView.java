package com.cookie.base;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/** The compact movable entry point kept outside the main panel. */
@SuppressLint("ViewConstructor")
public final class GlassOrbView extends View {

    public interface Listener {
        void onOrbDragged(int deltaX, int deltaY);

        void onOrbTapped();
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Listener listener;
    private final int touchSlop;
    private GlassPalette palette;
    private RadialGradient faceGradient;
    private LinearGradient rimGradient;
    private float downX;
    private float downY;
    private float lastRawX;
    private float lastRawY;
    private boolean dragging;

    public GlassOrbView(Context context, GlassPalette palette, Listener listener) {
        super(context);
        this.palette = palette;
        this.listener = listener;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setContentDescription("Open Cookie control panel");
    }

    public void setPalette(GlassPalette palette) {
        this.palette = palette;
        rebuildShaders();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        rebuildShaders();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f - dp(5);

        paint.setShader(faceGradient);
        paint.setShadowLayer(dp(10), 0f, dp(5), GlassPalette.withAlpha(palette.shadow, 142));
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.clearShadowLayer();

        paint.setShader(rimGradient);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);

        paint.setColor(GlassPalette.withAlpha(0xFFFFFFFF, 142));
        canvas.drawCircle(centerX - radius * .34f, centerY - radius * .36f, radius * .22f, paint);
        paint.setColor(GlassPalette.withAlpha(0xFFFFFFFF, 220));
        float dotRadius = dp(2.2f);
        canvas.drawCircle(centerX - dp(7), centerY, dotRadius, paint);
        canvas.drawCircle(centerX, centerY, dotRadius, paint);
        canvas.drawCircle(centerX + dp(7), centerY, dotRadius, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                lastRawX = event.getRawX();
                lastRawY = event.getRawY();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getRawX() - lastRawX;
                float dy = event.getRawY() - lastRawY;
                if (!dragging && Math.hypot(event.getX() - downX, event.getY() - downY) > touchSlop) {
                    dragging = true;
                }
                if (dragging) {
                    listener.onOrbDragged(Math.round(dx), Math.round(dy));
                }
                lastRawX = event.getRawX();
                lastRawY = event.getRawY();
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragging) {
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        listener.onOrbTapped();
        return true;
    }

    private void rebuildShaders() {
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) / 2f - dp(5);
        faceGradient = new RadialGradient(
                centerX - radius * .32f,
                centerY - radius * .42f,
                radius * 1.75f,
                new int[]{GlassPalette.withAlpha(palette.accent, 224), palette.glassBottom},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        );
        rimGradient = new LinearGradient(
                0f, 0f, 0f, getHeight(),
                GlassPalette.withAlpha(palette.glassStroke, 190),
                GlassPalette.withAlpha(palette.glassStroke, 30),
                Shader.TileMode.CLAMP
        );
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
