package com.fabric.air;

/** Reference-space measurements extracted from the supplied 1920 x 886 capture. */
public final class ReferenceMetrics {

    public static final float REFERENCE_WIDTH = 1920f;
    public static final float REFERENCE_HEIGHT = 886f;

    public static final float PANEL_LEFT = 354f;
    public static final float PANEL_TOP = 69f;
    public static final float PANEL_RIGHT = 1566f;
    public static final float PANEL_BOTTOM = 848f;
    public static final float PANEL_RADIUS = 32f;
    public static final float SIDEBAR_RIGHT = 465f;

    public static final float CONTENT_LEFT = 498f;
    public static final float CONTENT_RIGHT = 1534f;
    public static final float CONTENT_TOP = 180f;
    public static final float CONTENT_BOTTOM = 828f;

    /** Fixed module-catalog context that remains visible above the scrollable card grid. */
    public static final float MODULE_CONTEXT_BASELINE = 214f;
    public static final float MODULE_CONTEXT_TITLE_SIZE = 24f;
    public static final float MODULE_CONTEXT_COUNT_SIZE = 18f;
    public static final float MODULE_CONTEXT_COUNT_GAP = 12f;
    public static final float MODULE_GRID_TOP = 238f;

    public static final float MODS_CATEGORY_BAR_LEFT = CONTENT_LEFT;
    public static final float MODS_CATEGORY_BAR_RIGHT = 1168f;
    public static final float MODS_CATEGORY_BAR_TOP = 93f;
    public static final float MODS_CATEGORY_BAR_BOTTOM = 169f;
    public static final float MODS_CATEGORY_BAR_RADIUS = 18f;
    public static final float MODS_CATEGORY_BAR_DIVIDER_INSET = 18f;
    public static final float MODS_CATEGORY_BAR_DIVIDER_HEIGHT = 1f;
    public static final float MODS_FILTER_TOP = 103f;
    public static final float MODS_FILTER_BOTTOM = 156f;
    public static final float MODS_FILTER_RADIUS = 26.5f;
    public static final float MODS_FILTER_TEXT_BASELINE = 136.5f;
    public static final float MODS_FILTER_INDICATOR_HEIGHT = 3f;
    public static final float MODS_FILTER_INDICATOR_BOTTOM = 164f;
    public static final float MODS_FILTER_INDICATOR_HORIZONTAL_INSET = 13f;

    public static final float SEARCH_LEFT = 1200f;
    public static final float SEARCH_TOP = 103f;
    public static final float SEARCH_RIGHT = 1534f;
    public static final float SEARCH_BOTTOM = 156f;

    public static final int MODULE_GRID_COLUMNS = 4;
    public static final float CARD_WIDTH = 244f;
    public static final float CARD_HEIGHT = 187f;
    public static final float CARD_BODY_HEIGHT = 138f;
    public static final float CARD_GAP_X = 20f;
    public static final float CARD_GAP_Y = 38f;
    public static final float CARD_FIRST_X = 498f;
    public static final float CARD_FIRST_Y = 242f;
    public static final float CARD_RADIUS = 21f;

    /** Wide two-column module cards inspired by the supplied reference surface. */
    public static final int MODULE_GRID_TWO_COLUMNS = 2;
    public static final float GRID_CARD_WIDTH = 508f;
    public static final float GRID_CARD_HEIGHT = 116f;
    public static final float GRID_CARD_GAP_X = 20f;
    public static final float GRID_CARD_GAP_Y = 16f;
    public static final float GRID_CARD_RADIUS = 17f;
    public static final float GRID_CARD_HORIZONTAL_INSET = 24f;
    public static final float GRID_STATUS_DOT_SIZE = 12f;

    /** Horizontal alternative to the card grid. It shares the same content origin and clip area. */
    public static final float MODULE_LIST_ROW_HEIGHT = 78f;
    public static final float MODULE_LIST_ROW_GAP_Y = 12f;
    public static final float MODULE_LIST_RADIUS = 17f;
    public static final float MODULE_LIST_ICON_SIZE = 33f;
    public static final float MODULE_LIST_HORIZONTAL_INSET = 28f;
    public static final float MODULE_LIST_SWITCH_WIDTH = 78f;
    public static final float MODULE_LIST_SWITCH_HEIGHT = 36f;

    public static final long CATEGORY_TRANSITION_MS = 180L;
    public static final long CATEGORY_DRAG_SETTLE_MS = 120L;
    public static final long STRIP_TRANSITION_MS = 140L;
    public static final long SWITCH_TRANSITION_MS = 160L;
    public static final long PAGE_TRANSITION_MS = 240L;
    public static final long THEME_TRANSITION_MS = 100L;

    private ReferenceMetrics() {
    }
}
