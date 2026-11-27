package com.fabric.air;

import android.graphics.Canvas;

/**
 * The Mods overview owns its All plus Combat/Motion/Render/World/Player filters.
 * Misc and HUD are intentionally independent left-side destinations.
 */
final class ModsPage {

    private static final ClickGuiState.Category[] FILTERS = {
            ClickGuiState.Category.ALL,
            ClickGuiState.Category.COMBAT,
            ClickGuiState.Category.MOTION,
            ClickGuiState.Category.RENDER,
            ClickGuiState.Category.WORLD,
            ClickGuiState.Category.PLAYER
    };
    private static final float FILTER_TEXT_SIZE = 23f;
    private static final float[] FILTER_LEFTS = {510f, 596f, 713f, 830f, 942f, 1054f};
    private static final float[] FILTER_WIDTHS = {74f, 105f, 105f, 100f, 100f, 100f};

    private final ModuleCategoryPage[] categoryPages = {
            new CombatPage(),
            new MotionPage(),
            new RenderPage(),
            new WorldPage(),
            new PlayerPage()
    };
    private boolean selectionIndicatorInitialized;
    private boolean selectionIndicatorAnimating;
    private long selectionIndicatorStartMs;
    private long selectionIndicatorDurationMs = ReferenceMetrics.CATEGORY_TRANSITION_MS;
    private float selectionIndicatorFromLeft;
    private float selectionIndicatorFromRight;
    private float selectionIndicatorTargetLeft;
    private float selectionIndicatorTargetRight;
    private boolean categoryDragActive;
    private float categoryDragLeft;
    private float categoryDragRight;

    void open(ClickGuiState state) {
        state.showMods();
    }

    void registerModules(ModuleRegistrar registrar) {
        for (ModuleCategoryPage page : categoryPages) {
            page.registerModules(registrar);
        }
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        int selectedIndex = filterIndex(view.getState().getCategory());
        if (!categoryDragActive) {
            updateSelectionIndicator(selectedIndex, now, view.areAnimationsEnabled());
        }
        drawCategoryBar(view, canvas, palette, now);
        for (int index = 0; index < FILTERS.length; index++) {
            ClickGuiState.Category item = FILTERS[index];
            float left = FILTER_LEFTS[index];
            float right = left + FILTER_WIDTHS[index];
            boolean selected = view.getState().getCategory() == item;
            view.drawCenteredText(canvas, view.getState().getCategoryLabel(item), (left + right) * 0.5f,
                    ReferenceMetrics.MODS_FILTER_TEXT_BASELINE, FILTER_TEXT_SIZE,
                    selected ? palette.text : palette.mutedText, selected);
        }
        view.drawSearchField(canvas, palette);
        drawCategoryDivider(view, canvas, palette);
        view.drawModuleContextHeader(canvas, palette);
        view.drawModuleGrid(canvas, palette, now);
    }

    private void drawCategoryBar(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        view.fillRoundRect(canvas, ReferenceMetrics.MODS_CATEGORY_BAR_LEFT,
                ReferenceMetrics.MODS_CATEGORY_BAR_TOP, ReferenceMetrics.MODS_CATEGORY_BAR_RIGHT,
                ReferenceMetrics.MODS_CATEGORY_BAR_BOTTOM,
                ReferenceMetrics.MODS_CATEGORY_BAR_RADIUS, palette.categoryBar);

        float left;
        float right;
        if (categoryDragActive) {
            left = categoryDragLeft;
            right = categoryDragRight;
        } else {
            float progress = selectionIndicatorProgress(now);
            left = lerp(selectionIndicatorFromLeft, selectionIndicatorTargetLeft, progress);
            right = lerp(selectionIndicatorFromRight, selectionIndicatorTargetRight, progress);
        }
        view.fillRoundRect(canvas, left, ReferenceMetrics.MODS_FILTER_TOP, right,
                ReferenceMetrics.MODS_FILTER_BOTTOM, ReferenceMetrics.MODS_FILTER_RADIUS,
                palette.categorySelected);
        float indicatorInset = ReferenceMetrics.MODS_FILTER_INDICATOR_HORIZONTAL_INSET;
        float indicatorTop = ReferenceMetrics.MODS_FILTER_INDICATOR_BOTTOM
                - ReferenceMetrics.MODS_FILTER_INDICATOR_HEIGHT;
        view.fillRoundRect(canvas, left + indicatorInset, indicatorTop, right - indicatorInset,
                ReferenceMetrics.MODS_FILTER_INDICATOR_BOTTOM,
                ReferenceMetrics.MODS_FILTER_INDICATOR_HEIGHT * 0.5f, palette.categoryIndicator);
    }

