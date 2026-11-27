package com.fabric.air;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;

/** Centered, Canvas-rendered settings dialog for one UI-only module. */
final class ModuleSettingsPanel {

    enum Result {
        NONE,
        DISMISS,
        EDIT_TEXT
    }

    private enum TouchTarget {
        NONE,
        CLOSE,
        SETTING,
        SLIDER,
        COLOR_PICKER,
        SCROLL
    }

    private static final float DIALOG_LEFT = 720f;
    private static final float DIALOG_TOP = 132f;
    private static final float DIALOG_RIGHT = 1200f;
    private static final float DIALOG_BOTTOM = 754f;
    private static final float DIALOG_CENTER_X = (DIALOG_LEFT + DIALOG_RIGHT) * 0.5f;
    private static final float DIALOG_CENTER_Y = (DIALOG_TOP + DIALOG_BOTTOM) * 0.5f;
    private static final float DIALOG_RADIUS = 22f;
    private static final float HEADER_BOTTOM = DIALOG_TOP + 96f;
    private static final float CONTENT_LEFT = DIALOG_LEFT + 24f;
    private static final float CONTENT_RIGHT = DIALOG_RIGHT - 24f;
    private static final float CONTENT_TOP = HEADER_BOTTOM + 16f;
    private static final float CONTENT_BOTTOM = DIALOG_BOTTOM - 28f;
    private static final float CLOSE_CENTER_X = DIALOG_RIGHT - 36f;
    private static final float CLOSE_CENTER_Y = DIALOG_TOP + 40f;
    private static final float CLOSE_RADIUS = 21f;
    private static final float ROW_GAP = 4f;
    private static final float STANDARD_ROW_HEIGHT = 72f;
    private static final float SLIDER_ROW_HEIGHT = 96f;
    private static final float COLOR_ROW_HEIGHT = 82f;
    private static final float FIELD_ROW_HEIGHT = 92f;
    private static final float OPTION_CHIP_HEIGHT = 28f;
    private static final float OPTION_CHIP_GAP = 7f;
    private static final int OPTION_COLUMNS = 3;
    private static final float ENUM_LABEL_BASELINE_OFFSET = 24f;
    private static final float ENUM_CHIPS_TOP_OFFSET = 37f;
    private static final float SLIDER_LABEL_BASELINE_OFFSET = 27f;
    private static final float SLIDER_TRACK_CENTER_OFFSET = 68f;
    private static final float SLIDER_TRACK_TOUCH_INSET_X = 16f;
    private static final float SLIDER_TRACK_TOUCH_RADIUS_Y = 18f;
    private static final float CONTROL_LABEL_GAP = 16f;
    private static final float SWITCH_WIDTH = 64f;
    private static final float SLIDER_VALUE_RESERVE = 80f;
    private static final float SLIDER_TRACK_HEIGHT = 10f;
    private static final float SLIDER_THUMB_WIDTH = 9f;
    private static final float SLIDER_THUMB_HEIGHT = 24f;
    private static final float SLIDER_THUMB_RADIUS = 4.5f;
    private static final int SLIDER_TICK_COUNT = 5;
    private static final float SLIDER_TICK_RADIUS = 1.8f;
    private static final int SLIDER_TICK_ALPHA = 115;
    private static final int SLIDER_INACTIVE_TRACK_ALPHA = 84;
    private static final float COLOR_CHOICES_TOP_OFFSET = 39f;
    private static final float PICKER_LEFT = 770f;
    private static final float PICKER_RIGHT = 1150f;
    private static final float PICKER_TOP = 210f;
    private static final float PICKER_BOTTOM = 660f;
    private static final float PICKER_RADIUS = 22f;
    private static final float PICKER_PAD = 22f;
    private static final float PICKER_TITLE_BASELINE = PICKER_TOP + 40f;
    private static final float PICKER_SV_TOP = PICKER_TOP + 58f;
    private static final float PICKER_SV_BOTTOM = PICKER_TOP + 298f;
    private static final float PICKER_HUE_TOP = PICKER_SV_BOTTOM + 18f;
    private static final float PICKER_HUE_BOTTOM = PICKER_HUE_TOP + 20f;
    private static final float PICKER_CLOSE_WIDTH = 86f;
    private static final float PICKER_CLOSE_HEIGHT = 38f;
    private static final float FIELD_TOP_OFFSET = 38f;
    private static final float SCROLLBAR_WIDTH = 4f;
    private static final float TOUCH_SLOP = 9f;
    private static final long ENTRY_DURATION_MS = 220L;
    private static final long EXIT_DURATION_MS = 160L;

    private final Paint shapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final IdentityHashMap<ModuleSetting, SwitchAnimation> switchAnimations =
            new IdentityHashMap<>();

    private ModuleSetting colorPickerSetting;
    private float pickerHue;
    private float pickerSat = 1f;
    private float pickerVal = 1f;
    private int pickerDrag;

