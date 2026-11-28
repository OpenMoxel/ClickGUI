/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.panel;

import com.saopal.max.ui.epsilon.gui.UiRect;
import com.saopal.max.ui.epsilon.gui.theme.MD3Theme;

/** 在保留 reference 三栏比例的基础上，按 Android 可用视口计算面板布局。 */
public final class PanelLayout {
    static final float MIN_VIEWPORT_WIDTH = 560.0f;
    static final float MIN_VIEWPORT_HEIGHT = 332.0f;
    private static final float MIN_PANEL_WIDTH = 528.0f;
    private static final float MIN_PANEL_HEIGHT = 300.0f;
    private static final float MAX_TABLET_PANEL_WIDTH = 680.0f;
    private static final float MAX_TABLET_PANEL_HEIGHT = 400.0f;
    private static final float PANEL_WIDTH_FRACTION = 0.88f;
    private static final float PANEL_HEIGHT_FRACTION = 0.84f;
    private static final float TABLET_PANEL_WIDTH_FRACTION = 0.58f;
    private static final float TABLET_PANEL_HEIGHT_FRACTION = 0.55f;
    private static final float TABLET_MIN_WIDTH = 840.0f;
    private static final float TABLET_MIN_HEIGHT = 600.0f;

    private PanelLayout() {
    }

    /**
     * Uses density as the preferred dp-like canvas scale, but reduces it when a compact device
     * cannot fit the minimum three-column layout. This keeps tablets readable without allowing
     * a phone to crop the panel.
     */
    public static float computeRenderScale(int widthPx, int heightPx, float density) {
        if (widthPx <= 0 || heightPx <= 0) return 1.0f;
        float preferredScale = density > 0.0f ? density : 1.0f;
        float fitScale = Math.min(widthPx / MIN_VIEWPORT_WIDTH,
                heightPx / MIN_VIEWPORT_HEIGHT);
        return Math.max(0.1f, Math.min(preferredScale, fitScale));
    }

    static int enumGridColumns(int optionCount) {
        if (optionCount <= 0) return 1;
        return optionCount <= 5 ? optionCount : 3;
    }

    public static Layout compute(int screenWidth, int screenHeight, float railWidth) {
        boolean tablet = Math.min(screenWidth, screenHeight) >= TABLET_MIN_HEIGHT
                && Math.max(screenWidth, screenHeight) >= TABLET_MIN_WIDTH;
        float widthFraction = tablet ? TABLET_PANEL_WIDTH_FRACTION : PANEL_WIDTH_FRACTION;
        float heightFraction = tablet ? TABLET_PANEL_HEIGHT_FRACTION : PANEL_HEIGHT_FRACTION;
        float maxWidth = tablet ? MAX_TABLET_PANEL_WIDTH : screenWidth;
        float maxHeight = tablet ? MAX_TABLET_PANEL_HEIGHT : screenHeight;
        float panelWidth = clamp(screenWidth * widthFraction, MIN_PANEL_WIDTH, maxWidth);
        float panelHeight = clamp(screenHeight * heightFraction, MIN_PANEL_HEIGHT, maxHeight);
        return build(screenWidth, screenHeight, panelWidth, panelHeight, railWidth);
    }

    /** Fits the panel tightly inside a system-overlay window, leaving room for its shadow. */
    public static Layout computeOverlay(int viewportWidth, int viewportHeight, float railWidth) {
        float panelWidth = Math.max(MIN_PANEL_WIDTH, viewportWidth - 24.0f);
        float panelHeight = Math.max(MIN_PANEL_HEIGHT, viewportHeight - 24.0f);
        return build(viewportWidth, viewportHeight, panelWidth, panelHeight, railWidth);
    }

    private static Layout build(int screenWidth, int screenHeight,
                                float panelWidth, float panelHeight, float railWidth) {
        float x = (screenWidth - panelWidth) / 2.0f;
        float y = (screenHeight - panelHeight) / 2.0f;
        float gap = MD3Theme.SECTION_GAP;
        float columnHeight = panelHeight - MD3Theme.OUTER_PADDING * 2.0f;
        float railX = x + MD3Theme.OUTER_PADDING;
        float modulesX = railX + railWidth + gap;
        float maxContentRight = x + panelWidth - MD3Theme.OUTER_PADDING;
        float moduleWidth = clamp(panelWidth * 0.292f, 154.0f, 220.0f);
        float detailX = modulesX + moduleWidth + gap;
        float detailWidth = maxContentRight - detailX;
        return new Layout(
                new UiRect(x, y, panelWidth, panelHeight),
                new UiRect(railX, y + MD3Theme.OUTER_PADDING, railWidth, columnHeight),
                new UiRect(modulesX, y + MD3Theme.OUTER_PADDING, moduleWidth, columnHeight),
                new UiRect(detailX, y + MD3Theme.OUTER_PADDING, detailWidth, columnHeight));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class Layout {
        public final UiRect panel;
        public final UiRect rail;
        public final UiRect modules;
        public final UiRect detail;

        Layout(UiRect panel, UiRect rail, UiRect modules, UiRect detail) {
            this.panel = panel;
            this.rail = rail;
            this.modules = modules;
            this.detail = detail;
        }
    }
}
