/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack;

import com.tros.hack.data.DemoModuleRepository;
import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.ColorSetting;
import com.tros.hack.model.AdvancedPalette;
import com.tros.hack.model.AdvancedPaletteRegistry;
import com.tros.hack.model.AdvancedThemeConfig;
import com.tros.hack.model.AdvancedThemeSetting;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.MultiSelectSetting;
import com.tros.hack.model.NumberSetting;
import com.tros.hack.model.StringSetting;

import org.junit.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ClickGuiModelTest {
    @Test
    public void repositoryContainsRequiredCategoriesAndSettings() {
        List<CategoryModel> categories = DemoModuleRepository.create();
        assertEquals(6, categories.size());
        assertEquals("Combat", categories.get(0).getName());
        assertEquals("Movement", categories.get(1).getName());
        assertEquals("World", categories.get(2).getName());
        assertEquals("Misc", categories.get(3).getName());
        assertEquals("Player", categories.get(4).getName());
        assertEquals("Render", categories.get(5).getName());

        ModuleModel killAura = find(categories, "KillAura");
        ModuleModel fly = find(categories, "Fly");
        assertNotNull(killAura);
        assertNotNull(fly);
        assertEquals(4, killAura.getSettings().size());
        assertEquals("Mode", killAura.getSettings().get(0).getName());
        assertEquals("CPS", killAura.getSettings().get(1).getName());
        assertEquals("RANGE", killAura.getSettings().get(2).getName());
        assertEquals(3, fly.getSettings().size());
        assertEquals("Mode", fly.getSettings().get(0).getName());
        assertFalse(killAura.isSettingsExpanded());
        assertFalse(fly.isSettingsExpanded());
        assertTrue(categories.get(1).isExpanded());
        assertTrue(categories.get(3).isExpanded());
        assertTrue(categories.get(4).isExpanded());
        assertTrue(categories.get(5).isExpanded());
    }

    @Test
    public void numberSettingsClampAndRound() {
        NumberSetting value = new NumberSetting("speed", "Speed", 0.1f, 5f, 0.7f, 1);
        value.setValue(7f);
        assertEquals(5f, value.getValue(), 0.001f);
        value.setValue(1.26f);
        assertEquals("1.3", value.getDisplayValue());
    }

    @Test
    public void modeAndMultiSelectRejectInvalidValues() {
        ModeSetting mode = new ModeSetting("mode", "Mode", "Single", false,
                "Single", "Switch", "Multi");
        mode.setValue("Invalid");
        assertEquals("Single", mode.getValue());

        MultiSelectSetting target = new MultiSelectSetting("target", "Target",
                new String[]{"Player", "NPC"}, "Player");
        target.toggle("NPC");
        assertTrue(target.isSelected("Player"));
        assertTrue(target.isSelected("NPC"));
        target.toggle("Player");
        assertFalse(target.isSelected("Player"));
    }

    @Test
    public void colorAndStringSettingsStoreCorrectly() {
        ColorSetting color = new ColorSetting("color", "颜色", 0xFFFF6464);
        assertEquals(0xFFFF6464, color.getColor());
        color.setColor(0xFF00FF64);
        assertEquals(0xFF00FF64, color.getColor());

        StringSetting text = new StringSetting("name", "名称", "Solar", 24);
        assertEquals("Solar", text.getValue());
        text.setValue("NewName");
        assertEquals("NewName", text.getValue());
        text.setValue("ThisStringIsWayTooLongForTwentyFourChars");
        assertEquals("ThisStringIsWayTooLongFo", text.getValue());
        assertEquals(24, text.getMaxLength());
    }

    @Test
    public void allCombatModulesPresent() {
        List<CategoryModel> categories = DemoModuleRepository.create();
        CategoryModel combat = categories.get(0);
        assertEquals(15, combat.getModules().size());
        assertNotNull(findInList(combat.getModules(), "KillAura"));
        assertNotNull(findInList(combat.getModules(), "NoHurtCam"));
    }

    @Test
    public void allMovementModulesPresent() {
        List<CategoryModel> categories = DemoModuleRepository.create();
        CategoryModel movement = categories.get(1);
        assertEquals(15, movement.getModules().size());
        assertNotNull(findInList(movement.getModules(), "Fly"));
        assertNotNull(findInList(movement.getModules(), "SafeWalk"));
    }

    @Test
    public void miscContainsHudModules() {
        List<CategoryModel> categories = DemoModuleRepository.create();
        CategoryModel misc = categories.get(3);
        assertEquals(11, misc.getModules().size());
        assertNotNull(findInList(misc.getModules(), "Language"));
        assertNotNull(findInList(misc.getModules(), "Watermark"));
    }

    @Test
    public void themeKeepsSixPresetValuesAndAppendsAdvancedSettings() {
        ModuleModel theme = find(DemoModuleRepository.create(), "Theme");
        assertNotNull(theme);
        assertEquals(2, theme.getSettings().size());
        assertTrue(theme.getSettings().get(0) instanceof ModeSetting);
        ModeSetting preset = (ModeSetting) theme.getSettings().get(0);
        assertEquals("preset", preset.getKey());
        assertEquals(Arrays.asList("默认", "海洋", "日落", "森林", "黑白", "星空"),
                preset.getOptions());
        assertTrue(theme.getSettings().get(1) instanceof AdvancedThemeSetting);
    }

    @Test
    public void advancedPaletteRegistryHasStableFiftyFourNodePalettes() {
        assertEquals(50, AdvancedPaletteRegistry.size());
        for (int index = 1; index <= 50; index++) {
            AdvancedPalette palette = AdvancedPaletteRegistry.get(index);
            assertEquals(index, palette.getId());
            assertEquals(4, palette.size());
        }
        assertEquals(0xFFE49AAF, AdvancedPaletteRegistry.get(1).colorAt(0));
        assertEquals(0xFF6E687D, AdvancedPaletteRegistry.get(50).colorAt(3));
    }

    @Test
    public void advancedThemeHasOnlyFiveRequiredControls() {
        ModuleModel theme = find(DemoModuleRepository.create(), "Theme");
        AdvancedThemeSetting advanced = (AdvancedThemeSetting) theme.getSettings().get(1);
        assertEquals("高级动态主题", advanced.getName());
        NumberSetting colorMode = advanced.getColorModeIndex();
        assertEquals("Color Mode", colorMode.getName());
        assertEquals(1f, colorMode.getMin(), 0f);
        assertEquals(50f, colorMode.getMax(), 0f);
        assertEquals(0, colorMode.getDecimals());
        assertEquals(5, advanced.getChildren().size());
        assertEquals(Arrays.asList("Color Mode", "Background Alpha", "Background Blend",
                        "Background Outline", "Background Glow"),
                Arrays.asList(advanced.getChildren().get(0).getName(),
                        advanced.getChildren().get(1).getName(),
                        advanced.getChildren().get(2).getName(),
                        advanced.getChildren().get(3).getName(),
                        advanced.getChildren().get(4).getName()));
    }

    @Test
    public void advancedThemeUsesSafeModeIndexAndClosedLoop() {
        AdvancedThemeConfig config = new AdvancedThemeConfig(true, 99,
                2f, 20f, 7f, -1f);
        assertEquals(AdvancedThemeConfig.DEFAULT_PALETTE_INDEX, config.getColorModeIndex());
        assertEquals(1f, config.getBackgroundAlpha(), 0f);
        assertEquals(10f, config.getBackgroundBlend(), 0f);
        assertEquals(3f, config.getBackgroundOutline(), 0f);
        assertEquals(0f, config.getBackgroundGlow(), 0f);
        int[] colors = config.createClosedGradientColors();
        assertEquals(colors[0], colors[colors.length - 1]);
        AdvancedThemeConfig mode50 = new AdvancedThemeConfig(true, 50,
                0.5f, 7f, 1.2f, 0.25f);
        assertEquals(50, mode50.getColorModeIndex());
        assertFalse(Arrays.equals(colors, mode50.createClosedGradientColors()));
    }

    @Test
    public void everyModuleDefaultsOffWithClosedSettingsAndPanelsOpen() {
        for (CategoryModel category : DemoModuleRepository.create()) {
            assertTrue(category.isExpanded());
            for (ModuleModel module : category.getModules()) {
                assertFalse(module.isEnabled());
                assertFalse(module.isSettingsExpanded());
            }
        }
    }

    private ModuleModel find(List<CategoryModel> categories, String name) {
        for (CategoryModel category : categories) {
            for (ModuleModel module : category.getModules()) {
                if (name.equals(module.getName())) return module;
            }
        }
        return null;
    }

    private ModuleModel findInList(List<ModuleModel> modules, String name) {
        for (ModuleModel m : modules) {
            if (name.equals(m.getName())) return m;
        }
        return null;
    }
}
