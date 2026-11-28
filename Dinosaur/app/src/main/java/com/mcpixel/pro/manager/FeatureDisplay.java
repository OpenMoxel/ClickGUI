package com.mcpixel.pro.manager;

import com.mcpixel.pro.model.BoolSetting;
import com.mcpixel.pro.model.Setting;
import com.mcpixel.pro.model.SliderSetting;

/**
 * Builds the full "标签:值 标签:值 …" HUD display string for a feature from its
 * settings, and keeps the ArrayList overlay in sync automatically.
 *
 * <p>Construct once per module with the feature name and its settings in menu
 * order — every setting gets a change listener that re-pushes the display on
 * any value change. Call {@link #push()} right after
 * {@code ArrayListManager.addFeature(...)} so the initial values show up.
 * Pushing while the feature is not registered/enabled is a safe no-op.
 *
 * <p>Value formatting matches the ClickGUI widgets: sliders follow their step
 * precision (int / 1 decimal / 2 decimals), mode settings show the current
 * mode, bool settings show 开/关.
 */
public class FeatureDisplay {

    private final String featureName;
    private final Setting<?>[] settings;

    public FeatureDisplay(String featureName, Setting<?>... settings) {
        this.featureName = featureName;
        this.settings = settings;
        for (Setting<?> setting : settings) {
            hook(setting);
        }
    }

    private <T> void hook(Setting<T> setting) {
        setting.setChangeListener(new Setting.ChangeListener<T>() {
            @Override
            public void onValueChanged(Setting<T> changed, T oldValue, T newValue) {
                push();
            }
        });
    }

    /** Full display string, e.g. {@code "速度:5 模式:普通"}. */
    public String build() {
        StringBuilder builder = new StringBuilder();
        for (Setting<?> setting : settings) {
            if (builder.length() > 0) builder.append(' ');
            builder.append(setting.getDisplayName()).append(':').append(format(setting));
        }
        return builder.toString();
    }

    /** Pushes the current display string to the ArrayList overlay. */
    public void push() {
        ArrayListManager.getInstance().updateFeatureDisplay(featureName, build());
    }

    private static String format(Setting<?> setting) {
        if (setting instanceof SliderSetting) {
            return ((SliderSetting) setting).getDisplayValue();
        }
        if (setting instanceof BoolSetting) {
            return ((BoolSetting) setting).getValue() ? "开" : "关";
        }
        Object value = setting.getValue();
        return value == null ? "" : value.toString();
    }
}
