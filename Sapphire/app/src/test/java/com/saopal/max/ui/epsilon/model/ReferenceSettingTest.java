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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReferenceSettingTest {
    @Test
    public void factoriesExposeTheExpectedControlTypes() {
        assertEquals(ReferenceSetting.Type.BOOL,
                ReferenceSetting.bool("Enabled", true).type);
        assertEquals(ReferenceSetting.Type.INT,
                ReferenceSetting.integer("Count", 1, 0, 10, 1).type);
        assertEquals(ReferenceSetting.Type.DOUBLE,
                ReferenceSetting.decimal("Speed", 1, 0, 10, .1).type);
        assertEquals(ReferenceSetting.Type.ENUM,
                ReferenceSetting.enumeration("Mode", "A", "A", "B").type);
        assertEquals(ReferenceSetting.Type.COLOR,
                ReferenceSetting.color("Color", 0xffffffff).type);
        assertEquals(ReferenceSetting.Type.STRING,
                ReferenceSetting.string("Text", "value").type);
    }

    @Test
    public void resetToDefaultRestoresValueAndCollapsesUiState() {
        ReferenceSetting setting = ReferenceSetting.integer("Count", 3, 0, 10, 1);
        setting.value = 8;
        setting.visible = false;
        setting.expanded = true;

        setting.resetToDefault();

        assertEquals(3, ((Number) setting.value).intValue());
        assertTrue(setting.visible);
        assertFalse(setting.expanded);
    }
}
