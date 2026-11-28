/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.panel;

import com.saopal.max.ui.epsilon.gui.UiRect;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PanelLayoutTest {
    private static final float EPSILON = 0.01f;

    @Test
    public void compactPhoneScalesDownToFitMinimumViewport() {
        float scale = PanelLayout.computeRenderScale(1080, 2400, 3.0f);

        assertEquals(1080.0f / PanelLayout.MIN_VIEWPORT_WIDTH, scale, EPSILON);
        PanelLayout.Layout layout = PanelLayout.compute(
                Math.round(1080.0f / scale), Math.round(2400.0f / scale), 42.0f);
        assertContained(layout.panel, Math.round(1080.0f / scale),
                Math.round(2400.0f / scale));
    }

    @Test
    public void landscapePhoneUsesDensityScaleAndGrowsPanel() {
        float scale = PanelLayout.computeRenderScale(2400, 1080, 3.0f);
        PanelLayout.Layout layout = PanelLayout.compute(800, 360, 42.0f);

        assertEquals(3.0f, scale, EPSILON);
        assertTrue(layout.panel.width > 584.0f);
        assertContained(layout.panel, 800, 360);
    }

    @Test
    public void tabletPanelLeavesMostOfTheGameVisible() {
        float scale = PanelLayout.computeRenderScale(2560, 1600, 2.0f);
        PanelLayout.Layout layout = PanelLayout.compute(1280, 800, 120.0f);

        assertEquals(2.0f, scale, EPSILON);
        assertEquals(680.0f, layout.panel.width, EPSILON);
        assertEquals(400.0f, layout.panel.height, EPSILON);
        assertTrue(layout.panel.width / 1280.0f < 0.55f);
        assertTrue(layout.panel.height / 800.0f <= 0.50f);
        assertContained(layout.panel, 1280, 800);
        assertTrue(layout.modules.width > 154.0f);
        assertTrue(layout.detail.width > 0.0f);
    }

    @Test
    public void portraitTabletKeepsTheCompactTabletLimit() {
        PanelLayout.Layout layout = PanelLayout.compute(800, 1280, 42.0f);

        assertEquals(528.0f, layout.panel.width, EPSILON);
        assertEquals(400.0f, layout.panel.height, EPSILON);
        assertContained(layout.panel, 800, 1280);
    }

    @Test
    public void enumGridKeepsUpToFiveOptionsOnOneRow() {
        assertEquals(1, PanelLayout.enumGridColumns(1));
        assertEquals(2, PanelLayout.enumGridColumns(2));
        assertEquals(3, PanelLayout.enumGridColumns(3));
        assertEquals(4, PanelLayout.enumGridColumns(4));
        assertEquals(5, PanelLayout.enumGridColumns(5));
        assertEquals(3, PanelLayout.enumGridColumns(6));
    }

    @Test
    public void overlayViewportWrapsTheTabletPanelWithoutBecomingFullscreen() {
        PanelLayout.Layout layout = PanelLayout.computeOverlay(704, 424, 42.0f);

        assertEquals(680.0f, layout.panel.width, EPSILON);
        assertEquals(400.0f, layout.panel.height, EPSILON);
        assertEquals(12.0f, layout.panel.x, EPSILON);
        assertEquals(12.0f, layout.panel.y, EPSILON);
        assertContained(layout.panel, 704, 424);
    }

    private static void assertContained(UiRect panel, int width, int height) {
        assertTrue(panel.x >= 0.0f);
        assertTrue(panel.y >= 0.0f);
        assertTrue(panel.right() <= width + EPSILON);
        assertTrue(panel.bottom() <= height + EPSILON);
    }
}