    private void drawCategoryDivider(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        float left = ReferenceMetrics.MODS_CATEGORY_BAR_LEFT
                + ReferenceMetrics.MODS_CATEGORY_BAR_DIVIDER_INSET;
        float right = ReferenceMetrics.MODS_CATEGORY_BAR_RIGHT
                - ReferenceMetrics.MODS_CATEGORY_BAR_DIVIDER_INSET;
        float bottom = ReferenceMetrics.MODS_CATEGORY_BAR_BOTTOM;
        view.fillRoundRect(canvas, left,
                bottom - ReferenceMetrics.MODS_CATEGORY_BAR_DIVIDER_HEIGHT, right, bottom,
                0f, palette.divider);
    }

    ClickGuiState.Category findFilterAt(float x, float y) {
        for (int index = 0; index < FILTERS.length; index++) {
            float left = FILTER_LEFTS[index];
            float right = left + FILTER_WIDTHS[index];
            if (x >= left && x <= right && y >= ReferenceMetrics.MODS_FILTER_TOP
                    && y <= ReferenceMetrics.MODS_FILTER_BOTTOM) {
                return FILTERS[index];
            }
        }
        return null;
    }

    /** Keeps a held horizontal drag continuous across the intentional gaps between filter pills. */
    ClickGuiState.Category findFilterForDrag(float x, float y) {
        if (x < ReferenceMetrics.MODS_CATEGORY_BAR_LEFT
                || x > ReferenceMetrics.MODS_CATEGORY_BAR_RIGHT
                || y < ReferenceMetrics.MODS_CATEGORY_BAR_TOP
                || y > ReferenceMetrics.MODS_CATEGORY_BAR_BOTTOM) {
            return null;
        }
        int closestIndex = 0;
        float closestDistance = Math.abs(x - filterCenter(0));
        for (int index = 1; index < FILTERS.length; index++) {
            float distance = Math.abs(x - filterCenter(index));
            if (distance < closestDistance) {
                closestIndex = index;
                closestDistance = distance;
            }
        }
        return FILTERS[closestIndex];
    }

    int filterIndex(ClickGuiState.Category category) {
        for (int index = 0; index < FILTERS.length; index++) {
            if (FILTERS[index] == category) {
                return index;
            }
        }
        return 0;
    }

    float filterLeft(int index) {
        return FILTER_LEFTS[index];
    }

    float filterRight(int index) {
        return FILTER_LEFTS[index] + FILTER_WIDTHS[index];
    }

    void beginCategoryDrag(float x) {
        categoryDragActive = true;
        updateCategoryDrag(x);
    }

    void updateCategoryDrag(float x) {
        if (!categoryDragActive) {
            categoryDragActive = true;
        }
        int lastIndex = FILTERS.length - 1;
        float firstCenter = filterCenter(0);
        float lastCenter = filterCenter(lastIndex);
        if (x <= firstCenter) {
            categoryDragLeft = filterLeft(0);
            categoryDragRight = filterRight(0);
            return;
        }
        if (x >= lastCenter) {
            categoryDragLeft = filterLeft(lastIndex);
            categoryDragRight = filterRight(lastIndex);
            return;
        }

        int startIndex = 0;
        while (startIndex < lastIndex - 1 && x > filterCenter(startIndex + 1)) {
            startIndex++;
        }
        float startCenter = filterCenter(startIndex);
        float endCenter = filterCenter(startIndex + 1);
        float amount = (x - startCenter) / Math.max(0.001f, endCenter - startCenter);
        categoryDragLeft = lerp(filterLeft(startIndex), filterLeft(startIndex + 1), amount);
        categoryDragRight = lerp(filterRight(startIndex), filterRight(startIndex + 1), amount);
    }

