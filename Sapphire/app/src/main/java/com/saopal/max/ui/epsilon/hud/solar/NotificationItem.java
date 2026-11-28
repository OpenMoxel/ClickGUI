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

/** A single shared HUD notification whose presentation timeline advances only on rendered frames. */
public final class NotificationItem {
    /** Shared queue-retention grace period; individual renderers use it for their exit phase. */
    static final float EXIT_DURATION_SECONDS = 0.20f;

    public enum Type {
        INFO,
        WARNING,
        ERROR
    }

    private final long id;
    private final String title;
    private final String description;
    private final Type type;
    private final long createdTime;
    private final float duration;
    private final ReferenceCatalog.Category category;
    private final String moduleName;
    private final boolean enabledState;
    private final String stateDescription;
    private float timeShown;
    private boolean timeUp;

    public NotificationItem(long id, String title, String description, Type type,
                            long createdTime, float duration) {
        this(id, title, description, type, createdTime, duration,
                null, title, false);
    }

    public NotificationItem(long id, ReferenceModule module, boolean enabled,
                            long createdTime, float duration) {
        this(id,
                module == null ? "" : module.name + " was "
                        + (enabled ? "enabled" : "disabled"),
                "", Type.INFO, createdTime, duration,
                module == null ? null : module.category,
                module == null ? "" : module.name,
                enabled);
    }

    private NotificationItem(long id, String title, String description, Type type,
                             long createdTime, float duration,
                             ReferenceCatalog.Category category, String moduleName,
                             boolean enabledState) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
        this.type = type == null ? Type.INFO : type;
        this.createdTime = createdTime;
        this.duration = Math.max(0.001f, duration);
        this.category = category;
        this.moduleName = moduleName == null ? "" : moduleName;
        this.enabledState = enabledState;
        this.stateDescription = (enabledState ? "Enabled " : "Disabled ") + this.moduleName;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Type getType() {
        return type;
    }

    public long getCreatedTime() {
        return createdTime;
    }

    public float getDuration() {
        return duration;
    }

    public ReferenceCatalog.Category getCategory() {
        return category;
    }

    public String getModuleName() {
        return moduleName;
    }

    public boolean isEnabledState() {
        return enabledState;
    }

    public String getStateDescription() {
        return stateDescription;
    }

    public float getElapsedSeconds(long nowMillis) {
        return Math.max(0f, (nowMillis - createdTime) / 1_000f);
    }

    public float getTimeShown() {
        return timeShown;
    }

    public boolean isTimeUp() {
        return timeUp;
    }

    public float getPercentComplete() {
        return Math.max(0f, Math.min(1f, timeShown / duration));
    }

    public void update(float deltaSeconds) {
        float delta = Math.max(0f, deltaSeconds);
        timeShown += delta;
        timeUp = timeShown >= duration;
    }

    public boolean isExpired() {
        return timeShown >= duration + EXIT_DURATION_SECONDS;
    }

    /** Uses wall-clock age so a hidden overlay cannot retain stale messages indefinitely. */
    public boolean isExpiredAt(long nowMillis) {
        return getElapsedSeconds(nowMillis) >= duration + EXIT_DURATION_SECONDS;
    }
}
