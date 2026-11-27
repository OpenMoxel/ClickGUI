package com.fabric.air;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/** Owns Settings overview, appearance controls, and their hit regions. */
final class SettingPage {

    private static final float KEYBIND_ROW_TOP = 181f;
    private static final float OVERVIEW_APPEARANCE_ROW_TOP = 292f;
    private static final float OVERVIEW_ABOUT_ROW_TOP = 403f;
    private static final float OVERVIEW_CONFIG_ROW_TOP = 514f;
    private static final float CONFIG_ROW_TOP = 181f;
    private static final float CONFIG_ROW_GAP = 12f;
    private static final float CONFIG_BUTTON_LEFT = 1285f;
    private static final float CONFIG_BUTTON_RIGHT = 1495f;
    private static final float CONFIG_BUTTON_INSET_Y = 18f;
    private static final float CONFIG_BUTTON_HEIGHT = 45f;
    private static final float LANGUAGE_ROW_TOP = 273f;
    private static final float MODULE_LAYOUT_ROW_TOP = 365f;
    private static final float COLOR_ROW_TOP = 457f;
    private static final float DARK_ROW_TOP = 549f;
    private static final float BLUR_ROW_TOP = 641f;
    private static final float INTENSITY_ROW_TOP = 733f;
    private static final float DETAIL_ROW_HEIGHT = 80f;
    private static final float KEYBIND_CONTROL_TOP = KEYBIND_ROW_TOP + 18f;
    private static final float LANGUAGE_LEFT = 1285f;
    private static final float LANGUAGE_TOP = LANGUAGE_ROW_TOP + 18f;
    private static final float LANGUAGE_RIGHT = 1495f;
    private static final float LANGUAGE_BOTTOM = LANGUAGE_TOP + 45f;
    private static final float LANGUAGE_GAP = 4f;
    private static final float LANGUAGE_OPTION_WIDTH =
            (LANGUAGE_RIGHT - LANGUAGE_LEFT - LANGUAGE_GAP) * 0.5f;
    private static final float MODULE_LAYOUT_TOP = MODULE_LAYOUT_ROW_TOP + 18f;
    private static final float MODULE_LAYOUT_BOTTOM = MODULE_LAYOUT_TOP + 45f;
    private static final float HUE_LEFT = 1285f;
    private static final float HUE_TOP = COLOR_ROW_TOP + 9f;
    private static final float HUE_RIGHT = 1495f;
    private static final float HUE_BOTTOM = HUE_TOP + 26f;
    private static final float SWATCH_TOP = COLOR_ROW_TOP + 41f;
    private static final float SWATCH_BOTTOM = SWATCH_TOP + 30f;
    private static final float SWATCH_RADIUS = 9f;
    private static final float SWATCH_GAP = 8f;
    private static final float SWITCH_LEFT = 1399f;
    private static final float SWITCH_RIGHT = 1495f;
    private static final float DARK_SWITCH_TOP = DARK_ROW_TOP + 18f;
    private static final float BLUR_SWITCH_TOP = BLUR_ROW_TOP + 18f;
    private static final float SWITCH_HEIGHT = 45f;
    private static final float INTENSITY_LEFT = 1285f;
    private static final float INTENSITY_RIGHT = 1495f;
    private static final float INTENSITY_Y = INTENSITY_ROW_TOP + 42f;
    private static final float STYLE_ROW_TOP = 181f;
    private static final float STYLE_SELECTOR_LEFT = 1285f;
    private static final float STYLE_SELECTOR_RIGHT = 1495f;
    private static final float STYLE_SELECTOR_TOP = STYLE_ROW_TOP + 18f;
    private static final float STYLE_SELECTOR_BOTTOM = STYLE_SELECTOR_TOP + 45f;
    private static final float STYLE_SELECTOR_GAP = 4f;
    private static final float SLIDER_TRACK_HEIGHT = 10f;
    private static final float SLIDER_THUMB_WIDTH = 9f;
    private static final float SLIDER_THUMB_HEIGHT = 24f;
    private static final float SLIDER_THUMB_RADIUS = 4.5f;
    private static final int SLIDER_TICK_COUNT = 5;
    private static final float SLIDER_TICK_RADIUS = 1.8f;
    private static final int SLIDER_TICK_ALPHA = 115;
    private static final int SLIDER_INACTIVE_TRACK_ALPHA = 84;

