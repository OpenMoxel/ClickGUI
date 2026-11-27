package com.cookie.base;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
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
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.Switch;

/**
 * Liquid Glass switch reconstructed from the supplied recording.
 *
 * <p>The visual track is 63x28dp, the parked capsule is 38x24dp, and a held
 * gesture expands it into a 60x38dp lens. The lens follows a horizontal drag
 * continuously; only the release commits the boolean state at the midpoint.</p>
 */
@SuppressLint("ViewConstructor")
public final class LiquidSwitch extends View {

    public interface OnCheckedChangeListener {
        void onCheckedChanged(LiquidSwitch view, boolean checked);
    }

    private static final float TRACK_WIDTH_DP = 63f;
    private static final float TRACK_HEIGHT_DP = 28f;
    private static final float PARKED_WIDTH_DP = 38f;
    private static final float PARKED_HEIGHT_DP = 24f;
    private static final float LENS_WIDTH_DP = 60f;
    private static final float LENS_HEIGHT_DP = 38f;
    // Measured from the 60fps reference: four frames to form the lens, six
    // frames for the full-size lens to traverse the track, and nine frames to
    // resolve back to the parked capsule. The reference has no overshoot.
    private static final long PRESS_IN_DURATION_MS = 67L;
    private static final long TRACK_TRAVEL_DURATION_MS = 100L;
    private static final long RELEASE_OUT_DURATION_MS = 150L;
    private static final PathInterpolator PRESS_EASE =
            new PathInterpolator(.14f, .82f, .18f, 1f);
    private static final PathInterpolator TRACK_EASE =
            new PathInterpolator(.16f, .78f, .22f, 1f);
    private static final PathInterpolator RELEASE_EASE =
            new PathInterpolator(.22f, .60f, .45f, .65f);

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final RectF thumb = new RectF();
    private final RectF liquidLens = new RectF();
    private final RectF liquidSignal = new RectF();
    private final RectF haloBounds = new RectF();
    private final Path lensClip = new Path();
    private final Matrix reflectionMatrix = new Matrix();
    private final Matrix haloMatrix = new Matrix();
    private final LinearGradient lensReflection = new LinearGradient(
            0f, 0f, 0f, 1f,
            new int[]{
                    Color.argb(238, 255, 255, 255),
                    Color.argb(54, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Color.argb(210, 255, 255, 255)
            },
            new float[]{0f, .18f, .56f, 1f},
            Shader.TileMode.CLAMP
    );
    private final LinearGradient parkedReflection = new LinearGradient(
            0f, 0f, 0f, 1f,
            new int[]{
                    Color.argb(100, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Color.argb(38, 226, 232, 242)
            },
            new float[]{0f, .62f, 1f},
            Shader.TileMode.CLAMP
    );
    private final RadialGradient haloShader = new RadialGradient(
            0f, 0f, 1f,
            new int[]{
                    Color.argb(105, 18, 28, 43),
                    Color.argb(34, 18, 28, 43),
                    Color.TRANSPARENT
            },
            new float[]{0f, .60f, 1f},
            Shader.TileMode.CLAMP
    );

    private GlassPalette palette;
    private boolean checked;
    private float progress;
    private float lensProgress;
    private String accessibilityLabel = "Module switch";
    private OnCheckedChangeListener listener;
    private ValueAnimator progressAnimator;
    private ValueAnimator lensAnimator;
    private final int touchSlop;
    private float downX;
    private float dragAnchorX;
    private float dragAnchorProgress;
    private boolean checkedAtDown;
    private boolean dragging;
    private int motionGeneration;
    private boolean staticLayerDirty = true;
    private Api29TrackLayer staticTrackLayer;

    public LiquidSwitch(Context context, GlassPalette palette) {
        super(context);
        this.palette = palette;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);
        // Do not force a software layer: every effect below is drawn by the
        // hardware Canvas, with a normal Canvas fallback on older releases.
        updateContentDescription();
    }

    public void setPalette(GlassPalette palette) {
        this.palette = palette;
        staticLayerDirty = true;
        invalidate();
    }

    public boolean isChecked() {
        return checked;
    }

    public void setAccessibilityLabel(String label) {
        accessibilityLabel = label;
        updateContentDescription();
    }

    public void setChecked(boolean checked, boolean notify) {
        // External state updates do not synthesize a touch interaction, but
        // they still interrupt an in-flight one cleanly.
        abortMotionSequence();
        commitCheckedState(checked, notify);
        animateProgressTo(checked ? 1f : 0f, TRACK_TRAVEL_DURATION_MS, TRACK_EASE, null);
        if (lensProgress > .001f) {
            animateLensTo(0f, durationForDistance(RELEASE_OUT_DURATION_MS,
                    lensProgress, 0f), RELEASE_EASE, null);
        }
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(dp(72), widthMeasureSpec),
                resolveSize(dp(48), heightMeasureSpec)
        );
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        staticLayerDirty = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        configureGeometry();

        float state = clamp(progress);
        int trackColor = GlassPalette.blend(systemOff(), systemGreen(), state);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(trackColor);
        fillPaint.setAlpha(255);
        fillPaint.setShader(null);
        canvas.drawRoundRect(track, track.height() / 2f, track.height() / 2f, fillPaint);
        drawTrackDecoration(canvas);

        float parkedWidth = parkedWidth();
        float parkedHeight = parkedHeight();
        float inset = parkedInset(parkedWidth);
        float offCenter = track.left + inset + parkedWidth / 2f;
        float onCenter = track.right - inset - parkedWidth / 2f;
        float centerX = lerp(offCenter, Math.max(offCenter, onCenter), state);
        float centerY = track.centerY();

        if (lensProgress > .001f) {
            drawLiquidLens(canvas, centerX, centerY, trackColor, lensProgress);
        } else {
            drawParkedCapsule(canvas, centerX, centerY, parkedWidth, parkedHeight);
        }
    }

