package com.cookie.base;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.SeekBar;

/**
 * Liquid Glass continuous slider reconstructed from the supplied recording.
 *
 * <p>The reference uses a 6dp rail, a 38x24dp resting capsule, and a 60x40dp
 * lens while touching. Visual position remains a float and listener dispatch
 * is coalesced to one callback per display frame.</p>
 */
@SuppressLint("ViewConstructor")
public final class GlassSlider extends View {

    public interface OnValueChangeListener {
        void onValueChanged(GlassSlider slider, int value, boolean fromUser);
    }

    private static final float TRACK_HEIGHT_DP = 6f;
    private static final float PARKED_WIDTH_DP = 38f;
    private static final float PARKED_HEIGHT_DP = 24f;
    private static final float LENS_WIDTH_DP = 60f;
    private static final float LENS_HEIGHT_DP = 40f;
    private static final long PRESS_IN_DURATION_MS = 67L;
    private static final long SETTLE_DURATION_MS = 180L;
    private static final PathInterpolator PRESS_EASE =
            new PathInterpolator(.14f, .82f, .18f, 1f);
    private static final PathInterpolator SETTLE_EASE =
            new PathInterpolator(.20f, 0f, .08f, 1f);

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackRailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final RectF activeTrack = new RectF();
    private final RectF thumb = new RectF();
    private final RectF liquidLens = new RectF();
    private final RectF haloBounds = new RectF();
    private final Path lensClip = new Path();
    private final Matrix reflectionMatrix = new Matrix();
    private final Matrix haloMatrix = new Matrix();
    private final LinearGradient lensReflection = new LinearGradient(
            0f, 0f, 0f, 1f,
            new int[]{
                    Color.argb(242, 255, 255, 255),
                    Color.argb(58, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Color.argb(208, 255, 255, 255)
            },
            new float[]{0f, .17f, .57f, 1f},
            Shader.TileMode.CLAMP
    );
    private final LinearGradient parkedReflection = new LinearGradient(
            0f, 0f, 0f, 1f,
            new int[]{
                    Color.argb(98, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Color.argb(40, 226, 232, 242)
            },
            new float[]{0f, .62f, 1f},
            Shader.TileMode.CLAMP
    );
    private final RadialGradient haloShader = new RadialGradient(
            0f, 0f, 1f,
            new int[]{
                    Color.argb(108, 18, 28, 43),
                    Color.argb(36, 18, 28, 43),
                    Color.TRANSPARENT
            },
            new float[]{0f, .60f, 1f},
            Shader.TileMode.CLAMP
    );

    private final int minimum;
    private final int maximum;
    private GlassPalette palette;
    private int value;
    private float visualFraction;
    private float lensProgress;
    private String accessibilityLabel = "Slider";
    private OnValueChangeListener listener;
    private ValueAnimator lensAnimator;
    private boolean valueDispatchScheduled;
    private int pendingUserValue;
    private final Runnable valueDispatch = this::dispatchPendingUserValue;
    private boolean staticRailDirty = true;
    private Api29RailLayer staticRailLayer;

    public GlassSlider(Context context, GlassPalette palette, int minimum, int maximum, int value) {
        super(context);
        this.palette = palette;
        this.minimum = minimum;
        this.maximum = Math.max(minimum + 1, maximum);
        this.value = Math.max(minimum, Math.min(this.maximum, value));
        this.visualFraction = fractionFor(this.value);
        this.pendingUserValue = this.value;
        setClickable(true);
        // Keep the View on the hardware path. The local liquid effects use
        // shaders and clipped Canvas redraws rather than a software shadow.
        updateContentDescription();
    }

    public void setPalette(GlassPalette palette) {
        this.palette = palette;
        staticRailDirty = true;
        invalidate();
    }

    public void setOnValueChangeListener(OnValueChangeListener listener) {
        this.listener = listener;
    }

    public void setAccessibilityLabel(String label) {
        accessibilityLabel = label;
        updateContentDescription();
    }

    public void setValue(int value) {
        updateValue(value, false);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(dp(170), widthMeasureSpec),
                resolveSize(dp(48), heightMeasureSpec)
        );
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        staticRailDirty = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        configureGeometry();
        drawInactiveRail(canvas);

        float position = track.left + track.width() * visualFraction;
        activeTrack.set(track.left, track.top, position, track.bottom);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(null);
        fillPaint.setColor(systemBlue());
        fillPaint.setAlpha(255);
        canvas.drawRoundRect(activeTrack, track.height() / 2f, track.height() / 2f, fillPaint);
        drawRailOutline(canvas);

        if (lensProgress > .001f) {
            drawLiquidLens(canvas, position, track.centerY(), lensProgress);
        } else {
            drawParkedCapsule(canvas, position, track.centerY());
        }
    }

    private void configureGeometry() {
        float inset = horizontalInset();
        float left = inset;
        float right = Math.max(left + dp(1), getWidth() - inset);
        float centerY = getHeight() / 2f;
        float height = Math.min(dp(TRACK_HEIGHT_DP), Math.max(dp(1), getHeight() - dp(12)));
        track.set(left, centerY - height / 2f, right, centerY + height / 2f);
    }

    private void drawInactiveRail(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && canvas.isHardwareAccelerated()) {
            if (staticRailLayer == null) {
                staticRailLayer = new Api29RailLayer();
            }
            staticRailLayer.draw(canvas, getWidth(), getHeight(), track, systemTrack(), palette.dark,
                    staticRailDirty);
            staticRailDirty = false;
            return;
        }
        fallbackRailPaint.setStyle(Paint.Style.FILL);
        fallbackRailPaint.setColor(systemTrack());
        fallbackRailPaint.setAlpha(255);
        canvas.drawRoundRect(track, track.height() / 2f, track.height() / 2f, fallbackRailPaint);
    }

