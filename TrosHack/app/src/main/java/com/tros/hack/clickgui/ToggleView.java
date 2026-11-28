/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.View;


public class ToggleView extends View implements ThemeAnimationController.Listener {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final PanelTheme theme;
    private final float scale;
    private boolean checked;
    private float progress;

    public ToggleView(Context context, PanelTheme theme, float scale) {
        super(context);
        this.theme = theme;
        this.scale = scale;
    }

    public void setChecked(boolean checked, boolean animate) {
        this.checked = checked;
        float target = checked ? 1f : 0f;
        if (!animate) {
            progress = target;
            invalidate();
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(150);
        animator.addUpdateListener(value -> {
            progress = (float) value.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public boolean isChecked() { return checked; }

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
        if (checked) invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.TOGGLE_WIDTH, scale),
                ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.TOGGLE_HEIGHT, scale));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight();
        float radius = h / 2f;
        paint.setColor(blend(theme.toggleOff(), theme.controlAccent(), progress));
        canvas.drawRoundRect(0, 0, getWidth(), h, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(android.graphics.Color.WHITE);
        float knob = ClickGuiDimensions.dp(getContext(), 7, scale);
        float x = radius + progress * (getWidth() - h);
        canvas.drawCircle(x, radius, knob, paint);
    }

    private int blend(int from, int to, float amount) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * amount),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * amount),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * amount));
    }
}
