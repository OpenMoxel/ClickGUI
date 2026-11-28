/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.color;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ColorPickerStateTest {
    @Test
    public void convertsAndroidHueDegreesAtTheApiBoundary() {
        assertEquals(0.5f, ColorPickerState.normalizeHueDegrees(180f), 0.0001f);
        assertEquals(180f, ColorPickerState.hueDegrees(0.5f), 0.0001f);
    }

    @Test
    public void achromaticRgbUpdatesKeepTheLastSelectedHue() {
        ColorPickerState state = new ColorPickerState();
        state.syncFromNormalizedHsv(0.64f, 1f, 1f, 255);
        state.syncFromNormalizedHsv(0f, 0f, 0.45f, 255);

        assertEquals(0.64f, state.getHue(), 0.0001f);
    }
}