    private void drawRailOutline(Canvas canvas) {
        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(.45f)));
        edgePaint.setColor(Color.argb(palette.dark ? 30 : 22, 255, 255, 255));
        canvas.drawRoundRect(track, track.height() / 2f, track.height() / 2f, edgePaint);
        edgePaint.setStyle(Paint.Style.FILL);
    }

    private void drawParkedCapsule(Canvas canvas, float centerX, float centerY) {
        float width = parkedWidth();
        float height = parkedHeight();
        float radius = height / 2f;
        thumb.set(centerX - width / 2f, centerY - height / 2f,
                centerX + width / 2f, centerY + height / 2f);
        drawHalo(canvas, thumb, .62f, dp(2f));

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(null);
        fillPaint.setColor(palette.dark ? Color.rgb(250, 250, 252) : Color.WHITE);
        fillPaint.setAlpha(255);
        canvas.drawRoundRect(thumb, radius, radius, fillPaint);
        drawReflection(canvas, thumb, parkedReflection, 150);

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(.6f)));
        edgePaint.setColor(Color.argb(palette.dark ? 74 : 92, 255, 255, 255));
        canvas.drawRoundRect(thumb, radius, radius, edgePaint);
        edgePaint.setStyle(Paint.Style.FILL);
    }

    private void drawLiquidLens(Canvas canvas, float centerX, float centerY, float amount) {
        float expansion = clamp(amount);
        float width = lerp(parkedWidth(), dp(LENS_WIDTH_DP), expansion);
        float height = lerp(parkedHeight(), dp(LENS_HEIGHT_DP), expansion);
        float radius = height / 2f;
        liquidLens.set(centerX - width / 2f, centerY - height / 2f,
                centerX + width / 2f, centerY + height / 2f);
        drawHalo(canvas, liquidLens, lerp(.70f, 1f, expansion), dp(4f));

        lensClip.reset();
        lensClip.addRoundRect(liquidLens, radius, radius, Path.Direction.CW);
        int checkpoint = canvas.save();
        canvas.clipPath(lensClip);

        // Recompose only the slider's own rail inside the lens. The tiny scale
        // and offset create the recorded refraction without sampling pixels
        // from the desktop or another application behind the overlay.
        float refractScale = lerp(1.01f, 1.085f, expansion);
        float refractOffset = lerp(dp(.5f), dp(1.6f), expansion)
                * (visualFraction - .5f) * 2f;
        canvas.save();
        canvas.scale(refractScale, 1.12f, centerX, centerY);
        canvas.translate(refractOffset, 0f);
        fillPaint.setShader(null);
        fillPaint.setColor(systemTrack());
        fillPaint.setAlpha(Math.round(188 * expansion));
        canvas.drawRoundRect(track, track.height() / 2f, track.height() / 2f, fillPaint);
        fillPaint.setColor(systemBlue());
        fillPaint.setAlpha(Math.round(196 * expansion));
        canvas.drawRoundRect(activeTrack, track.height() / 2f, track.height() / 2f, fillPaint);
        canvas.restore();
        canvas.restoreToCount(checkpoint);

        fillPaint.setShader(null);
        fillPaint.setColor(Color.rgb(250, 253, 255));
        fillPaint.setAlpha(Math.round(138 + 54 * expansion));
        canvas.drawRoundRect(liquidLens, radius, radius, fillPaint);
        drawReflection(canvas, liquidLens, lensReflection, Math.round(206 * expansion));

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(.9f)));
        edgePaint.setColor(Color.argb(Math.round(148 * expansion), 255, 195, 86));
        canvas.drawArc(liquidLens, 145f, 122f, false, edgePaint);
        edgePaint.setColor(Color.argb(Math.round(178 * expansion), 76, 204, 255));
        canvas.drawArc(liquidLens, 302f, 154f, false, edgePaint);
        edgePaint.setColor(Color.argb(Math.round(184 * expansion), 255, 255, 255));
        canvas.drawRoundRect(liquidLens, radius, radius, edgePaint);
        edgePaint.setStyle(Paint.Style.FILL);
    }

    private void drawHalo(Canvas canvas, RectF source, float amount, float verticalOffset) {
        float radiusX = source.width() * .67f;
        float radiusY = source.height() * .86f;
        float centerX = source.centerX();
        float centerY = source.centerY() + verticalOffset;
        haloBounds.set(centerX - radiusX, centerY - radiusY,
                centerX + radiusX, centerY + radiusY);
        haloMatrix.reset();
        haloMatrix.setScale(radiusX, radiusY);
        haloMatrix.postTranslate(centerX, centerY);
        haloShader.setLocalMatrix(haloMatrix);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(haloShader);
        fillPaint.setAlpha(Math.round((palette.dark ? 108 : 86) * amount));
        canvas.drawOval(haloBounds, fillPaint);
        fillPaint.setShader(null);
        fillPaint.setAlpha(255);
    }

    private void drawReflection(Canvas canvas, RectF bounds, LinearGradient gradient, int alpha) {
        reflectionMatrix.reset();
        reflectionMatrix.setScale(1f, Math.max(1f, bounds.height()));
        reflectionMatrix.postTranslate(0f, bounds.top);
        gradient.setLocalMatrix(reflectionMatrix);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(gradient);
        fillPaint.setAlpha(alpha);
        canvas.drawRoundRect(bounds, bounds.height() / 2f, bounds.height() / 2f, fillPaint);
        fillPaint.setShader(null);
        fillPaint.setAlpha(255);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                setPressed(true);
                animateLensTo(1f, PRESS_IN_DURATION_MS, PRESS_EASE);
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                updateFromPosition(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromPosition(event.getX());
                return true;
            case MotionEvent.ACTION_UP:
                updateFromPosition(event.getX());
                flushPendingUserValue();
                setPressed(false);
                animateLensTo(0f, SETTLE_DURATION_MS, SETTLE_EASE);
                releaseParentTouchLock();
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                flushPendingUserValue();
                setPressed(false);
                animateLensTo(0f, SETTLE_DURATION_MS, SETTLE_EASE);
                releaseParentTouchLock();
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

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(SeekBar.class.getName());
        info.setScrollable(true);
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, minimum, maximum, value));
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()
                && arguments != null
                && arguments.containsKey(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)) {
            updateValue(Math.round(arguments.getFloat(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)), true);
            return true;
        }
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
            updateValue(value + 1, true);
            return true;
        }
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            updateValue(value - 1, true);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (lensAnimator != null) {
            lensAnimator.cancel();
            lensAnimator = null;
        }
        removeCallbacks(valueDispatch);
        valueDispatchScheduled = false;
        staticRailLayer = null;
        super.onDetachedFromWindow();
    }

    private void updateFromPosition(float x) {
        // Input may be delivered before onDraw after a size change, so do not
        // derive a fraction from a stale or empty rail RectF.
        configureGeometry();
        float left = track.left;
        float right = Math.max(left + dp(1), track.right);
        float amount = clamp((x - left) / Math.max(1f, right - left));
        visualFraction = amount;
        postInvalidateOnAnimation();
        int next = Math.round(minimum + ((maximum - minimum) * amount));
        updateUserValue(next);
    }

    private void updateValue(int next, boolean fromUser) {
        int clamped = Math.max(minimum, Math.min(maximum, next));
        if (!fromUser && valueDispatchScheduled) {
            removeCallbacks(valueDispatch);
            valueDispatchScheduled = false;
        }
        visualFraction = fractionFor(clamped);
        postInvalidateOnAnimation();
        if (value == clamped) {
            return;
        }
        value = clamped;
        updateContentDescription();
        if (listener != null) {
            listener.onValueChanged(this, value, fromUser);
        }
    }

    private void updateUserValue(int next) {
        int clamped = Math.max(minimum, Math.min(maximum, next));
        if (value == clamped) {
            return;
        }
        value = clamped;
        pendingUserValue = clamped;
        updateContentDescription();
        if (!valueDispatchScheduled) {
            valueDispatchScheduled = true;
            postOnAnimation(valueDispatch);
        }
    }

    private void dispatchPendingUserValue() {
        valueDispatchScheduled = false;
        if (listener != null) {
            listener.onValueChanged(this, pendingUserValue, true);
        }
    }

    private void flushPendingUserValue() {
        if (!valueDispatchScheduled) {
            return;
        }
        removeCallbacks(valueDispatch);
        dispatchPendingUserValue();
    }

    private void animateLensTo(float target, long duration, PathInterpolator interpolator) {
        target = clamp(target);
        if (!ValueAnimator.areAnimatorsEnabled() || !isAttachedToWindow()) {
            lensProgress = target;
            invalidate();
            return;
        }
        if (lensAnimator != null) {
            lensAnimator.cancel();
        }
        if (Math.abs(lensProgress - target) < .001f) {
            postInvalidateOnAnimation();
            return;
        }
        lensAnimator = ValueAnimator.ofFloat(lensProgress, target);
        lensAnimator.setDuration(duration);
        lensAnimator.setInterpolator(interpolator);
        lensAnimator.addUpdateListener(animation -> {
            lensProgress = (float) animation.getAnimatedValue();
            postInvalidateOnAnimation();
        });
        lensAnimator.start();
    }

    private void releaseParentTouchLock() {
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(false);
        }
    }

    private float fractionFor(int sourceValue) {
        return (sourceValue - minimum) / (float) (maximum - minimum);
    }

    private float horizontalInset() {
        // A 30dp inset lets the 60dp expanded lens reach either rail endpoint
        // without clipping against the view's side edges.
        return dp(30);
    }

    private float parkedWidth() {
        return Math.min(dp(PARKED_WIDTH_DP), Math.max(dp(12), track.width()));
    }

    private float parkedHeight() {
        return Math.min(dp(PARKED_HEIGHT_DP), Math.max(dp(10), getHeight() - dp(12)));
    }

    private int systemBlue() {
        return Color.rgb(10, 132, 255);
    }

    private int systemTrack() {
        return palette.dark ? Color.rgb(72, 72, 74) : Color.rgb(225, 225, 225);
    }

    private void updateContentDescription() {
        setContentDescription(accessibilityLabel + ", " + value);
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private float lerp(float start, float end, float amount) {
        return start + (end - start) * clamp(amount);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** API 29 only: stores the immutable inactive slider rail in the GPU display list. */
    @TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29RailLayer {
        private final RenderNode node = new RenderNode("GlassSliderInactiveRail");
        private int width = -1;
        private int height = -1;
        private int railColor;
        private boolean dark;

        void draw(
                Canvas canvas,
                int nextWidth,
                int nextHeight,
                RectF track,
                int nextRailColor,
                boolean nextDark,
                boolean dirty
        ) {
            if (dirty || width != nextWidth || height != nextHeight || railColor != nextRailColor
                    || dark != nextDark || !node.hasDisplayList()) {
                width = nextWidth;
                height = nextHeight;
                railColor = nextRailColor;
                dark = nextDark;
                node.setPosition(0, 0, width, height);
                RecordingCanvas recording = node.beginRecording(width, height);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                float radius = track.height() / 2f;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(railColor);
                recording.drawRoundRect(track, radius, radius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, track.height() * .075f));
                paint.setColor(Color.argb(dark ? 28 : 20, 255, 255, 255));
                recording.drawRoundRect(track, radius, radius, paint);
                node.endRecording();
            }
            canvas.drawRenderNode(node);
        }
    }
}