    private void configureGeometry() {
        float width = Math.min(dp(TRACK_WIDTH_DP), Math.max(dp(1), getWidth() - dp(8)));
        float height = Math.min(dp(TRACK_HEIGHT_DP), Math.max(dp(1), getHeight() - dp(12)));
        float left = (getWidth() - width) / 2f;
        float top = (getHeight() - height) / 2f;
        track.set(left, top, left + width, top + height);
    }

    private void drawTrackDecoration(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && canvas.isHardwareAccelerated()) {
            if (staticTrackLayer == null) {
                staticTrackLayer = new Api29TrackLayer();
            }
            staticTrackLayer.draw(canvas, getWidth(), getHeight(), track, palette.dark,
                    staticLayerDirty);
            staticLayerDirty = false;
            return;
        }
        drawTrackDecorationFallback(canvas, track, palette.dark);
    }

    private void drawTrackDecorationFallback(Canvas canvas, RectF bounds, boolean dark) {
        float radius = bounds.height() / 2f;
        fallbackTrackPaint.setStyle(Paint.Style.STROKE);
        fallbackTrackPaint.setStrokeWidth(Math.max(1f, dp(.75f)));
        fallbackTrackPaint.setColor(Color.argb(dark ? 45 : 70, 255, 255, 255));
        canvas.drawRoundRect(bounds, radius, radius, fallbackTrackPaint);
        fallbackTrackPaint.setColor(Color.argb(dark ? 38 : 28, 0, 0, 0));
        fallbackTrackPaint.setStrokeWidth(Math.max(1f, dp(.5f)));
        canvas.drawRoundRect(bounds, radius, radius, fallbackTrackPaint);
        fallbackTrackPaint.setStyle(Paint.Style.FILL);
    }

    private void drawParkedCapsule(
            Canvas canvas,
            float centerX,
            float centerY,
            float width,
            float height
    ) {
        float radius = height / 2f;
        thumb.set(centerX - width / 2f, centerY - height / 2f,
                centerX + width / 2f, centerY + height / 2f);
        drawHalo(canvas, thumb, .62f, dp(2f));

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(null);
        fillPaint.setAlpha(255);
        fillPaint.setColor(palette.dark ? Color.rgb(250, 250, 252) : Color.WHITE);
        canvas.drawRoundRect(thumb, radius, radius, fillPaint);
        drawReflection(canvas, thumb, parkedReflection, 150);

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(.6f)));
        edgePaint.setColor(Color.argb(palette.dark ? 74 : 92, 255, 255, 255));
        canvas.drawRoundRect(thumb, radius, radius, edgePaint);
        edgePaint.setStyle(Paint.Style.FILL);
    }

    private void drawLiquidLens(
            Canvas canvas,
            float centerX,
            float centerY,
            int trackColor,
            float amount
    ) {
        float expansion = clamp(amount);
        float optical = smoothStep(expansion);
        float width = lerp(parkedWidth(), dp(LENS_WIDTH_DP), expansion);
        float height = lerp(parkedHeight(), dp(LENS_HEIGHT_DP), expansion);
        float radius = height / 2f;
        liquidLens.set(centerX - width / 2f, centerY - height / 2f,
                centerX + width / 2f, centerY + height / 2f);
        drawHalo(canvas, liquidLens, lerp(.70f, 1f, optical), dp(4f));

        lensClip.reset();
        lensClip.addRoundRect(liquidLens, radius, radius, Path.Direction.CW);
        int checkpoint = canvas.save();
        canvas.clipPath(lensClip);

        // Only locally-owned content is re-drawn inside the lens. This is a
        // visual refraction cue, not an attempt to read another app's pixels.
        float refractionOffset = lerp(dp(.55f), dp(1.8f), optical)
                * (clamp(progress) - .5f) * 2f;
        canvas.save();
        canvas.scale(lerp(1f, 1.065f, optical), lerp(1f, 1.11f, optical),
                centerX, centerY);
        canvas.translate(refractionOffset, 0f);
        fillPaint.setShader(null);
        fillPaint.setAlpha(Math.round(154 * optical));
        fillPaint.setColor(trackColor);
        canvas.drawRoundRect(track, track.height() / 2f, track.height() / 2f, fillPaint);
        canvas.restore();

        float signalInset = lerp(dp(3f), dp(6f), optical);
        float signalHeight = lerp(track.height() * .72f, track.height() * .78f, optical);
        liquidSignal.set(liquidLens.left + signalInset, centerY - signalHeight / 2f,
                liquidLens.right - signalInset, centerY + signalHeight / 2f);
        fillPaint.setColor(trackColor);
        fillPaint.setAlpha(Math.round(48 + 108 * optical));
        canvas.drawRoundRect(liquidSignal, signalHeight / 2f, signalHeight / 2f, fillPaint);
        canvas.restoreToCount(checkpoint);

        fillPaint.setShader(null);
        fillPaint.setColor(Color.rgb(250, 253, 255));
        // Keep the track visibly transmitted through the glass. The prior
        // opaque white wash made the held state read as a conventional thumb.
        fillPaint.setAlpha(Math.round(42 + 66 * optical));
        canvas.drawRoundRect(liquidLens, radius, radius, fillPaint);
        drawReflection(canvas, liquidLens, lensReflection, Math.round(188 * optical));

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(.9f)));
        // The recorded lens has a dark upper-left pressure edge, a warm lower
        // shoulder, and a cool right/bottom edge; all three fade with pressure.
        edgePaint.setColor(Color.argb(Math.round(94 * optical), 20, 30, 36));
        canvas.drawArc(liquidLens, 135f, 112f, false, edgePaint);
        edgePaint.setColor(Color.argb(Math.round(124 * optical), 255, 195, 86));
        canvas.drawArc(liquidLens, 158f, 96f, false, edgePaint);
        edgePaint.setColor(Color.argb(Math.round(170 * optical), 76, 204, 255));
        canvas.drawArc(liquidLens, 302f, 154f, false, edgePaint);
        edgePaint.setColor(Color.argb(Math.round(152 * optical), 255, 255, 255));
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
        fillPaint.setAlpha(Math.round((palette.dark ? 106 : 84) * amount));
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
                // A touch can arrive before the first draw after a layout pass;
                // keep drag distance based on the current measured geometry.
                configureGeometry();
                abortMotionSequence();
                downX = event.getX();
                dragAnchorX = downX;
                dragAnchorProgress = progress;
                checkedAtDown = checked;
                dragging = false;
                setPressed(true);
                animateLensTo(1f, durationForDistance(PRESS_IN_DURATION_MS,
                        lensProgress, 1f), PRESS_EASE, null);
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(event.getX() - downX) > touchSlop) {
                    dragging = true;
                    dragAnchorX = event.getX();
                    dragAnchorProgress = progress;
                }
                if (dragging) {
                    progress = clamp(dragAnchorProgress + (event.getX() - dragAnchorX) / thumbTravel());
                    postInvalidateOnAnimation();
                }
                return true;
            case MotionEvent.ACTION_UP:
                setPressed(false);
                if (dragging) {
                    boolean nextChecked = progress >= .5f;
                    startInteractionCommit(nextChecked, nextChecked != checkedAtDown);
                } else if (isInside(event)) {
                    performClick();
                } else {
                    startInteractionCommit(checkedAtDown, false);
                }
                dragging = false;
                releaseParentTouchLock();
                return true;
            case MotionEvent.ACTION_CANCEL:
                setPressed(false);
                dragging = false;
                startInteractionCommit(checkedAtDown, false);
                releaseParentTouchLock();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        startInteractionCommit(!checked, true);
        return true;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(Switch.class.getName());
        info.setCheckable(true);
        info.setChecked(checked);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_CLICK) {
            performClick();
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    @Override
    protected void onDetachedFromWindow() {
        abortMotionSequence();
        staticTrackLayer = null;
        super.onDetachedFromWindow();
    }

    /** Keeps the liquid material intact until the track finishes settling. */
    private void startInteractionCommit(boolean target, boolean notify) {
        final int sequence = ++motionGeneration;
        cancelProgressAnimator();
        commitCheckedState(target, notify);
        if (sequence != motionGeneration) {
            return;
        }
        animateLensTo(1f, durationForDistance(PRESS_IN_DURATION_MS, lensProgress, 1f),
                PRESS_EASE, () -> {
                    if (sequence != motionGeneration) {
                        return;
                    }
                    animateProgressTo(target ? 1f : 0f,
                            durationForDistance(TRACK_TRAVEL_DURATION_MS, progress,
                                    target ? 1f : 0f),
                            TRACK_EASE, () -> {
                                if (sequence != motionGeneration) {
                                    return;
                                }
                                animateLensTo(0f, durationForDistance(RELEASE_OUT_DURATION_MS,
                                        lensProgress, 0f), RELEASE_EASE, null);
                            });
                });
    }

    private void commitCheckedState(boolean nextChecked, boolean notify) {
        boolean changed = checked != nextChecked;
        checked = nextChecked;
        updateContentDescription();
        if (notify && changed && listener != null) {
            listener.onCheckedChanged(this, nextChecked);
        }
    }

    private void animateProgressTo(
            float target,
            long duration,
            TimeInterpolator interpolator,
            Runnable onEnd
    ) {
        target = clamp(target);
        if (!ValueAnimator.areAnimatorsEnabled() || !isAttachedToWindow()) {
            progress = target;
            invalidate();
            runAnimationEnd(onEnd);
            return;
        }
        cancelProgressAnimator();
        if (Math.abs(progress - target) < .001f) {
            postInvalidateOnAnimation();
            runAnimationEnd(onEnd);
            return;
        }
        final ValueAnimator animator = ValueAnimator.ofFloat(progress, target);
        progressAnimator = animator;
        animator.setDuration(Math.max(1L, duration));
        animator.setInterpolator(interpolator);
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            postInvalidateOnAnimation();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean canceled;

            @Override
            public void onAnimationCancel(Animator animation) {
                canceled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (progressAnimator == animator) {
                    progressAnimator = null;
                }
                if (!canceled) {
                    runAnimationEnd(onEnd);
                }
            }
        });
        animator.start();
    }

    private void animateLensTo(
            float target,
            long duration,
            TimeInterpolator interpolator,
            Runnable onEnd
    ) {
        target = clamp(target);
        if (!ValueAnimator.areAnimatorsEnabled() || !isAttachedToWindow()) {
            lensProgress = target;
            invalidate();
            runAnimationEnd(onEnd);
            return;
        }
        cancelLensAnimator();
        if (Math.abs(lensProgress - target) < .001f) {
            postInvalidateOnAnimation();
            runAnimationEnd(onEnd);
            return;
        }
        final ValueAnimator animator = ValueAnimator.ofFloat(lensProgress, target);
        lensAnimator = animator;
        animator.setDuration(Math.max(1L, duration));
        animator.setInterpolator(interpolator);
        animator.addUpdateListener(animation -> {
            lensProgress = (float) animation.getAnimatedValue();
            postInvalidateOnAnimation();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean canceled;

            @Override
            public void onAnimationCancel(Animator animation) {
                canceled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (lensAnimator == animator) {
                    lensAnimator = null;
                }
                if (!canceled) {
                    runAnimationEnd(onEnd);
                }
            }
        });
        animator.start();
    }

    private void cancelProgressAnimator() {
        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator = null;
        }
    }

    private void cancelLensAnimator() {
        if (lensAnimator != null) {
            lensAnimator.cancel();
            lensAnimator = null;
        }
    }

    private void abortMotionSequence() {
        motionGeneration++;
        cancelProgressAnimator();
        cancelLensAnimator();
    }

    private long durationForDistance(long fullDuration, float from, float target) {
        return Math.max(1L, Math.round(fullDuration * Math.abs(clamp(target) - clamp(from))));
    }

    private void runAnimationEnd(Runnable onEnd) {
        if (onEnd != null) {
            onEnd.run();
        }
    }

    private boolean isInside(MotionEvent event) {
        return event.getX() >= 0f && event.getX() <= getWidth()
                && event.getY() >= 0f && event.getY() <= getHeight();
    }

    private void releaseParentTouchLock() {
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(false);
        }
    }

    private float parkedWidth() {
        return Math.min(dp(PARKED_WIDTH_DP), Math.max(dp(12), track.width() - dp(4)));
    }

    private float parkedHeight() {
        return Math.min(dp(PARKED_HEIGHT_DP), Math.max(dp(10), track.height() - dp(4)));
    }

    private float parkedInset(float parkedWidth) {
        return Math.min(dp(2f), Math.max(0f, (track.width() - parkedWidth) / 2f));
    }

    private float thumbTravel() {
        float width = parkedWidth();
        float inset = parkedInset(width);
        return Math.max(1f, track.width() - width - inset * 2f);
    }

    private int systemGreen() {
        return palette.dark ? Color.rgb(48, 209, 88) : Color.rgb(52, 199, 89);
    }

    private int systemOff() {
        return palette.dark ? Color.rgb(58, 58, 60) : Color.rgb(199, 199, 204);
    }

    private void updateContentDescription() {
        setContentDescription(accessibilityLabel + ", " + (checked ? "on" : "off"));
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private float lerp(float start, float end, float amount) {
        return start + (end - start) * clamp(amount);
    }

    private float smoothStep(float amount) {
        float clamped = clamp(amount);
        return clamped * clamped * (3f - 2f * clamped);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** API 29 only: caches geometry that is independent from the moving lens. */
    @TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29TrackLayer {
        private final RenderNode node = new RenderNode("LiquidSwitchTrackDecoration");
        private int width = -1;
        private int height = -1;
        private boolean dark;

        void draw(
                Canvas canvas,
                int nextWidth,
                int nextHeight,
                RectF track,
                boolean nextDark,
                boolean dirty
        ) {
            if (dirty || width != nextWidth || height != nextHeight || dark != nextDark
                    || !node.hasDisplayList()) {
                width = nextWidth;
                height = nextHeight;
                dark = nextDark;
                node.setPosition(0, 0, width, height);
                RecordingCanvas recording = node.beginRecording(width, height);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                float radius = track.height() / 2f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, track.height() * .027f));
                paint.setColor(Color.argb(dark ? 45 : 70, 255, 255, 255));
                recording.drawRoundRect(track, radius, radius, paint);
                paint.setStrokeWidth(Math.max(1f, track.height() * .018f));
                paint.setColor(Color.argb(dark ? 38 : 28, 0, 0, 0));
                recording.drawRoundRect(track, radius, radius, paint);
                node.endRecording();
            }
            canvas.drawRenderNode(node);
        }
    }
}
