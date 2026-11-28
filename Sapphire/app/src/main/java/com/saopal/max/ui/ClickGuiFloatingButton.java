/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

import com.saopal.max.R;

/** A 40dp in-activity floating control for the existing ClickGUI instance. */
public final class ClickGuiFloatingButton extends AppCompatImageView {

    public interface ToggleListener {
        void onToggleClickGui();
    }

    private static final int BUTTON_SIZE_DP = 40;
    private static final int DEFAULT_EDGE_MARGIN_DP = 12;
    private static final float DEFAULT_VERTICAL_POSITION = 0.36f;
    private static final float PRESSED_SCALE = 0.94f;
    private static final float DRAG_SCALE = 1.08f;

    private final int touchSlop;
    private final Runnable longPressRunnable = this::activateLongPress;
    private final View.OnLayoutChangeListener hostLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                    post(this::placeOrClampInsideHost);

    private FrameLayout host;
    private boolean initiallyPositioned;
    private boolean touchActive;
    private boolean longPressActive;
    private boolean dragging;
    private boolean movedBeforeLongPress;
    private float downRawX;
    private float downRawY;
    private float startViewX;
    private float startViewY;
    private int animationSequence;
    private ToggleListener toggleListener;

    public ClickGuiFloatingButton(@NonNull Context context) {
        this(context, null);
    }

    public ClickGuiFloatingButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ClickGuiFloatingButton(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        setImageResource(R.drawable.clickgui);
        setScaleType(ScaleType.CENTER_INSIDE);
        setBackground(null);
        setPadding(0, 0, 0, 0);
        setClickable(true);
        setFocusable(true);
        setContentDescription(context.getString(R.string.clickgui_floating_button_description));
    }

    public void setToggleListener(@NonNull ToggleListener listener) {
        toggleListener = listener;
    }

