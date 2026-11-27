package com.fabric.air;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;

/** Centered, Canvas-rendered "About" overlay reached from the Settings overview. */
final class AboutDialog {

    private static final float CARD_LEFT = 560f;
    private static final float CARD_RIGHT = 1360f;
    private static final float CARD_TOP = 170f;
    private static final float CARD_BOTTOM = 700f;
    private static final float CARD_RADIUS = 22f;
    private static final float CARD_CENTER_X = (CARD_LEFT + CARD_RIGHT) * 0.5f;
    private static final float CARD_CENTER_Y = (CARD_TOP + CARD_BOTTOM) * 0.5f;
    private static final float CONTENT_LEFT = CARD_LEFT + 42f;
    private static final float CONTENT_RIGHT = CARD_RIGHT - 42f;
    private static final float CLOSE_CENTER_X = CARD_RIGHT - 40f;
    private static final float CLOSE_CENTER_Y = CARD_TOP + 42f;
    private static final float CLOSE_RADIUS = 21f;
    private static final float BODY_SIZE = 20f;
    private static final float BODY_LINE_HEIGHT = 33f;
    private static final float BODY_FIRST_BASELINE = CARD_TOP + 132f;
    private static final long ENTRY_DURATION_MS = 200L;
    private static final long EXIT_DURATION_MS = 150L;

    private static final String BODY =
            "Fabric Module 是一款多功能拓展插件模块。\n\n"
                    + "本作品仅用于学习与交流，请勿将其用于任何非法用途。"
                    + "使用者因使用本作品而产生的任何问题、损失或后果，其相关法律责任均由使用者自行承担，"
                    + "开发者不承担由此产生的相关法律责任。";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<String> lines = new ArrayList<>();
    private boolean linesReady;
    private boolean visible;
    private boolean dismissing;
    private boolean transitionActive;
    private long transitionStartMs;

    void show(long now, boolean animate) {
        visible = true;
        dismissing = false;
        transitionActive = animate;
        transitionStartMs = now;
    }

    boolean isVisible() {
        return visible;
    }

    boolean isInteractive() {
        return visible && !dismissing;
    }

    boolean isAnimating(long now) {
        if (transitionActive) {
            transitionProgress(now);
        }
        return transitionActive;
    }

    void dismiss(long now, boolean animate) {
        if (!visible || dismissing) {
            return;
        }
        dismissing = true;
        transitionActive = animate;
        transitionStartMs = now;
        if (!animate) {
            visible = false;
            dismissing = false;
        }
    }

    void dismissImmediately() {
        visible = false;
        dismissing = false;
        transitionActive = false;
    }

    void onTouchDown() {
        // No drag state; the dialog is dismissed on a tap that leaves the card or hits close.
    }

    void onTouchUp(ClickGuiView view, float x, float y, long now) {
        if (!isInteractive()) {
            return;
        }
        boolean withinCard = x >= CARD_LEFT && x <= CARD_RIGHT && y >= CARD_TOP && y <= CARD_BOTTOM;
        if (isCloseHit(x, y) || !withinCard) {
            dismiss(now, view.areAnimationsEnabled());
        }
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        if (!visible) {
            return;
        }
        float progress = transitionProgress(now);
        if (!visible) {
            return;
        }
        ensureLines(view);
        int dimAlpha = Math.round(106f * progress);
        view.fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS, withAlpha(palette.panelShadow, dimAlpha));

        int dialogSave = canvas.save();
        float scale = 0.965f + 0.035f * progress;
        canvas.scale(scale, scale, CARD_CENTER_X, CARD_CENTER_Y);
        int layer = canvas.saveLayerAlpha(CARD_LEFT - 18f, CARD_TOP - 18f,
                CARD_RIGHT + 18f, CARD_BOTTOM + 20f, Math.round(255f * progress));

        view.fillRoundRect(canvas, CARD_LEFT - 11f, CARD_TOP + 12f, CARD_RIGHT + 11f,
                CARD_BOTTOM + 17f, CARD_RADIUS + 11f, withAlpha(palette.panelShadow, 28));
        view.fillRoundRect(canvas, CARD_LEFT, CARD_TOP, CARD_RIGHT, CARD_BOTTOM,
                CARD_RADIUS, palette.cardBody);

        String title = view.getState().text("About");
        view.drawText(canvas, title, CONTENT_LEFT, CARD_TOP + 62f, 30f, palette.text, true);
        view.fillRoundRect(canvas, CONTENT_LEFT, CARD_TOP + 86f, CONTENT_RIGHT, CARD_TOP + 87f,
                0f, palette.divider);

        float baseline = BODY_FIRST_BASELINE;
        for (String line : lines) {
            if (baseline > CARD_BOTTOM - 24f) {
                break;
            }
            view.drawText(canvas, line, CONTENT_LEFT, baseline, BODY_SIZE, palette.mutedText, false);
            baseline += BODY_LINE_HEIGHT;
        }

        view.fillRoundRect(canvas, CLOSE_CENTER_X - CLOSE_RADIUS, CLOSE_CENTER_Y - CLOSE_RADIUS,
                CLOSE_CENTER_X + CLOSE_RADIUS, CLOSE_CENTER_Y + CLOSE_RADIUS,
                CLOSE_RADIUS, palette.input);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(palette.mutedText);
        float cross = 6.5f;
        canvas.drawLine(CLOSE_CENTER_X - cross, CLOSE_CENTER_Y - cross,
                CLOSE_CENTER_X + cross, CLOSE_CENTER_Y + cross, paint);
        canvas.drawLine(CLOSE_CENTER_X + cross, CLOSE_CENTER_Y - cross,
                CLOSE_CENTER_X - cross, CLOSE_CENTER_Y + cross, paint);

        canvas.restoreToCount(layer);
        canvas.restoreToCount(dialogSave);
    }

    private void ensureLines(ClickGuiView view) {
        if (linesReady) {
            return;
        }
        float maxWidth = CONTENT_RIGHT - CONTENT_LEFT;
        for (String paragraph : BODY.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder current = new StringBuilder();
            for (int index = 0; index < paragraph.length(); index++) {
                char character = paragraph.charAt(index);
                current.append(character);
                if (view.measureText(current.toString(), BODY_SIZE, false) > maxWidth
                        && current.length() > 1) {
                    current.deleteCharAt(current.length() - 1);
                    lines.add(current.toString());
                    current.setLength(0);
                    current.append(character);
                }
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
        }
        linesReady = true;
    }

    private static boolean isCloseHit(float x, float y) {
        float dx = x - CLOSE_CENTER_X;
        float dy = y - CLOSE_CENTER_Y;
        return dx * dx + dy * dy <= (CLOSE_RADIUS + 8f) * (CLOSE_RADIUS + 8f);
    }

    private float transitionProgress(long now) {
        if (!transitionActive) {
            return dismissing ? 0f : 1f;
        }
        long duration = dismissing ? EXIT_DURATION_MS : ENTRY_DURATION_MS;
        float amount = clamp((now - transitionStartMs) / (float) duration);
        if (amount >= 1f) {
            transitionActive = false;
            if (dismissing) {
                visible = false;
                dismissing = false;
                return 0f;
            }
            return 1f;
        }
        float eased = easeOut(amount);
        return dismissing ? 1f - eased : eased;
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float easeOut(float amount) {
        float inverse = 1f - clamp(amount);
        return 1f - inverse * inverse * inverse;
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color),
                Color.green(color), Color.blue(color));
    }
}
