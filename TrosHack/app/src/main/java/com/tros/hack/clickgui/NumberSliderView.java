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
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

import com.tros.hack.model.NumberSetting;
import com.tros.hack.util.UiUtils;

public class NumberSliderView extends View implements ThemeAnimationController.Listener {
    public interface Listener { void onValueChanged(); }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final NumberSetting setting;
    private final PanelTheme theme;
    private final Listener listener;
    private final float scale;
    private final Matrix fromMatrix = new Matrix();
    private final Matrix toMatrix = new Matrix();
    private LinearGradient fromShader;
    private LinearGradient toShader;
    private int shaderGeneration = -1;
    private int shaderWidth = -1;

    public NumberSliderView(Context context, NumberSetting setting,
                            PanelTheme theme, float scale, Listener listener) {
        super(context);
        this.setting = setting;
        this.theme = theme;
        this.scale = scale;
        this.listener = listener;
        setClickable(true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec),
                ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.SLIDER_TOUCH_HEIGHT, scale));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float padding = ClickGuiDimensions.dp(getContext(), 2, scale);
        float centerY = getHeight() / 2f;
        float end = getWidth() - padding;
        float fraction = (setting.getValue() - setting.getMin()) / (setting.getMax() - setting.getMin());
        float x = padding + fraction * (end - padding);
        float trackHeight = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.SLIDER_TRACK_HEIGHT, scale);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(theme.trackOff());
        canvas.drawRoundRect(padding, centerY - trackHeight / 2f, end,
                centerY + trackHeight / 2f, trackHeight / 2f, trackHeight / 2f, paint);
        if (theme.isAdvanced()) {
            drawAdvancedProgress(canvas, padding, centerY, x, trackHeight);
        } else {
            paint.setColor(theme.controlAccent());
            canvas.drawRoundRect(padding, centerY - trackHeight / 2f, x,
                    centerY + trackHeight / 2f, trackHeight / 2f, trackHeight / 2f, paint);
        }
        float thumb = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.SLIDER_THUMB_RADIUS, scale);
        paint.setColor(theme.panelSurface());
        canvas.drawCircle(x, centerY, thumb + UiUtils.dp(getContext(), 3), paint);
        paint.setColor(android.graphics.Color.WHITE);
        canvas.drawCircle(x, centerY, thumb, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                || event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            getParent().requestDisallowInterceptTouchEvent(true);
            float padding = ClickGuiDimensions.dp(getContext(), 2, scale);
            float fraction = Math.max(0f, Math.min(1f,
                    (event.getX() - padding) / Math.max(1f, getWidth() - 2 * padding)));
            setting.setValue(setting.getMin() + fraction * (setting.getMax() - setting.getMin()));
            invalidate();
            listener.onValueChanged();
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP
                || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            getParent().requestDisallowInterceptTouchEvent(false);
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (theme.isAdvanced()) ThemeAnimationController.get().addListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (theme.isAdvanced()) ThemeAnimationController.get().removeListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    public void onThemeAnimationFrame() {
        invalidate();
    }

    private void drawAdvancedProgress(Canvas canvas, float start, float centerY, float end,
                                      float trackHeight) {
        if (end <= start) return;
        ensureShaders();
        ThemeAnimationController controller = ThemeAnimationController.get();
        float translation = getWidth() * controller.getPhase();
        fromMatrix.setTranslate(translation, 0f);
        toMatrix.setTranslate(translation, 0f);
        fromShader.setLocalMatrix(fromMatrix);
        toShader.setLocalMatrix(toMatrix);
        float transition = controller.getTransitionProgress();
        float top = centerY - trackHeight / 2f;
        float bottom = centerY + trackHeight / 2f;
        if (transition < 1f) {
            paint.setShader(fromShader);
            paint.setAlpha(Math.round(255f * (1f - transition)));
            canvas.drawRoundRect(start, top, end, bottom, trackHeight / 2f, trackHeight / 2f, paint);
        }
        paint.setShader(toShader);
        paint.setAlpha(Math.round(255f * transition));
        canvas.drawRoundRect(start, top, end, bottom, trackHeight / 2f, trackHeight / 2f, paint);
        paint.setShader(null);
        paint.setAlpha(255);
    }

    private void ensureShaders() {
        ThemeAnimationController controller = ThemeAnimationController.get();
        int generation = controller.getPaletteGeneration();
        int width = getWidth();
        if (fromShader != null && shaderGeneration == generation && shaderWidth == width) return;
        shaderGeneration = generation;
        shaderWidth = width;
        float shaderEnd = Math.max(1f, width);
        fromShader = new LinearGradient(0f, 0f, shaderEnd, 0f,
                controller.getFromColors().clone(), controller.getPositions(), Shader.TileMode.REPEAT);
        toShader = new LinearGradient(0f, 0f, shaderEnd, 0f,
                controller.getToColors().clone(), controller.getPositions(), Shader.TileMode.REPEAT);
    }
}
