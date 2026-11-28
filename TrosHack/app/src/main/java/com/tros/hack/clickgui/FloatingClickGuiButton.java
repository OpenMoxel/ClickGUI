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
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import com.tros.hack.util.UiUtils;

/**
 * Independent floating control for the Click GUI.
 *
 * <p>A short tap toggles the GUI. A long press starts dragging. The drag offset is always
 * derived from the touch-down point, so the button never jumps under the finger. Once the
 * finger is released the button stays exactly where it is: there is deliberately no edge
 * snapping, no attraction, and no post-release position correction.</p>
 */
public class FloatingClickGuiButton extends View implements ThemeAnimationController.Listener {
    public static final float SIZE_DP = 52f;

    private static final long LONG_PRESS_MS = 400L;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF buttonBounds = new RectF();
    private final int touchSlop;
    private final int buttonSize;
    private final float cornerRadius;
    private final Runnable longPressRunnable = this::startDragging;

    private Shader gradientShader;
    private int gradientTopColor;
    private int gradientBottomColor;
    private float gradientTop;
    private float gradientBottom;
    private boolean clickGuiVisible;
    private boolean pointerDown;
    private boolean dragging;
    private boolean movedBeyondSlop;
    private float downRawX;
    private float downRawY;
    private float startX;
    private float startY;

    public FloatingClickGuiButton(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        buttonSize = UiUtils.dp(context, SIZE_DP);
        cornerRadius = UiUtils.dp(context, ClickGuiDimensions.OUTER_RADIUS);
        textPaint.setTypeface(UiUtils.font(context, Typeface.NORMAL));
        textPaint.setTextSize(UiUtils.sp(context, 13f));
        textPaint.setTextAlign(Paint.Align.CENTER);
        borderPaint.setStyle(Paint.Style.STROKE);
        setClickable(true);
        setFocusable(true);
        setElevation(UiUtils.dp(context, 8f));
        updateContentDescription();
    }

    /** Keeps the button appearance in sync with the real Click GUI visibility. */
    public void setClickGuiVisible(boolean visible) {
        if (clickGuiVisible == visible) return;
        clickGuiVisible = visible;
        updateContentDescription();
        invalidate();
    }

    /** Cancels a pending long press and any in-progress drag gesture. */
    public void cancelPendingGesture() {
        removeCallbacks(longPressRunnable);
        pointerDown = false;
        dragging = false;
        movedBeyondSlop = false;
        setPressed(false);
    }

    private void startDragging() {
        if (!pointerDown || movedBeyondSlop) return;
        dragging = true;
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(buttonSize, buttonSize);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) return;

        float inset = UiUtils.dp(getContext(), 1.5f);
        buttonBounds.set(inset, inset, width - inset, height - inset);

        PanelTheme theme = PanelTheme.forCategory(0);
        fillPaint.setStyle(Paint.Style.FILL);
        if (clickGuiVisible) {
            updateGradient(theme.frameColorAt(0.2f), theme.frameColorAt(0.8f));
            fillPaint.setShader(gradientShader);
        } else {
            fillPaint.setShader(null);
            fillPaint.setColor(theme.controlSurface());
        }
        canvas.drawRoundRect(buttonBounds, cornerRadius, cornerRadius, fillPaint);

        borderPaint.setStrokeWidth(UiUtils.dp(getContext(), clickGuiVisible ? 2f : 1f));
        borderPaint.setColor(clickGuiVisible
                ? Color.WHITE
                : Color.argb(110, 255, 255, 255));
        canvas.drawRoundRect(buttonBounds, cornerRadius, cornerRadius, borderPaint);

        textPaint.setColor(clickGuiVisible ? Color.WHITE : UiUtils.SECONDARY);
        Paint.FontMetrics metrics = textPaint.getFontMetrics();
        float baseline = height / 2f - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText("GUI", width / 2f, baseline, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                removeCallbacks(longPressRunnable);
                pointerDown = true;
                dragging = false;
                movedBeyondSlop = false;
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                startX = getX();
                startY = getY();
                setPressed(true);
                postDelayed(longPressRunnable, LONG_PRESS_MS);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!pointerDown) return true;
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;
                if (!dragging) {
                    if (Math.hypot(dx, dy) > touchSlop) {
                        // Movement before the long-press threshold cancels the tap, but it
                        // must not start a drag early or fire the Click GUI toggle.
                        movedBeyondSlop = true;
                        removeCallbacks(longPressRunnable);
                    }
                    return true;
                }
                moveButtonTo(startX + dx, startY + dy);
                return true;
            case MotionEvent.ACTION_UP:
                removeCallbacks(longPressRunnable);
                boolean wasDragging = dragging;
                boolean wasTap = pointerDown && !dragging && !movedBeyondSlop;
                pointerDown = false;
                dragging = false;
                movedBeyondSlop = false;
                setPressed(false);
                if (wasDragging) {
                    // The button already sits at the last dragged position. Do not animate,
                    // snap, or correct it on release.
                    return true;
                }
                if (wasTap) performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                cancelPendingGesture();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void moveButtonTo(float x, float y) {
        View parent = (View) getParent();
        if (parent == null) return;
        float maxX = Math.max(0f, parent.getWidth() - getWidth());
        float maxY = Math.max(0f, parent.getHeight() - getHeight());
        setX(Math.max(0f, Math.min(maxX, x)));
        setY(Math.max(0f, Math.min(maxY, y)));
    }

    private void updateGradient(int topColor, int bottomColor) {
        if (gradientShader != null
                && gradientTopColor == topColor
                && gradientBottomColor == bottomColor
                && gradientTop == buttonBounds.top
                && gradientBottom == buttonBounds.bottom) {
            return;
        }
        gradientTopColor = topColor;
        gradientBottomColor = bottomColor;
        gradientTop = buttonBounds.top;
        gradientBottom = buttonBounds.bottom;
        gradientShader = new LinearGradient(
                0f, gradientTop, 0f, gradientBottom,
                topColor, bottomColor, Shader.TileMode.CLAMP);
    }

    private void updateContentDescription() {
        setContentDescription(clickGuiVisible
                ? "Click GUI is open, tap to close"
                : "Click GUI is closed, tap to open");
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ThemeAnimationController.get().addListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        ThemeAnimationController.get().removeListener(this);
        cancelPendingGesture();
        super.onDetachedFromWindow();
    }

    @Override
    public void onThemeAnimationFrame() {
        if (isShown()) invalidate();
    }
}
