/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;

import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;
import com.saopal.max.ui.epsilon.model.ReferenceSetting;

/** Small, transparent window that expands only around the active bottom-right Notification HUD. */
public final class NotificationOverlayView extends View implements ReferenceCatalog.Listener {
    public interface WindowListener {
        void onWindowMetricsChanged(int width, int height);
    }

    private static final String NOTIFICATION_MODULE = "Notification";

    private final NotificationQueue notificationQueue = new NotificationQueue();
    private final RecordingNotificationRenderer renderer;
    private final ReferenceCatalog catalog;
    private final java.util.Map<String, Boolean> previousModuleStates = new java.util.HashMap<>();
    private long lastFrameNanos;
    private WindowListener windowListener;
    private int lastWidth = -1;
    private int lastHeight = -1;

    public NotificationOverlayView(Context context) {
        super(context);
        catalog = ReferenceCatalog.getShared(context);
        renderer = new RecordingNotificationRenderer(context);
        setBackgroundColor(Color.TRANSPARENT);
        setWillNotDraw(false);
        setVisibility(INVISIBLE);
    }

    public void setWindowListener(WindowListener listener) {
        windowListener = listener;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        snapshotModuleStates();
        catalog.addListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        catalog.removeListener(this);
        previousModuleStates.clear();
        notificationQueue.clear();
        lastFrameNanos = 0L;
        lastWidth = -1;
        lastHeight = -1;
        super.onDetachedFromWindow();
    }

    @Override
    public void onCatalogChanged() {
        observeModuleStates();
        if (getVisibility() != VISIBLE) {
            setVisibility(VISIBLE);
        }
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long frameNanos = System.nanoTime();
        float deltaSeconds = lastFrameNanos == 0L
                ? 1f / 60f
                : Math.min(0.05f, (frameNanos - lastFrameNanos) / 1_000_000_000f);
        lastFrameNanos = frameNanos;
        long nowMillis = SystemClock.uptimeMillis();
        ReferenceModule feature = notificationModule();
        boolean windowReady = isWindowReady();
        if (feature == null || !feature.enabled) {
            notificationQueue.clear();
        } else if (windowReady) {
            notificationQueue.update(deltaSeconds, nowMillis);
        }
        renderer.render(canvas, feature, notificationQueue.snapshot(),
                getWidth(), getHeight(), windowReady ? deltaSeconds : 0f,
                nowMillis, transVisualScale());
        publishWindowMetrics(renderer.getDesiredWidth(), renderer.getDesiredHeight());
        if (renderer.hasActiveNotifications()) {
            if (!windowReady) {
                // Do not advance an entrance while WindowManager is still growing the overlay.
                lastFrameNanos = 0L;
            }
            postInvalidateOnAnimation();
        } else {
            notificationQueue.clear();
            lastFrameNanos = 0L;
            setVisibility(INVISIBLE);
        }
    }

    private void snapshotModuleStates() {
        previousModuleStates.clear();
        for (ReferenceModule module : catalog.allModules()) {
            previousModuleStates.put(module.name, module.enabled);
        }
    }

    private void observeModuleStates() {
        ReferenceModule notificationFeature = notificationModule();
        boolean notificationsListening = Boolean.TRUE.equals(
                previousModuleStates.get(NOTIFICATION_MODULE))
                && readBool(notificationFeature, "show_on_toggle", true);
        for (ReferenceModule module : catalog.allModules()) {
            boolean enabled = module.enabled;
            Boolean previous = previousModuleStates.put(module.name, enabled);
            if (previous == null || previous == enabled) {
                continue;
            }
            if (notificationsListening) {
                notificationQueue.enqueueModuleState(module, enabled, SystemClock.uptimeMillis());
            }
        }
    }

    private ReferenceModule notificationModule() {
        return catalog.module(ReferenceCatalog.Category.MISC, NOTIFICATION_MODULE);
    }

    private void publishWindowMetrics(int width, int height) {
        if (width == lastWidth && height == lastHeight) return;
        lastWidth = width;
        lastHeight = height;
        if (windowListener != null) {
            windowListener.onWindowMetricsChanged(width, height);
        }
    }

    private boolean isWindowReady() {
        // WindowManager can clamp a tall notification stack to the current display. Requiring the
        // requested size here would then freeze its animation forever, so only wait out the
        // initial 1×1 placeholder window before beginning presentation time.
        return getWidth() > 1 && getHeight() > 1;
    }

    private static boolean readBool(ReferenceModule module, String key, boolean fallback) {
        if (module == null) return fallback;
        for (ReferenceSetting setting : module.settings) {
            if (key.equals(setting.key) && setting.type == ReferenceSetting.Type.BOOL) {
                return Boolean.TRUE.equals(setting.value);
            }
        }
        return fallback;
    }

    private float transVisualScale() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        return RecordingNotificationRenderer.visualScaleForViewport(
                metrics.widthPixels, metrics.heightPixels, metrics.density);
    }
}
