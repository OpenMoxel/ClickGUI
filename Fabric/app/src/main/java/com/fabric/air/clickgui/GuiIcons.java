package com.fabric.air;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Centralized, dependency-free Canvas icon set. Every glyph is hand-drawn from vector primitives
 * so the ClickGUI keeps its no-asset, single-Paint rendering model. Icons are drawn around a
 * center point and scale with the supplied size; colors always come from the caller's palette.
 */
final class GuiIcons {

    enum Icon {
        // Module categories.
        COMBAT,
        MOTION,
        RENDER,
        WORLD,
        PLAYER,
        MISC,
        HUD,
        // Settings and Home chrome.
        MODULES,
        LAYOUT,
        BRUSH,
        DROPLET,
        MOON,
        BLUR,
        SLIDERS,
        KEYBOARD,
        LANGUAGE,
        INFO,
        CHEVRON_RIGHT,
        // Generic utilities.
        SEARCH,
        USER,
        MENU,
        CHAT,
        MUSIC,
        EXPORT,
        IMPORT
    }

    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path PATH = new Path();
    private static final RectF RECT = new RectF();

    /**
     * Glyphs are authored against a nominal half box of {@code size / 2}; this factor lets them
     * occupy ~90% of the containing slot so icons read as full and confident rather than thin.
     */
    private static final float GLYPH_FILL = 1.10f;

    private GuiIcons() {
    }

    static Icon forCategory(ClickGuiState.Category category) {
        if (category == null) {
            return Icon.MODULES;
        }
        switch (category) {
            case COMBAT:
                return Icon.COMBAT;
            case MOTION:
                return Icon.MOTION;
            case RENDER:
                return Icon.RENDER;
            case WORLD:
                return Icon.WORLD;
            case PLAYER:
                return Icon.PLAYER;
            case MISC:
                return Icon.MISC;
            case HUD:
                return Icon.HUD;
            default:
                return Icon.MODULES;
        }
    }

    static void draw(Canvas canvas, Icon icon, float centerX, float centerY, float size, int color) {
        if (icon == null || size <= 0f) {
            return;
        }
        float half = size * 0.5f * GLYPH_FILL;
        PAINT.setColor(color);
        PAINT.setStrokeWidth(Math.min(Math.max(2.05f, size * 0.125f), 4.6f));
        PAINT.setStrokeCap(Paint.Cap.ROUND);
        PAINT.setStrokeJoin(Paint.Join.ROUND);
        PAINT.setStyle(Paint.Style.STROKE);
        switch (icon) {
            case COMBAT:
                drawCombat(canvas, centerX, centerY, half);
                break;
            case MOTION:
                drawMotion(canvas, centerX, centerY, half);
                break;
            case RENDER:
                drawRender(canvas, centerX, centerY, half);
                break;
            case WORLD:
                drawWorld(canvas, centerX, centerY, half);
                break;
            case PLAYER:
                drawPerson(canvas, centerX, centerY, half, 0.62f, 0.02f);
                break;
            case MISC:
                drawDots(canvas, centerX, centerY, half);
                break;
            case HUD:
                drawMonitor(canvas, centerX, centerY, half);
                break;
            case MODULES:
                drawGrid(canvas, centerX, centerY, half);
                break;
            case LAYOUT:
                drawLayout(canvas, centerX, centerY, half);
                break;
            case BRUSH:
                drawBrush(canvas, centerX, centerY, half);
                break;
            case DROPLET:
                drawDroplet(canvas, centerX, centerY, half);
                break;
            case MOON:
                drawMoon(canvas, centerX, centerY, half);
                break;
            case BLUR:
                drawBlur(canvas, centerX, centerY, half);
                break;
            case SLIDERS:
                drawSliders(canvas, centerX, centerY, half);
                break;
            case KEYBOARD:
                drawKey(canvas, centerX, centerY, half);
                break;
            case LANGUAGE:
                drawLanguage(canvas, centerX, centerY, half);
                break;
            case INFO:
                drawInfo(canvas, centerX, centerY, half);
                break;
            case CHEVRON_RIGHT:
                canvas.drawLine(centerX - half * 0.38f, centerY - half * 0.62f,
                        centerX + half * 0.38f, centerY, PAINT);
                canvas.drawLine(centerX + half * 0.38f, centerY,
                        centerX - half * 0.38f, centerY + half * 0.62f, PAINT);
                break;
            case SEARCH:
                canvas.drawCircle(centerX - half * 0.18f, centerY - half * 0.18f, half * 0.55f, PAINT);
                canvas.drawLine(centerX + half * 0.22f, centerY + half * 0.22f,
                        centerX + half * 0.75f, centerY + half * 0.75f, PAINT);
                break;
            case USER:
                drawPerson(canvas, centerX, centerY, half, 0.68f, 0.02f);
                break;
            case MENU:
                canvas.drawLine(centerX - half * 0.72f, centerY - half * 0.42f,
                        centerX + half * 0.72f, centerY - half * 0.42f, PAINT);
                canvas.drawLine(centerX - half * 0.72f, centerY,
                        centerX + half * 0.72f, centerY, PAINT);
                canvas.drawLine(centerX - half * 0.72f, centerY + half * 0.42f,
                        centerX + half * 0.72f, centerY + half * 0.42f, PAINT);
                break;
            case CHAT:
                drawChat(canvas, centerX, centerY, half);
                break;
            case MUSIC:
                drawMusic(canvas, centerX, centerY, half);
                break;
            case EXPORT:
                drawExport(canvas, centerX, centerY, half, true);
                break;
            case IMPORT:
                drawExport(canvas, centerX, centerY, half, false);
                break;
            default:
                break;
        }
    }

