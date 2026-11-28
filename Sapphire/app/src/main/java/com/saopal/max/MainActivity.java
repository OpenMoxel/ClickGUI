/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.saopal.max.ui.ClickGuiFloatingButton;
import com.saopal.max.ui.epsilon.gui.panel.EpsilonPanelView;

/** reference Java 自绘 UI 的 Android 全屏宿主。 */
public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATIONS = 120;

    private FrameLayout clickGuiHost;
    private EpsilonPanelView panelView;
    private ClickGuiFloatingButton floatingButton;
    private boolean overlayPermissionLaunched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureReferenceWindow();
        initializeClickGuiHost();
        showPanel();
        UiSessionReset.onFreshActivity(this, panelView, savedInstanceState);
        initializeFloatingButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Settings.canDrawOverlays(this)) {
            startSystemOverlay();
        } else {
            ensureSystemOverlay();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    private void initializeClickGuiHost() {
        clickGuiHost = new FrameLayout(this);
        clickGuiHost.setBackgroundResource(R.color.trans_background);
        setContentView(clickGuiHost);
    }

    private void initializeFloatingButton() {
        floatingButton = new ClickGuiFloatingButton(this);
        floatingButton.setToggleListener(this::togglePanel);
        floatingButton.attachTo(clickGuiHost);
    }

    private void showPanel() {
        if (panelView == null) {
            panelView = new EpsilonPanelView(this);
            clickGuiHost.addView(panelView, 0, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        }
        panelView.setVisibility(View.VISIBLE);
        hideSystemBars();
    }

    private void hidePanel() {
        if (panelView != null) {
            panelView.setVisibility(View.GONE);
        }
    }

    private void togglePanel() {
        if (panelView == null || panelView.getVisibility() != View.VISIBLE) {
            showPanel();
        } else {
            hidePanel();
        }
        floatingButton.bringToFront();
    }

    private void configureReferenceWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.getAttributes().layoutInDisplayCutoutMode =
                android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
    }

    private void ensureSystemOverlay() {
        if (Settings.canDrawOverlays(this)) {
            startSystemOverlay();
            return;
        }
        if (overlayPermissionLaunched) return;
        overlayPermissionLaunched = true;
        Toast.makeText(this, R.string.overlay_permission_required, Toast.LENGTH_LONG).show();
        Intent permissionIntent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        try {
            startActivity(permissionIntent);
        } catch (ActivityNotFoundException ignored) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void startSystemOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATIONS);
        }
        ContextCompat.startForegroundService(this,
                new Intent(this, ClickGuiOverlayService.class));
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getDecorView().getWindowInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }
}