    private ModuleItem module;
    private boolean visible;
    private boolean dismissing;
    private boolean transitionActive;
    private long transitionStartMs;
    private float scrollY;
    private float contentHeight;
    private TouchTarget touchTarget = TouchTarget.NONE;
    private ModuleSetting activeSetting;
    private ModuleSetting textEditingSetting;
    private float activeRowTop;
    private float downX;
    private float downY;
    private float lastY;
    private boolean scrolling;
    private boolean sliderDragLocked;
    private boolean movedBeyondTouchSlop;

    void show(ModuleItem module, long now, boolean animate) {
        this.module = module;
        visible = module != null;
        dismissing = false;
        transitionActive = visible && animate;
        transitionStartMs = now;
        scrollY = 0f;
        contentHeight = 0f;
        switchAnimations.clear();
        cancelTouch();
        textEditingSetting = null;
        colorPickerSetting = null;
        pickerDrag = 0;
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
        return transitionActive || hasActiveSwitchAnimation(now);
    }

    void dismiss(long now, boolean animate) {
        if (!visible || dismissing) {
            return;
        }
        dismissing = true;
        transitionActive = animate;
        transitionStartMs = now;
        cancelTouch();
        textEditingSetting = null;
        if (!animate) {
            visible = false;
            dismissing = false;
            module = null;
            switchAnimations.clear();
        }
    }

    void dismissImmediately() {
        visible = false;
        dismissing = false;
        transitionActive = false;
        module = null;
        textEditingSetting = null;
        colorPickerSetting = null;
        pickerDrag = 0;
        switchAnimations.clear();
        cancelTouch();
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette,
              ModuleSettingsStore settingsStore, long now) {
        if (!visible || module == null) {
            return;
        }
        float progress = transitionProgress(now);
        if (!visible || module == null) {
            return;
        }
        int dimAlpha = Math.round(106f * progress);
        view.fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS, withAlpha(palette.panelShadow, dimAlpha));

        int dialogSave = canvas.save();
        float scale = 0.965f + 0.035f * progress;
        canvas.scale(scale, scale, DIALOG_CENTER_X, DIALOG_CENTER_Y);
        int contentLayer = canvas.saveLayerAlpha(DIALOG_LEFT - 18f, DIALOG_TOP - 18f,
                DIALOG_RIGHT + 18f, DIALOG_BOTTOM + 20f, Math.round(255f * progress));

        drawDialogShadow(view, canvas, palette);
        view.fillRoundRect(canvas, DIALOG_LEFT, DIALOG_TOP, DIALOG_RIGHT, DIALOG_BOTTOM,
                DIALOG_RADIUS, palette.cardBody);
        drawHeader(view, canvas, palette);
        drawContent(view, canvas, palette, settingsStore, now);
        drawColorPicker(view, canvas, palette);