    private static void drawMusic(Canvas canvas, float cx, float cy, float h) {
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx - h * 0.30f, cy + h * 0.42f, h * 0.24f, PAINT);
        canvas.drawCircle(cx + h * 0.44f, cy + h * 0.16f, h * 0.24f, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
        canvas.drawLine(cx - h * 0.06f, cy + h * 0.42f, cx - h * 0.06f, cy - h * 0.68f, PAINT);
        canvas.drawLine(cx + h * 0.68f, cy + h * 0.16f, cx + h * 0.68f, cy - h * 0.88f, PAINT);
        canvas.drawLine(cx - h * 0.06f, cy - h * 0.68f, cx + h * 0.68f, cy - h * 0.88f, PAINT);
    }

    /** Tray with an arrow leaving (export) or entering (import) the container. */
    private static void drawExport(Canvas canvas, float cx, float cy, float h, boolean outward) {
        PATH.reset();
        PATH.moveTo(cx - h * 0.66f, cy + h * 0.08f);
        PATH.lineTo(cx - h * 0.66f, cy + h * 0.74f);
        PATH.lineTo(cx + h * 0.66f, cy + h * 0.74f);
        PATH.lineTo(cx + h * 0.66f, cy + h * 0.08f);
        canvas.drawPath(PATH, PAINT);
        float startY = outward ? cy + h * 0.40f : cy - h * 0.74f;
        float endY = outward ? cy - h * 0.74f : cy + h * 0.40f;
        float arrowY = outward ? cy - h * 0.40f : cy + h * 0.06f;
        canvas.drawLine(cx, startY, cx, endY, PAINT);
        canvas.drawLine(cx - h * 0.34f, arrowY, cx, endY, PAINT);
        canvas.drawLine(cx + h * 0.34f, arrowY, cx, endY, PAINT);
    }

