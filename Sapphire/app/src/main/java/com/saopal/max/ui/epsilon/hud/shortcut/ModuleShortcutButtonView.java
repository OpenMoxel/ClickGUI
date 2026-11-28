/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.shortcut;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import com.saopal.max.ui.epsilon.gui.theme.MD3Theme;

/** Compact, independently touchable module shortcut that only starts moving after a long press. */
public final class ModuleShortcutButtonView extends View {
    public interface DragListener {
        void onDragBy(ModuleShortcutButtonView view, int deltaX, int deltaY);

        void onDragFinished(ModuleShortcutButtonView view);
    }

    private static final int HEIGHT_DP = 32;
    private static final int HORIZONTAL_PADDING_DP = 12;
    private static final int MIN_WIDTH_DP = 60;
    private static final int CORNER_RADIUS_DP = 6;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final RectF bounds = new RectF();
    private final int fixedHeight;
    private final int horizontalPadding;
    private final int minimumWidth;
    private final int touchSlop;

    private String label = "";
    private boolean moduleEnabled;
    private DragListener dragListener;
    private float downRawX;
    private float downRawY;
    private float lastRawX;
    private float lastRawY;
    private boolean dragging;
    private boolean suppressClick;
    private final Runnable longPressStarter = () -> {
        if (!isPressed() || suppressClick) return;
        dragging = true;
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    };

    public ModuleShortcutButtonView(Context context) {
        super(context);
        fixedHeight = dp(HEIGHT_DP);
        horizontalPadding = dp(HORIZONTAL_PADDING_DP);
        minimumWidth = dp(MIN_WIDTH_DP);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextSize(sp(12));
        setClickable(true);
        setFocusable(true);
    }

    public void bind(String moduleName, boolean enabled) {
        String nextLabel = moduleName == null ? "" : moduleName;
        boolean sizeChanged = !nextLabel.equals(label);
        label = nextLabel;
        moduleEnabled = enabled;
        setContentDescription(nextLabel);
        if (sizeChanged) requestLayout();
        invalidate();
    }

    public int getPreferredWidth() {
        return Math.max(minimumWidth, Math.round(text.measureText(label) + horizontalPadding * 2.0f));
    }

    public int getFixedHeight() {
        return fixedHeight;
    }

    public void setDragListener(DragListener listener) {
        dragListener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(resolveSize(getPreferredWidth(), widthMeasureSpec),
                resolveSize(fixedHeight, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        bounds.set(0.5f, 0.5f, getWidth() - 0.5f, getHeight() - 0.5f);
        float radius = Math.min(dp(CORNER_RADIUS_DP), getHeight() * 0.5f);
        int background = moduleEnabled ? MD3Theme.SYSTEM_BLUE : MD3Theme.SURFACE_CONTAINER_LOWEST;
        if (isPressed() && !dragging) background = MD3Theme.lerp(background, Color.BLACK, 0.14f);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(background);
        canvas.drawRoundRect(bounds, radius, radius, fill);

        String visibleLabel = TextUtils.ellipsize(label, text,
                Math.max(0, getWidth() - horizontalPadding * 2), TextUtils.TruncateAt.END).toString();
        text.setColor(moduleEnabled ? MD3Theme.ON_SYSTEM_BLUE : MD3Theme.TEXT_PRIMARY);
        Paint.FontMetrics metrics = text.getFontMetrics();
        float baseline = getHeight() * 0.5f - (metrics.ascent + metrics.descent) * 0.5f;
        canvas.drawText(visibleLabel, (getWidth() - text.measureText(visibleLabel)) * 0.5f,
                baseline, text);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downRawX = lastRawX = event.getRawX();
                downRawY = lastRawY = event.getRawY();
                dragging = false;
                suppressClick = false;
                setPressed(true);
                postDelayed(longPressStarter, ViewConfiguration.getLongPressTimeout());
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && !suppressClick) {
                    float dx = event.getRawX() - downRawX;
                    float dy = event.getRawY() - downRawY;
                    if (Math.hypot(dx, dy) > touchSlop) {
                        suppressClick = true;
                        removeCallbacks(longPressStarter);
                    }
                }
                if (dragging && dragListener != null) {
                    int deltaX = Math.round(event.getRawX() - lastRawX);
                    int deltaY = Math.round(event.getRawY() - lastRawY);
                    if (deltaX != 0 || deltaY != 0) dragListener.onDragBy(this, deltaX, deltaY);
                }
                lastRawX = event.getRawX();
                lastRawY = event.getRawY();
                return true;
            case MotionEvent.ACTION_UP:
                removeCallbacks(longPressStarter);
                setPressed(false);
                if (dragging) {
                    dragging = false;
                    if (dragListener != null) dragListener.onDragFinished(this);
                } else if (!suppressClick) {
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                removeCallbacks(longPressStarter);
                if (dragging && dragListener != null) dragListener.onDragFinished(this);
                dragging = false;
                setPressed(false);
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(longPressStarter);
        dragging = false;
        setPressed(false);
        super.onDetachedFromWindow();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private float sp(int value) {
        return value * getResources().getDisplayMetrics().scaledDensity;
    }
}
