/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.saopal.max.ui.epsilon.gui.panel.EpsilonPanelView;
import com.saopal.max.ui.epsilon.model.ReferenceCatalog;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Restores the whole UI/settings session to catalog defaults.
 *
 * <p>This is the explicit full-reset mode: module settings, themes, colors, language, keybinds,
 * shortcut positions are cleared. No database, account or file storage is touched.</p>
 */
public final class UiSessionReset {
    private static final String SHORTCUT_POSITION_PREFERENCES =
            "epsilon_module_shortcut_positions";
    private static final AtomicBoolean PROCESS_RESET_DONE = new AtomicBoolean(false);

    private UiSessionReset() {
    }

    /** Runs once when a new app process starts. */
    public static void onProcessStart(Context context) {
        if (!PROCESS_RESET_DONE.compareAndSet(false, true)) return;
        resetSessionState(context);
    }

    /**
     * Resets settings and panel state when an Activity is newly created rather than restored for a
     * configuration change. Configuration changes keep the current session.
     */
    public static void onFreshActivity(Context context, EpsilonPanelView panelView,
                                       Bundle savedInstanceState) {
        if (savedInstanceState == null) resetSessionState(context);
        if (panelView != null) panelView.resetToDefault();
    }

    /** Resets the session when the user removes the app task while the overlay service lives. */
    public static void onTaskRemoved(Context context) {
        resetSessionState(context);
    }

    private static void resetSessionState(Context context) {
        Context applicationContext = context.getApplicationContext();

        // The user explicitly asked for every setting to return to defaults. Only these
        // application preference files are affected; no database, account or file storage is
        // touched.
        SharedPreferences positions = applicationContext.getSharedPreferences(
                SHORTCUT_POSITION_PREFERENCES, Context.MODE_PRIVATE);
        positions.edit().clear().commit();
        // Clears epsilon_reference_ui and restores module/setting objects in place to their
        // catalog defaults, so existing overlay views keep valid references.
        ReferenceCatalog.getShared(applicationContext).resetAllToDefaults();
    }
}