    /** Adds this button above the existing ClickGUI in the supplied Activity host. */
    public void attachTo(@NonNull FrameLayout parent) {
        if (getParent() != null) {
            throw new IllegalStateException("ClickGuiFloatingButton is already attached");
        }
        host = parent;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                dp(BUTTON_SIZE_DP), dp(BUTTON_SIZE_DP));
        parent.addView(this, params);
        parent.addOnLayoutChangeListener(hostLayoutListener);
        parent.post(this::placeOrClampInsideHost);
    }

    public void show() {
        setVisibility(VISIBLE);
        bringToFront();
        post(this::placeOrClampInsideHost);
    }

    public void hide() {
        cancelGesture();
        setVisibility(GONE);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                beginGesture(event);
                return true;
            case MotionEvent.ACTION_MOVE:
                updateGesture(event);
                return true;
            case MotionEvent.ACTION_UP:
                if (finishGesture(event, false)) {
                    performClick();
                    animateToggleFeedback();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                finishGesture(event, true);
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        if (toggleListener != null) {
            toggleListener.onToggleClickGui();
        }
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(longPressRunnable);
        if (host != null) {
            host.removeOnLayoutChangeListener(hostLayoutListener);
            host = null;
        }
        cancelVisualAnimation();
        super.onDetachedFromWindow();
    }

    private void beginGesture(MotionEvent event) {
        removeCallbacks(longPressRunnable);
        touchActive = true;
        longPressActive = false;
        dragging = false;
        movedBeforeLongPress = false;
        downRawX = event.getRawX();
        downRawY = event.getRawY();
        startViewX = getX();
        startViewY = getY();
        setPressed(true);
        requestParentTouchCapture(true);
        animatePressedState();
        postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
    }

    private void updateGesture(MotionEvent event) {
        if (!touchActive) return;
        float dx = event.getRawX() - downRawX;
        float dy = event.getRawY() - downRawY;
        boolean beyondSlop = Math.hypot(dx, dy) > touchSlop;

        if (!longPressActive) {
            if (beyondSlop) {
                movedBeforeLongPress = true;
                removeCallbacks(longPressRunnable);
            }
            return;
        }

        if (!dragging && beyondSlop) {
            dragging = true;
            animateDragState();
        }
        if (dragging) {
            moveInsideHost(startViewX + dx, startViewY + dy);
        }
    }

    private boolean finishGesture(MotionEvent event, boolean cancelled) {
        if (!touchActive) {
            restoreVisualState();
            return false;
        }
        removeCallbacks(longPressRunnable);
        float dx = event.getRawX() - downRawX;
        float dy = event.getRawY() - downRawY;
        boolean withinClickSlop = Math.hypot(dx, dy) <= touchSlop;
        boolean shouldClick = !cancelled
                && !longPressActive
                && !dragging
                && !movedBeforeLongPress
                && withinClickSlop;

        touchActive = false;
        setPressed(false);
        requestParentTouchCapture(false);
        if (!shouldClick) {
            restoreVisualState();
        }
        longPressActive = false;
        dragging = false;
        movedBeforeLongPress = false;
        return shouldClick;
    }

    private void activateLongPress() {
        if (!touchActive || movedBeforeLongPress) return;
        longPressActive = true;
        animateLongPressState();
    }

    private void cancelGesture() {
        removeCallbacks(longPressRunnable);
        touchActive = false;
        longPressActive = false;
        dragging = false;
        movedBeforeLongPress = false;
        setPressed(false);
        requestParentTouchCapture(false);
        restoreVisualState();
    }

    private void placeOrClampInsideHost() {
        if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0
                || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        if (!initiallyPositioned) {
            initiallyPositioned = true;
            float x = dp(DEFAULT_EDGE_MARGIN_DP);
            float availableHeight = host.getHeight() - getHeight();
            float y = Math.max(dp(DEFAULT_EDGE_MARGIN_DP),
                    availableHeight * DEFAULT_VERTICAL_POSITION);
            moveInsideHost(x, y);
        } else {
            moveInsideHost(getX(), getY());
        }
    }

    private void moveInsideHost(float requestedX, float requestedY) {
        if (host == null) return;
        // Reserve the maximum animation overflow as well, so the image remains fully visible
        // even while the drag feedback is scaled to DRAG_SCALE.
        float scaleInsetX = getWidth() * (DRAG_SCALE - 1.0f) * 0.5f;
        float scaleInsetY = getHeight() * (DRAG_SCALE - 1.0f) * 0.5f;
        float maxX = Math.max(scaleInsetX,
                host.getWidth() - getWidth() - scaleInsetX);
        float maxY = Math.max(scaleInsetY,
                host.getHeight() - getHeight() - scaleInsetY);
        setX(clamp(requestedX, scaleInsetX, maxX));
        setY(clamp(requestedY, scaleInsetY, maxY));
    }

    private void animatePressedState() {
        beginVisualAnimation();
        animate()
                .scaleX(PRESSED_SCALE)
                .scaleY(PRESSED_SCALE)
                .alpha(0.86f)
                .setDuration(90L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void animateLongPressState() {
        beginVisualAnimation();
        animate()
                .scaleX(DRAG_SCALE)
                .scaleY(DRAG_SCALE)
                .alpha(0.94f)
                .setDuration(120L)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();
    }

    private void animateDragState() {
        beginVisualAnimation();
        animate()
                .scaleX(DRAG_SCALE)
                .scaleY(DRAG_SCALE)
                .alpha(0.94f)
                .setDuration(80L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void animateToggleFeedback() {
        int sequence = beginVisualAnimation();
        animate()
                .scaleX(0.90f)
                .scaleY(0.90f)
                .alpha(0.84f)
                .setDuration(70L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    if (sequence != animationSequence || touchActive) return;
                    animationSequence++;
                    animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .alpha(1.0f)
                            .setDuration(150L)
                            .setInterpolator(new OvershootInterpolator(1.4f))
                            .start();
                })
                .start();
    }

    private void restoreVisualState() {
        beginVisualAnimation();
        animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .alpha(1.0f)
                .setDuration(150L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private int beginVisualAnimation() {
        animationSequence++;
        animate().cancel();
        return animationSequence;
    }

    private void cancelVisualAnimation() {
        animationSequence++;
        animate().cancel();
        setScaleX(1.0f);
        setScaleY(1.0f);
        setAlpha(1.0f);
    }

    private void requestParentTouchCapture(boolean disallow) {
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
