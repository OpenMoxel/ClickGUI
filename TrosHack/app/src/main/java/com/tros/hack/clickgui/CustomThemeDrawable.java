/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.tros.hack.model.AdvancedThemeConfig;

/** Cached local horizontal shaders used only by the advanced-theme render branch. */
public final class CustomThemeDrawable extends Drawable
        implements ThemeAnimationController.Listener {
    public enum Layer { BODY, HEADER, OUTLINE, CONTROL }

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fromPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint toPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Matrix fromMatrix = new Matrix();
    private final Matrix toMatrix = new Matrix();
    private final float radius;
    private final float density;
    private final int baseColor;
    private final Layer layer;
    private LinearGradient fromShader;
    private LinearGradient toShader;
    private int shaderGeneration = -1;
    private int shaderWidth = -1;

    public CustomThemeDrawable(Layer layer, int baseColor, float radius, float density) {
        this.layer = layer;
        this.baseColor = baseColor;
        this.radius = radius;
        this.density = Math.max(1f, density);
        basePaint.setStyle(Paint.Style.FILL);
        fromPaint.setStyle(Paint.Style.FILL);
        toPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.STROKE);
        ThemeAnimationController.get().addListener(this);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        AdvancedThemeConfig config = PanelTheme.getAdvancedConfig();
        rect.set(bounds.left, bounds.top, bounds.right, bounds.bottom);

        int baseAlpha = layer == Layer.BODY
                ? Math.round((0.28f + config.getBackgroundAlpha() * 0.72f) * 255f)
                : Color.alpha(baseColor);
        basePaint.setColor(withAlpha(baseColor, baseAlpha));
        canvas.drawRoundRect(rect, radius, radius, basePaint);

        ensureShaders(bounds.width());
        float translation = bounds.width() * ThemeAnimationController.get().getPhase();
        fromMatrix.setTranslate(translation, 0f);
        toMatrix.setTranslate(translation, 0f);
        fromShader.setLocalMatrix(fromMatrix);
        toShader.setLocalMatrix(toMatrix);

        float transition = ThemeAnimationController.get().getTransitionProgress();
        int intensity = Math.round(layerIntensity(config) * 255f);
        if (layer == Layer.OUTLINE) {
            drawOutline(canvas, config, intensity, transition);
        } else {
            drawFill(canvas, intensity, transition);
        }
        if (layer == Layer.OUTLINE && config.getBackgroundGlow() > 0f) {
            drawGlow(canvas, config, transition);
        }
    }

    @Override
    public void onThemeAnimationFrame() { invalidateSelf(); }

    @Override
    public void setAlpha(int alpha) {
        basePaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        basePaint.setColorFilter(colorFilter);
        fromPaint.setColorFilter(colorFilter);
        toPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() { return PixelFormat.TRANSLUCENT; }

    private void ensureShaders(int width) {
        ThemeAnimationController controller = ThemeAnimationController.get();
        int generation = controller.getPaletteGeneration();
        if (fromShader != null && shaderGeneration == generation && shaderWidth == width) return;
        shaderGeneration = generation;
        shaderWidth = width;
        float end = Math.max(1f, width);
        float[] positions = controller.getPositions();
        fromShader = new LinearGradient(0f, 0f, end, 0f,
                controller.getFromColors().clone(), positions, Shader.TileMode.REPEAT);
        toShader = new LinearGradient(0f, 0f, end, 0f,
                controller.getToColors().clone(), positions, Shader.TileMode.REPEAT);
        fromPaint.setShader(fromShader);
        toPaint.setShader(toShader);
    }

    private void drawFill(Canvas canvas, int intensity, float transition) {
        if (transition < 1f) {
            fromPaint.setAlpha(Math.round(intensity * (1f - transition)));
            canvas.drawRoundRect(rect, radius, radius, fromPaint);
        }
        toPaint.setAlpha(Math.round(intensity * transition));
        canvas.drawRoundRect(rect, radius, radius, toPaint);
    }

    private void drawOutline(Canvas canvas, AdvancedThemeConfig config,
                             int intensity, float transition) {
        float width = config.getBackgroundOutline() * density;
        if (width <= 0f) return;
        fromPaint.setStyle(Paint.Style.STROKE);
        toPaint.setStyle(Paint.Style.STROKE);
        fromPaint.setStrokeWidth(width);
        toPaint.setStrokeWidth(width);
        float inset = width / 2f;
        rect.inset(inset, inset);
        if (transition < 1f) {
            fromPaint.setAlpha(Math.round(intensity * (1f - transition)));
            canvas.drawRoundRect(rect, radius, radius, fromPaint);
        }
        toPaint.setAlpha(Math.round(intensity * transition));
        canvas.drawRoundRect(rect, radius, radius, toPaint);
        rect.inset(-inset, -inset);
        fromPaint.setStyle(Paint.Style.FILL);
        toPaint.setStyle(Paint.Style.FILL);
    }

    private float layerIntensity(AdvancedThemeConfig config) {
        float normalizedBlend = config.getBackgroundBlend() / 10f;
        if (layer == Layer.BODY) return normalizedBlend * 0.55f;
        if (layer == Layer.HEADER) return Math.min(0.92f, 0.55f + normalizedBlend * 0.35f);
        if (layer == Layer.CONTROL) return Math.min(0.85f, 0.45f + normalizedBlend * 0.35f);
        return Math.min(0.95f, 0.60f + normalizedBlend * 0.30f);
    }

    private void drawGlow(Canvas canvas, AdvancedThemeConfig config, float transition) {
        float strength = config.getBackgroundGlow();
        if (strength <= 0f) return;
        float outline = Math.max(density, config.getBackgroundOutline() * density);
        for (int layerIndex = 3; layerIndex >= 1; layerIndex--) {
            float width = outline + density * layerIndex * 1.5f;
            glowPaint.setStrokeWidth(width);
            int alpha = Math.round(22f * strength * (4 - layerIndex));
            float inset = width / 2f;
            rect.inset(inset, inset);
            if (transition < 1f) {
                glowPaint.setShader(fromShader);
                glowPaint.setAlpha(Math.round(alpha * (1f - transition)));
                canvas.drawRoundRect(rect, radius, radius, glowPaint);
            }
            glowPaint.setShader(toShader);
            glowPaint.setAlpha(Math.round(alpha * transition));
            canvas.drawRoundRect(rect, radius, radius, glowPaint);
            rect.inset(-inset, -inset);
        }
        glowPaint.setShader(null);
        glowPaint.setAlpha(255);
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }
}
