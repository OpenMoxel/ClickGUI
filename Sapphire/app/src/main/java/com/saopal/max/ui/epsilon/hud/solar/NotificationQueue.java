/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import com.saopal.max.ui.epsilon.model.ReferenceModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** One lifecycle queue feeds both notification styles; renderers only choose presentation. */
final class NotificationQueue {
    private static final float MESSAGE_DURATION_SECONDS = 3f;

    private final List<NotificationItem> notifications = new ArrayList<>();
    private final List<NotificationItem> readOnlyNotifications =
            Collections.unmodifiableList(notifications);
    private long nextId = 1L;

    void enqueueModuleState(ReferenceModule module, boolean enabled, long nowMillis) {
        if (module == null) return;
        notifications.add(new NotificationItem(nextId++, module, enabled,
                nowMillis, MESSAGE_DURATION_SECONDS));
    }

    void update(float deltaSeconds, long nowMillis) {
        Iterator<NotificationItem> iterator = notifications.iterator();
        while (iterator.hasNext()) {
            NotificationItem notification = iterator.next();
            // Keep presentation motion tied to display frames. Wall-clock time only removes
            // stale messages after a hidden or stalled overlay resumes.
            notification.update(deltaSeconds);
            if (notification.isExpired() || notification.isExpiredAt(nowMillis)) {
                iterator.remove();
            }
        }
    }

    List<NotificationItem> snapshot() {
        return readOnlyNotifications;
    }

    void clear() {
        notifications.clear();
    }
}
