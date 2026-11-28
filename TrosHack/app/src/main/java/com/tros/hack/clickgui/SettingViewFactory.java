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
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.tros.hack.model.ActionSetting;
import com.tros.hack.model.BooleanSetting;
import com.tros.hack.model.ColorSetting;
import com.tros.hack.model.AdvancedThemeSetting;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.MultiSelectSetting;
import com.tros.hack.model.NumberSetting;
import com.tros.hack.model.SettingModel;
import com.tros.hack.model.StringSetting;
import com.tros.hack.util.AnimationUtils;
import com.tros.hack.util.GradientDrawableFactory;
import com.tros.hack.util.UiUtils;

public class SettingViewFactory {
    public interface Listener { void onSettingChanged(); }

    private final Context context;
    private final float scale;
    private final PanelTheme theme;
    private final ModuleModel module;
    private final Listener listener;

    public SettingViewFactory(Context context, float scale, PanelTheme theme, ModuleModel module,
                              Listener listener) {
        this.context = context;
        this.scale = scale;
        this.theme = theme;
        this.module = module;
        this.listener = listener;
    }

    public View create(SettingModel setting) {
        if (setting instanceof AdvancedThemeSetting) {
            return advancedThemeView((AdvancedThemeSetting) setting);
        }
        if (setting instanceof BooleanSetting) return booleanView((BooleanSetting) setting);
        if (setting instanceof NumberSetting) return numberView((NumberSetting) setting);
        if (setting instanceof ModeSetting) return modeView((ModeSetting) setting);
        if (setting instanceof MultiSelectSetting) return multiView((MultiSelectSetting) setting);
        if (setting instanceof ColorSetting) return colorView((ColorSetting) setting);
        if (setting instanceof StringSetting) return stringView((StringSetting) setting);
        return actionView((ActionSetting) setting);
    }

    private View advancedThemeView(AdvancedThemeSetting setting) {
        LinearLayout root = column();
        LinearLayout title = row();
        TextView label = text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                UiUtils.SECONDARY);
        label.setGravity(Gravity.CENTER_VERTICAL);
        title.addView(label, new LinearLayout.LayoutParams(0,
                dp(ClickGuiDimensions.BOOLEAN_ROW_HEIGHT), 1f));
        ChevronView arrow = new ChevronView(context, scale);
        arrow.setExpanded(setting.isExpanded());
        title.addView(arrow, new LinearLayout.LayoutParams(
                dp(ClickGuiDimensions.ARROW_TOUCH_WIDTH),
                dp(ClickGuiDimensions.BOOLEAN_ROW_HEIGHT)));
        root.addView(title);

        LinearLayout content = column();
        content.setPadding(dp(4), 0, dp(4), dp(4));
        addSetting(content, numberView(setting.getColorModeIndex()));
        addSetting(content, numberView(setting.getBackgroundAlpha()));
        addSetting(content, numberView(setting.getBackgroundBlend()));
        addSetting(content, numberView(setting.getBackgroundOutline()));
        addSetting(content, numberView(setting.getBackgroundGlow()));
        content.setVisibility(setting.isExpanded() ? View.VISIBLE : View.GONE);
        root.addView(content);