    private static void drawCombat(Canvas canvas, float cx, float cy, float h) {
        float arm = h * 0.72f;
        canvas.drawLine(cx - arm, cy + arm, cx + arm, cy - arm, PAINT);
        canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, PAINT);
        canvas.drawLine(cx + h * 0.12f, cy - h * 0.52f, cx + h * 0.52f, cy - h * 0.12f, PAINT);
        canvas.drawLine(cx - h * 0.52f, cy - h * 0.12f, cx - h * 0.12f, cy - h * 0.52f, PAINT);
    }

    private static void drawMotion(Canvas canvas, float cx, float cy, float h) {
        canvas.drawLine(cx - h * 0.20f, cy, cx + h * 0.70f, cy, PAINT);
        canvas.drawLine(cx + h * 0.30f, cy - h * 0.38f, cx + h * 0.70f, cy, PAINT);
        canvas.drawLine(cx + h * 0.30f, cy + h * 0.38f, cx + h * 0.70f, cy, PAINT);
        canvas.drawLine(cx - h * 0.80f, cy, cx - h * 0.45f, cy, PAINT);
        canvas.drawLine(cx - h * 0.66f, cy - h * 0.42f, cx - h * 0.36f, cy - h * 0.42f, PAINT);
        canvas.drawLine(cx - h * 0.66f, cy + h * 0.42f, cx - h * 0.36f, cy + h * 0.42f, PAINT);
    }

    private static void drawRender(Canvas canvas, float cx, float cy, float h) {
        PATH.reset();
        PATH.moveTo(cx - h * 0.86f, cy);
        PATH.quadTo(cx, cy - h * 0.86f, cx + h * 0.86f, cy);
        PATH.quadTo(cx, cy + h * 0.86f, cx - h * 0.86f, cy);
        PATH.close();
        canvas.drawPath(PATH, PAINT);
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, h * 0.30f, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }

    private static void drawWorld(Canvas canvas, float cx, float cy, float h) {
        canvas.drawCircle(cx, cy, h * 0.80f, PAINT);
        RECT.set(cx - h * 0.80f, cy - h * 0.34f, cx + h * 0.80f, cy + h * 0.34f);
        canvas.drawOval(RECT, PAINT);
        RECT.set(cx - h * 0.34f, cy - h * 0.80f, cx + h * 0.34f, cy + h * 0.80f);
        canvas.drawOval(RECT, PAINT);
    }

    private static void drawPerson(Canvas canvas, float cx, float cy, float h,
                                   float shoulderHalf, float shoulderTopOffset) {
        canvas.drawCircle(cx, cy - h * 0.35f, h * 0.32f, PAINT);
        PATH.reset();
        PATH.moveTo(cx - h * shoulderHalf, cy + h * 0.72f);
        PATH.quadTo(cx - h * shoulderHalf, cy + h * shoulderTopOffset, cx, cy + h * shoulderTopOffset);
        PATH.quadTo(cx + h * shoulderHalf, cy + h * shoulderTopOffset, cx + h * shoulderHalf,
                cy + h * 0.72f);
        canvas.drawPath(PATH, PAINT);
    }

    private static void drawDots(Canvas canvas, float cx, float cy, float h) {
        PAINT.setStyle(Paint.Style.FILL);
        float radius = h * 0.16f;
        canvas.drawCircle(cx - h * 0.50f, cy, radius, PAINT);
        canvas.drawCircle(cx, cy, radius, PAINT);
        canvas.drawCircle(cx + h * 0.50f, cy, radius, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }

    private static void drawMonitor(Canvas canvas, float cx, float cy, float h) {
        float width = h * 0.82f;
        float height = h * 0.60f;
        float radius = h * 0.14f;
        canvas.drawRoundRect(cx - width, cy - height, cx + width, cy + height * 0.55f,
                radius, radius, PAINT);
        canvas.drawLine(cx, cy + height * 0.55f, cx, cy + height * 1.02f, PAINT);
        canvas.drawLine(cx - h * 0.36f, cy + height * 1.02f,
                cx + h * 0.36f, cy + height * 1.02f, PAINT);
    }

    private static void drawGrid(Canvas canvas, float cx, float cy, float h) {
        float q = h * 0.58f;
        float r = h * 0.14f;
        canvas.drawRoundRect(cx - h * 0.78f, cy - h * 0.78f, cx - h * 0.78f + q,
                cy - h * 0.78f + q, r, r, PAINT);
        canvas.drawRoundRect(cx + h * 0.78f - q, cy - h * 0.78f, cx + h * 0.78f,
                cy - h * 0.78f + q, r, r, PAINT);
        canvas.drawRoundRect(cx - h * 0.78f, cy + h * 0.78f - q, cx - h * 0.78f + q,
                cy + h * 0.78f, r, r, PAINT);
        canvas.drawRoundRect(cx + h * 0.78f - q, cy + h * 0.78f - q, cx + h * 0.78f,
                cy + h * 0.78f, r, r, PAINT);
    }

    private static void drawLayout(Canvas canvas, float cx, float cy, float h) {
        float r = h * 0.12f;
        canvas.drawRoundRect(cx - h * 0.80f, cy - h * 0.64f, cx - h * 0.36f, cy - h * 0.20f,
                r, r, PAINT);
        canvas.drawLine(cx - h * 0.14f, cy - h * 0.42f, cx + h * 0.80f, cy - h * 0.42f, PAINT);
        canvas.drawRoundRect(cx - h * 0.80f, cy + h * 0.20f, cx - h * 0.36f, cy + h * 0.64f,
                r, r, PAINT);
        canvas.drawLine(cx - h * 0.14f, cy + h * 0.42f, cx + h * 0.80f, cy + h * 0.42f, PAINT);
    }

    private static void drawBrush(Canvas canvas, float cx, float cy, float h) {
        int save = canvas.save();
        canvas.rotate(-40f, cx, cy);
        canvas.drawLine(cx, cy - h * 0.02f, cx, cy + h * 0.76f, PAINT);
        canvas.drawLine(cx - h * 0.24f, cy - h * 0.04f, cx + h * 0.24f, cy - h * 0.04f, PAINT);
        PATH.reset();
        PATH.moveTo(cx - h * 0.30f, cy - h * 0.08f);
        PATH.lineTo(cx + h * 0.30f, cy - h * 0.08f);
        PATH.lineTo(cx, cy - h * 0.76f);
        PATH.close();
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawPath(PATH, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
        canvas.restoreToCount(save);
    }

    private static void drawDroplet(Canvas canvas, float cx, float cy, float h) {
        PATH.reset();
        PATH.moveTo(cx, cy - h * 0.82f);
        PATH.cubicTo(cx + h * 0.72f, cy - h * 0.05f, cx + h * 0.50f, cy + h * 0.78f,
                cx, cy + h * 0.78f);
        PATH.cubicTo(cx - h * 0.50f, cy + h * 0.78f, cx - h * 0.72f, cy - h * 0.05f,
                cx, cy - h * 0.82f);
        PATH.close();
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawPath(PATH, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }

    private static void drawMoon(Canvas canvas, float cx, float cy, float h) {
        PATH.reset();
        PATH.setFillType(Path.FillType.WINDING);
        PATH.addCircle(cx, cy, h * 0.72f, Path.Direction.CW);
        PATH.addCircle(cx + h * 0.44f, cy - h * 0.20f, h * 0.66f, Path.Direction.CCW);
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawPath(PATH, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }

    private static void drawBlur(Canvas canvas, float cx, float cy, float h) {
        canvas.drawCircle(cx - h * 0.30f, cy, h * 0.50f, PAINT);
        canvas.drawCircle(cx + h * 0.30f, cy, h * 0.50f, PAINT);
    }

    private static void drawSliders(Canvas canvas, float cx, float cy, float h) {
        canvas.drawLine(cx - h * 0.80f, cy - h * 0.45f, cx + h * 0.80f, cy - h * 0.45f, PAINT);
        canvas.drawLine(cx - h * 0.80f, cy, cx + h * 0.80f, cy, PAINT);
        canvas.drawLine(cx - h * 0.80f, cy + h * 0.45f, cx + h * 0.80f, cy + h * 0.45f, PAINT);
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx - h * 0.20f, cy - h * 0.45f, h * 0.16f, PAINT);
        canvas.drawCircle(cx + h * 0.30f, cy, h * 0.16f, PAINT);
        canvas.drawCircle(cx - h * 0.45f, cy + h * 0.45f, h * 0.16f, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }

    private static void drawKey(Canvas canvas, float cx, float cy, float h) {
        canvas.drawCircle(cx - h * 0.35f, cy + h * 0.35f, h * 0.30f, PAINT);
        canvas.drawLine(cx - h * 0.13f, cy + h * 0.13f, cx + h * 0.62f, cy - h * 0.62f, PAINT);
        canvas.drawLine(cx + h * 0.28f, cy - h * 0.28f, cx + h * 0.58f, cy - h * 0.28f, PAINT);
        canvas.drawLine(cx + h * 0.50f, cy - h * 0.10f, cx + h * 0.74f, cy - h * 0.10f, PAINT);
    }

    private static void drawLanguage(Canvas canvas, float cx, float cy, float h) {
        canvas.drawRoundRect(cx - h * 0.82f, cy - h * 0.68f, cx + h * 0.82f, cy + h * 0.42f,
                h * 0.26f, h * 0.26f, PAINT);
        canvas.drawLine(cx - h * 0.32f, cy + h * 0.12f, cx, cy - h * 0.40f, PAINT);
        canvas.drawLine(cx, cy - h * 0.40f, cx + h * 0.32f, cy + h * 0.12f, PAINT);
        canvas.drawLine(cx - h * 0.16f, cy - h * 0.08f, cx + h * 0.16f, cy - h * 0.08f, PAINT);
    }

    private static void drawInfo(Canvas canvas, float cx, float cy, float h) {
        canvas.drawCircle(cx, cy, h * 0.82f, PAINT);
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy - h * 0.34f, h * 0.11f, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
        canvas.drawLine(cx, cy - h * 0.04f, cx, cy + h * 0.42f, PAINT);
    }

    private static void drawChat(Canvas canvas, float cx, float cy, float h) {
        canvas.drawRoundRect(cx - h * 0.82f, cy - h * 0.68f, cx + h * 0.82f, cy + h * 0.36f,
                h * 0.26f, h * 0.26f, PAINT);
        PATH.reset();
        PATH.moveTo(cx - h * 0.42f, cy + h * 0.34f);
        PATH.lineTo(cx - h * 0.44f, cy + h * 0.78f);
        PATH.lineTo(cx - h * 0.05f, cy + h * 0.34f);
        PATH.close();
        PAINT.setStyle(Paint.Style.FILL);
        canvas.drawPath(PATH, PAINT);
        canvas.drawCircle(cx - h * 0.32f, cy - h * 0.16f, h * 0.11f, PAINT);
        canvas.drawCircle(cx, cy - h * 0.16f, h * 0.11f, PAINT);
        canvas.drawCircle(cx + h * 0.32f, cy - h * 0.16f, h * 0.11f, PAINT);
        PAINT.setStyle(Paint.Style.STROKE);
    }
}
