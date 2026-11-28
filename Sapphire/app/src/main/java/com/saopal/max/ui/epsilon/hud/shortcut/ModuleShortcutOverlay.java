/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.shortcut;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Manages one small, non-modal system window for every module whose Shortcut setting is enabled. */
public final class ModuleShortcutOverlay {
    private static final String POSITION_PREFERENCES = "epsilon_module_shortcut_positions";
    private static final String USER_POSITION_SUFFIX = ".user_placed";
    private static final String DEFAULT_POSITION_SUFFIX = ".default_placed";
    private static final int EDGE_MARGIN_DP = 8;
    private static final int DEFAULT_GAP_DP = 8;

    private final Context context;
    private final WindowManager windowManager;
    private final ReferenceCatalog catalog;
    private final SharedPreferences positions;
    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private final int edgeMargin;
    private final int defaultGap;

    public ModuleShortcutOverlay(Context context, WindowManager windowManager,
                                 ReferenceCatalog catalog) {
        this.context = context;
        this.windowManager = windowManager;
        this.catalog = catalog;
        positions = context.getSharedPreferences(POSITION_PREFERENCES, Context.MODE_PRIVATE);
        edgeMargin = dp(context, EDGE_MARGIN_DP);
        defaultGap = dp(context, DEFAULT_GAP_DP);
    }

    public void sync() {
        if (windowManager == null || catalog == null) return;
        Map<String, ReferenceModule> requested = new LinkedHashMap<>();
        for (ReferenceModule module : catalog.allModules()) {
            if (catalog.isShortcutEnabled(module)) requested.put(idFor(module), module);
        }

        for (Map.Entry<String, ReferenceModule> request : requested.entrySet()) {
            Entry entry = entries.get(request.getKey());
            if (entry == null) add(request.getKey(), request.getValue());
            else update(entry, request.getValue());
        }

        List<String> removed = new ArrayList<>();
        for (String id : entries.keySet()) {
            if (!requested.containsKey(id)) removed.add(id);
        }
        for (String id : removed) remove(id);
        layoutDefaultEntries();
    }

    public void onConfigurationChanged() {
        sync();
        for (Entry entry : entries.values()) {
            clamp(entry);
            updateWindow(entry);
            persistPosition(entry);
        }
    }

    public void destroy() {
        for (Entry entry : new ArrayList<>(entries.values())) removeView(entry.view);
        entries.clear();
    }

    private void add(String id, ReferenceModule module) {
        ModuleShortcutButtonView view = new ModuleShortcutButtonView(context);
        view.bind(catalog.moduleName(module), module.enabled);
        int[] screen = screenSize();
        int width = boundedWidth(view, screen[0]);
        WindowManager.LayoutParams params = createParams(width, view.getFixedHeight());
        Entry entry = new Entry(id, module, view, params, hasSavedUserPosition(id));
        view.setOnClickListener(ignored -> catalog.toggleModuleFromShortcut(entry.module));
        view.setDragListener(new ModuleShortcutButtonView.DragListener() {
            @Override
            public void onDragBy(ModuleShortcutButtonView ignored, int deltaX, int deltaY) {
                entry.params.x += deltaX;
                entry.params.y += deltaY;
                clamp(entry);
                updateWindow(entry);
            }

            @Override
            public void onDragFinished(ModuleShortcutButtonView ignored) {
                entry.userPositioned = true;
                persistUserPosition(entry);
            }
        });
        restoreOrPlace(entry);
        try {
            windowManager.addView(view, params);
            entries.put(id, entry);
        } catch (RuntimeException ignored) {
            removeView(view);
        }
    }

    private void update(Entry entry, ReferenceModule module) {
        entry.module = module;
        entry.view.bind(catalog.moduleName(module), module.enabled);
        int[] screen = screenSize();
        entry.params.width = boundedWidth(entry.view, screen[0]);
        entry.params.height = entry.view.getFixedHeight();
        clamp(entry);
        updateWindow(entry);
    }

