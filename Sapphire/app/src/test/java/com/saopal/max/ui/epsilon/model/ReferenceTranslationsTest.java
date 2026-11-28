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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class ReferenceTranslationsTest {
    @Test
    public void translatesModuleTableNamesWithoutChangingStableEnglishKeys() {
        assertEquals("杀戮光环", ReferenceTranslations.translate("KillAura", true));
        assertEquals("自杀光环", ReferenceTranslations.translate("SuicideAura", true));
        assertEquals("模块列表", ReferenceTranslations.translate("ArrayList", true));
        assertEquals("KillAura", ReferenceTranslations.translate("KillAura", false));
    }

    @Test
    public void distinguishesSettingAndOptionWording() {
        assertEquals("环绕距离", ReferenceTranslations.translate("Distance", true));
        assertEquals("距离", ReferenceTranslations.translateOption("Distance", true));
        assertEquals("瞬移切换", ReferenceTranslations.translate("Teleport", true));
        assertEquals("瞬移", ReferenceTranslations.translateOption("Teleport", true));
        assertEquals("动画风格",
                ReferenceTranslations.translateSetting("SwingAnim", "Style", true));
        assertEquals("速度加成倍率",
                ReferenceTranslations.translateSetting("MoveJump", "Speed Multiplier", true));
        assertEquals("Range",
                ReferenceTranslations.translateSetting("KillAura", "Range", false));
        assertEquals("快捷键", ReferenceTranslations.translate("Shortcut", true));
        assertEquals("亮色", ReferenceTranslations.translateOption("Light", true));
        assertEquals("面板主题", ReferenceTranslations.translate("Panel Theme", true));
    }

    @Test
    public void searchMatchesEnglishAndChineseModuleNames() {
        assertTrue(ReferenceTranslations.matches("AutoAim", "auto"));
        assertTrue(ReferenceTranslations.matches("AutoAim", "自动瞄准"));
    }

    @Test
    public void all64DeclaredModulesHaveChineseDisplayNames() {
        int count = 0;
        for (ReferenceCatalog.Category category : ReferenceCatalog.Category.values()) {
            for (String module : ReferenceCatalog.moduleNames(category)) {
                count++;
                assertNotEquals("missing translation for " + module, module,
                        ReferenceTranslations.translate(module, true));
            }
        }
        assertEquals(64, count);
    }
}
