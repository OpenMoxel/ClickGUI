package com.fabric.air;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.util.function.Consumer;

/**
 * A service-owned, transparent ClickGUI panel for the desktop overlay. On Android 12 and later,
 * the system compositor can blur the live content behind this window without capturing it.
 */
final class DesktopPanelOverlay {

    private enum InputMode {
        SEARCH,
        MODULE_SETTING_TEXT
    }

    /** The full-screen visual/HUD host never participates in desktop touch dispatch. */
    private static final int HUD_ONLY_FLAGS =
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    /** Only this compact window receives panel gestures; areas beyond it keep passing through. */
    private static final int PANEL_INPUT_FLAGS =
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
    /** Below Android 12's maximum obscuring opacity, so the visual host may pass touches through. */
    private static final float ANDROID_S_PASS_THROUGH_ALPHA = 0.79f;
    private static final float DESKTOP_BLUR_MIN_DP = 8f;
    private static final float DESKTOP_BLUR_MAX_DP = 34f;

    private final Context context;
    private final WindowManager windowManager;
    private final ClickGuiState state;
    private final DesktopPanelRoot root;
    private final DesktopPanelInputRoot panelInputRoot;
    private final PanelTouchRouter panelTouchRouter;
    private final EditText searchInput;
    private final ClickGuiView clickGuiView;
    private final MusicPlaybackController musicPlaybackController;
    private ModuleShortcutOverlay shortcutOverlay;
    private final Consumer<Boolean> crossWindowBlurEnabledListener = enabled -> {
        crossWindowBlurEnabled = Boolean.TRUE.equals(enabled);
        applyDesktopBlurIfVisible();
    };

    private WindowManager.LayoutParams layoutParams;
    private WindowManager.LayoutParams panelInputLayoutParams;
    private final Rect panelBounds = new Rect();
    private final Rect searchBounds = new Rect();
    private boolean attached;
    private boolean panelInputAttached;
    private boolean visible;
    private boolean panelTargetVisible;
    private boolean crossWindowBlurEnabled;
    private boolean crossWindowBlurListenerRegistered;
    private InputMode inputMode = InputMode.SEARCH;

