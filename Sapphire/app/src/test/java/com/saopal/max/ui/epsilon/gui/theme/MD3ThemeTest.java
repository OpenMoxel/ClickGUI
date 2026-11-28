/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.theme;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MD3ThemeTest {
    @Test
    public void enabledSwitchesExposeAppleSystemBlueTokens() {
        assertEquals(0xff007aff, MD3Theme.SYSTEM_BLUE);
        assertEquals(0xffffffff, MD3Theme.ON_SYSTEM_BLUE);
    }

    @Test
    public void lightPanelThemeUsesBlueAccentAndRestoresDarkPalette() {
        try {
            MD3Theme.applyPanelTheme("Light");
            assertEquals(0xff0a68ee, MD3Theme.PRIMARY);
            assertEquals(0xfff6f9fd, MD3Theme.BACKGROUND);
            assertEquals(0xfff5f8fc, MD3Theme.SURFACE_DIM);
            assertEquals(0xfff8fafe, MD3Theme.SURFACE_CONTAINER);
            assertEquals(0xfffbfdff, MD3Theme.SURFACE_CONTAINER_HIGH);
            assertEquals(52, MD3Theme.PANEL_SHADOW_ALPHA);
        } finally {
            MD3Theme.applyPanelTheme("Dark");
        }
        assertEquals(0xff131313, MD3Theme.BACKGROUND);
        assertEquals(96, MD3Theme.PANEL_SHADOW_ALPHA);
    }
}
