package com.fabric.air;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small, independent desktop windows for module shortcuts. Each window consumes touches only
 * inside its own button bounds, while the transparent HUD host remains non-touchable.
 */
final class ModuleShortcutOverlay {

    private static final String POSITION_X_PREFIX = "module_shortcut_x_";
    private static final String POSITION_Y_PREFIX = "module_shortcut_y_";
    private static final int BUTTON_HEIGHT_DP = 34;
    private static final int BUTTON_MIN_WIDTH_DP = 56;
    private static final int BUTTON_HORIZONTAL_PADDING_DP = 10;
    private static final int BUTTON_TEXT_SIZE_DP = 13;
    private static final int BUTTON_CORNER_RADIUS_DP = 8;
    private static final int SCREEN_GAP_DP = 18;

    private final Context context;
    private final WindowManager windowManager;
    private final ClickGuiState state;
    private final ClickGuiView clickGuiView;
    private final SharedPreferences preferences;
    private final Map<String, ShortcutWindow> windows = new LinkedHashMap<>();
    private final Paint labelMeasurePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    private boolean desktopVisible;

    ModuleShortcutOverlay(Context context, WindowManager windowManager, ClickGuiState state,
                          ClickGuiView clickGuiView) {
        this.context = context.getApplicationContext();
        this.windowManager = windowManager;
        this.state = state;
        this.clickGuiView = clickGuiView;
        preferences = this.context.getSharedPreferences(ClickGuiState.PREFS_NAME,
                Context.MODE_PRIVATE);
        labelMeasurePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    void setDesktopVisible(boolean visible) {
        if (desktopVisible == visible) {
            if (visible) {
                refresh();
            }
            return;
        }
        desktopVisible = visible;
        refresh();
    }

    /** Reconciles the visible windows with the persisted show-shortcut settings. */
    void refresh() {
        if (!desktopVisible) {
            removeAll();
            return;
        }

        List<ModuleItem> desired = collectVisibleModules();
        ArrayList<String> obsoleteIds = new ArrayList<>();
        for (String id : windows.keySet()) {
            if (!containsModule(desired, id)) {
                obsoleteIds.add(id);
            }
        }
        for (String id : obsoleteIds) {
            removeShortcut(id);
        }
        for (int index = 0; index < desired.size(); index++) {
            ModuleItem module = desired.get(index);
            ShortcutWindow entry = windows.get(module.id);
            if (entry == null) {
                addShortcut(module);
            } else {
                entry.view.invalidate();
            }
        }
    }

    void invalidateButtons() {
        for (ShortcutWindow entry : windows.values()) {
            entry.view.postInvalidateOnAnimation();
        }
    }

    void release() {
        desktopVisible = false;
        removeAll();
    }

    private List<ModuleItem> collectVisibleModules() {
        ArrayList<ModuleItem> visibleModules = new ArrayList<>();
        ModuleSettingsStore settingsStore = state.getModuleSettingsStore();
        for (ModuleItem module : state.getAllModules()) {
            ModuleSetting shortcutSetting = settingsStore.findSetting(module,
                    ModuleSettingsStore.SHORTCUT_VISIBILITY_KEY);
            if (shortcutSetting != null && shortcutSetting.getBooleanValue()) {
                visibleModules.add(module);
            }
        }
        return visibleModules;
    }

    private void addShortcut(ModuleItem module) {
        int buttonWidth = buttonWidthFor(module);
        int buttonHeight = dp(BUTTON_HEIGHT_DP);
        int fallbackX = defaultX(buttonWidth);
        int fallbackY = defaultY(buttonHeight);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                buttonWidth,
                buttonHeight,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = clamp(preferences.getInt(POSITION_X_PREFIX + module.id, fallbackX),
                screenGap(), maximumX(buttonWidth));
        params.y = clamp(preferences.getInt(POSITION_Y_PREFIX + module.id, fallbackY),
                screenGap(), maximumY(buttonHeight));

        ShortcutButtonView view = new ShortcutButtonView(context, module);
        ShortcutWindow entry = new ShortcutWindow(view, params);
        try {
            windowManager.addView(view, params);
            windows.put(module.id, entry);
        } catch (SecurityException | WindowManager.BadTokenException ignored) {
            // The service already checks overlay permission; this protects asynchronous teardown.
        }
    }

    private void removeAll() {
        ArrayList<String> ids = new ArrayList<>(windows.keySet());
        for (String id : ids) {
            removeShortcut(id);
        }
    }

    private void removeShortcut(String id) {
        ShortcutWindow entry = windows.remove(id);
        if (entry == null) {
            return;
        }
        entry.view.cancelInteraction();
        try {
            windowManager.removeViewImmediate(entry.view);
        } catch (IllegalArgumentException ignored) {
            // The system already detached this shortcut window.
        }
    }

    private void moveShortcut(ShortcutWindow entry, int targetX, int targetY) {
        // Clamp only to the usable screen bounds. No edge snapping or alignment is applied.
        entry.params.x = clamp(targetX, screenGap(), maximumX(entry.params.width));
        entry.params.y = clamp(targetY, screenGap(), maximumY(entry.params.height));
        try {
            windowManager.updateViewLayout(entry.view, entry.params);
        } catch (IllegalArgumentException ignored) {
            // The view was removed while this drag event was pending.
        }
    }

    private void persistPosition(ModuleItem module, WindowManager.LayoutParams params) {
        preferences.edit()
                .putInt(POSITION_X_PREFIX + module.id, params.x)
                .putInt(POSITION_Y_PREFIX + module.id, params.y)
                .apply();
    }

    private int buttonWidthFor(ModuleItem module) {
        labelMeasurePaint.setTextSize(dp(BUTTON_TEXT_SIZE_DP));
        int maximum = Math.max(1, screenWidth() - screenGap() * 2);
        int minimum = Math.min(dp(BUTTON_MIN_WIDTH_DP), maximum);
        int desired = Math.round(labelMeasurePaint.measureText(module.name))
                + dp(BUTTON_HORIZONTAL_PADDING_DP * 2);
        return clamp(desired, minimum, maximum);
    }

    private int defaultX(int buttonWidth) {
        return (screenWidth() - buttonWidth) / 2;
    }

    private int defaultY(int buttonHeight) {
        return (screenHeight() - buttonHeight) / 2;
    }

    private int maximumX(int buttonWidth) {
        return Math.max(screenGap(), screenWidth() - buttonWidth - screenGap());
    }

    private int maximumY(int buttonHeight) {
        return Math.max(screenGap(), screenHeight() - buttonHeight - screenGap());
    }

    private int screenWidth() {
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    private int screenHeight() {
        return context.getResources().getDisplayMetrics().heightPixels;
    }

    private int screenGap() {
        return dp(SCREEN_GAP_DP);
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private float dp(float value) {
        return value * context.getResources().getDisplayMetrics().density;
    }

    private static boolean containsModule(List<ModuleItem> modules, String id) {
        for (ModuleItem module : modules) {
            if (module.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private final class ShortcutButtonView extends View {

        private final ModuleItem module;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final int touchSlop;
        private final Runnable longPressRunnable = new Runnable() {
            @Override
            public void run() {
                if (pressed && tapEligible) {
                    dragging = true;
                    invalidate();
                }
            }
        };

        private boolean pressed;
        private boolean tapEligible;
        private boolean dragging;
        private float downRawX;
        private float downRawY;
        private int downWindowX;
        private int downWindowY;

        ShortcutButtonView(Context context, ModuleItem module) {
            super(context);
            this.module = module;
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextAlign(Paint.Align.CENTER);
            setContentDescription(module.name);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            ThemePalette palette = state.getThemeState().paletteAt(SystemClock.uptimeMillis());
            float width = getWidth();
            float height = getHeight();
            float radius = Math.min(dp(BUTTON_CORNER_RADIUS_DP), height * 0.5f);
            boolean enabled = module.isEnabled();

            fillPaint.setColor(enabled ? palette.accent : palette.cardBody);
            canvas.drawRoundRect(0f, 0f, width, height, radius, radius, fillPaint);
            fillPaint.setStyle(Paint.Style.STROKE);
            fillPaint.setStrokeWidth(Math.max(1f, dp(1)));
            fillPaint.setColor(withAlpha(enabled ? palette.categoryIndicator : palette.divider,
                    enabled ? 190 : 180));
            canvas.drawRoundRect(dp(0.5f), dp(0.5f), width - dp(0.5f), height - dp(0.5f),
                    radius, radius, fillPaint);
            fillPaint.setStyle(Paint.Style.FILL);

            textPaint.setColor(enabled ? palette.text : palette.mutedText);
            textPaint.setTextSize(dp(BUTTON_TEXT_SIZE_DP));
            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            float baseline = (height - metrics.bottom - metrics.top) * 0.5f;
            canvas.drawText(module.name, width * 0.5f, baseline, textPaint);
            if (pressed) {
                fillPaint.setColor(withAlpha(palette.pressOverlay, dragging ? 150 : 105));
                canvas.drawRoundRect(0f, 0f, width, height, radius, radius, fillPaint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                ShortcutWindow entry = windows.get(module.id);
                if (entry == null) {
                    return false;
                }
                pressed = true;
                tapEligible = true;
                dragging = false;
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                downWindowX = entry.params.x;
                downWindowY = entry.params.y;
                postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                invalidate();
                return true;
            }
            if (!pressed) {
                return false;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float deltaX = event.getRawX() - downRawX;
                float deltaY = event.getRawY() - downRawY;
                if (!dragging) {
                    if (deltaX * deltaX + deltaY * deltaY > touchSlop * touchSlop) {
                        tapEligible = false;
                        removeCallbacks(longPressRunnable);
                    }
                    return true;
                }
                ShortcutWindow entry = windows.get(module.id);
                if (entry != null) {
                    moveShortcut(entry, downWindowX + Math.round(deltaX),
                            downWindowY + Math.round(deltaY));
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                removeCallbacks(longPressRunnable);
                if (tapEligible && !dragging) {
                    performClick();
                    clickGuiView.toggleModuleFromShortcut(module);
                } else if (dragging) {
                    ShortcutWindow entry = windows.get(module.id);
                    if (entry != null) {
                        persistPosition(module, entry.params);
                    }
                }
                clearInteraction();
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                clearInteraction();
                return true;
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        void cancelInteraction() {
            clearInteraction();
        }

        private void clearInteraction() {
            removeCallbacks(longPressRunnable);
            pressed = false;
            tapEligible = false;
            dragging = false;
            invalidate();
        }

    }

    private static final class ShortcutWindow {
        final ShortcutButtonView view;
        final WindowManager.LayoutParams params;

        ShortcutWindow(ShortcutButtonView view, WindowManager.LayoutParams params) {
            this.view = view;
            this.params = params;
        }
    }
}
