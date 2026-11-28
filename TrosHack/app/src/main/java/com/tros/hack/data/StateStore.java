/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.tros.hack.model.BooleanSetting;
import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.ColorSetting;
import com.tros.hack.model.AdvancedThemeConfig;
import com.tros.hack.model.AdvancedThemeSetting;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.MultiSelectSetting;
import com.tros.hack.model.NumberSetting;
import com.tros.hack.model.SettingModel;
import com.tros.hack.model.StringSetting;

import java.util.HashSet;
import java.util.List;

public class StateStore {
    private static final String FILE = "click_gui_state";
    private static final int STATE_SCHEMA = 5;
    private static final int LAYOUT_SCHEMA = 2;
    private static final String ADVANCED_THEME_PREFIX = "theme.advanced.";
    private final SharedPreferences preferences;

    public StateStore(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        resetForLaunch();
    }

    private void resetForLaunch() {
        preferences.edit()
                .clear()
                .putInt("state_schema", STATE_SCHEMA)
                .putInt("layout_schema", LAYOUT_SCHEMA)
                .apply();
    }

    public void restore(List<CategoryModel> categories) {
        for (CategoryModel category : categories) {
            category.setExpanded(preferences.getBoolean(
                    "panel." + category.getKey() + ".expanded", category.isExpanded()));
            for (ModuleModel module : category.getModules()) {
                String prefix = "module." + module.getKey();
                module.setEnabled(preferences.getBoolean(prefix + ".enabled", module.isEnabled()));
                module.setSettingsExpanded(preferences.getBoolean(prefix + ".expanded",
                        module.isSettingsExpanded()));
                for (SettingModel setting : module.getSettings()) restoreSetting(prefix, setting);
            }
        }
    }

    private void restoreSetting(String prefix, SettingModel setting) {
        String key = prefix + "." + setting.getKey();
        if (setting instanceof AdvancedThemeSetting) {
            restoreAdvancedTheme((AdvancedThemeSetting) setting);
        } else if (setting instanceof BooleanSetting) {
            BooleanSetting value = (BooleanSetting) setting;
            value.setEnabled(preferences.getBoolean(key, value.isEnabled()));
        } else if (setting instanceof NumberSetting) {
            NumberSetting value = (NumberSetting) setting;
            value.setValue(preferences.getFloat(key, value.getValue()));
        } else if (setting instanceof ModeSetting) {
            ModeSetting value = (ModeSetting) setting;
            value.setValue(preferences.getString(key, value.getValue()));
        } else if (setting instanceof MultiSelectSetting) {
            MultiSelectSetting value = (MultiSelectSetting) setting;
            value.setSelected(preferences.getStringSet(key, new HashSet<>(value.getSelected())));
        } else if (setting instanceof ColorSetting) {
            ColorSetting value = (ColorSetting) setting;
            value.setColor(preferences.getInt(key, value.getColor()));
        } else if (setting instanceof StringSetting) {
            StringSetting value = (StringSetting) setting;
            value.setValue(preferences.getString(key, value.getValue()));
        }
    }

    public void saveModule(ModuleModel module) {
        String prefix = "module." + module.getKey();
        SharedPreferences.Editor editor = preferences.edit()
                .putBoolean(prefix + ".enabled", module.isEnabled())
                .putBoolean(prefix + ".expanded", module.isSettingsExpanded());
        for (SettingModel setting : module.getSettings()) {
            String key = prefix + "." + setting.getKey();
            if (setting instanceof AdvancedThemeSetting) {
                saveAdvancedTheme(editor, (AdvancedThemeSetting) setting);
            } else if (setting instanceof BooleanSetting) {
                editor.putBoolean(key, ((BooleanSetting) setting).isEnabled());
            } else if (setting instanceof NumberSetting) {
                editor.putFloat(key, ((NumberSetting) setting).getValue());
            } else if (setting instanceof ModeSetting) {
                editor.putString(key, ((ModeSetting) setting).getValue());
            } else if (setting instanceof MultiSelectSetting) {
                editor.putStringSet(key, new HashSet<>(((MultiSelectSetting) setting).getSelected()));
            } else if (setting instanceof ColorSetting) {
                editor.putInt(key, ((ColorSetting) setting).getColor());
            } else if (setting instanceof StringSetting) {
                editor.putString(key, ((StringSetting) setting).getValue());
            }
        }
        editor.apply();
    }

