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

public class NotificationMotionTest {
    @Test
    public void reachesTheStableSlotAtTheMeasuredEntryDuration() {
        assertEquals(0f, NotificationMotion.horizontalProgress(0f, 3f), 0.0001f);
        assertEquals(1f, NotificationMotion.horizontalProgress(
                NotificationSpec.ENTER_DURATION_SECONDS, 3f), 0.0001f);
        assertEquals(1f, NotificationMotion.layerAlpha(
                NotificationSpec.ENTER_DURATION_SECONDS, 3f), 0.0001f);
    }

    @Test
    public void keepsTheExitVisibleUntilItsMeasuredGracePeriodEnds() {
        float visibleSeconds = 3f;
        assertEquals(1f, NotificationMotion.horizontalProgress(visibleSeconds, visibleSeconds),
                0.0001f);
        assertTrue(NotificationMotion.horizontalProgress(
                visibleSeconds + NotificationSpec.EXIT_DURATION_SECONDS * 0.5f,
                visibleSeconds) < 1f);
        assertEquals(0f, NotificationMotion.horizontalProgress(
                visibleSeconds + NotificationSpec.EXIT_DURATION_SECONDS, visibleSeconds),
                0.0001f);
        assertEquals(0f, NotificationMotion.layerAlpha(
                visibleSeconds + NotificationSpec.EXIT_DURATION_SECONDS, visibleSeconds),
                0.0001f);
    }

    @Test
    public void progressShrinksWithoutResettingWhenTheCardMoves() {
        assertEquals(1f, NotificationMotion.progressRemaining(
                NotificationSpec.PROGRESS_DELAY_SECONDS), 0.0001f);
        assertEquals(0.5f, NotificationMotion.progressRemaining(
                NotificationSpec.PROGRESS_DELAY_SECONDS
                        + NotificationSpec.PROGRESS_DURATION_SECONDS * 0.5f), 0.0001f);
        assertEquals(0f, NotificationMotion.progressRemaining(
                NotificationSpec.PROGRESS_DELAY_SECONDS
                        + NotificationSpec.PROGRESS_DURATION_SECONDS), 0.0001f);
    }
}
