package com.fabric.air;

import java.lang.ref.WeakReference;

/**
 * Narrow bridge to an already resumed Activity. When no Activity is available, the service uses
 * its own overlay-hosted panel instead of launching the app.
 */
public final class DesktopOverlayCoordinator {

    private static WeakReference<MainActivity> activeActivity = new WeakReference<>(null);

    private DesktopOverlayCoordinator() {
    }

    public static void attach(MainActivity activity) {
        activeActivity = new WeakReference<>(activity);
    }

    public static void detach(MainActivity activity) {
        MainActivity current = activeActivity.get();
        if (current == activity) {
            activeActivity.clear();
        }
    }

    /** Returns false when no foreground Activity owns the visible ClickGUI surface. */
    public static boolean dispatchDesktopButtonTap(float buttonCenterX, float buttonCenterY) {
        MainActivity current = activeActivity.get();
        if (current == null || current.isFinishing() || current.isDestroyed()) {
            return false;
        }
        current.onDesktopOverlayButtonTapped(buttonCenterX, buttonCenterY);
        return true;
    }
}