    void endCategoryDrag(ClickGuiState.Category category, long now, boolean animationsEnabled) {
        if (!categoryDragActive) {
            return;
        }
        int selectedIndex = filterIndex(category);
        float targetLeft = filterLeft(selectedIndex);
        float targetRight = filterRight(selectedIndex);
        categoryDragActive = false;
        selectionIndicatorInitialized = true;
        selectionIndicatorFromLeft = categoryDragLeft;
        selectionIndicatorFromRight = categoryDragRight;
        selectionIndicatorTargetLeft = targetLeft;
        selectionIndicatorTargetRight = targetRight;
        selectionIndicatorStartMs = now;
        selectionIndicatorDurationMs = ReferenceMetrics.CATEGORY_DRAG_SETTLE_MS;
        selectionIndicatorAnimating = animationsEnabled
                && (Math.abs(categoryDragLeft - targetLeft) > 0.01f
                || Math.abs(categoryDragRight - targetRight) > 0.01f);
        if (!selectionIndicatorAnimating) {
            selectionIndicatorFromLeft = targetLeft;
            selectionIndicatorFromRight = targetRight;
        }
    }

    void cancelCategoryDrag(ClickGuiState.Category category) {
        if (!categoryDragActive) {
            return;
        }
        int selectedIndex = filterIndex(category);
        categoryDragActive = false;
        selectionIndicatorInitialized = true;
        selectionIndicatorFromLeft = filterLeft(selectedIndex);
        selectionIndicatorFromRight = filterRight(selectedIndex);
        selectionIndicatorTargetLeft = selectionIndicatorFromLeft;
        selectionIndicatorTargetRight = selectionIndicatorFromRight;
        selectionIndicatorAnimating = false;
    }

    ModuleCategoryPage findCategoryPage(ClickGuiState.Category category) {
        for (ModuleCategoryPage page : categoryPages) {
            if (page.getCategory() == category) {
                return page;
            }
        }
        return null;
    }

    boolean ownsCategory(ClickGuiState.Category category) {
        return findCategoryPage(category) != null;
    }

    boolean isAnimating(long now) {
        return selectionIndicatorAnimating && selectionIndicatorProgress(now) < 0.999f;
    }

    private void updateSelectionIndicator(int selectedIndex, long now, boolean animationsEnabled) {
        float targetLeft = filterLeft(selectedIndex);
        float targetRight = filterRight(selectedIndex);
        if (!selectionIndicatorInitialized) {
            selectionIndicatorInitialized = true;
            selectionIndicatorFromLeft = targetLeft;
            selectionIndicatorFromRight = targetRight;
            selectionIndicatorTargetLeft = targetLeft;
            selectionIndicatorTargetRight = targetRight;
            return;
        }
        if (selectionIndicatorTargetLeft == targetLeft && selectionIndicatorTargetRight == targetRight) {
            return;
        }
        float progress = selectionIndicatorProgress(now);
        selectionIndicatorFromLeft = lerp(selectionIndicatorFromLeft, selectionIndicatorTargetLeft,
                progress);
        selectionIndicatorFromRight = lerp(selectionIndicatorFromRight, selectionIndicatorTargetRight,
                progress);
        selectionIndicatorTargetLeft = targetLeft;
        selectionIndicatorTargetRight = targetRight;
        selectionIndicatorStartMs = now;
        selectionIndicatorDurationMs = ReferenceMetrics.CATEGORY_TRANSITION_MS;
        selectionIndicatorAnimating = animationsEnabled;
        if (!animationsEnabled) {
            selectionIndicatorFromLeft = targetLeft;
            selectionIndicatorFromRight = targetRight;
        }
    }

    private float selectionIndicatorProgress(long now) {
        if (!selectionIndicatorAnimating) {
            return 1f;
        }
        float amount = (now - selectionIndicatorStartMs)
                / (float) Math.max(1L, selectionIndicatorDurationMs);
        if (amount >= 1f) {
            selectionIndicatorAnimating = false;
            return 1f;
        }
        return easeOut(amount);
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private float filterCenter(int index) {
        return (filterLeft(index) + filterRight(index)) * 0.5f;
    }

    private static float easeOut(float amount) {
        float clamped = Math.max(0f, Math.min(1f, amount));
        float inverse = 1f - clamped;
        return 1f - inverse * inverse * inverse;
    }
}
