package com.mcpixel.pro.ui.clickgui.widget;

import android.graphics.Canvas;

import com.mcpixel.pro.animation.Animation;
import com.mcpixel.pro.animation.Easing;
import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.ModeSetting;
import com.mcpixel.pro.theme.DinosaurTheme;
import com.mcpixel.pro.util.RenderHelper;

import java.util.List;

/**
 * Segmented mode selector for a {@link ModeSetting}.
 *
 * <p>Layout: label row on top, one row of equal-width rounded segments below —
 * all modes visible at once, exactly one active. The white highlight pill
 * slides from the previous segment to the newly selected one via
 * {@code selectedXAnim} (EASE_OUT_CUBIC); segment text colors crossfade with
 * the highlight position. The selected mode itself lives in the setting —
 * this widget only renders and forwards taps.
 */
public class ModeWidget extends SettingWidget<ModeSetting> {

    private static final float ROW_GAP = 4.0f;
    private static final float BOTTOM_GAP = 5.0f;
    private static final float SEGMENT_GAP = 3.0f;
    private static final float SEGMENT_TEXT_SIZE_SP = 9.0f;
    private static final float SEGMENT_TEXT_PADDING = 3.0f;
    private static final float TAP_SLOP_Y = 4.0f;

    private final Animation selectedXAnim;
    private boolean highlightInit;

    // Segment geometry, computed once per draw() and reused by touch handling.
    private float segmentsX;
    private float segmentsY;
    private float segmentW;
    private float segmentH;
    private float segmentGap;

    // Cached truncated labels so draw() never re-measures unchanged text.
    private final String[] segmentLabels;
    private float cachedSegmentW = -1.0f;
    private float cachedTextSize = -1.0f;

    public ModeWidget(ModeSetting setting) {
        super(setting);
        segmentLabels = new String[setting.getModes().size()];
        selectedXAnim = new Animation(Easing.EASE_OUT_CUBIC, DinosaurTheme.ANIM_TOGGLE);
        AnimationManager.getInstance().register(selectedXAnim);
    }

    @Override
    public float getHeight(RenderHelper renderer) {
        return renderer.dp(DinosaurTheme.SETTING_HEIGHT
                + ROW_GAP
                + DinosaurTheme.INPUT_HEIGHT
                + BOTTOM_GAP);
    }

    @Override
    public void draw(Canvas canvas, RenderHelper renderer, float x, float y,
                     float width, float touchX, float touchY) {
        updateDrawBounds(x, y, width);

        float paddingX = renderer.dp(DinosaurTheme.SETTING_PADDING_X);
        float labelTextSize = renderer.sp(DinosaurTheme.SETTING_TEXT_SIZE_SP);
        float labelAreaH = renderer.dp(DinosaurTheme.SETTING_HEIGHT);

        renderer.drawText(canvas, setting.getDisplayName(), x + paddingX,
                renderer.textBaselineForCenter(y + labelAreaH * 0.5f, labelTextSize),
                labelTextSize, DinosaurTheme.settingLabel());

        List<String> modes = setting.getModes();
        int count = modes.size();
        if (count == 0) return;

        segmentGap = renderer.dp(SEGMENT_GAP);
        segmentsX = x + paddingX;
        segmentsY = y + labelAreaH + renderer.dp(ROW_GAP);
        segmentH = renderer.dp(DinosaurTheme.INPUT_HEIGHT);
        segmentW = (width - paddingX * 2.0f - segmentGap * (count - 1)) / count;
        float radius = renderer.dp(DinosaurTheme.INPUT_RADIUS);
        float textSize = renderer.sp(SEGMENT_TEXT_SIZE_SP);

        for (int i = 0; i < count; i++) {
            renderer.drawRoundRect(canvas, segmentX(i), segmentsY, segmentW, segmentH,
                    radius, DinosaurTheme.modeSegment());
        }

        float targetX = segmentX(setting.getSelectedIndex());
        if (!highlightInit) {
            highlightInit = true;
            selectedXAnim.snapTo(targetX);
        }
        selectedXAnim.run(targetX);
        float selectedX = selectedXAnim.getValue();
        renderer.drawRoundRect(canvas, selectedX, segmentsY, segmentW, segmentH,
                radius, DinosaurTheme.modeHighlight());

        updateSegmentLabels(renderer, textSize);
        float highlightCenter = selectedX + segmentW * 0.5f;
        float baseline = renderer.textBaselineForCenter(segmentsY + segmentH * 0.5f, textSize);
        for (int i = 0; i < count; i++) {
            float segCenter = segmentX(i) + segmentW * 0.5f;
            float coverage = 1.0f - Math.min(1.0f,
                    Math.abs(highlightCenter - segCenter) / (segmentW + segmentGap));
            int textColor = DinosaurTheme.lerp(DinosaurTheme.modeTextNormal(),
                    DinosaurTheme.modeTextSelected(), coverage);
            String label = segmentLabels[i];
            float textW = renderer.textWidth(label, textSize);
            renderer.drawText(canvas, label, segCenter - textW * 0.5f, baseline,
                    textSize, textColor);
        }
    }

    private float segmentX(int index) {
        return segmentsX + index * (segmentW + segmentGap);
    }

    private void updateSegmentLabels(RenderHelper renderer, float textSize) {
        if (segmentW == cachedSegmentW && textSize == cachedTextSize) return;
        cachedSegmentW = segmentW;
        cachedTextSize = textSize;
        float maxTextW = segmentW - renderer.dp(SEGMENT_TEXT_PADDING) * 2.0f;
        List<String> modes = setting.getModes();
        for (int i = 0; i < segmentLabels.length; i++) {
            segmentLabels[i] = renderer.truncateText(modes.get(i), textSize, maxTextW);
        }
    }

    @Override
    public boolean handleTap(float touchX, float touchY, RenderHelper renderer) {
        int count = setting.getModes().size();
        if (count == 0 || segmentW <= 0.0f) return false;
        float slopY = renderer.dp(TAP_SLOP_Y);
        if (touchY < segmentsY - slopY || touchY > segmentsY + segmentH + slopY) return false;
        float relativeX = touchX - segmentsX;
        float totalW = count * segmentW + (count - 1) * segmentGap;
        if (relativeX < 0.0f || relativeX > totalW) return false;
        int index = Math.min(count - 1, (int) (relativeX / (segmentW + segmentGap)));
        setting.setSelectedIndex(index);
        return true;
    }
}
