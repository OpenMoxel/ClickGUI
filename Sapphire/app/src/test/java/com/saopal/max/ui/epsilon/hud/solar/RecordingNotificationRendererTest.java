/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RecordingNotificationRendererTest {
    @Test
    public void preservesReferenceScaleAtReferenceViewport() {
        assertEquals(1f, RecordingNotificationRenderer.visualScaleForViewport(
                564, 234, 1f), 0.0001f);
    }

    @Test
    public void capsHighDensityScreensBeforeTheHudCanFillTheWindow() {
        float scale = RecordingNotificationRenderer.visualScaleForViewport(2_400, 1_080, 3f);

        assertEquals(1.50f, scale, 0.0001f);
        assertTrue(scale < 1_080f / RecordingNotificationRenderer.REFERENCE_SCREEN_HEIGHT);
    }

    @Test
    public void keepsTheCardWithinTheNarrowViewportBudget() {
        float scale = RecordingNotificationRenderer.visualScaleForViewport(720, 1_280, 3f);

        assertTrue(scale * 386f <= 720f * 0.70f + 0.001f);
    }

    @Test
    public void usesOpaqueDarkAndLightSurfacesForStableCards() {
        assertEquals(1f, NotificationSpec.DARK_PALETTE.cardSurfaceAlpha, 0.0001f);
        assertEquals(0xff27232e, NotificationSpec.DARK_PALETTE.cardSurface);
        assertEquals(1f, NotificationSpec.LIGHT_PALETTE.cardSurfaceAlpha, 0.0001f);
        assertEquals(0xffffffff, NotificationSpec.LIGHT_PALETTE.cardSurface);
        assertEquals(0xff19283c, NotificationSpec.LIGHT_PALETTE.title);
    }
}
