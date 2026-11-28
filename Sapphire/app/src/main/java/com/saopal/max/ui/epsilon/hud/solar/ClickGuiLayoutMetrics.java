/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import android.graphics.RectF;

public final class ClickGuiLayoutMetrics {
    public static final float DESIGN_WIDTH = 1280f;
    public static final float DESIGN_HEIGHT = 720f;
    public static final float PANEL_VISUAL_SCALE = 0.90f;
    public static final float MIN_READABLE_CONTENT_SCALE = 0.78f;

    public static final float BASE_CATEGORY_WIDTH = 200f;
    public static final float BASE_ROW_HEIGHT = 30f;
    public static final float BASE_CATEGORY_GAP = 40f;
    public static final float BASE_CATEGORY_TOP = 80f;
    public static final float BASE_HEADER_EXTRA_HEIGHT = 1.5f;
    public static final float BASE_CORNER_RADIUS = 15f;

    public static final float CATEGORY_WIDTH =
            BASE_CATEGORY_WIDTH * PANEL_VISUAL_SCALE;
    public static final float ROW_HEIGHT =
            BASE_ROW_HEIGHT * PANEL_VISUAL_SCALE;
    public static final float CATEGORY_GAP =
            BASE_CATEGORY_GAP * PANEL_VISUAL_SCALE;
    public static final float CATEGORY_TOP =
            BASE_CATEGORY_TOP * PANEL_VISUAL_SCALE;
    public static final float HEADER_EXTRA_HEIGHT =
            BASE_HEADER_EXTRA_HEIGHT * PANEL_VISUAL_SCALE;
    public static final float HEADER_HEIGHT =
            (BASE_ROW_HEIGHT + BASE_HEADER_EXTRA_HEIGHT) * PANEL_VISUAL_SCALE;
    public static final float CORNER_RADIUS =
            BASE_CORNER_RADIUS * PANEL_VISUAL_SCALE;

    private float scale = 1f;
    private float offsetX;
    private float offsetY;
    private int viewportWidth;
    private int viewportHeight;
    private float horizontalPan;

    public void update(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        float oldMaximumPan = getMaximumHorizontalPan();
        float oldPanRatio = oldMaximumPan <= 0f
                ? 0f : horizontalPan / oldMaximumPan;
        viewportWidth = width;
        viewportHeight = height;
        float fitWidth = width / DESIGN_WIDTH;
        float fitHeight = height / DESIGN_HEIGHT;
        scale = Math.min(
                fitHeight,
                Math.max(fitWidth, MIN_READABLE_CONTENT_SCALE));
        horizontalPan = getMaximumHorizontalPan() * oldPanRatio;
        updateOffsets();
    }

    public float toDesignX(float screenX) {
        return (screenX - offsetX) / scale;
    }

    public float toDesignY(float screenY) {
        return (screenY - offsetY) / scale;
    }

    public float getScale() {
        return scale;
    }

    public float getOffsetX() {
        return offsetX;
    }

    public float getOffsetY() {
        return offsetY;
    }

    public float getContentScale() {
        return scale;
    }

    public float getFinalPanelScale() {
        return scale * PANEL_VISUAL_SCALE;
    }

    public boolean requiresHorizontalPan() {
        return getMaximumHorizontalPan() > 0.001f;
    }

    public float getHorizontalPan() {
        return horizontalPan;
    }

    public float getMaximumHorizontalPan() {
        return Math.max(0f, DESIGN_WIDTH * scale - viewportWidth);
    }

    public boolean panByScreenPixels(float deltaScreenX) {
        if (!Float.isFinite(deltaScreenX) || !requiresHorizontalPan()) {
            return false;
        }
        float previous = horizontalPan;
        horizontalPan = Math.max(0f, Math.min(
                getMaximumHorizontalPan(),
                horizontalPan - deltaScreenX));
        updateOffsets();
        return Math.abs(previous - horizontalPan) > 0.001f;
    }

    public RectF getDesignBounds() {
        return new RectF(offsetX, offsetY,
                offsetX + DESIGN_WIDTH * scale,
                offsetY + DESIGN_HEIGHT * scale);
    }

    public static float initialCategoryX(int categoryCount, int index) {
        return initialCategoryX(categoryCount, index, PANEL_VISUAL_SCALE);
    }

    public static float initialCategoryX(int categoryCount, int index,
                                         float panelVisualScale) {
        float width = categoryWidth(panelVisualScale);
        float gap = categoryGap(panelVisualScale);
        float totalWidth = totalPanelsWidth(categoryCount, panelVisualScale);
        return (DESIGN_WIDTH - totalWidth) * 0.5f
                + index * (width + gap);
    }

    public static float totalPanelsWidth(int categoryCount) {
        return totalPanelsWidth(categoryCount, PANEL_VISUAL_SCALE);
    }

    public static float totalPanelsWidth(int categoryCount,
                                         float panelVisualScale) {
        int safeCount = Math.max(0, categoryCount);
        if (safeCount == 0) {
            return 0f;
        }
        return categoryWidth(panelVisualScale) * safeCount
                + categoryGap(panelVisualScale) * (safeCount - 1);
    }

    public static float categoryWidth(float panelVisualScale) {
        return scaledPanelValue(BASE_CATEGORY_WIDTH, panelVisualScale);
    }

    public static float categoryGap(float panelVisualScale) {
        return scaledPanelValue(BASE_CATEGORY_GAP, panelVisualScale);
    }

    public static float scaledPanelValue(float originalValue) {
        return scaledPanelValue(originalValue, PANEL_VISUAL_SCALE);
    }

    public static float scaledPanelValue(float originalValue,
                                         float panelVisualScale) {
        if (!Float.isFinite(originalValue)
                || !Float.isFinite(panelVisualScale)
                || originalValue < 0f
                || panelVisualScale <= 0f) {
            return 0f;
        }
        return originalValue * panelVisualScale;
    }

    public static RectF expandForTouch(RectF visualBounds, float padding) {
        float safePadding = Float.isFinite(padding)
                ? Math.max(0f, padding) : 0f;
        return new RectF(
                Math.max(0f, visualBounds.left - safePadding),
                Math.max(0f, visualBounds.top - safePadding),
                Math.min(DESIGN_WIDTH, visualBounds.right + safePadding),
                Math.min(DESIGN_HEIGHT, visualBounds.bottom + safePadding));
    }

    private void updateOffsets() {
        float scaledWidth = DESIGN_WIDTH * scale;
        offsetX = scaledWidth <= viewportWidth
                ? (viewportWidth - scaledWidth) * 0.5f
                : -horizontalPan;
        offsetY = (viewportHeight - DESIGN_HEIGHT * scale) * 0.5f;
    }
}

