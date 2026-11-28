/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReferenceCatalogOrderTest {
    @Test
    public void categoriesAndModulesKeepDeclaredOrder() {
        assertArrayEquals(new ReferenceCatalog.Category[] {
                ReferenceCatalog.Category.COMBAT,
                ReferenceCatalog.Category.MOVEMENT,
                ReferenceCatalog.Category.WORLD,
                ReferenceCatalog.Category.RENDER,
                ReferenceCatalog.Category.PLAYER,
                ReferenceCatalog.Category.MISC
        }, ReferenceCatalog.Category.values());

        assertArrayEquals(new String[] {"KillAura", "AutoAim", "AutoClick"},
                firstThree(ReferenceCatalog.moduleNames(ReferenceCatalog.Category.COMBAT)));
        assertArrayEquals(new String[] {"Language", "Watermark", "Theme"},
                firstThree(ReferenceCatalog.moduleNames(ReferenceCatalog.Category.MISC)));
    }

    @Test
    public void catalogContainsExactly64Modules() {
        int count = 0;
        for (ReferenceCatalog.Category category : ReferenceCatalog.Category.values()) {
            count += ReferenceCatalog.moduleNames(category).length;
        }
        assertEquals(64, count);
        assertEquals("Criticals", last(ReferenceCatalog.Category.COMBAT));
        assertEquals("ClickTP", last(ReferenceCatalog.Category.MOVEMENT));
        assertEquals("PacketRepeat", last(ReferenceCatalog.Category.WORLD));
        assertEquals("Keystrokes", last(ReferenceCatalog.Category.RENDER));
        assertEquals("Chat", last(ReferenceCatalog.Category.PLAYER));
        assertEquals("ArrayList", last(ReferenceCatalog.Category.MISC));
    }

    @Test
    public void arrayListOffersOnlyCompactAndOpenStylesInDeclaredOrder() {
        assertArrayEquals(new String[] {"Compact", "Open"},
                ReferenceCatalog.arrayListStyles());
        assertEquals("Compact", ReferenceCatalog.DEFAULT_ARRAY_LIST_STYLE);
        assertTrue(ReferenceCatalog.defaultEnabled("ArrayList"));
        assertTrue(ReferenceCatalog.defaultEnabled("BottomInfoBar"));
        assertTrue(ReferenceCatalog.defaultEnabled("Notification"));
    }

    @Test
    public void compactOnlyShowsCompactAndSharedOriginalSettings() {
        assertVisible("Compact", "style");
        assertVisible("Compact", "Mode");
        assertVisible("Compact", "Sorting Mode");
        assertHidden("Compact", "Show Icon");
    }

    @Test
    public void openOnlyShowsOpenAndSharedOriginalSettings() {
        assertVisible("Open", "style");
        assertVisible("Open", "Sorting Mode");
        assertVisible("Open", "Show Icon");
        assertHidden("Open", "Mode");
    }

    @Test
    public void originalDependentSettingsKeepTheirOwnConditions() {
        assertFalse(ReferenceCatalog.isArrayListSettingVisible(
                "Open", "Bind Only", true, true, true, true));
        assertFalse(ReferenceCatalog.isArrayListSettingVisible(
                "Open", "Rainbow Length", false, false, true, true));
        assertFalse(ReferenceCatalog.isArrayListSettingVisible(
                "Open", "Shadow Blur", false, true, false, true));
        assertFalse(ReferenceCatalog.isArrayListSettingVisible(
                "Open", "Blur Strength", false, true, true, false));
    }

    @Test
    public void panelThemeDefaultsToDarkAndOffersLightAsTheAlternatePalette() {
        assertArrayEquals(new String[] {"Dark", "Light"}, ReferenceCatalog.panelThemes());
        assertEquals("Dark", ReferenceCatalog.DEFAULT_PANEL_THEME);
    }

    @Test
    public void shortcutSettingIsAFirstClassPersistentBooleanControl() {
        ReferenceSetting shortcut = ReferenceCatalog.shortcutSetting();
        assertEquals(ReferenceCatalog.SHORTCUT_SETTING_KEY, shortcut.key);
        assertEquals(ReferenceSetting.Type.BOOL, shortcut.type);
        assertFalse(Boolean.TRUE.equals(shortcut.value));
        assertTrue(ReferenceCatalog.isArrayListSettingVisible(
                "Compact", ReferenceCatalog.SHORTCUT_SETTING_KEY,
                false, false, false, false));
        assertTrue(ReferenceCatalog.isArrayListSettingVisible(
                "Open", ReferenceCatalog.SHORTCUT_SETTING_KEY,
                false, false, false, false));
    }

    private static void assertVisible(String style, String key) {
        assertTrue(ReferenceCatalog.isArrayListSettingVisible(
                style, key, false, true, true, true));
    }

    private static void assertHidden(String style, String key) {
        assertFalse(ReferenceCatalog.isArrayListSettingVisible(
                style, key, false, true, true, true));
    }

    private static String[] firstThree(String[] values) {
        return new String[] {values[0], values[1], values[2]};
    }

    private static String last(ReferenceCatalog.Category category) {
        String[] values = ReferenceCatalog.moduleNames(category);
        return values[values.length - 1];
    }
}
