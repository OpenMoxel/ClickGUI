package com.mcpixel.pro.ui.clickgui.widget;

import android.graphics.Canvas;

import com.mcpixel.pro.animation.Animation;
import com.mcpixel.pro.animation.Easing;
import com.mcpixel.pro.manager.AnimationManager;
import com.mcpixel.pro.model.BoolSetting;
import com.mcpixel.pro.theme.DinosaurTheme;
import com.mcpixel.pro.util.RenderHelper;

public class BoolWidget extends SettingWidget<BoolSetting> {

    private static final float SWITCH_WIDTH = 22.0f;
    private static final float SWITCH_HEIGHT = 12.0f;
    private static final float SWITCH_RADIUS = 6.0f;
    private static final float KNOB_SIZE_OFF = 6.0f;
    private static final float KNOB_SIZE_ON = 9.0f;
    private static final float KNOB_INSET_OFF = 3.5f;
    private static final float KNOB_INSET_ON = 2.0f;
    private static final float STATE_LAYER_SIZE = 16.0f;
    private static final float KNOB_STRETCH = 3.5f;

    private final Animation toggleAnim;
    private final Animation knobBounceAnim;
    private final Animation hoverAnim;

    public BoolWidget(BoolSetting setting) {
        super(setting);
        float initial = setting.getValue() ? 1.0f : 0.0f;
        toggleAnim = new Animation(Easing.EASE_OUT_CUBIC, DinosaurTheme.ANIM_TOGGLE);
        knobBounceAnim = new Animation(Easing.EASE_OUT_ELASTIC, 450L);
        hoverAnim = new Animation(Easing.EASE_OUT_CUBIC, DinosaurTheme.ANIM_HOVER);
        toggleAnim.snapTo(initial);
        knobBounceAnim.snapTo(initial);
        hoverAnim.snapTo(0.0f);
        AnimationManager.getInstance().register(toggleAnim);
        AnimationManager.getInstance().register(knobBounceAnim);
        AnimationManager.getInstance().register(hoverAnim);
    }

    @Override
    public float getHeight(RenderHelper renderer) {
        return renderer.dp(DinosaurTheme.SETTING_HEIGHT);
    }

    @Override
    public void draw(Canvas canvas, RenderHelper renderer, float x, float y,
                     float width, float touchX, float touchY) {
        updateDrawBounds(x, y, width);

        float target = setting.getValue() ? 1.0f : 0.0f;
        toggleAnim.run(target);
        knobBounceAnim.run(target);

        float t = toggleAnim.getValue();
        float bounce = knobBounceAnim.getValue();

        float sw = renderer.dp(SWITCH_WIDTH);
        float sh = renderer.dp(SWITCH_HEIGHT);
        float sx = x + width - renderer.dp(DinosaurTheme.SETTING_PADDING_X) - sw;
        float sy = y + (getHeight(renderer) - sh) * 0.5f;

        boolean hovered = isInBounds(touchX, touchY, sx - renderer.dp(2.0f),
                sy - renderer.dp(2.0f), sw + renderer.dp(4.0f), sh + renderer.dp(4.0f));
        hoverAnim.run(hovered ? 1.0f : 0.0f);
        float hoverProgress = hoverAnim.getValue();

        float textSize = renderer.sp(DinosaurTheme.SETTING_TEXT_SIZE_SP);
        float textY = renderer.textBaselineForCenter(y + getHeight(renderer) * 0.5f, textSize);
        renderer.drawText(canvas, setting.getDisplayName(),
                x + renderer.dp(DinosaurTheme.SETTING_PADDING_X), textY,
                textSize, DinosaurTheme.settingLabel());

        float switchRadius = renderer.dp(SWITCH_RADIUS);
        renderer.drawRoundRect(canvas, sx, sy, sw, sh, switchRadius,
                DinosaurTheme.switchTrack(t));

        float knobSize = lerp(clamp01(t), renderer.dp(KNOB_SIZE_OFF), renderer.dp(KNOB_SIZE_ON));
        float stretchFactor = 4.0f * t * (1.0f - t);
        float knobW = knobSize + renderer.dp(KNOB_STRETCH) * stretchFactor;
        float inset = lerp(t, renderer.dp(KNOB_INSET_OFF), renderer.dp(KNOB_INSET_ON));
        float knobMinX = sx + inset + knobW * 0.5f;
        float knobMaxX = sx + sw - inset - knobW * 0.5f;
        float knobCx = lerp(bounce, knobMinX, knobMaxX);
        float knobCy = sy + sh * 0.5f;

        if (hoverProgress > 0.02f) {
            float haloSize = renderer.dp(STATE_LAYER_SIZE);
            float haloX = knobCx - haloSize * 0.5f;
            float haloY = knobCy - haloSize * 0.5f;
            renderer.drawRoundRect(canvas, haloX, haloY, haloSize, haloSize,
                    haloSize * 0.5f,
                    DinosaurTheme.stateLayer(DinosaurTheme.TEXT_PRIMARY, hoverProgress, 18));
        }

        float knobRadius = knobSize * 0.5f;
        renderer.drawRoundRect(canvas, knobCx - knobW * 0.5f, knobCy - knobSize * 0.5f,
                knobW, knobSize, knobRadius, DinosaurTheme.switchKnob(t));
    }

    @Override
    public boolean handleTap(float touchX, float touchY, RenderHelper renderer) {
        float sw = renderer.dp(SWITCH_WIDTH);
        float sh = renderer.dp(SWITCH_HEIGHT);
        float sx = getLastDrawX() + getLastDrawWidth()
                - renderer.dp(DinosaurTheme.SETTING_PADDING_X) - sw;
        float sy = getLastDrawY() + (getHeight(renderer) - sh) * 0.5f;
        if (isInBounds(touchX, touchY, sx - renderer.dp(2.0f),
                sy - renderer.dp(2.0f), sw + renderer.dp(4.0f), sh + renderer.dp(4.0f))) {
            setting.toggle();
            return true;
        }
        return false;
    }

    private static float clamp01(float value) {
        if (value < 0.0f) return 0.0f;
        if (value > 1.0f) return 1.0f;
        return value;
    }

    private static float lerp(float t, float a, float b) {
        return a + (b - a) * clamp01(t);
    }
}
