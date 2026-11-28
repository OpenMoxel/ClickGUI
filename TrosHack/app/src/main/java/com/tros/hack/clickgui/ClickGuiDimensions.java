/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.content.Context;

import com.tros.hack.util.UiUtils;

/** Reference-proportional dimensions for the 2388 x 1080 horizontal layout. */
public final class ClickGuiDimensions {
    public static final float REFERENCE_WIDTH = 2388f;
    public static final float REFERENCE_HEIGHT = 1080f;

    public static final float PANEL_WIDTH = 315f;
    public static final float PANEL_GAP = 32f;
    public static final float LEFT_MARGIN = 76f;
    public static final float TOP_MARGIN = 84f;

    public static final float OUTER_RADIUS = 12f;
    public static final float INNER_RADIUS = 5f;
    public static final float SHELL_INSET_HORIZONTAL = 8f;
    public static final float SHELL_INSET_BOTTOM = 8f;
    public static final float HEADER_HEIGHT = 54f;
    public static final float HEADER_TEXT_SIZE = 20f;
    public static final float MODULE_ROW_HEIGHT = 39f;
    public static final float MODULE_TEXT_SIZE = 16f;
    public static final float MODULE_PADDING_HORIZONTAL = 10f;
    public static final float ARROW_SIZE = 9f;
    public static final float ARROW_TOUCH_WIDTH = 34f;
    public static final float SETTING_PADDING_HORIZONTAL = 6f;
    public static final float SETTING_PADDING_TOP = 0f;
    public static final float SETTING_PADDING_BOTTOM = 4f;
    public static final float SETTING_RADIUS = 0f;
    public static final float SETTING_BORDER_WIDTH = 0f;
    public static final float CONTROL_RADIUS = 7f;
    public static final float CONTROL_HEIGHT = 37f;
    public static final float SETTING_LABEL_TEXT_SIZE = 16f;
    public static final float SETTING_VALUE_TEXT_SIZE = 15f;
    public static final float SETTING_LABEL_HEIGHT = 27f;
    public static final float DROPDOWN_HEIGHT = 39f;
    public static final float OPTION_HEIGHT = 32f;
    public static final float BOOLEAN_ROW_HEIGHT = 32f;
    public static final float TOGGLE_WIDTH = 42f;
    public static final float TOGGLE_HEIGHT = 22f;
    public static final float CHIP_HEIGHT = 31f;
    public static final float CHIP_RADIUS = 6f;
    public static final float SLIDER_TRACK_HEIGHT = 8f;
    public static final float SLIDER_THUMB_RADIUS = 8f;
    public static final float SLIDER_TOUCH_HEIGHT = 25f;
    public static final float HUD_TEXT_SIZE = 15f;
    public static final float HUD_ROW_HEIGHT = 25f;
    public static final float HUD_RIGHT_MARGIN = 18f;
    public static final float HUD_TOP_MARGIN = 19f;

    private ClickGuiDimensions() {}

    public static float uiScale(int widthPx, int heightPx, float density) {
        float width = widthPx / Math.max(1f, density);
        float height = heightPx / Math.max(1f, density);
        return Math.max(0.25f, Math.min(width / REFERENCE_WIDTH, height / REFERENCE_HEIGHT));
    }

    public static int dp(Context context, float value, float scale) {
        return UiUtils.dp(context, value * scale);
    }

    public static float sp(float value, float scale) {
        return value * scale;
    }

    public static float panelXRatio(int index, int widthPx) {
        float x = LEFT_MARGIN + index * (PANEL_WIDTH + PANEL_GAP);
        return x / Math.max(1f, widthPx);
    }

    public static float topRatio(int heightPx) {
        return TOP_MARGIN / Math.max(1f, heightPx);
    }
}
