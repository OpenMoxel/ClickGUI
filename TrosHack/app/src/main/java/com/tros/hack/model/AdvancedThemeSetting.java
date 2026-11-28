/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Seventh theme entry and its five foldable dynamic-theme controls. */
public final class AdvancedThemeSetting extends SettingModel {
    private boolean expanded;
    private final BooleanSetting enabled = new BooleanSetting(
            "enabled", "高级动态主题", false);
    private final NumberSetting colorModeIndex = new NumberSetting(
            "color_mode_index", "Color Mode", 1f, 50f,
            AdvancedThemeConfig.DEFAULT_PALETTE_INDEX, 0);
    private final NumberSetting backgroundAlpha = new NumberSetting(
            "background_alpha", "Background Alpha", 0f, 1f,
            AdvancedThemeConfig.DEFAULT_BACKGROUND_ALPHA, 2);
    private final NumberSetting backgroundBlend = new NumberSetting(
            "background_blend", "Background Blend", 0f, 10f,
            AdvancedThemeConfig.DEFAULT_BACKGROUND_BLEND, 1);
    private final NumberSetting backgroundOutline = new NumberSetting(
            "background_outline", "Background Outline", 0f, 3f,
            AdvancedThemeConfig.DEFAULT_BACKGROUND_OUTLINE, 1);
    private final NumberSetting backgroundGlow = new NumberSetting(
            "background_glow", "Background Glow", 0f, 1f,
            AdvancedThemeConfig.DEFAULT_BACKGROUND_GLOW, 2);
    private final List<SettingModel> children = Collections.unmodifiableList(Arrays.asList(
            colorModeIndex, backgroundAlpha, backgroundBlend, backgroundOutline, backgroundGlow));

    public AdvancedThemeSetting() {
        super("advanced_dynamic_theme", "高级动态主题");
    }

    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
    public BooleanSetting getEnabled() { return enabled; }
    public NumberSetting getColorModeIndex() { return colorModeIndex; }
    public NumberSetting getBackgroundAlpha() { return backgroundAlpha; }
    public NumberSetting getBackgroundBlend() { return backgroundBlend; }
    public NumberSetting getBackgroundOutline() { return backgroundOutline; }
    public NumberSetting getBackgroundGlow() { return backgroundGlow; }
    public List<SettingModel> getChildren() { return children; }

    public AdvancedThemeConfig snapshot() {
        return new AdvancedThemeConfig(enabled.isEnabled(),
                Math.round(colorModeIndex.getValue()), backgroundAlpha.getValue(),
                backgroundBlend.getValue(), backgroundOutline.getValue(),
                backgroundGlow.getValue());
    }
}
