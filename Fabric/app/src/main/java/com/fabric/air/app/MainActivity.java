package com.fabric.air;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/** Hosts the app-owned background, Canvas GUI, and an invisible native text-input bridge. */
public class MainActivity extends AppCompatActivity {

    private enum InputMode {
        SEARCH,
        MODULE_SETTING_TEXT
    }

    private DemoBackdropView backdropView;
    private ClickGuiView clickGuiView;
    private MusicPlaybackController musicPlaybackController;
    private EditText searchInput;
    private boolean overlayPermissionRequestLaunched;
    private InputMode inputMode = InputMode.SEARCH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        FrameLayout root = findViewById(R.id.click_gui_root);
        ClickGuiState state = new ClickGuiState(getSharedPreferences(ClickGuiState.PREFS_NAME, MODE_PRIVATE));
        backdropView = new DemoBackdropView(this);
        backdropView.setBlurState(state.getThemeState().isBlurEnabled(), state.getThemeState().getBlurIntensity());
        root.addView(backdropView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        searchInput = createSearchInput();
        root.addView(searchInput, new FrameLayout.LayoutParams(1, 1));

        clickGuiView = new ClickGuiView(this, state, new ClickGuiView.HostCallbacks() {
            @Override
            public void onRequestExit() {
                MainActivity.this.finish();
            }

            @Override
            public void onSearchBoundsChanged(Rect boundsInPixels) {
                updateSearchInputBounds(boundsInPixels);
            }

            @Override
            public void onPanelBoundsChanged(Rect boundsInPixels) {
                // The in-app host already owns the complete application window.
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
                if (searchInput == null) {
                    return;
                }
                searchInput.setText("");
                searchInput.setSelection(0);
                showSearchKeyboard();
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
                backdropView.setBlurState(enabled, intensity);
            }

            @Override
            public void onPanelVisibilityChanged(boolean visible) {
                if (!visible) {
                    hideSearchKeyboard();
                    endModuleSettingInput();
                }
                searchInput.clearFocus();
                searchInput.setVisibility(visible ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onPanelTransitionFinished(boolean visible) {
                // Input visibility follows the target state immediately; no window cleanup is needed.
            }

            @Override
            public void onShortcutConfigurationChanged() {
                // Desktop-only shortcut windows are not attached while the Activity is visible.
            }

            @Override
            public void onShortcutThemeChanged() {
                // Desktop-only shortcut windows are not attached while the Activity is visible.
            }
        });
        root.addView(clickGuiView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        musicPlaybackController = new MusicPlaybackController(getApplicationContext(),
                clickGuiView.getMusicPanel());
        clickGuiView.post(clickGuiView::refreshSearchBounds);

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets safeInsets = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            clickGuiView.setSafeInsets(safeInsets.left, safeInsets.top, safeInsets.right, safeInsets.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
        hideSystemBars();
    }

    @Override
    protected void onResume() {
        super.onResume();
        clickGuiView.setHostVisible(true);
        DesktopOverlayCoordinator.attach(this);
        ensureDesktopOverlayService();
    }

    @Override
    protected void onPause() {
        clickGuiView.setHostVisible(false);
        DesktopOverlayCoordinator.detach(this);
        clickGuiView.persistState();
        // Hand the persistent HUD over to the desktop overlay while backgrounded.
        if (Settings.canDrawOverlays(this)) {
            DesktopOverlayService.startForBackground(this);
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (musicPlaybackController != null) {
            musicPlaybackController.release();
        }
        if (clickGuiView != null) {
            clickGuiView.release();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (!clickGuiView.handleBack()) {
            super.onBackPressed();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    private EditText createSearchInput() {
        EditText input = new EditText(this);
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
        input.setOnEditorActionListener((view, actionId, event) ->
                actionId == EditorInfo.IME_ACTION_DONE
                        && clickGuiView != null
                        && clickGuiView.submitClientIrcMessage());
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {
                // No-op.
            }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                if (clickGuiView != null) {
                    if (inputMode == InputMode.MODULE_SETTING_TEXT) {
                        clickGuiView.onModuleSettingTextChanged(value.toString());
                    } else {
                        clickGuiView.onSearchTextChanged(value.toString());
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable value) {
                // No-op.
            }
        });
        return input;
    }

    private void updateSearchInputBounds(@NonNull Rect bounds) {
        if (searchInput == null) {
            return;
        }
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Math.max(1, bounds.width()), Math.max(1, bounds.height()));
        params.leftMargin = bounds.left;
        params.topMargin = bounds.top;
        searchInput.setLayoutParams(params);
    }

    private void showSearchKeyboard() {
        if (searchInput.getVisibility() != View.VISIBLE) {
            return;
        }
        searchInput.requestFocus();
        searchInput.post(() -> {
            InputMethodManager manager = getSystemService(InputMethodManager.class);
            if (manager != null) {
                manager.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void hideSearchKeyboard() {
        InputMethodManager manager = getSystemService(InputMethodManager.class);
        if (manager != null) {
            manager.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
    }

    private void updateSearchInputMode(boolean musicSearch) {
        if (searchInput == null) {
            return;
        }
        inputMode = InputMode.SEARCH;
        hideSearchKeyboard();
        searchInput.clearFocus();
        searchInput.setContentDescription(musicSearch ? "Search music" : "Search modules");
        if (searchInput.length() > 0) {
            searchInput.setText("");
        }
    }

    private void showModuleSettingKeyboard(ModuleSetting setting) {
        if (searchInput == null || setting == null) {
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
        if (searchInput == null || inputMode != InputMode.MODULE_SETTING_TEXT) {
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

    void onDesktopOverlayButtonTapped(float buttonCenterX, float buttonCenterY) {
        clickGuiView.setPanelTransitionOriginOnScreen(buttonCenterX, buttonCenterY);
        clickGuiView.togglePanelFromDesktopOverlay();
    }

    private void ensureDesktopOverlayService() {
        boolean overlayAllowed = Settings.canDrawOverlays(this);
        clickGuiView.setDesktopOverlayButtonActive(overlayAllowed);
        if (overlayAllowed) {
            DesktopOverlayService.startForForegroundActivity(this);
            return;
        }
        if (overlayPermissionRequestLaunched) {
            return;
        }
        overlayPermissionRequestLaunched = true;
        Intent permissionIntent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivity(permissionIntent);
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }
}