    private void restoreAdvancedTheme(AdvancedThemeSetting setting) {
        setting.setExpanded(preferences.getBoolean(ADVANCED_THEME_PREFIX + "expanded", false));
        setting.getEnabled().setEnabled(preferences.getBoolean(
                ADVANCED_THEME_PREFIX + "enabled", setting.getEnabled().isEnabled()));
        int legacyIndex = safeInt(ADVANCED_THEME_PREFIX + "color_preset_index",
                AdvancedThemeConfig.DEFAULT_PALETTE_INDEX);
        int storedIndex = safeInt(ADVANCED_THEME_PREFIX + "color_mode_index", legacyIndex);
        setting.getColorModeIndex().setValue(validColorModeIndex(storedIndex));
        setting.getBackgroundAlpha().setValue(safeFloat(ADVANCED_THEME_PREFIX + "background_alpha",
                setting.getBackgroundAlpha().getValue()));
        setting.getBackgroundBlend().setValue(safeFloat(ADVANCED_THEME_PREFIX + "background_blend",
                setting.getBackgroundBlend().getValue()));
        setting.getBackgroundOutline().setValue(safeFloat(
                ADVANCED_THEME_PREFIX + "background_outline",
                setting.getBackgroundOutline().getValue()));
        setting.getBackgroundGlow().setValue(safeFloat(ADVANCED_THEME_PREFIX + "background_glow",
                setting.getBackgroundGlow().getValue()));
    }

    private void saveAdvancedTheme(SharedPreferences.Editor editor, AdvancedThemeSetting setting) {
        editor.putBoolean(ADVANCED_THEME_PREFIX + "expanded", setting.isExpanded())
                .putBoolean(ADVANCED_THEME_PREFIX + "enabled", setting.getEnabled().isEnabled())
                .putInt(ADVANCED_THEME_PREFIX + "color_mode_index",
                        Math.round(setting.getColorModeIndex().getValue()))
                .putFloat(ADVANCED_THEME_PREFIX + "background_alpha",
                        setting.getBackgroundAlpha().getValue())
                .putFloat(ADVANCED_THEME_PREFIX + "background_blend",
                        setting.getBackgroundBlend().getValue())
                .putFloat(ADVANCED_THEME_PREFIX + "background_outline",
                        setting.getBackgroundOutline().getValue())
                .putFloat(ADVANCED_THEME_PREFIX + "background_glow",
                        setting.getBackgroundGlow().getValue());
    }

    private int validColorModeIndex(int value) {
        return value >= 1 && value <= 50 ? value : AdvancedThemeConfig.DEFAULT_PALETTE_INDEX;
    }

    private float safeFloat(String key, float fallback) {
        try {
            float value = preferences.getFloat(key, fallback);
            return Float.isFinite(value) ? value : fallback;
        } catch (ClassCastException ignored) {
            return fallback;
        }
    }

    private int safeInt(String key, int fallback) {
        try {
            return preferences.getInt(key, fallback);
        } catch (ClassCastException ignored) {
            try {
                return Math.round(preferences.getFloat(key, fallback));
            } catch (ClassCastException ignoredAgain) {
                return fallback;
            }
        }
    }

    public void savePanel(String key, boolean expanded, float xRatio, float yRatio) {
        preferences.edit()
                .putBoolean("panel." + key + ".expanded", expanded)
                .putFloat("panel." + key + ".x", xRatio)
                .putFloat("panel." + key + ".y", yRatio)
                .apply();
    }

    public float panelX(String key, float fallback) {
        return preferences.getFloat("panel." + key + ".x", fallback);
    }

    public float panelY(String key, float fallback) {
        return preferences.getFloat("panel." + key + ".y", fallback);
    }

    public void resetLayout() {
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : preferences.getAll().keySet()) {
            if (key.startsWith("panel.")) editor.remove(key);
        }
        editor.apply();
    }
}