    DesktopPanelOverlay(Context context, WindowManager windowManager) {
        this.context = context;
        this.windowManager = windowManager;
        state = new ClickGuiState(context.getSharedPreferences(
                ClickGuiState.PREFS_NAME, Context.MODE_PRIVATE));

        root = new DesktopPanelRoot(context);
        // TYPE_APPLICATION_OVERLAY is translucent; no backdrop is added here by design.
        root.setBackgroundColor(Color.TRANSPARENT);

        searchInput = createSearchInput();
        panelInputRoot = new DesktopPanelInputRoot(context);
        panelInputRoot.setBackgroundColor(Color.TRANSPARENT);
        panelInputRoot.setFocusableInTouchMode(true);
        panelInputRoot.addView(searchInput, new FrameLayout.LayoutParams(1, 1));
        panelTouchRouter = new PanelTouchRouter(context);
        // Keep the router above the invisible EditText so Canvas hit testing remains authoritative.
        panelInputRoot.addView(panelTouchRouter, fullScreenParams());

        clickGuiView = new ClickGuiView(context, state, new ClickGuiView.HostCallbacks() {
            @Override
            public void onRequestExit() {
                hide();
            }

            @Override
            public void onSearchBoundsChanged(Rect boundsInPixels) {
                updateSearchInputBounds(boundsInPixels);
            }

            @Override
            public void onPanelBoundsChanged(Rect boundsInPixels) {
                updatePanelInputBounds(boundsInPixels);
            }

            @Override
            public void onSearchRequested() {
                showSearchKeyboard();
            }

            @Override
            public void onSearchModeChanged(boolean musicSearch) {
                updateSearchInputMode(musicSearch);
            }

            @Override
            public void onSearchSessionEnded() {
                if (inputMode == InputMode.SEARCH) {
                    hideSearchKeyboard();
                    searchInput.clearFocus();
                }
            }

            @Override
            public void onClientIrcMessageSent() {
                clearClientIrcInput();
            }

            @Override
            public void onModuleSettingTextRequested(ModuleSetting setting) {
                showModuleSettingKeyboard(setting);
            }

            @Override
            public void onModuleSettingTextSessionEnded() {
                endModuleSettingInput();
            }

            @Override
            public void onBlurStateChanged(boolean enabled, float intensity) {
                applyDesktopBlur(enabled, intensity);
            }

            @Override
            public void onPanelVisibilityChanged(boolean panelVisible) {
                // Input is explicitly gated at the start of requestHide and after an open finishes.
            }

            @Override
            public void onPanelTransitionFinished(boolean panelVisible) {
                if (panelVisible) {
                    attachOrUpdatePanelInputWindow();
                } else {
                    completeHide();
                }
            }

            @Override
            public void onShortcutConfigurationChanged() {
                if (shortcutOverlay != null) {
                    shortcutOverlay.refresh();
                }
            }

            @Override
            public void onShortcutThemeChanged() {
                if (shortcutOverlay != null) {
                    shortcutOverlay.invalidateButtons();
                }
            }
        });
        // The desktop control remains a separate, draggable overlay window above this panel.
        clickGuiView.setDesktopOverlayButtonActive(true);
        clickGuiView.setHostVisible(false);
        clickGuiView.initializePanelVisibility(false);
        root.addView(clickGuiView, fullScreenParams());
        shortcutOverlay = new ModuleShortcutOverlay(context, windowManager, state, clickGuiView);
        musicPlaybackController = new MusicPlaybackController(context.getApplicationContext(),
                clickGuiView.getMusicPanel());

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {
                // No-op.
            }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                if (inputMode == InputMode.MODULE_SETTING_TEXT) {
                    clickGuiView.onModuleSettingTextChanged(value.toString());
                } else {
                    clickGuiView.onSearchTextChanged(value.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable value) {
                // No-op.
            }
        });
        searchInput.setOnEditorActionListener((view, actionId, event) ->
                actionId == EditorInfo.IME_ACTION_DONE
                        && clickGuiView.submitClientIrcMessage());
    }

    boolean attach() {
        if (attached) {
            return true;
        }
        layoutParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                HUD_ONLY_FLAGS,
                PixelFormat.TRANSLUCENT);
        layoutParams.gravity = Gravity.TOP | Gravity.START;
        applyVisualHostTouchTransparency();
        // The transparent host is visible by default so the persistent HUD shows on desktop
        // without requiring the floating button; the app's foreground activity hides it instead.
        root.setVisibility(View.VISIBLE);
        try {
            windowManager.addView(root, layoutParams);
            attached = true;
            registerCrossWindowBlurListener();
            clickGuiView.post(clickGuiView::refreshSearchBounds);
            return true;
        } catch (SecurityException | WindowManager.BadTokenException exception) {
            unregisterCrossWindowBlurListener();
            root.setVisibility(View.GONE);
            return false;
        }
    }

    void toggle(float buttonCenterX, float buttonCenterY) {
        if (!attach()) {
            return;
        }
        clickGuiView.setPanelTransitionOriginOnScreen(buttonCenterX, buttonCenterY);
        if (panelTargetVisible) {
            requestHide();
        } else {
            show();
        }
    }

    void hideForForegroundActivity() {
        hideCompletelyForForegroundActivity();
    }

    /** Shows the transparent HUD host without opening the interactive panel. */
    void showVisualHost() {
        if (!attached || panelTargetVisible || layoutParams == null) {
            return;
        }
        visible = false;
        layoutParams.flags = HUD_ONLY_FLAGS;
        applyVisualHostTouchTransparency();
        clearDesktopBlur();
        root.setVisibility(View.VISIBLE);
        try {
            windowManager.updateViewLayout(root, layoutParams);
        } catch (IllegalArgumentException ignored) {
            // The overlay was removed while the app was backgrounding.
        }
    }

    void destroy() {
        hideSearchKeyboard();
        endModuleSettingInput();
        removePanelInputWindow();
        clickGuiView.persistState();
        clickGuiView.setHostVisible(false);
        shortcutOverlay.release();
        musicPlaybackController.release();
        clickGuiView.release();
        unregisterCrossWindowBlurListener();
        clearDesktopBlur();
        if (attached) {
            try {
                windowManager.removeViewImmediate(root);
            } catch (IllegalArgumentException ignored) {
                // The system already detached this overlay window.
            }
        }
        attached = false;
        visible = false;
        panelTargetVisible = false;
    }

    private void show() {
        if (panelTargetVisible || !attached) {
            return;
        }
        panelTargetVisible = true;
        visible = true;
        configureVisiblePanelParams(state.getThemeState().isBlurEnabled(),
                state.getThemeState().getBlurIntensity());
        root.setVisibility(View.VISIBLE);
        try {
            windowManager.updateViewLayout(root, layoutParams);
            clickGuiView.setHostVisible(true);
            clickGuiView.setPanelVisibilityFromDesktopOverlay(true);
            // Shortcut visibility is controlled only by each module's persisted setting.
            shortcutOverlay.setDesktopVisible(true);
            clickGuiView.refreshSearchBounds();
        } catch (IllegalArgumentException exception) {
            panelTargetVisible = false;
            visible = false;
            removePanelInputWindow();
            root.setVisibility(View.GONE);
            layoutParams.flags = HUD_ONLY_FLAGS;
            clearDesktopBlur();
        }
    }

    private void hide() {
        requestHide();
    }

    private void requestHide() {
        if (!panelTargetVisible) {
            return;
        }
        panelTargetVisible = false;
        hideSearchKeyboard();
        removePanelInputWindow();
        clickGuiView.persistState();
        clickGuiView.setPanelVisibilityFromDesktopOverlay(false);
        shortcutOverlay.setDesktopVisible(true);
        searchInput.clearFocus();
        root.clearFocus();
        root.setVisibility(View.VISIBLE);
        // Restore Android 12 pass-through before waiting for the close animation callback.
        layoutParams.flags = HUD_ONLY_FLAGS;
        applyVisualHostTouchTransparency();
        try {
            windowManager.updateViewLayout(root, layoutParams);
        } catch (IllegalArgumentException ignored) {
            // The overlay was removed while the close transition was starting.
        }
    }

    private void completeHide() {
        if (panelTargetVisible) {
            return;
        }
        // The panel is gone, but the transparent host stays to render the desktop HUD.
        visible = false;
        layoutParams.flags = HUD_ONLY_FLAGS;
        applyVisualHostTouchTransparency();
        clearDesktopBlur();
        try {
            windowManager.updateViewLayout(root, layoutParams);
        } catch (IllegalArgumentException ignored) {
            // The service is being torn down and the window is already detached.
        }
    }

    private void hideCompletelyForForegroundActivity() {
        panelTargetVisible = false;
        hideSearchKeyboard();
        removePanelInputWindow();
        clickGuiView.persistState();
        clickGuiView.setPanelVisibilityImmediatelyFromDesktopOverlay(false);
        clickGuiView.setHostVisible(false);
        shortcutOverlay.setDesktopVisible(false);
        searchInput.clearFocus();
        root.clearFocus();
        root.setVisibility(View.GONE);
        layoutParams.flags = HUD_ONLY_FLAGS;
        applyVisualHostTouchTransparency();
        clearDesktopBlur();
        try {
            windowManager.updateViewLayout(root, layoutParams);
        } catch (IllegalArgumentException ignored) {
            // The service is being torn down and the window is already detached.
        }
        visible = false;
    }

    private void registerCrossWindowBlurListener() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || crossWindowBlurListenerRegistered) {
            return;
        }
        try {
            crossWindowBlurEnabled = windowManager.isCrossWindowBlurEnabled();
            windowManager.addCrossWindowBlurEnabledListener(
                    context.getMainExecutor(), crossWindowBlurEnabledListener);
            crossWindowBlurListenerRegistered = true;
        } catch (UnsupportedOperationException ignored) {
            // The system keeps the overlay transparent when cross-window blur is unavailable.
            crossWindowBlurEnabled = false;
        }
    }

    private void unregisterCrossWindowBlurListener() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !crossWindowBlurListenerRegistered) {
            return;
        }
        windowManager.removeCrossWindowBlurEnabledListener(crossWindowBlurEnabledListener);
        crossWindowBlurListenerRegistered = false;
        crossWindowBlurEnabled = false;
    }

    private void applyDesktopBlur(boolean enabled, float intensity) {
        if (!visible || layoutParams == null) {
            return;
        }
        configureVisiblePanelParams(enabled, intensity);
        try {
            windowManager.updateViewLayout(root, layoutParams);
        } catch (IllegalArgumentException ignored) {
            // The overlay was removed while a blur-state callback was in flight.
        }
    }

    private void applyDesktopBlurIfVisible() {
        applyDesktopBlur(state.getThemeState().isBlurEnabled(),
                state.getThemeState().getBlurIntensity());
    }

    private void configureVisiblePanelParams(boolean enabled, float intensity) {
        layoutParams.flags = HUD_ONLY_FLAGS;
        // Keep the opened ClickGUI at its original window opacity.
        layoutParams.alpha = 1f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && enabled && crossWindowBlurEnabled) {
            layoutParams.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            layoutParams.setBlurBehindRadius(desktopBlurRadiusPixels(intensity));
        } else {
            clearDesktopBlur();
        }
    }

    private void clearDesktopBlur() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && layoutParams != null) {
            layoutParams.setBlurBehindRadius(0);
        }
    }

    private void applyVisualHostTouchTransparency() {
        // Android 12 blocks touches that pass through an untrusted SAW overlay above this value.
        layoutParams.alpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? ANDROID_S_PASS_THROUGH_ALPHA : 1f;
    }

    private int desktopBlurRadiusPixels(float intensity) {
        float clampedIntensity = Math.max(0f, Math.min(1f, intensity));
        float radiusDp = DESKTOP_BLUR_MIN_DP
                + (DESKTOP_BLUR_MAX_DP - DESKTOP_BLUR_MIN_DP) * clampedIntensity;
        return Math.round(radiusDp * context.getResources().getDisplayMetrics().density);
    }

    private EditText createSearchInput() {
        EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setTextSize(1f);
        input.setTextColor(Color.TRANSPARENT);
        input.setHintTextColor(Color.TRANSPARENT);
        input.setHighlightColor(Color.TRANSPARENT);
        input.setBackground(null);
        input.setPadding(0, 0, 0, 0);
        input.setIncludeFontPadding(false);
        input.setCursorVisible(false);
        input.setMinHeight(0);
        input.setMinimumHeight(0);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setContentDescription("Search modules");
        return input;
    }

    private FrameLayout.LayoutParams fullScreenParams() {
        return new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
    }

    private void updateSearchInputBounds(Rect bounds) {
        searchBounds.set(bounds);
        int relativeLeft = Math.max(0, bounds.left - panelBounds.left);
        int relativeTop = Math.max(0, bounds.top - panelBounds.top);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Math.max(1, bounds.width()), Math.max(1, bounds.height()));
        params.leftMargin = relativeLeft;
        params.topMargin = relativeTop;
        searchInput.setLayoutParams(params);
    }

    private void updatePanelInputBounds(Rect bounds) {
        if (bounds.isEmpty()) {
            return;
        }
        panelBounds.set(bounds);
        if (!searchBounds.isEmpty()) {
            updateSearchInputBounds(searchBounds);
        }
        attachOrUpdatePanelInputWindow();
    }

    private void attachOrUpdatePanelInputWindow() {
        if (!visible || !panelTargetVisible || !clickGuiView.isPanelFullyVisible()
                || panelBounds.isEmpty()) {
            return;
        }
        int width = Math.max(1, panelBounds.width());
        if (panelInputLayoutParams == null) {
            panelInputLayoutParams = new WindowManager.LayoutParams(
                    width, Math.max(1, panelBounds.bottom),
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    PANEL_INPUT_FLAGS,
                    PixelFormat.TRANSLUCENT);
            panelInputLayoutParams.gravity = Gravity.TOP | Gravity.START;
        }
        // Extend the touchable window up to the screen top so the top tab bar remains
        // interactive within the panel's column.
        panelInputLayoutParams.width = width;
        panelInputLayoutParams.height = Math.max(1, panelBounds.bottom);
        panelInputLayoutParams.x = panelBounds.left;
        panelInputLayoutParams.y = 0;
        try {
            if (panelInputAttached) {
                windowManager.updateViewLayout(panelInputRoot, panelInputLayoutParams);
            } else {
                windowManager.addView(panelInputRoot, panelInputLayoutParams);
                panelInputAttached = true;
            }
            panelInputRoot.requestFocus();
        } catch (SecurityException | WindowManager.BadTokenException exception) {
            panelInputAttached = false;
        } catch (IllegalArgumentException exception) {
            panelInputAttached = false;
        }
    }

    private void removePanelInputWindow() {
        if (!panelInputAttached) {
            return;
        }
        panelInputRoot.clearFocus();
        try {
            windowManager.removeViewImmediate(panelInputRoot);
        } catch (IllegalArgumentException ignored) {
            // The system already detached the compact input window.
        }
        panelInputAttached = false;
    }

    private void showSearchKeyboard() {
        if (!visible) {
            return;
        }
        searchInput.requestFocus();
        searchInput.post(() -> {
            InputMethodManager manager = context.getSystemService(InputMethodManager.class);
            if (manager != null) {
                manager.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void hideSearchKeyboard() {
        InputMethodManager manager = context.getSystemService(InputMethodManager.class);
        if (manager != null) {
            manager.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
    }

    private void updateSearchInputMode(boolean musicSearch) {
        inputMode = InputMode.SEARCH;
        hideSearchKeyboard();
        searchInput.clearFocus();
        searchInput.setContentDescription(musicSearch ? "Search music" : "Search modules");
        if (searchInput.length() > 0) {
            searchInput.setText("");
        }
    }

    private void clearClientIrcInput() {
        if (searchInput.length() > 0) {
            searchInput.setText("");
        }
        searchInput.setSelection(0);
        showSearchKeyboard();
    }

    private void showModuleSettingKeyboard(ModuleSetting setting) {
        if (!visible || setting == null) {
            return;
        }
        inputMode = InputMode.MODULE_SETTING_TEXT;
        hideSearchKeyboard();
        searchInput.clearFocus();
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT
                | (setting.isSensitive() ? InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_TEXT_FLAG_CAP_SENTENCES));
        searchInput.setContentDescription(setting.getLabel());
        searchInput.setText(setting.getTextValue());
        searchInput.setSelection(searchInput.length());
        showSearchKeyboard();
    }

    private void endModuleSettingInput() {
        if (inputMode != InputMode.MODULE_SETTING_TEXT) {
            return;
        }
        hideSearchKeyboard();
        searchInput.clearFocus();
        inputMode = InputMode.SEARCH;
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        searchInput.setContentDescription("Search modules");
        String query = clickGuiView == null ? "" : clickGuiView.getState().getSearchQuery();
        searchInput.setText(query);
        searchInput.setSelection(searchInput.length());
    }

    private final class DesktopPanelRoot extends FrameLayout {

        DesktopPanelRoot(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_UP
                    && clickGuiView != null) {
                handlePanelBack();
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
    }

    private void handlePanelBack() {
        if (clickGuiView.handleBack()) {
            return;
        }
        hide();
    }

    /** Transparent compact window that forwards only panel-local gestures to the Canvas surface. */
    private final class PanelTouchRouter extends View {

        PanelTouchRouter(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent sourceEvent) {
            if (!visible || !panelTargetVisible || !clickGuiView.isPanelFullyVisible()
                    || !panelInputAttached || panelInputLayoutParams == null) {
                return false;
            }
            android.view.MotionEvent panelEvent = android.view.MotionEvent.obtain(sourceEvent);
            panelEvent.offsetLocation(panelInputLayoutParams.x, panelInputLayoutParams.y);
            boolean handled = clickGuiView.onTouchEvent(panelEvent);
            panelEvent.recycle();
            return handled;
        }
    }

    private final class DesktopPanelInputRoot extends FrameLayout {

        DesktopPanelInputRoot(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_UP) {
                handlePanelBack();
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
    }
}
