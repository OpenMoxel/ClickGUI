package com.mcpixel.pro.ui.backdrop;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

/**
 * 背景层实际绘制的 View。
 *
 * <p>只做两件低成本的事：</p>
 * <ul>
 *     <li>绘制一层半透明暗色遮罩（所有版本都有）；</li>
 *     <li>系统模糊不可用时，再叠一层极淡的静态磨砂渐变，作为旧系统的兜底观感。</li>
 * </ul>
 *
 * <p>不截图、不做逐帧模糊、不持有 Activity；画面内容由 SurfaceFlinger 在
 * {@link BlurBackdrop} 请求的 FLAG_BLUR_BEHIND 后完成。</p>
 */
@SuppressLint("ViewConstructor")
final class BackdropView extends View {

    /** 有系统实时模糊时，暗色遮罩可以浅一些。 */
    private static final int SYSTEM_SCRIM_COLOR = 0x70000000;
    /** 旧系统兜底时没有实时模糊，遮罩略深，避免背后画面过硬。 */
    private static final int FALLBACK_SCRIM_COLOR = 0x8C000000;

    private static final int FROST_TOP_COLOR = 0x14FFFFFF;
    private static final int FROST_MID_COLOR = 0x00FFFFFF;
    private static final int FROST_BOTTOM_COLOR = 0x0AFFFFFF;

    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frostPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int scrimColor;
    private final boolean fallback;

    private float progress;

    BackdropView(Context context, boolean fallback) {
        super(context);
        this.fallback = fallback;
        this.scrimColor = fallback ? FALLBACK_SCRIM_COLOR : SYSTEM_SCRIM_COLOR;
        scrimPaint.setStyle(Paint.Style.FILL);
        frostPaint.setStyle(Paint.Style.FILL);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** 0 = 完全透明，1 = 目标遮罩强度。 */
    void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            frostPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{FROST_TOP_COLOR, FROST_MID_COLOR, FROST_BOTTOM_COLOR},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0 || progress <= 0f) {
            return;
        }

        scrimPaint.setColor(scrimColor);
        scrimPaint.setAlpha(Math.round(Color.alpha(scrimColor) * progress));
        canvas.drawRect(0f, 0f, w, h, scrimPaint);

        if (fallback) {
            // 渐变自身带 alpha，这里只用进度调制整体强度，作为“静态磨砂”的轻微质感。
            frostPaint.setAlpha(Math.round(255f * progress));
            canvas.drawRect(0f, 0f, w, h, frostPaint);
        }
    }
}
