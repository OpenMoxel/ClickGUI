package com.fabric.air;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;

/**
 * App-owned decorative background only. It never samples another window, game, or video frame.
 */
public final class DemoBackdropView extends View {

    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shapeOnePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shapeTwoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shapeThreePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackWashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean blurEnabled;
    private float blurIntensity;

    public DemoBackdropView(Context context) {
        this(context, null);
    }

    public DemoBackdropView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
        shapeOnePaint.setColor(Color.rgb(42, 104, 121));
        shapeTwoPaint.setColor(Color.rgb(58, 146, 136));
        shapeThreePaint.setColor(Color.rgb(38, 72, 105));
        fallbackWashPaint.setColor(Color.rgb(21, 31, 42));
    }

    public void setBlurState(boolean enabled, float intensity) {
        blurEnabled = enabled;
        blurIntensity = Math.max(0f, Math.min(1f, intensity));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (enabled) {
                float radius = 8f + 26f * blurIntensity;
                setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
            } else {
                setRenderEffect(null);
            }
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        backgroundPaint.setShader(new LinearGradient(
                0f,
                0f,
                Math.max(1, width),
                Math.max(1, height),
                Color.rgb(20, 42, 65),
                Color.rgb(27, 86, 82),
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        canvas.drawRect(0f, 0f, width, height, backgroundPaint);
        canvas.drawCircle(width * 0.16f, height * 0.22f, height * 0.42f, shapeOnePaint);
        canvas.drawCircle(width * 0.78f, height * 0.16f, height * 0.36f, shapeTwoPaint);
        canvas.drawCircle(width * 0.68f, height * 0.89f, height * 0.48f, shapeThreePaint);
        if (blurEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            // API 28-30 intentionally uses a low-detail, semi-transparent app-owned fallback.
            fallbackWashPaint.setAlpha(Math.round(94f + blurIntensity * 76f));
            canvas.drawRect(0f, 0f, width, height, fallbackWashPaint);
        }
    }
}