    private final LinearGradient hueShader = new LinearGradient(
            HUE_LEFT,
            HUE_TOP,
            HUE_RIGHT,
            HUE_TOP,
            new int[]{
                    Color.rgb(245, 81, 81),
                    Color.rgb(245, 216, 81),
                    Color.rgb(99, 224, 112),
                    Color.rgb(75, 206, 232),
                    Color.rgb(114, 105, 233),
                    Color.rgb(223, 94, 224),
                    Color.rgb(245, 81, 81)
            },
            null,
            Shader.TileMode.CLAMP);
    private final RectF hueRect = new RectF();
    private final float[] huePreviewHsv = new float[3];

    void open(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.SETTINGS_OVERVIEW);
    }

    void openAppearance(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.SETTINGS_APPEARANCE);
    }

    void openConfig(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.SETTINGS_CONFIG);
    }

    enum ConfigAction {
        EXPORT,
        IMPORT
    }

    void drawOverview(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        view.drawPageTitleAndSearch(canvas, state.text("Settings"), palette);
        drawSettingsRow(view, canvas, KEYBIND_ROW_TOP, GuiIcons.Icon.MODULES,
                state.text("Mod Menu"), state.text("Configure the visual interface"), palette);
        drawSettingsRow(view, canvas, OVERVIEW_APPEARANCE_ROW_TOP, GuiIcons.Icon.BRUSH,
                state.text("Appearance"), state.text("Theme values are applied immediately"), palette);
        drawSettingsRow(view, canvas, OVERVIEW_ABOUT_ROW_TOP, GuiIcons.Icon.INFO,
                state.text("About"), state.text("Canvas-only local demonstration"), palette);
        drawSettingsRow(view, canvas, OVERVIEW_CONFIG_ROW_TOP, GuiIcons.Icon.EXPORT,
                state.text("Config"), state.text("Back up or restore all settings"), palette);
    }

    /** Backup/restore screen reached from the Settings overview. */
    void drawConfig(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        view.drawPageTitleAndSearch(canvas, state.text("Config"), palette);
        drawConfigRow(view, canvas, CONFIG_ROW_TOP, GuiIcons.Icon.EXPORT,
                state.text("Export config"), state.text("Save all settings to a file"),
                state.text("Export"), palette);
        drawConfigRow(view, canvas, CONFIG_ROW_TOP + DETAIL_ROW_HEIGHT + CONFIG_ROW_GAP,
                GuiIcons.Icon.IMPORT, state.text("Import config"),
                state.text("Restore settings from a file"), state.text("Import"), palette);
    }

    private void drawConfigRow(ClickGuiView view, Canvas canvas, float top, GuiIcons.Icon icon,
                               String title, String subtitle, String button,
                               ThemePalette palette) {
        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, top,
                ReferenceMetrics.CONTENT_RIGHT, top + DETAIL_ROW_HEIGHT, 20f, palette.cardBody);
        view.drawIcon(canvas, icon, 541f, top + 40f, 27f, palette.mutedText);
        view.drawText(canvas, title, 570f, top + 39f, 26f, palette.text, true);
        view.drawText(canvas, subtitle, 570f, top + 62f, 17f, palette.mutedText, false);
        float buttonTop = top + CONFIG_BUTTON_INSET_Y;
        view.fillRoundRect(canvas, CONFIG_BUTTON_LEFT, buttonTop,
                CONFIG_BUTTON_RIGHT, buttonTop + CONFIG_BUTTON_HEIGHT, 15f,
                palette.categorySelected);
        view.drawCenteredText(canvas, button, (CONFIG_BUTTON_LEFT + CONFIG_BUTTON_RIGHT) * 0.5f,
                buttonTop + 29f, 17f, palette.text, true);
    }

    ConfigAction findConfigActionAt(float x, float y) {
        if (x < CONFIG_BUTTON_LEFT || x > CONFIG_BUTTON_RIGHT) {
            return null;
        }
        if (isConfigButtonHit(y, CONFIG_ROW_TOP)) {
            return ConfigAction.EXPORT;
        }
        if (isConfigButtonHit(y, CONFIG_ROW_TOP + DETAIL_ROW_HEIGHT + CONFIG_ROW_GAP)) {
            return ConfigAction.IMPORT;
        }
        return null;
    }

    void showConfigPress(ClickGuiView view, ConfigAction action) {
        if (action == null) {
            return;
        }
        float top = action == ConfigAction.EXPORT
                ? CONFIG_ROW_TOP
                : CONFIG_ROW_TOP + DETAIL_ROW_HEIGHT + CONFIG_ROW_GAP;
        view.setPress(CONFIG_BUTTON_LEFT, top + CONFIG_BUTTON_INSET_Y,
                CONFIG_BUTTON_RIGHT, top + CONFIG_BUTTON_INSET_Y + CONFIG_BUTTON_HEIGHT);
    }

    private static boolean isConfigButtonHit(float y, float rowTop) {
        float top = rowTop + CONFIG_BUTTON_INSET_Y;
        return y >= top && y <= top + CONFIG_BUTTON_HEIGHT;
    }

    void drawModMenu(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        ClickGuiState state = view.getState();
        view.drawPageTitleAndSearch(canvas, state.text("Mod Menu"), palette);
        drawDetailRow(view, canvas, KEYBIND_ROW_TOP, GuiIcons.Icon.KEYBOARD,
                state.text("Keybind"), state.text("Open the ClickGUI"), palette);
        view.fillRoundRect(canvas, 1285f, KEYBIND_CONTROL_TOP, 1495f,
                KEYBIND_CONTROL_TOP + 45f, 15f, palette.selectedBackground);
        float keybindCenterY = KEYBIND_CONTROL_TOP + 22.5f;
        view.drawIcon(canvas, GuiIcons.Icon.KEYBOARD, 1312f, keybindCenterY, 20f, palette.text);
        view.drawText(canvas, "RSHIFT", 1330f, keybindCenterY + 7f, 18f, palette.text, true);

        drawDetailRow(view, canvas, LANGUAGE_ROW_TOP, GuiIcons.Icon.LANGUAGE,
                state.text("Language"), state.text("Change interface language"), palette);
        drawLanguageSelector(view, canvas, palette, state.getLanguage());

        drawDetailRow(view, canvas, MODULE_LAYOUT_ROW_TOP, GuiIcons.Icon.LAYOUT,
                state.text("Module layout"), state.text("Choose cards, list, or a two-column grid"),
                palette);
        drawModuleLayoutSelector(view, canvas, palette, state);

        drawDetailRow(view, canvas, COLOR_ROW_TOP, GuiIcons.Icon.DROPLET,
                state.text("Color"), state.text("Changes enabled module strips and active controls"),
                palette);
        hueRect.set(HUE_LEFT, HUE_TOP, HUE_RIGHT, HUE_BOTTOM);
        Paint paint = view.getFillPaint();
        paint.setShader(hueShader);
        canvas.drawRoundRect(hueRect, 13f, 13f, paint);
        paint.setShader(null);
        float huePosition = HUE_LEFT + (state.getThemeState().getHue() / 360f)
                * (HUE_RIGHT - HUE_LEFT);
        paint.setColor(palette.root);
        canvas.drawCircle(huePosition, (HUE_TOP + HUE_BOTTOM) * 0.5f, 12f, paint);
        huePreviewHsv[0] = state.getThemeState().getHue();
        huePreviewHsv[1] = 0.76f;
        huePreviewHsv[2] = 0.94f;
        paint.setColor(Color.HSVToColor(huePreviewHsv));
        canvas.drawCircle(huePosition, (HUE_TOP + HUE_BOTTOM) * 0.5f, 7f, paint);
        drawColorPresets(view, canvas, palette, state);

        drawDetailRow(view, canvas, DARK_ROW_TOP, GuiIcons.Icon.MOON,
                state.text("Dark mode"), state.text("Use the low-luminance palette"), palette);
        view.drawSwitch(canvas, SWITCH_LEFT, DARK_SWITCH_TOP, SWITCH_RIGHT,
                DARK_SWITCH_TOP + SWITCH_HEIGHT, view.darkSwitchProgress(now), palette);

        drawDetailRow(view, canvas, BLUR_ROW_TOP, GuiIcons.Icon.BLUR,
                state.text("Blur Background"), state.text("Blur only this app-owned demo backdrop"),
                palette);
        view.drawSwitch(canvas, SWITCH_LEFT, BLUR_SWITCH_TOP, SWITCH_RIGHT,
                BLUR_SWITCH_TOP + SWITCH_HEIGHT, view.blurSwitchProgress(now), palette);

        drawDetailRow(view, canvas, INTENSITY_ROW_TOP, GuiIcons.Icon.SLIDERS,
                state.text("Blur Intensity"), state.text("Controls the app-owned background effect"),
                palette);
        drawBlurIntensitySlider(view, canvas, palette);
    }

    /** Appearance screen: only the Cards option is rendered today; List is a reserved choice. */
    void drawAppearance(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        view.drawPageTitleAndSearch(canvas, state.text("Appearance"), palette);
        drawDetailRow(view, canvas, STYLE_ROW_TOP, GuiIcons.Icon.LAYOUT,
                state.text("UI style"), state.text("Choose cards or a compact list"), palette);
        drawUiStyleSelector(view, canvas, palette, state);
    }

    private void drawUiStyleSelector(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                     ClickGuiState state) {
        view.fillRoundRect(canvas, STYLE_SELECTOR_LEFT, STYLE_SELECTOR_TOP,
                STYLE_SELECTOR_RIGHT, STYLE_SELECTOR_BOTTOM, 15f, palette.input);
        float optionWidth = styleOptionWidth();
        float cardsRight = STYLE_SELECTOR_LEFT + optionWidth;
        float listLeft = cardsRight + STYLE_SELECTOR_GAP;
        boolean cardsSelected = state.getUiStyle() == ClickGuiState.UiStyle.CARDS;
        view.fillRoundRect(canvas, STYLE_SELECTOR_LEFT, STYLE_SELECTOR_TOP,
                cardsRight, STYLE_SELECTOR_BOTTOM, 13f,
                cardsSelected ? palette.categorySelected : palette.input);
        view.fillRoundRect(canvas, listLeft, STYLE_SELECTOR_TOP,
                STYLE_SELECTOR_RIGHT, STYLE_SELECTOR_BOTTOM, 13f,
                cardsSelected ? palette.input : palette.categorySelected);
        float baseline = STYLE_SELECTOR_TOP + 28.5f;
        view.drawCenteredText(canvas, state.text("Cards"), (STYLE_SELECTOR_LEFT + cardsRight) * 0.5f,
                baseline, 17f, cardsSelected ? palette.text : palette.mutedText, cardsSelected);
        view.drawCenteredText(canvas, state.text("List"), (listLeft + STYLE_SELECTOR_RIGHT) * 0.5f,
                baseline, 17f, cardsSelected ? palette.mutedText : palette.text, !cardsSelected);
    }

    ClickGuiState.UiStyle findUiStyleAt(float x, float y) {
        if (y < STYLE_SELECTOR_TOP || y > STYLE_SELECTOR_BOTTOM) {
            return null;
        }
        float optionWidth = styleOptionWidth();
        float cardsRight = STYLE_SELECTOR_LEFT + optionWidth;
        if (x >= STYLE_SELECTOR_LEFT && x <= cardsRight) {
            return ClickGuiState.UiStyle.CARDS;
        }
        float listLeft = cardsRight + STYLE_SELECTOR_GAP;
        if (x >= listLeft && x <= STYLE_SELECTOR_RIGHT) {
            return ClickGuiState.UiStyle.LIST;
        }
        return null;
    }

    void showUiStylePress(ClickGuiView view, ClickGuiState.UiStyle uiStyle) {
        if (uiStyle == null) {
            return;
        }
        float optionWidth = styleOptionWidth();
        float left = uiStyle == ClickGuiState.UiStyle.CARDS
                ? STYLE_SELECTOR_LEFT : STYLE_SELECTOR_LEFT + optionWidth + STYLE_SELECTOR_GAP;
        view.setPress(left, STYLE_SELECTOR_TOP, left + optionWidth, STYLE_SELECTOR_BOTTOM);
    }

    private static float styleOptionWidth() {
        return (STYLE_SELECTOR_RIGHT - STYLE_SELECTOR_LEFT - STYLE_SELECTOR_GAP) * 0.5f;
    }

    int findOverviewRowAt(ClickGuiView view, float x, float y) {
        int closest = -1;
        float closestDistance = Float.MAX_VALUE;
        for (int row = 0; row < 4; row++) {
            float top = overviewRowTop(row);
            if (view.isHit(x, y, ReferenceMetrics.CONTENT_LEFT, top,
                    ReferenceMetrics.CONTENT_RIGHT, top + 88f)) {
                float distance = Math.abs(y - (top + 44f));
                if (distance < closestDistance) {
                    closest = row;
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }

    float overviewRowTop(int row) {
        switch (row) {
            case 0:
                return KEYBIND_ROW_TOP;
            case 1:
                return OVERVIEW_APPEARANCE_ROW_TOP;
            case 2:
                return OVERVIEW_ABOUT_ROW_TOP;
            case 3:
                return OVERVIEW_CONFIG_ROW_TOP;
            default:
                return KEYBIND_ROW_TOP;
        }
    }

    ClickGuiState.Language findLanguageAt(float x, float y) {
        if (y < LANGUAGE_TOP || y > LANGUAGE_BOTTOM) {
            return null;
        }
        float chineseRight = LANGUAGE_LEFT + LANGUAGE_OPTION_WIDTH;
        float englishLeft = chineseRight + LANGUAGE_GAP;
        if (x >= LANGUAGE_LEFT && x <= chineseRight) {
            return ClickGuiState.Language.CHINESE;
        }
        if (x >= englishLeft && x <= LANGUAGE_RIGHT) {
            return ClickGuiState.Language.ENGLISH;
        }
        return null;
    }

    void showLanguagePress(ClickGuiView view, ClickGuiState.Language language) {
        if (language == null) {
            return;
        }
        float left = language == ClickGuiState.Language.CHINESE
                ? LANGUAGE_LEFT : LANGUAGE_LEFT + LANGUAGE_OPTION_WIDTH + LANGUAGE_GAP;
        view.setPress(left, LANGUAGE_TOP, left + LANGUAGE_OPTION_WIDTH, LANGUAGE_BOTTOM);
    }

    ClickGuiState.ModuleLayout findModuleLayoutAt(float x, float y) {
        if (y < MODULE_LAYOUT_TOP || y > MODULE_LAYOUT_BOTTOM) {
            return null;
        }
        float optionWidth = (LANGUAGE_RIGHT - LANGUAGE_LEFT - LANGUAGE_GAP * 2f) / 3f;
        float cardsRight = LANGUAGE_LEFT + optionWidth;
        float listLeft = cardsRight + LANGUAGE_GAP;
        float listRight = listLeft + optionWidth;
        float gridLeft = listRight + LANGUAGE_GAP;
        if (x >= LANGUAGE_LEFT && x <= cardsRight) {
            return ClickGuiState.ModuleLayout.CARDS;
        }
        if (x >= listLeft && x <= listRight) {
            return ClickGuiState.ModuleLayout.LIST;
        }
        if (x >= gridLeft && x <= LANGUAGE_RIGHT) {
            return ClickGuiState.ModuleLayout.GRID;
        }
        return null;
    }

    void showModuleLayoutPress(ClickGuiView view, ClickGuiState.ModuleLayout moduleLayout) {
        if (moduleLayout == null) {
            return;
        }
        float optionWidth = (LANGUAGE_RIGHT - LANGUAGE_LEFT - LANGUAGE_GAP * 2f) / 3f;
        int index = moduleLayout == ClickGuiState.ModuleLayout.CARDS ? 0
                : moduleLayout == ClickGuiState.ModuleLayout.LIST ? 1 : 2;
        float left = LANGUAGE_LEFT + index * (optionWidth + LANGUAGE_GAP);
        view.setPress(left, MODULE_LAYOUT_TOP, left + optionWidth, MODULE_LAYOUT_BOTTOM);
    }

    boolean isHueHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, HUE_LEFT, HUE_TOP, HUE_RIGHT, HUE_BOTTOM);
    }

    /** Row of quick-pick theme palettes shown under the hue bar; a match highlights the swatch. */
    private void drawColorPresets(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                  ClickGuiState state) {
        ClickGuiState.ThemePreset[] presets = ClickGuiState.ThemePreset.values();
        float width = colorSwatchWidth();
        float hue = state.getThemeState().getHue();
        Paint paint = view.getFillPaint();
        for (int index = 0; index < presets.length; index++) {
            float left = colorSwatchLeft(index);
            float right = left + width;
            boolean selected = presets[index].matches(hue);
            huePreviewHsv[0] = presets[index].hue;
            huePreviewHsv[1] = 0.76f;
            huePreviewHsv[2] = 0.94f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.HSVToColor(huePreviewHsv));
            canvas.drawRoundRect(left, SWATCH_TOP, right, SWATCH_BOTTOM,
                    SWATCH_RADIUS, SWATCH_RADIUS, paint);
            // Base outline gives every swatch a defined edge on both themes.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f);
            paint.setColor(withAlpha(palette.text, 80));
            canvas.drawRoundRect(left, SWATCH_TOP, right, SWATCH_BOTTOM,
                    SWATCH_RADIUS, SWATCH_RADIUS, paint);
            // Selected swatch gets a heavier outline so the active palette reads instantly.
            if (selected) {
                paint.setStrokeWidth(3f);
                paint.setColor(palette.text);
                canvas.drawRoundRect(left - 3f, SWATCH_TOP - 3f, right + 3f, SWATCH_BOTTOM + 3f,
                        SWATCH_RADIUS + 3f, SWATCH_RADIUS + 3f, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(1f);
    }

    ClickGuiState.ThemePreset findColorPresetAt(float x, float y) {
        if (y < SWATCH_TOP - 4f || y > SWATCH_BOTTOM + 4f) {
            return null;
        }
        ClickGuiState.ThemePreset[] presets = ClickGuiState.ThemePreset.values();
        float width = colorSwatchWidth();
        for (int index = 0; index < presets.length; index++) {
            float left = colorSwatchLeft(index);
            if (x >= left && x <= left + width) {
                return presets[index];
            }
        }
        return null;
    }

    void showColorPresetPress(ClickGuiView view, ClickGuiState.ThemePreset preset) {
        if (preset == null) {
            return;
        }
        float left = colorSwatchLeft(preset.ordinal());
        view.setPress(left, SWATCH_TOP, left + colorSwatchWidth(), SWATCH_BOTTOM);
    }

    private static float colorSwatchWidth() {
        int count = ClickGuiState.ThemePreset.values().length;
        return (HUE_RIGHT - HUE_LEFT - SWATCH_GAP * (count - 1)) / count;
    }

    private static float colorSwatchLeft(int index) {
        return HUE_LEFT + index * (colorSwatchWidth() + SWATCH_GAP);
    }

    boolean isDarkSwitchHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, SWITCH_LEFT, DARK_SWITCH_TOP,
                SWITCH_RIGHT, DARK_SWITCH_TOP + SWITCH_HEIGHT);
    }

    void showDarkSwitchPress(ClickGuiView view) {
        view.setPress(SWITCH_LEFT, DARK_SWITCH_TOP,
                SWITCH_RIGHT, DARK_SWITCH_TOP + SWITCH_HEIGHT);
    }

    boolean isBlurSwitchHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, SWITCH_LEFT, BLUR_SWITCH_TOP,
                SWITCH_RIGHT, BLUR_SWITCH_TOP + SWITCH_HEIGHT);
    }

    void showBlurSwitchPress(ClickGuiView view) {
        view.setPress(SWITCH_LEFT, BLUR_SWITCH_TOP,
                SWITCH_RIGHT, BLUR_SWITCH_TOP + SWITCH_HEIGHT);
    }

    boolean isBlurIntensityHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, INTENSITY_LEFT, INTENSITY_Y - 24f,
                INTENSITY_RIGHT, INTENSITY_Y + 24f);
    }

    void updateHue(ClickGuiState state, float x, long now) {
        float amount = clamp((x - HUE_LEFT) / (HUE_RIGHT - HUE_LEFT));
        state.setThemeHue(amount * 360f, now, false);
    }

    float blurIntensityFromX(float x) {
        return clamp((x - INTENSITY_LEFT) / (INTENSITY_RIGHT - INTENSITY_LEFT));
    }

    private void drawSettingsRow(ClickGuiView view, Canvas canvas, float top, GuiIcons.Icon icon,
                                 String title, String subtitle, ThemePalette palette) {
        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, top,
                ReferenceMetrics.CONTENT_RIGHT, top + 88f, 20f, palette.cardBody);
        view.drawIcon(canvas, icon, 541f, top + 44f, 29f, palette.mutedText);
        view.drawText(canvas, title, 570f, top + 43f, 27f, palette.text, true);
        view.drawText(canvas, subtitle, 570f, top + 67f, 19f, palette.mutedText, false);
        view.drawIcon(canvas, GuiIcons.Icon.CHEVRON_RIGHT, 1492f, top + 44f, 17f, palette.mutedText);
    }

    private void drawDetailRow(ClickGuiView view, Canvas canvas, float top, GuiIcons.Icon icon,
                               String title, String subtitle, ThemePalette palette) {
        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, top,
                ReferenceMetrics.CONTENT_RIGHT, top + DETAIL_ROW_HEIGHT, 20f, palette.cardBody);
        view.drawIcon(canvas, icon, 541f, top + 40f, 27f, palette.mutedText);
        view.drawText(canvas, title, 570f, top + 39f, 26f, palette.text, true);
        view.drawText(canvas, subtitle, 570f, top + 62f, 17f, palette.mutedText, false);
    }

    private void drawLanguageSelector(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                      ClickGuiState.Language language) {
        view.fillRoundRect(canvas, LANGUAGE_LEFT, LANGUAGE_TOP, LANGUAGE_RIGHT, LANGUAGE_BOTTOM,
                15f, palette.input);
        float chineseRight = LANGUAGE_LEFT + LANGUAGE_OPTION_WIDTH;
        float englishLeft = chineseRight + LANGUAGE_GAP;
        boolean chineseSelected = language == ClickGuiState.Language.CHINESE;
        view.fillRoundRect(canvas, LANGUAGE_LEFT, LANGUAGE_TOP, chineseRight, LANGUAGE_BOTTOM,
                13f, chineseSelected ? palette.categorySelected : palette.input);
        view.fillRoundRect(canvas, englishLeft, LANGUAGE_TOP, LANGUAGE_RIGHT, LANGUAGE_BOTTOM,
                13f, chineseSelected ? palette.input : palette.categorySelected);
        float baseline = LANGUAGE_TOP + 28.5f;
        view.drawCenteredText(canvas, "中文", (LANGUAGE_LEFT + chineseRight) * 0.5f, baseline,
                17f, chineseSelected ? palette.text : palette.mutedText, chineseSelected);
        view.drawCenteredText(canvas, "English", (englishLeft + LANGUAGE_RIGHT) * 0.5f, baseline,
                17f, chineseSelected ? palette.mutedText : palette.text, !chineseSelected);
    }

    private void drawModuleLayoutSelector(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                          ClickGuiState state) {
        view.fillRoundRect(canvas, LANGUAGE_LEFT, MODULE_LAYOUT_TOP,
                LANGUAGE_RIGHT, MODULE_LAYOUT_BOTTOM, 15f, palette.input);
        float optionWidth = (LANGUAGE_RIGHT - LANGUAGE_LEFT - LANGUAGE_GAP * 2f) / 3f;
        float cardsRight = LANGUAGE_LEFT + optionWidth;
        float listLeft = cardsRight + LANGUAGE_GAP;
        float listRight = listLeft + optionWidth;
        float gridLeft = listRight + LANGUAGE_GAP;
        boolean cardsSelected = state.getModuleLayout() == ClickGuiState.ModuleLayout.CARDS;
        boolean listSelected = state.getModuleLayout() == ClickGuiState.ModuleLayout.LIST;
        boolean gridSelected = state.getModuleLayout() == ClickGuiState.ModuleLayout.GRID;
        view.fillRoundRect(canvas, LANGUAGE_LEFT, MODULE_LAYOUT_TOP,
                cardsRight, MODULE_LAYOUT_BOTTOM, 13f,
                cardsSelected ? palette.categorySelected : palette.input);
        view.fillRoundRect(canvas, listLeft, MODULE_LAYOUT_TOP,
                listRight, MODULE_LAYOUT_BOTTOM, 13f,
                listSelected ? palette.categorySelected : palette.input);
        view.fillRoundRect(canvas, gridLeft, MODULE_LAYOUT_TOP,
                LANGUAGE_RIGHT, MODULE_LAYOUT_BOTTOM, 13f,
                gridSelected ? palette.categorySelected : palette.input);
        float baseline = MODULE_LAYOUT_TOP + 28.5f;
        view.drawCenteredText(canvas, state.text("Cards"), (LANGUAGE_LEFT + cardsRight) * 0.5f,
                baseline, 15f, cardsSelected ? palette.text : palette.mutedText, cardsSelected);
        view.drawCenteredText(canvas, state.text("List"), (listLeft + listRight) * 0.5f,
                baseline, 15f, listSelected ? palette.text : palette.mutedText, listSelected);
        view.drawCenteredText(canvas, state.text("Grid"), (gridLeft + LANGUAGE_RIGHT) * 0.5f,
                baseline, 15f, gridSelected ? palette.text : palette.mutedText, gridSelected);
    }

    private void drawBlurIntensitySlider(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        float trackTop = INTENSITY_Y - SLIDER_TRACK_HEIGHT * 0.5f;
        float trackBottom = INTENSITY_Y + SLIDER_TRACK_HEIGHT * 0.5f;
        float trackRadius = SLIDER_TRACK_HEIGHT * 0.5f;
        view.fillRoundRect(canvas, INTENSITY_LEFT, trackTop, INTENSITY_RIGHT, trackBottom,
                trackRadius, withAlpha(palette.accent, SLIDER_INACTIVE_TRACK_ALPHA));
        float intensity = view.getState().getThemeState().getBlurIntensity();
        float thumbX = INTENSITY_LEFT + (INTENSITY_RIGHT - INTENSITY_LEFT) * intensity;
        view.fillRoundRect(canvas, INTENSITY_LEFT, trackTop, thumbX, trackBottom,
                trackRadius, palette.accent);
        Paint paint = view.getFillPaint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(palette.text, SLIDER_TICK_ALPHA));
        for (int index = 1; index <= SLIDER_TICK_COUNT; index++) {
            float tickX = INTENSITY_LEFT
                    + (INTENSITY_RIGHT - INTENSITY_LEFT) * index / (SLIDER_TICK_COUNT + 1);
            canvas.drawCircle(tickX, INTENSITY_Y, SLIDER_TICK_RADIUS, paint);
        }
        paint.setColor(palette.controlThumb);
        canvas.drawRoundRect(thumbX - SLIDER_THUMB_WIDTH * 0.5f,
                INTENSITY_Y - SLIDER_THUMB_HEIGHT * 0.5f,
                thumbX + SLIDER_THUMB_WIDTH * 0.5f,
                INTENSITY_Y + SLIDER_THUMB_HEIGHT * 0.5f,
                SLIDER_THUMB_RADIUS, SLIDER_THUMB_RADIUS, paint);
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color),
                Color.green(color), Color.blue(color));
    }
}