        canvas.restoreToCount(contentLayer);
        canvas.restoreToCount(dialogSave);
    }

    void onTouchDown(ClickGuiView view, ModuleSettingsStore settingsStore, float x, float y) {
        cancelTouch();
        if (!isInteractive()) {
            return;
        }
        downX = x;
        downY = y;
        lastY = y;
        if (colorPickerSetting != null) {
            if (isPickerSvHit(x, y)) {
                touchTarget = TouchTarget.COLOR_PICKER;
                pickerDrag = 1;
                updatePickerFrom(settingsStore, x, y);
            } else if (isPickerHueHit(x, y)) {
                touchTarget = TouchTarget.COLOR_PICKER;
                pickerDrag = 2;
                updatePickerFrom(settingsStore, x, y);
            } else {
                closeColorPicker(settingsStore);
            }
            return;
        }
        if (isCloseHit(x, y)) {
            touchTarget = TouchTarget.CLOSE;
            return;
        }
        if (!isInContent(x, y)) {
            return;
        }
        ModuleSetting setting = findSettingAt(settingsStore.getSettings(module), y);
        if (setting == null) {
            touchTarget = TouchTarget.SCROLL;
            return;
        }
        if (setting.getType() == ModuleSetting.Type.SLIDER) {
            if (isSliderTrackHit(x, y, activeRowTop)) {
                activeSetting = setting;
                touchTarget = TouchTarget.SLIDER;
            } else {
                activeSetting = null;
                touchTarget = TouchTarget.SCROLL;
            }
            return;
        }
        if (setting.getType() == ModuleSetting.Type.ENUM
                && findEnumOptionAt(setting, x, y, activeRowTop) < 0) {
            activeSetting = null;
            touchTarget = TouchTarget.SCROLL;
            return;
        }
        activeSetting = setting;
        touchTarget = TouchTarget.SETTING;
    }

    void onTouchMove(ClickGuiView view, ModuleSettingsStore settingsStore, float x, float y) {
        if (!isInteractive()) {
            return;
        }
        if (touchTarget == TouchTarget.COLOR_PICKER) {
            updatePickerFrom(settingsStore, x, y);
            return;
        }
        if (touchTarget == TouchTarget.NONE || touchTarget == TouchTarget.CLOSE) {
            return;
        }
        float horizontal = Math.abs(x - downX);
        float vertical = Math.abs(y - downY);
        if (horizontal > TOUCH_SLOP || vertical > TOUCH_SLOP) {
            movedBeyondTouchSlop = true;
        }
        if (touchTarget == TouchTarget.SLIDER) {
            if (sliderDragLocked) {
                updateSlider(settingsStore, activeSetting, x);
                return;
            }
            if (horizontal <= TOUCH_SLOP && vertical <= TOUCH_SLOP) {
                return;
            }
            if (horizontal >= vertical) {
                sliderDragLocked = true;
                updateSlider(settingsStore, activeSetting, x);
                return;
            }
        }
        if (!scrolling && vertical > TOUCH_SLOP) {
            scrolling = true;
            touchTarget = TouchTarget.SCROLL;
            activeSetting = null;
            sliderDragLocked = false;
        }
        if (scrolling) {
            scrollY = clamp(scrollY + lastY - y, 0f, maxScroll(settingsStore.getSettings(module)));
            lastY = y;
        }
    }

    Result onTouchUp(ClickGuiView view, ModuleSettingsStore settingsStore,
                     float x, float y, long now) {
        if (!isInteractive()) {
            cancelTouch();
            return Result.NONE;
        }
        if (touchTarget == TouchTarget.COLOR_PICKER) {
            settingsStore.commit(colorPickerSetting);
            cancelTouch();
            return Result.NONE;
        }
        if (touchTarget == TouchTarget.CLOSE && isCloseHit(x, y)) {
            cancelTouch();
            return Result.DISMISS;
        }
        Result result = Result.NONE;
        boolean activeSlider = activeSetting != null
                && activeSetting.getType() == ModuleSetting.Type.SLIDER
                && touchTarget == TouchTarget.SLIDER;
        boolean canActivateSetting = activeSlider || (!movedBeyondTouchSlop && isInContent(x, y));
        if (!scrolling && activeSetting != null && canActivateSetting) {
            switch (activeSetting.getType()) {
                case BOOLEAN:
                    float switchFrom = switchProgress(activeSetting, now);
                    settingsStore.toggle(activeSetting);
                    animateSwitch(activeSetting, switchFrom, now, view.areAnimationsEnabled());
                    break;
                case SLIDER:
                    updateSlider(settingsStore, activeSetting, x);
                    settingsStore.commit(activeSetting);
                    break;
                case ENUM:
                    int option = findEnumOptionAt(activeSetting, x, y, activeRowTop);
                    if (option >= 0) {
                        settingsStore.selectOption(activeSetting, option);
                    }
                    break;
                case COLOR:
                    openColorPicker(activeSetting);
                    break;
                case TEXT:
                    if (textEditingSetting != null && textEditingSetting != activeSetting) {
                        settingsStore.commit(textEditingSetting);
                    }
                    textEditingSetting = activeSetting;
                    result = Result.EDIT_TEXT;
                    break;
                case ACTION:
                    settingsStore.trigger(activeSetting);
                    break;
                default:
                    break;
            }
        }
        cancelTouch();
        return result;
    }

    void cancelTouch() {
        touchTarget = TouchTarget.NONE;
        activeSetting = null;
        scrolling = false;
        sliderDragLocked = false;
        movedBeyondTouchSlop = false;
    }

    ModuleSetting getTextEditingSetting() {
        return textEditingSetting;
    }

    void onTextChanged(ModuleSettingsStore settingsStore, String value) {
        if (textEditingSetting != null) {
            settingsStore.setText(textEditingSetting, value);
        }
    }

    void endTextEditing(ModuleSettingsStore settingsStore) {
        if (textEditingSetting != null) {
            settingsStore.commit(textEditingSetting);
        }
        textEditingSetting = null;
    }

    private void drawDialogShadow(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        view.fillRoundRect(canvas, DIALOG_LEFT - 11f, DIALOG_TOP + 12f,
                DIALOG_RIGHT + 11f, DIALOG_BOTTOM + 17f, DIALOG_RADIUS + 11f,
                withAlpha(palette.panelShadow, 28));
        view.fillRoundRect(canvas, DIALOG_LEFT - 5f, DIALOG_TOP + 7f,
                DIALOG_RIGHT + 5f, DIALOG_BOTTOM + 9f, DIALOG_RADIUS + 5f,
                withAlpha(palette.panelShadow, 48));
    }

    private void drawHeader(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        float titleWidth = CLOSE_CENTER_X - CLOSE_RADIUS - CONTENT_LEFT - CONTROL_LABEL_GAP;
        ClickGuiState state = view.getState();
        String title = view.ellipsize(state.getModuleLabel(module), titleWidth, 31f, true);
        view.drawText(canvas, title, CONTENT_LEFT, DIALOG_TOP + 48f, 31f, palette.text, true);
        String categoryLabel = state.getCategoryLabel(module.category);
        String subtitle = state.getLanguage() == ClickGuiState.Language.CHINESE
                ? categoryLabel + state.text("settings") : categoryLabel + " settings";
        view.drawText(canvas, subtitle, CONTENT_LEFT, DIALOG_TOP + 75f, 18f,
                palette.mutedText, false);
        view.fillRoundRect(canvas, DIALOG_LEFT + 1f, HEADER_BOTTOM - 1f,
                DIALOG_RIGHT - 1f, HEADER_BOTTOM, 0f, palette.divider);

        view.fillRoundRect(canvas, CLOSE_CENTER_X - CLOSE_RADIUS, CLOSE_CENTER_Y - CLOSE_RADIUS,
                CLOSE_CENTER_X + CLOSE_RADIUS, CLOSE_CENTER_Y + CLOSE_RADIUS,
                CLOSE_RADIUS, palette.input);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeWidth(2.4f);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setColor(palette.mutedText);
        float cross = 6.5f;
        canvas.drawLine(CLOSE_CENTER_X - cross, CLOSE_CENTER_Y - cross,
                CLOSE_CENTER_X + cross, CLOSE_CENTER_Y + cross, iconPaint);
        canvas.drawLine(CLOSE_CENTER_X + cross, CLOSE_CENTER_Y - cross,
                CLOSE_CENTER_X - cross, CLOSE_CENTER_Y + cross, iconPaint);
    }

    private void drawContent(ClickGuiView view, Canvas canvas, ThemePalette palette,
                             ModuleSettingsStore settingsStore, long now) {
        List<ModuleSetting> settings = settingsStore.getSettings(module);
        contentHeight = contentHeight(settings);
        scrollY = clamp(scrollY, 0f, maxScroll(settings));
        if (settings.isEmpty() || contentHeight <= 0f) {
            view.drawCenteredText(canvas, view.getState().text("No adjustable options"), DIALOG_CENTER_X,
                    (CONTENT_TOP + CONTENT_BOTTOM) * 0.5f - 4f, 22f, palette.mutedText, false);
            return;
        }

        int contentSave = canvas.save();
        view.clipRoundRect(canvas, CONTENT_LEFT, CONTENT_TOP, CONTENT_RIGHT, CONTENT_BOTTOM, 0f);
        float top = CONTENT_TOP - scrollY;
        for (ModuleSetting setting : settings) {
            if (!setting.isVisible(settings)) {
                continue;
            }
            float height = rowHeight(setting);
            if (top + height >= CONTENT_TOP && top <= CONTENT_BOTTOM) {
                drawSettingRow(view, canvas, palette, setting, top, height, now);
            }
            top += height + ROW_GAP;
        }
        canvas.restoreToCount(contentSave);
        drawScrollIndicator(view, canvas, palette, settings);
    }

    private void drawSettingRow(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                ModuleSetting setting, float top, float height, long now) {
        float dividerY = top + height;
        switch (setting.getType()) {
            case BOOLEAN:
                drawLabel(view, canvas, palette, setting, top + 29f,
                        CONTENT_RIGHT - CONTENT_LEFT - SWITCH_WIDTH - CONTROL_LABEL_GAP);
                view.drawSwitch(canvas, CONTENT_RIGHT - SWITCH_WIDTH, top + 16f,
                        CONTENT_RIGHT, top + 46f,
                        switchProgress(setting, now), palette);
                break;
            case SLIDER:
                drawLabel(view, canvas, palette, setting, top + SLIDER_LABEL_BASELINE_OFFSET,
                        CONTENT_RIGHT - CONTENT_LEFT - SLIDER_VALUE_RESERVE);
                String sliderValue = setting.getDisplayValue();
                view.drawText(canvas, sliderValue,
                        CONTENT_RIGHT - view.measureText(sliderValue, 18f, true),
                        top + SLIDER_LABEL_BASELINE_OFFSET,
                        18f, palette.text, true);
                drawSlider(view, canvas, palette, setting, top + SLIDER_TRACK_CENTER_OFFSET);
                break;
            case ENUM:
                drawLabel(view, canvas, palette, setting, top + ENUM_LABEL_BASELINE_OFFSET,
                        CONTENT_RIGHT - CONTENT_LEFT);
                drawEnumChoices(view, canvas, palette, setting, top + ENUM_CHIPS_TOP_OFFSET);
                break;
            case COLOR:
                drawLabel(view, canvas, palette, setting, top + 25f,
                        CONTENT_RIGHT - CONTENT_LEFT - 84f);
                drawColorSwatch(view, canvas, palette, setting, top, height);
                break;
            case TEXT:
                drawLabel(view, canvas, palette, setting, top + 25f,
                        CONTENT_RIGHT - CONTENT_LEFT);
                drawTextField(view, canvas, palette, setting, top + FIELD_TOP_OFFSET);
                break;
            case ACTION:
                drawLabel(view, canvas, palette, setting, top + 25f,
                        CONTENT_RIGHT - CONTENT_LEFT);
                drawActionButton(view, canvas, palette, setting, top + FIELD_TOP_OFFSET);
                break;
            default:
                break;
        }
        view.fillRoundRect(canvas, CONTENT_LEFT, dividerY, CONTENT_RIGHT, dividerY + 1f,
                0f, palette.divider);
    }

    private void drawLabel(ClickGuiView view, Canvas canvas, ThemePalette palette,
                           ModuleSetting setting, float baseline, float maximumWidth) {
        String label = view.ellipsize(view.getState().getSettingLabel(setting), maximumWidth, 20f, true);
        view.drawText(canvas, label, CONTENT_LEFT, baseline, 20f, palette.text, true);
    }

    private void drawSlider(ClickGuiView view, Canvas canvas, ThemePalette palette,
                            ModuleSetting setting, float centerY) {
        float trackLeft = CONTENT_LEFT;
        float trackRight = CONTENT_RIGHT;
        float trackTop = centerY - SLIDER_TRACK_HEIGHT * 0.5f;
        float trackBottom = centerY + SLIDER_TRACK_HEIGHT * 0.5f;
        float trackRadius = SLIDER_TRACK_HEIGHT * 0.5f;
        view.fillRoundRect(canvas, trackLeft, trackTop, trackRight, trackBottom,
                trackRadius, withAlpha(palette.accent, SLIDER_INACTIVE_TRACK_ALPHA));
        float thumbX = trackLeft + (trackRight - trackLeft) * setting.getSliderProgress();
        view.fillRoundRect(canvas, trackLeft, trackTop, thumbX, trackBottom,
                trackRadius, palette.accent);
        drawSliderTicks(canvas, palette, trackLeft, trackRight, centerY);
        view.fillRoundRect(canvas, thumbX - SLIDER_THUMB_WIDTH * 0.5f,
                centerY - SLIDER_THUMB_HEIGHT * 0.5f,
                thumbX + SLIDER_THUMB_WIDTH * 0.5f,
                centerY + SLIDER_THUMB_HEIGHT * 0.5f,
                SLIDER_THUMB_RADIUS, palette.controlThumb);
    }

    private void drawSliderTicks(Canvas canvas, ThemePalette palette,
                                 float trackLeft, float trackRight, float centerY) {
        if (trackRight <= trackLeft) {
            return;
        }
        shapePaint.setStyle(Paint.Style.FILL);
        shapePaint.setColor(withAlpha(palette.text, SLIDER_TICK_ALPHA));
        float span = trackRight - trackLeft;
        for (int index = 1; index <= SLIDER_TICK_COUNT; index++) {
            float tickX = trackLeft + span * index / (SLIDER_TICK_COUNT + 1);
            canvas.drawCircle(tickX, centerY, SLIDER_TICK_RADIUS, shapePaint);
        }
    }

    private void drawEnumChoices(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                 ModuleSetting setting, float top) {
        String[] options = setting.getOptions();
        float contentWidth = CONTENT_RIGHT - CONTENT_LEFT;
        float chipWidth = (contentWidth - OPTION_CHIP_GAP * (OPTION_COLUMNS - 1)) / OPTION_COLUMNS;
        for (int index = 0; index < options.length; index++) {
            int column = index % OPTION_COLUMNS;
            int row = index / OPTION_COLUMNS;
            float left = CONTENT_LEFT + column * (chipWidth + OPTION_CHIP_GAP);
            float chipTop = top + row * (OPTION_CHIP_HEIGHT + OPTION_CHIP_GAP);
            float right = left + chipWidth;
            boolean selected = index == setting.getSelectedOption();
            view.fillRoundRect(canvas, left, chipTop, right, chipTop + OPTION_CHIP_HEIGHT,
                    12f, selected ? palette.categorySelected : palette.input);
            String option = view.getState().getSettingOption(options[index]);
            view.drawCenteredText(canvas, view.ellipsize(option, chipWidth - 16f, 15f, selected),
                    (left + right) * 0.5f, chipTop + 20f, 15f,
                    selected ? palette.text : palette.mutedText, selected);
        }
    }

    /** Single current-colour swatch; tapping the row opens the HSV picker. */
    private void drawColorSwatch(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                 ModuleSetting setting, float top, float height) {
        float width = 64f;
        float swatchHeight = 30f;
        float left = CONTENT_RIGHT - width;
        float swatchTop = top + (height - swatchHeight) * 0.5f;
        view.fillRoundRect(canvas, left, swatchTop, left + width, swatchTop + swatchHeight,
                8f, setting.getColorValue());
        shapePaint.setStyle(Paint.Style.STROKE);
        shapePaint.setStrokeWidth(2f);
        shapePaint.setColor(palette.mutedText);
        canvas.drawRoundRect(left, swatchTop, left + width, swatchTop + swatchHeight,
                8f, 8f, shapePaint);
        shapePaint.setStyle(Paint.Style.FILL);
    }

    private void openColorPicker(ModuleSetting setting) {
        if (setting == null) {
            return;
        }
        colorPickerSetting = setting;
        float[] hsv = new float[3];
        Color.colorToHSV(setting.getColorValue(), hsv);
        pickerHue = hsv[0];
        pickerSat = hsv[1];
        pickerVal = hsv[2];
        pickerDrag = 0;
    }

    private void closeColorPicker(ModuleSettingsStore settingsStore) {
        if (colorPickerSetting != null) {
            settingsStore.commit(colorPickerSetting);
        }
        colorPickerSetting = null;
        pickerDrag = 0;
    }

    private void updatePickerFrom(ModuleSettingsStore settingsStore, float x, float y) {
        if (colorPickerSetting == null) {
            return;
        }
        float svLeft = PICKER_LEFT + PICKER_PAD;
        float svRight = PICKER_RIGHT - PICKER_PAD;
        float svWidth = Math.max(1f, svRight - svLeft);
        if (pickerDrag == 2) {
            pickerHue = clamp((x - svLeft) / svWidth, 0f, 1f) * 360f;
        } else {
            pickerSat = clamp((x - svLeft) / svWidth, 0f, 1f);
            pickerVal = 1f - clamp((y - PICKER_SV_TOP) / Math.max(1f, PICKER_SV_BOTTOM - PICKER_SV_TOP),
                    0f, 1f);
        }
        int color = Color.HSVToColor(new float[]{pickerHue, pickerSat, pickerVal});
        settingsStore.setColor(colorPickerSetting, color);
    }

    private void drawColorPicker(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        if (colorPickerSetting == null) {
            return;
        }
        float svLeft = PICKER_LEFT + PICKER_PAD;
        float svRight = PICKER_RIGHT - PICKER_PAD;
        view.fillRoundRect(canvas, PICKER_LEFT, PICKER_TOP, PICKER_RIGHT, PICKER_BOTTOM,
                PICKER_RADIUS, palette.cardBody);
        view.drawText(canvas, view.getState().text("Color Picker"), svLeft, PICKER_TITLE_BASELINE,
                24f, palette.text, true);

        Paint paint = view.getFillPaint();
        int hueColor = Color.HSVToColor(new float[]{pickerHue, 1f, 1f});
        paint.setShader(new LinearGradient(svLeft, PICKER_SV_TOP, svRight, PICKER_SV_TOP,
                Color.WHITE, hueColor, Shader.TileMode.CLAMP));
        canvas.drawRect(svLeft, PICKER_SV_TOP, svRight, PICKER_SV_BOTTOM, paint);
        paint.setShader(new LinearGradient(svLeft, PICKER_SV_TOP, svLeft, PICKER_SV_BOTTOM,
                Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP));
        canvas.drawRect(svLeft, PICKER_SV_TOP, svRight, PICKER_SV_BOTTOM, paint);
        paint.setShader(null);

        float cursorX = svLeft + pickerSat * (svRight - svLeft);
        float cursorY = PICKER_SV_TOP + (1f - pickerVal) * (PICKER_SV_BOTTOM - PICKER_SV_TOP);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(cursorX, cursorY, 7f, paint);

        paint.setShader(new LinearGradient(svLeft, PICKER_HUE_TOP, svRight, PICKER_HUE_TOP,
                new int[]{Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
                        Color.BLUE, Color.MAGENTA, Color.RED},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(svLeft, PICKER_HUE_TOP, svRight, PICKER_HUE_BOTTOM, paint);
        paint.setShader(null);
        float hueX = svLeft + pickerHue / 360f * (svRight - svLeft);
        canvas.drawLine(hueX, PICKER_HUE_TOP, hueX, PICKER_HUE_BOTTOM, paint);

        int current = Color.HSVToColor(new float[]{pickerHue, pickerSat, pickerVal});
        float previewTop = PICKER_HUE_BOTTOM + 18f;
        view.fillRoundRect(canvas, svLeft, previewTop, svLeft + 60f, previewTop + 34f, 8f, current);
        view.drawText(canvas, String.format(Locale.US, "#%06X", current & 0xFFFFFF),
                svLeft + 74f, previewTop + 24f, 18f, palette.text, false);

        float closeRight = PICKER_RIGHT - PICKER_PAD;
        float closeLeft = closeRight - PICKER_CLOSE_WIDTH;
        float closeBottom = PICKER_BOTTOM - PICKER_PAD;
        float closeTop = closeBottom - PICKER_CLOSE_HEIGHT;
        view.fillRoundRect(canvas, closeLeft, closeTop, closeRight, closeBottom, 12f,
                palette.categorySelected);
        view.drawCenteredText(canvas, view.getState().text("Close"),
                (closeLeft + closeRight) * 0.5f, closeTop + 25f, 16f, palette.text, true);
        paint.setStyle(Paint.Style.FILL);
    }

    private static boolean isPickerSvHit(float x, float y) {
        return x >= PICKER_LEFT + PICKER_PAD && x <= PICKER_RIGHT - PICKER_PAD
                && y >= PICKER_SV_TOP && y <= PICKER_SV_BOTTOM;
    }

    private static boolean isPickerHueHit(float x, float y) {
        return x >= PICKER_LEFT + PICKER_PAD && x <= PICKER_RIGHT - PICKER_PAD
                && y >= PICKER_HUE_TOP && y <= PICKER_HUE_BOTTOM;
    }

    private void drawTextField(ClickGuiView view, Canvas canvas, ThemePalette palette,
                               ModuleSetting setting, float top) {
        view.fillRoundRect(canvas, CONTENT_LEFT, top, CONTENT_RIGHT, top + 40f,
                14f, palette.input);
        String value = view.ellipsize(localizedDisplayValue(view, setting), CONTENT_RIGHT - CONTENT_LEFT - 22f,
                17f, false);
        view.drawText(canvas, value, CONTENT_LEFT + 12f, top + 26f, 17f,
                setting.getTextValue().isEmpty() ? palette.mutedText : palette.text, false);
    }

    private void drawActionButton(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                  ModuleSetting setting, float top) {
        view.fillRoundRect(canvas, CONTENT_RIGHT - 104f, top, CONTENT_RIGHT, top + 40f,
                14f, palette.categorySelected);
        view.drawCenteredText(canvas, localizedDisplayValue(view, setting), CONTENT_RIGHT - 52f, top + 26f,
                17f, palette.text, true);
    }

    private String localizedDisplayValue(ClickGuiView view, ModuleSetting setting) {
        if (setting.getType() == ModuleSetting.Type.TEXT && setting.getTextValue().isEmpty()) {
            return view.getState().text("Tap to enter");
        }
        if (setting.getType() == ModuleSetting.Type.ACTION) {
            return view.getState().text(setting.getDisplayValue());
        }
        return setting.getDisplayValue();
    }

    private void drawScrollIndicator(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                     List<ModuleSetting> settings) {
        float maximum = maxScroll(settings);
        if (maximum <= 0.01f) {
            return;
        }
        float visibleHeight = CONTENT_BOTTOM - CONTENT_TOP;
        float thumbHeight = Math.max(42f, visibleHeight * visibleHeight / contentHeight);
        float travel = visibleHeight - thumbHeight;
        float top = CONTENT_TOP + travel * (scrollY / maximum);
        view.fillRoundRect(canvas, DIALOG_RIGHT - 13f, top, DIALOG_RIGHT - 9f, top + thumbHeight,
                SCROLLBAR_WIDTH * 0.5f, palette.accent);
    }

    private ModuleSetting findSettingAt(List<ModuleSetting> settings, float y) {
        float top = CONTENT_TOP - scrollY;
        for (ModuleSetting setting : settings) {
            if (!setting.isVisible(settings)) {
                continue;
            }
            float height = rowHeight(setting);
            if (y >= top && y <= top + height) {
                activeRowTop = top;
                return setting;
            }
            top += height + ROW_GAP;
        }
        return null;
    }

    private void updateSlider(ModuleSettingsStore settingsStore, ModuleSetting setting, float x) {
        if (setting == null) {
            return;
        }
        float progress = clamp((x - CONTENT_LEFT) / (CONTENT_RIGHT - CONTENT_LEFT), 0f, 1f);
        float value = setting.getMinimum() + (setting.getMaximum() - setting.getMinimum()) * progress;
        settingsStore.setSlider(setting, value);
    }

    private boolean isSliderTrackHit(float x, float y, float rowTop) {
        float centerY = rowTop + SLIDER_TRACK_CENTER_OFFSET;
        return x >= CONTENT_LEFT - SLIDER_TRACK_TOUCH_INSET_X && x <= CONTENT_RIGHT
                && y >= centerY - SLIDER_TRACK_TOUCH_RADIUS_Y
                && y <= centerY + SLIDER_TRACK_TOUCH_RADIUS_Y;
    }

    private int findEnumOptionAt(ModuleSetting setting, float x, float y, float rowTop) {
        float chipsTop = rowTop + ENUM_CHIPS_TOP_OFFSET;
        if (y < chipsTop) {
            return -1;
        }
        float chipWidth = ((CONTENT_RIGHT - CONTENT_LEFT) - OPTION_CHIP_GAP * (OPTION_COLUMNS - 1))
                / OPTION_COLUMNS;
        int column = (int) ((x - CONTENT_LEFT) / (chipWidth + OPTION_CHIP_GAP));
        int row = (int) ((y - chipsTop) / (OPTION_CHIP_HEIGHT + OPTION_CHIP_GAP));
        if (column < 0 || column >= OPTION_COLUMNS || row < 0) {
            return -1;
        }
        float left = CONTENT_LEFT + column * (chipWidth + OPTION_CHIP_GAP);
        float top = chipsTop + row * (OPTION_CHIP_HEIGHT + OPTION_CHIP_GAP);
        int index = row * OPTION_COLUMNS + column;
        if (x < left || x > left + chipWidth || y < top || y > top + OPTION_CHIP_HEIGHT
                || index >= setting.getOptions().length) {
            return -1;
        }
        return index;
    }

    private int findColorAt(ModuleSetting setting, float x, float y, float rowTop) {
        int[] colors = setting.getColorOptions();
        float diameter = 28f;
        float gap = 11f;
        float top = rowTop + COLOR_CHOICES_TOP_OFFSET;
        float start = CONTENT_RIGHT - (colors.length * diameter + Math.max(0, colors.length - 1) * gap);
        for (int index = 0; index < colors.length; index++) {
            float centerX = start + diameter * 0.5f + index * (diameter + gap);
            float centerY = top + diameter * 0.5f;
            float dx = x - centerX;
            float dy = y - centerY;
            if (dx * dx + dy * dy <= (diameter * 0.5f + 7f) * (diameter * 0.5f + 7f)) {
                return colors[index];
            }
        }
        return 0;
    }

    private float contentHeight(List<ModuleSetting> settings) {
        float height = 0f;
        boolean first = true;
        for (ModuleSetting setting : settings) {
            if (!setting.isVisible(settings)) {
                continue;
            }
            if (!first) {
                height += ROW_GAP;
            }
            height += rowHeight(setting);
            first = false;
        }
        return height;
    }

    private float maxScroll(List<ModuleSetting> settings) {
        return Math.max(0f, contentHeight(settings) - (CONTENT_BOTTOM - CONTENT_TOP));
    }

    private static float rowHeight(ModuleSetting setting) {
        if (setting.getType() == ModuleSetting.Type.SLIDER) {
            return SLIDER_ROW_HEIGHT;
        }
        if (setting.getType() == ModuleSetting.Type.COLOR) {
            return COLOR_ROW_HEIGHT;
        }
        if (setting.getType() == ModuleSetting.Type.TEXT
                || setting.getType() == ModuleSetting.Type.ACTION) {
            return FIELD_ROW_HEIGHT;
        }
        if (setting.getType() == ModuleSetting.Type.ENUM) {
            int rows = Math.max(1, (setting.getOptions().length + OPTION_COLUMNS - 1) / OPTION_COLUMNS);
            return ENUM_CHIPS_TOP_OFFSET + rows * OPTION_CHIP_HEIGHT
                    + (rows - 1) * OPTION_CHIP_GAP + 12f;
        }
        return STANDARD_ROW_HEIGHT;
    }

    private static boolean isInContent(float x, float y) {
        return x >= CONTENT_LEFT && x <= CONTENT_RIGHT && y >= CONTENT_TOP && y <= CONTENT_BOTTOM;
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
        float amount = clamp((now - transitionStartMs) / (float) duration, 0f, 1f);
        if (amount >= 1f) {
            transitionActive = false;
            if (dismissing) {
                visible = false;
                dismissing = false;
                module = null;
                switchAnimations.clear();
                return 0f;
            }
            return 1f;
        }
        float eased = easeOut(amount);
        return dismissing ? 1f - eased : eased;
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color),
                Color.green(color), Color.blue(color));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float easeOut(float amount) {
        float inverse = 1f - amount;
        return 1f - inverse * inverse * inverse;
    }

    private float switchProgress(ModuleSetting setting, long now) {
        SwitchAnimation animation = switchAnimations.get(setting);
        float target = setting.getBooleanValue() ? 1f : 0f;
        if (animation == null) {
            animation = new SwitchAnimation();
            switchAnimations.put(setting, animation);
        }
        if (!animation.initialized) {
            animation.initialized = true;
            animation.value = target;
            animation.from = target;
            animation.target = target;
            return target;
        }
        if (!animation.active) {
            animation.value = target;
            return target;
        }
        float amount = clamp((now - animation.startMs)
                / (float) ReferenceMetrics.SWITCH_TRANSITION_MS, 0f, 1f);
        animation.value = animation.from + (animation.target - animation.from) * easeOut(amount);
        if (amount >= 1f) {
            animation.value = animation.target;
            animation.active = false;
        }
        return animation.value;
    }

    private void animateSwitch(ModuleSetting setting, float from, long now, boolean animate) {
        SwitchAnimation animation = switchAnimations.get(setting);
        if (animation == null) {
            animation = new SwitchAnimation();
            switchAnimations.put(setting, animation);
        }
        animation.initialized = true;
        animation.from = from;
        animation.value = from;
        animation.target = setting.getBooleanValue() ? 1f : 0f;
        animation.startMs = now;
        animation.active = animate && Math.abs(animation.target - from) > 0.001f;
        if (!animation.active) {
            animation.value = animation.target;
        }
    }

    private boolean hasActiveSwitchAnimation(long now) {
        for (SwitchAnimation animation : switchAnimations.values()) {
            if (!animation.active) {
                continue;
            }
            if (now - animation.startMs < ReferenceMetrics.SWITCH_TRANSITION_MS) {
                return true;
            }
            animation.value = animation.target;
            animation.active = false;
        }
        return false;
    }

    private static final class SwitchAnimation {
        boolean initialized;
        boolean active;
        float from;
        float target;
        float value;
        long startMs;
    }
}