    private WindowManager.LayoutParams createParams(int width, int height) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                width, height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return params;
    }

    private void restoreOrPlace(Entry entry) {
        String xKey = entry.id + ".x";
        String yKey = entry.id + ".y";
        if (entry.userPositioned) {
            entry.params.x = positions.getInt(xKey, edgeMargin);
            entry.params.y = positions.getInt(yKey, edgeMargin);
        } else {
            int[] screen = screenSize();
            entry.params.x = Math.round((screen[0] - entry.params.width) * 0.5f);
            entry.params.y = Math.round((screen[1] - entry.params.height) * 0.5f);
        }
        clamp(entry);
    }

    private void layoutDefaultEntries() {
        List<Entry> defaults = new ArrayList<>();
        for (Entry entry : entries.values()) {
            if (!entry.userPositioned) defaults.add(entry);
        }
        if (defaults.isEmpty()) return;

        int[] screen = screenSize();
        int totalHeight = Math.max(0, (defaults.size() - 1) * defaultGap);
        for (Entry entry : defaults) totalHeight += entry.params.height;
        int nextY = Math.round((screen[1] - totalHeight) * 0.5f);
        for (Entry entry : defaults) {
            entry.params.x = Math.round((screen[0] - entry.params.width) * 0.5f);
            entry.params.y = nextY;
            clamp(entry);
            updateWindow(entry);
            persistDefaultPosition(entry);
            nextY += entry.params.height + defaultGap;
        }
    }

    private void clamp(Entry entry) {
        int[] screen = screenSize();
        int maxX = Math.max(edgeMargin, screen[0] - entry.params.width - edgeMargin);
        int maxY = Math.max(edgeMargin, screen[1] - entry.params.height - edgeMargin);
        entry.params.x = Math.max(edgeMargin, Math.min(entry.params.x, maxX));
        entry.params.y = Math.max(edgeMargin, Math.min(entry.params.y, maxY));
    }

    private boolean hasSavedUserPosition(String id) {
        boolean hasCoordinates = positions.contains(id + ".x") && positions.contains(id + ".y");
        return hasCoordinates && (positions.getBoolean(id + USER_POSITION_SUFFIX, false)
                || !positions.getBoolean(id + DEFAULT_POSITION_SUFFIX, false));
    }

    private void persistPosition(Entry entry) {
        positions.edit()
                .putInt(entry.id + ".x", entry.params.x)
                .putInt(entry.id + ".y", entry.params.y)
                .apply();
    }

    private void persistDefaultPosition(Entry entry) {
        positions.edit()
                .putInt(entry.id + ".x", entry.params.x)
                .putInt(entry.id + ".y", entry.params.y)
                .putBoolean(entry.id + DEFAULT_POSITION_SUFFIX, true)
                .putBoolean(entry.id + USER_POSITION_SUFFIX, false)
                .apply();
    }

    private void persistUserPosition(Entry entry) {
        positions.edit()
                .putInt(entry.id + ".x", entry.params.x)
                .putInt(entry.id + ".y", entry.params.y)
                .putBoolean(entry.id + USER_POSITION_SUFFIX, true)
                .putBoolean(entry.id + DEFAULT_POSITION_SUFFIX, false)
                .apply();
    }

    private int boundedWidth(ModuleShortcutButtonView view, int screenWidth) {
        return Math.max(1, Math.min(view.getPreferredWidth(), screenWidth - edgeMargin * 2));
    }

    @SuppressWarnings("deprecation")
    private int[] screenSize() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Rect bounds = windowManager.getCurrentWindowMetrics().getBounds();
            return new int[] {bounds.width(), bounds.height()};
        }
        DisplayMetrics metrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getRealMetrics(metrics);
        return new int[] {metrics.widthPixels, metrics.heightPixels};
    }

    private void updateWindow(Entry entry) {
        if (!entry.view.isAttachedToWindow()) return;
        try {
            windowManager.updateViewLayout(entry.view, entry.params);
        } catch (RuntimeException ignored) {
        }
    }

    private void remove(String id) {
        Entry entry = entries.remove(id);
        if (entry != null) removeView(entry.view);
    }

    private void removeView(View view) {
        if (view == null || !view.isAttachedToWindow()) return;
        try {
            windowManager.removeViewImmediate(view);
        } catch (RuntimeException ignored) {
        }
    }

    private static String idFor(ReferenceModule module) {
        return "shortcut." + module.category.name().toLowerCase(Locale.ROOT) + "."
                + module.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static final class Entry {
        final String id;
        ReferenceModule module;
        final ModuleShortcutButtonView view;
        final WindowManager.LayoutParams params;
        boolean userPositioned;

        Entry(String id, ReferenceModule module, ModuleShortcutButtonView view,
              WindowManager.LayoutParams params, boolean userPositioned) {
            this.id = id;
            this.module = module;
            this.view = view;
            this.params = params;
            this.userPositioned = userPositioned;
        }
    }
}
