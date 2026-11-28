/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.graphics.Color;

import com.tros.hack.model.AdvancedThemeConfig;

import java.util.LinkedHashMap;
import java.util.Map;

/** The per-panel theme. Supports multiple named presets selectable at runtime. */
public final class PanelTheme {

    /** Ordered map of preset name → {shellTop, shellMid, shellBottom, controlAccent, inner, setting}. */
    public static final Map<String, int[]> PRESETS = new LinkedHashMap<>();

    static {
        PRESETS.put("默认", new int[]{
                Color.rgb(239, 119, 202), Color.rgb(205, 83, 190), Color.rgb(39, 166, 224),
                Color.rgb(53, 169, 216), Color.rgb(35, 37, 42), Color.rgb(45, 48, 52)});
        PRESETS.put("海洋", new int[]{
                Color.rgb(45, 200, 210), Color.rgb(35, 150, 185), Color.rgb(20, 80, 165),
                Color.rgb(42, 185, 205), Color.rgb(28, 35, 45), Color.rgb(40, 50, 62)});
        PRESETS.put("日落", new int[]{
                Color.rgb(255, 140, 60), Color.rgb(230, 90, 70), Color.rgb(160, 40, 120),
                Color.rgb(245, 130, 55), Color.rgb(38, 34, 36), Color.rgb(55, 47, 52)});
        PRESETS.put("森林", new int[]{
                Color.rgb(80, 200, 100), Color.rgb(50, 160, 70), Color.rgb(30, 100, 80),
                Color.rgb(70, 190, 90), Color.rgb(32, 40, 36), Color.rgb(44, 55, 48)});
        PRESETS.put("黑白", new int[]{
                Color.rgb(160, 160, 170), Color.rgb(120, 120, 130), Color.rgb(80, 80, 90),
                Color.rgb(140, 145, 155), Color.rgb(30, 32, 36), Color.rgb(42, 46, 52)});
        PRESETS.put("星空", new int[]{
                Color.rgb(180, 160, 255), Color.rgb(100, 70, 190), Color.rgb(15, 20, 70),
                Color.rgb(255, 200, 60), Color.rgb(18, 20, 38), Color.rgb(28, 30, 50)});
    }

    private static volatile String activePreset = "默认";
    private static volatile AdvancedThemeConfig advancedConfig = AdvancedThemeConfig.defaults();

    private final int accentLight;
    private final int accent;
    private final int accentDark;
    private final int controlAccent;
    private final int inner;
    private final int setting;
    private final boolean advanced;

    private PanelTheme(int[] colors) {
        this(colors, false);
    }

    private PanelTheme(int[] colors, boolean advanced) {
        accentLight = colors[0];
        accent = colors[1];
        accentDark = colors[2];
        controlAccent = colors[3];
        inner = colors[4];
        setting = colors[5];
        this.advanced = advanced;
    }

    /** Set the active preset by name. No-op if the name is unknown. */
    public static void setActivePreset(String name) {
        if (PRESETS.containsKey(name)) activePreset = name;
    }

    /** Return the currently active preset name. */
    public static String getActivePreset() {
        return activePreset;
    }

    public static void setAdvancedConfig(AdvancedThemeConfig config) {
        advancedConfig = config == null ? AdvancedThemeConfig.defaults() : config;
        ThemeAnimationController.get().configure(advancedConfig);
    }

    public static AdvancedThemeConfig getAdvancedConfig() {
        return advancedConfig;
    }

    public static PanelTheme forCategory(int categoryIndex) {
        int[] colors = PRESETS.get(activePreset);
        if (colors == null) colors = PRESETS.get("默认");
        return new PanelTheme(colors, advancedConfig.isEnabled());
    }

    public boolean isAdvanced() {
        return advanced;
    }

    public int getAccent() {
        return accent;
    }

    public int getAccentLight() {
        return accentLight;
    }

    public int getAccentDark() {
        return accentDark;
    }

    public int controlAccent() {
        return advanced ? ThemeAnimationController.get().colorAt(0.5f)
                : controlAccent;
    }

    public int[] headerGradient() {
        return new int[]{accentLight, accent};
    }

    public int[] frameGradient() {
        return new int[]{accentLight, accent, accentDark};
    }

    public int frameColorAt(float position) {
        if (advanced) {
            int animated = ThemeAnimationController.get().colorAt(position);
            float titleStrength = Math.min(0.9f,
                    0.45f + advancedConfig.getBackgroundBlend() / 20f);
            return blendArgb(inner, animated, titleStrength);
        }
        float value = Math.max(0f, Math.min(1f, position));
        if (value <= 0.5f) return blend(accentLight, accent, value * 2f);
        return blend(accent, accentDark, (value - 0.5f) * 2f);
    }

    public int panelSurface() {
        if (!advanced) return inner;
        float readableAlpha = 0.28f + advancedConfig.getBackgroundAlpha() * 0.72f;
        return Color.argb(Math.round(readableAlpha * 255f),
                Color.red(inner), Color.green(inner), Color.blue(inner));
    }

    public int settingSurface() {
        return setting;
    }

    public int controlSurface() {
        return Color.rgb(45, 49, 55);
    }

    public int inactiveControl() {
        return Color.rgb(69, 72, 77);
    }

    public int trackOff() {
        return Color.rgb(47, 51, 57);
    }

    public int toggleOff() {
        return Color.rgb(82, 88, 96);
    }

    public int border(int alpha) {
        int color = controlAccent();
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int blend(int from, int to, float amount) {
        float value = Math.max(0f, Math.min(1f, amount));
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * value),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * value),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * value));
    }

    private static int blendArgb(int from, int to, float amount) {
        float value = Math.max(0f, Math.min(1f, amount));
        return Color.argb(
                Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * value),
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * value),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * value),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * value));
    }
}