        title.setOnClickListener(view -> {
            if (!setting.getEnabled().isEnabled()) {
                setting.getEnabled().setEnabled(true);
                setting.setExpanded(true);
            } else {
                setting.setExpanded(!setting.isExpanded());
            }
            arrow.setExpanded(setting.isExpanded());
            if (setting.isExpanded()) AnimationUtils.show(content);
            else AnimationUtils.hide(content);
            listener.onSettingChanged();
        });
        return root;
    }

    private View booleanView(BooleanSetting setting) {
        LinearLayout row = row();
        TextView label = text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                UiUtils.SECONDARY);
        row.addView(label, new LinearLayout.LayoutParams(0,
                dp(ClickGuiDimensions.BOOLEAN_ROW_HEIGHT), 1f));
        ToggleView toggle = new ToggleView(context, theme, scale);
        toggle.setChecked(setting.isEnabled(), false);
        row.addView(toggle);
        row.setOnClickListener(view -> {
            setting.setEnabled(!setting.isEnabled());
            toggle.setChecked(setting.isEnabled(), true);
            listener.onSettingChanged();
        });
        return row;
    }

    private View numberView(NumberSetting setting) {
        return numberView(setting, null);
    }

    private View numberView(NumberSetting setting, Runnable extraChange) {
        LinearLayout root = column();
        LinearLayout header = row();
        String prefix = setting.getName() + ": ";
        TextView name = text(prefix + setting.getDisplayValue(),
                ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE, Color.WHITE);
        name.setTypeface(UiUtils.font(context, Typeface.BOLD));
        header.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ClickGuiDimensions.SETTING_LABEL_HEIGHT)));
        root.addView(header);
        NumberSliderView slider = new NumberSliderView(context, setting, theme, scale, () -> {
            name.setText(prefix + setting.getDisplayValue());
            if (extraChange != null) extraChange.run();
            listener.onSettingChanged();
        });
        root.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ClickGuiDimensions.SLIDER_TOUCH_HEIGHT)));
        return root;
    }

    private View modeView(ModeSetting setting) {
        return modeView(setting, null);
    }

    private View modeView(ModeSetting setting, Runnable extraChange) {
        LinearLayout root = column();
        root.addView(text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                UiUtils.SECONDARY), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ClickGuiDimensions.SETTING_LABEL_HEIGHT)));
        if (setting.usesPills()) {
            GridLayout flow = new GridLayout(context);
            flow.setColumnCount(2);
            flow.setPadding(dp(2), dp(2), dp(2), dp(2));
            flow.setBackground(themedControlBackground(theme.controlSurface(),
                    dp(ClickGuiDimensions.CONTROL_RADIUS)));
            for (String option : setting.getOptions()) {
                TextView pill = pill(option, setting.getValue().equals(option));
                pill.setOnClickListener(view -> {
                    setting.setValue(option);
                    if ("preset".equals(setting.getKey())) disableAdvancedTheme();
                    refreshPills(flow, setting);
                    if (extraChange != null) extraChange.run();
                    listener.onSettingChanged();
                });
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = dp(ClickGuiDimensions.CHIP_HEIGHT);
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                params.setMargins(dp(1), dp(1), dp(1), dp(1));
                flow.addView(pill, params);
            }
            root.addView(flow);
            return root;
        }

        LinearLayout selected = row();
        TextView selectedText = text(setting.getValue(),
                ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE, Color.WHITE);
        selectedText.setGravity(Gravity.CENTER_VERTICAL);
        selectedText.setPadding(dp(8), 0, dp(4), 0);
        selected.addView(selectedText, new LinearLayout.LayoutParams(0,
                dp(ClickGuiDimensions.DROPDOWN_HEIGHT), 1f));
        ChevronView selectedArrow = new ChevronView(context, scale);
        selectedArrow.setExpanded(true);
        selected.addView(selectedArrow, new LinearLayout.LayoutParams(
                dp(ClickGuiDimensions.ARROW_TOUCH_WIDTH),
                dp(ClickGuiDimensions.DROPDOWN_HEIGHT)));
        selected.setBackground(themedControlBackground(theme.controlSurface(),
                dp(ClickGuiDimensions.CONTROL_RADIUS)));
        root.addView(selected, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ClickGuiDimensions.DROPDOWN_HEIGHT)));
        LinearLayout options = column();
        options.setVisibility(setting.isInitiallyExpanded() ? View.VISIBLE : View.GONE);
        for (String option : setting.getOptions()) {
            TextView item = text(option, ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE, Color.WHITE);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(10), 0, 0, 0);
            item.setBackground(GradientDrawableFactory.solid(
                    theme.panelSurface(), dp(ClickGuiDimensions.CONTROL_RADIUS), 0,
                    Color.TRANSPARENT));
            item.setOnClickListener(view -> {
                setting.setValue(option);
                if ("preset".equals(setting.getKey())) disableAdvancedTheme();
                selectedText.setText(option);
                selectedArrow.setExpanded(false);
                refreshDropdownOptions(options, setting);
                AnimationUtils.hide(options);
                if (extraChange != null) extraChange.run();
                listener.onSettingChanged();
            });
            options.addView(item, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(ClickGuiDimensions.OPTION_HEIGHT)));
        }
        root.addView(options);
        refreshDropdownOptions(options, setting);
        selectedArrow.setExpanded(setting.isInitiallyExpanded());
        selected.setOnClickListener(view -> {
            if (options.getVisibility() == View.VISIBLE) {
                selectedText.setText(setting.getValue());
                selectedArrow.setExpanded(false);
                AnimationUtils.hide(options);
            } else {
                refreshDropdownOptions(options, setting);
                selectedText.setText(setting.getValue());
                selectedArrow.setExpanded(true);
                AnimationUtils.show(options);
            }
        });
        return root;
    }

    private void disableAdvancedTheme() {
        if (module == null) return;
        for (SettingModel candidate : module.getSettings()) {
            if (candidate instanceof AdvancedThemeSetting) {
                ((AdvancedThemeSetting) candidate).getEnabled().setEnabled(false);
                return;
            }
        }
    }

    private View multiView(MultiSelectSetting setting) {
        LinearLayout root = column();
        if ("transport".equals(setting.getKey())) {
            LinearLayout transportHeader = row();
            transportHeader.addView(text(setting.getName(),
                    ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE, UiUtils.SECONDARY),
                    new LinearLayout.LayoutParams(0,
                            dp(ClickGuiDimensions.SETTING_LABEL_HEIGHT), 1f));
            ChevronView transportArrow = new ChevronView(context, scale);
            transportArrow.setExpanded(true);
            transportHeader.addView(transportArrow, new LinearLayout.LayoutParams(
                    dp(ClickGuiDimensions.ARROW_TOUCH_WIDTH),
                    dp(ClickGuiDimensions.SETTING_LABEL_HEIGHT)));
            root.addView(transportHeader);
        } else {
            root.addView(text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                    UiUtils.SECONDARY), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(ClickGuiDimensions.SETTING_LABEL_HEIGHT)));
        }
        if ("transport".equals(setting.getKey())) {
            LinearLayout buttons = row();
            for (String option : setting.getOptions()) {
                TextView button = pill(option, setting.isSelected(option));
                styleTransport(button, setting.isSelected(option));
                button.setOnClickListener(view -> {
                    setting.toggle(option);
                    refreshTransport(buttons, setting);
                    listener.onSettingChanged();
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                        dp(ClickGuiDimensions.CONTROL_HEIGHT), 1f);
                params.setMargins(dp(2), 0, dp(2), 0);
                buttons.addView(button, params);
            }
            root.addView(buttons);
            return root;
        }
        FlowLayout flow = new FlowLayout(context, scale);
        flow.setPadding(dp(3), dp(3), dp(3), dp(3));
        flow.setBackground(themedControlBackground(theme.controlSurface(),
                dp(ClickGuiDimensions.CONTROL_RADIUS)));
        for (String option : setting.getOptions()) {
            TextView pill = pill(option, setting.isSelected(option));
            pill.setOnClickListener(view -> {
                setting.toggle(option);
                refreshMulti(flow, setting);
                listener.onSettingChanged();
            });
            flow.addView(pill);
        }
        root.addView(flow);
        return root;
    }

    private View actionView(ActionSetting setting) {
        TextView button = text(setting.getButtonText(), ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE,
                Color.WHITE);
        button.setGravity(Gravity.CENTER);
        if (theme.isAdvanced()) {
            button.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.CONTROL,
                    theme.controlSurface(), dp(ClickGuiDimensions.CONTROL_RADIUS),
                    context.getResources().getDisplayMetrics().density));
        } else {
            button.setBackground(GradientDrawableFactory.gradient(
                    theme.headerGradient(), dp(ClickGuiDimensions.CONTROL_RADIUS)));
        }
        button.setOnClickListener(view ->
                Toast.makeText(context, setting.getName(), Toast.LENGTH_SHORT).show());
        button.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ClickGuiDimensions.CONTROL_HEIGHT)));
        return button;
    }

    private View colorView(ColorSetting setting) {
        LinearLayout row = row();
        TextView label = text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                UiUtils.SECONDARY);
        row.addView(label, new LinearLayout.LayoutParams(0,
                dp(ClickGuiDimensions.BOOLEAN_ROW_HEIGHT), 1f));
        ColorSwatchView swatch = new ColorSwatchView(context, setting.getColor());
        int size = dp(ClickGuiDimensions.CONTROL_HEIGHT);
        swatch.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        row.addView(swatch);
        row.setOnClickListener(view -> ColorPickerDialog.show(context, setting.getName(),
                setting.getColor(), color -> {
                    setting.setColor(color);
                    swatch.setColor(color);
                    listener.onSettingChanged();
                }, () -> {}));
        return row;
    }

    private View stringView(StringSetting setting) {
        LinearLayout row = row();
        TextView label = text(setting.getName(), ClickGuiDimensions.SETTING_LABEL_TEXT_SIZE,
                UiUtils.SECONDARY);
        row.addView(label, new LinearLayout.LayoutParams(0,
                dp(ClickGuiDimensions.BOOLEAN_ROW_HEIGHT), 1f));
        EditText input = new EditText(context);
        input.setText(setting.getValue());
        input.setTextColor(Color.WHITE);
        input.setTextSize(ClickGuiDimensions.sp(ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE, scale));
        input.setTypeface(UiUtils.font(context, Typeface.NORMAL));
        input.setBackgroundColor(theme.controlSurface());
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setPadding(dp(8), 0, dp(8), 0);
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                setting.setValue(v.getText().toString());
                listener.onSettingChanged();
                return true;
            }
            return false;
        });
        input.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                setting.setValue(input.getText().toString());
                listener.onSettingChanged();
            }
        });
        int inputWidth = dp(140);
        row.addView(input, new LinearLayout.LayoutParams(inputWidth,
                dp(ClickGuiDimensions.CONTROL_HEIGHT)));
        return row;
    }

    private void refreshPills(ViewGroup flow, ModeSetting setting) {
        for (int i = 0; i < flow.getChildCount(); i++) {
            TextView child = (TextView) flow.getChildAt(i);
            stylePill(child, setting.getValue().contentEquals(child.getText()));
        }
    }

    private void refreshDropdownOptions(LinearLayout options, ModeSetting setting) {
        for (int i = 0; i < options.getChildCount(); i++) {
            TextView child = (TextView) options.getChildAt(i);
            child.setVisibility(setting.getValue().contentEquals(child.getText())
                    ? View.GONE : View.VISIBLE);
        }
    }

    private void refreshMulti(FlowLayout flow, MultiSelectSetting setting) {
        for (int i = 0; i < flow.getChildCount(); i++) {
            TextView child = (TextView) flow.getChildAt(i);
            stylePill(child, setting.isSelected(child.getText().toString()));
        }
    }

    private void refreshTransport(LinearLayout buttons, MultiSelectSetting setting) {
        for (int i = 0; i < buttons.getChildCount(); i++) {
            TextView child = (TextView) buttons.getChildAt(i);
            styleTransport(child, setting.isSelected(child.getText().toString()));
        }
    }

    private void styleTransport(TextView view, boolean selected) {
        view.setTextColor(selected ? Color.WHITE : UiUtils.DISABLED);
        if (selected && theme.isAdvanced()) {
            view.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.CONTROL,
                    theme.controlSurface(), dp(ClickGuiDimensions.CHIP_RADIUS),
                    context.getResources().getDisplayMetrics().density));
        } else {
            view.setBackground(GradientDrawableFactory.solid(
                    selected ? theme.controlAccent() : theme.controlSurface(),
                    dp(ClickGuiDimensions.CHIP_RADIUS), dp(1), theme.controlAccent()));
        }
    }

    private TextView pill(String label, boolean selected) {
        TextView pill = text(label, ClickGuiDimensions.SETTING_VALUE_TEXT_SIZE, Color.WHITE);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(6), 0, dp(6), 0);
        pill.setMinHeight(dp(ClickGuiDimensions.CHIP_HEIGHT));
        stylePill(pill, selected);
        return pill;
    }

    private void stylePill(TextView view, boolean selected) {
        view.setTextColor(selected ? Color.WHITE : UiUtils.DISABLED);
        if (selected && theme.isAdvanced()) {
            view.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.CONTROL,
                    theme.controlSurface(), dp(ClickGuiDimensions.CHIP_RADIUS),
                    context.getResources().getDisplayMetrics().density));
        } else {
            view.setBackground(GradientDrawableFactory.solid(
                    selected ? theme.controlAccent() : Color.TRANSPARENT,
                    dp(ClickGuiDimensions.CHIP_RADIUS),
                    0, Color.TRANSPARENT));
        }
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private Drawable themedControlBackground(int baseColor, int radius) {
        if (theme.isAdvanced()) {
            return new CustomThemeDrawable(CustomThemeDrawable.Layer.CONTROL, baseColor, radius,
                    context.getResources().getDisplayMetrics().density);
        }
        return GradientDrawableFactory.solid(baseColor, radius, dp(1), theme.controlAccent());
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private void addSetting(LinearLayout parent, View child) {
        parent.addView(child, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private TextView text(String value, float sp, int color) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(sp * scale);
        text.setTypeface(UiUtils.font(context, Typeface.NORMAL));
        text.setFontFeatureSettings("kern");
        text.setIncludeFontPadding(false);
        return text;
    }

    private int dp(float value) {
        return UiUtils.dp(context, value * scale);
    }
}
