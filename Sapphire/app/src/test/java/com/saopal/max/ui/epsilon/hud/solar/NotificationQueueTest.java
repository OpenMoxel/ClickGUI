/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NotificationQueueTest {
    @Test
    public void rapidToggleEventsKeepTheirOrderAndState() {
        NotificationQueue queue = new NotificationQueue();
        ReferenceModule scaffold = new ReferenceModule(
                ReferenceCatalog.Category.WORLD, "Scaffold");

        queue.enqueueModuleState(scaffold, true, 1_000L);
        queue.enqueueModuleState(scaffold, false, 1_010L);
        queue.enqueueModuleState(scaffold, true, 1_020L);
        queue.update(1f / 60f, 1_040L);

        List<NotificationItem> notifications = queue.snapshot();
        assertEquals(3, notifications.size());
        assertTrue(notifications.get(0).isEnabledState());
        assertFalse(notifications.get(1).isEnabledState());
        assertTrue(notifications.get(2).isEnabledState());
        assertEquals("Scaffold", notifications.get(0).getModuleName());
        assertEquals(ReferenceCatalog.Category.WORLD, notifications.get(0).getCategory());
    }

    @Test
    public void queueAdvancesPresentationFromFramesAndDropsExpiredMessages() {
        NotificationQueue queue = new NotificationQueue();
        ReferenceModule scaffold = new ReferenceModule(
                ReferenceCatalog.Category.WORLD, "Scaffold");

        queue.enqueueModuleState(scaffold, true, 1_000L);
        queue.update(1f / 60f, 1_500L);
        assertEquals(1, queue.snapshot().size());
        assertEquals(1f / 60f, queue.snapshot().get(0).getTimeShown(), 0.0001f);

        queue.update(3.3f, 4_800L);
        assertTrue(queue.snapshot().isEmpty());
    }

    @Test
    public void queueRetainsANotificationForItsCompleteExitAnimation() {
        NotificationQueue queue = new NotificationQueue();
        ReferenceModule scaffold = new ReferenceModule(
                ReferenceCatalog.Category.WORLD, "Scaffold");

        queue.enqueueModuleState(scaffold, true, 1_000L);
        queue.update(3.1f, 4_100L);
        assertEquals(1, queue.snapshot().size());

        queue.update(0.11f, 4_210L);
        assertTrue(queue.snapshot().isEmpty());
    }
}
