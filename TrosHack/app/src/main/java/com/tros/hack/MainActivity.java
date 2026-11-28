/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack;

import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.tros.hack.clickgui.ClickGuiView;
import com.tros.hack.clickgui.FloatingClickGuiButton;
import com.tros.hack.util.UiUtils;

public class MainActivity extends AppCompatActivity {
    private ClickGuiView clickGui;
    private FloatingClickGuiButton floatingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        enterImmersiveMode();
        setContentView(buildContent());
    }

    private View buildContent() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);

        clickGui = new ClickGuiView(this);
        root.addView(clickGui, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        // The Click GUI always starts closed; only the floating button can open it.
        clickGui.setVisibility(View.GONE);

        int buttonSize = UiUtils.dp(this, FloatingClickGuiButton.SIZE_DP);
        floatingButton = new FloatingClickGuiButton(this);
        floatingButton.setClickGuiVisible(false);
        floatingButton.setOnClickListener(view -> toggleClickGui());
        root.addView(floatingButton, new FrameLayout.LayoutParams(buttonSize, buttonSize));
        positionFloatingButton(root, buttonSize);
        return root;
    }

    private void positionFloatingButton(FrameLayout root, int buttonSize) {
        final int margin = UiUtils.dp(this, 24f);
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (view.getWidth() <= 0 || view.getHeight() <= 0) return;
                view.removeOnLayoutChangeListener(this);
                float x = view.getWidth() - buttonSize - margin;
                float y = (view.getHeight() - buttonSize) / 2f;
                floatingButton.setX(Math.max(0f, Math.min(view.getWidth() - buttonSize, x)));
                floatingButton.setY(Math.max(0f, Math.min(view.getHeight() - buttonSize, y)));
            }
        });
    }

    private void toggleClickGui() {
        boolean open = clickGui.getVisibility() != View.VISIBLE;
        clickGui.setVisibility(open ? View.VISIBLE : View.GONE);
        floatingButton.setClickGuiVisible(clickGui.getVisibility() == View.VISIBLE);
        floatingButton.bringToFront();
    }

    @Override
    protected void onResume() {
        super.onResume();
        enterImmersiveMode();
    }

    @Override
    protected void onDestroy() {
        if (floatingButton != null) floatingButton.cancelPendingGesture();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterImmersiveMode();
    }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}
