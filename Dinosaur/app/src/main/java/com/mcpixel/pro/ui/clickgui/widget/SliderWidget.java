package com.mcpixel.pro.ui.clickgui.widget;

import android.graphics.Canvas;

import com.mcpixel.pro.animation.Animation;
import com.mcpixel.pro.animation.Easing;
import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.SliderSetting;
import com.mcpixel.pro.theme.DinosaurTheme;
import com.mcpixel.pro.util.RenderHelper;

/**
 * Minimal thumbless slider for a {@link SliderSetting}.
 *
 * <p>Layout: one text row (label left, value right) with a single fully rounded
 * track below. The track is just a background pill plus an accent fill whose
 * width represents the current value — no thumb, no gradient, no shadow.
 *
 * <p>The fill width eases toward its target via {@code fillWidthAnim}
 * (EASE_OUT_CUBIC) instead of jumping. The widget only renders and forwards
 * touch positions; the value itself lives in the {@link SliderSetting}.
 */
public class SliderWidget extends SettingWidget<SliderSetting> {

    private static final float TRACK_TOP_GAP = 4.0f;
    private static final float TRACK_BOTTOM_GAP = 5.0f;
    private static final float TRACK_HIT_SLOP_X = 16.0f;
    private static final float LABEL_VALUE_GAP = 8.0f;

    private final Animation fillWidthAnim;
    private boolean dragging;

    // Track geometry, computed once per draw() and reused by touch handling.
    private float trackX;
    private float trackY;
    private float trackW;
    private float trackH;

    // Cached strings so draw() does not reformat/re-truncate every frame.
    private float cachedValue = Float.NaN;
    private String valueText = "";
    private float cachedLabelMaxW = -1.0f;
    private float cachedLabelTextSize = -1.0f;
    private String labelText = "";

    public SliderWidget(SliderSetting setting) {
        super(setting);
        fillWidthAnim = new Animation(Easing.EASE_OUT_CUBIC, DinosaurTheme.ANIM_TOGGLE);
        fillWidthAnim.snapTo(0.0f);
        AnimationManager.getInstance().register(fillWidthAnim);
    }

    @Override
    public float getHeight(RenderHelper renderer) {
        return renderer.dp(DinosaurTheme.SETTING_HEIGHT
                + TRACK_TOP_GAP
                + DinosaurTheme.SLIDER_HEIGHT
                + TRACK_BOTTOM_GAP);
    }

    @Override
    public void draw(Canvas canvas, RenderHelper renderer, float x, float y,
                     float width, float touchX, float touchY) {
        updateDrawBounds(x, y, width);

        float paddingX = renderer.dp(DinosaurTheme.SETTING_PADDING_X);
        float textSize = renderer.sp(DinosaurTheme.SETTING_TEXT_SIZE_SP);
        float labelAreaH = renderer.dp(DinosaurTheme.SETTING_HEIGHT);
        float baseline = renderer.textBaselineForCenter(y + labelAreaH * 0.5f, textSize);

        trackX = x + paddingX;
        trackY = y + labelAreaH + renderer.dp(TRACK_TOP_GAP);
        trackW = width - paddingX * 2.0f;
        trackH = renderer.dp(DinosaurTheme.SLIDER_HEIGHT);

        float value = setting.getValue();
        if (value != cachedValue) {
            cachedValue = value;
            valueText = setting.getDisplayValue();
        }
        float valueW = renderer.textWidth(valueText, textSize);
        float valueX = x + width - paddingX - valueW;
        float labelMaxW = valueX - x - paddingX - renderer.dp(LABEL_VALUE_GAP);

        drawLabel(canvas, renderer, x + paddingX, baseline, textSize, labelMaxW);
        drawValue(canvas, renderer, valueX, baseline, textSize);
        drawTrackBackground(canvas, renderer);
        drawTrackFill(canvas, renderer);
    }

    private void drawLabel(Canvas canvas, RenderHelper renderer, float labelX,
                            float baseline, float textSize, float maxWidth) {
        if (maxWidth != cachedLabelMaxW || textSize != cachedLabelTextSize) {
            cachedLabelMaxW = maxWidth;
            cachedLabelTextSize = textSize;
            labelText = renderer.truncateText(setting.getDisplayName(), textSize, maxWidth);
        }
        renderer.drawText(canvas, labelText, labelX, baseline, textSize,
                DinosaurTheme.settingLabel());
    }

    private void drawValue(Canvas canvas, RenderHelper renderer, float valueX,
                            float baseline, float textSize) {
        renderer.drawText(canvas, valueText, valueX, baseline, textSize,
                DinosaurTheme.settingLabelMuted());
    }

    private void drawTrackBackground(Canvas canvas, RenderHelper renderer) {
        renderer.drawRoundRect(canvas, trackX, trackY, trackW, trackH,
                trackH * 0.5f, DinosaurTheme.sliderTrack());
    }

    private void drawTrackFill(Canvas canvas, RenderHelper renderer) {
        float targetFill = trackW * clamp01(setting.getRatio());
        fillWidthAnim.run(targetFill);
        float fillW = clamp(fillWidthAnim.getValue(), 0.0f, trackW);
        if (fillW > 0.5f) {
            renderer.drawRoundRect(canvas, trackX, trackY, fillW, trackH,
                    trackH * 0.5f, DinosaurTheme.sliderActive());
        }
    }

    @Override
    public boolean handleTap(float touchX, float touchY, RenderHelper renderer) {
        if (trackW <= 0.0f) return false;
        float hitSlop = renderer.dp(TRACK_HIT_SLOP_X);
        float hitLeft = trackX - hitSlop;
        float hitRight = trackX + trackW + hitSlop;
        float hitTop = getLastDrawY();
        float hitBottom = hitTop + getHeight(renderer);
        if (isInBounds(touchX, touchY, hitLeft, hitTop,
                hitRight - hitLeft, hitBottom - hitTop)) {
            dragging = true;
            setting.setFromRatio(clamp01((touchX - trackX) / trackW));
            return true;
        }
        return false;
    }

    @Override
    public boolean handleDrag(float touchX, float touchY, RenderHelper renderer) {
        if (!dragging || trackW <= 0.0f) return false;
        setting.setFromRatio(clamp01((touchX - trackX) / trackW));
        return true;
    }

    @Override
    public boolean handleRelease(RenderHelper renderer) {
        if (!dragging) return false;
        dragging = false;
        return true;
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    private static float clamp01(float value) {
        return clamp(value, 0.0f, 1.0f);
    }
}
