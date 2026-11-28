/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.content.Context;
import android.graphics.Color;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.tros.hack.data.DemoModuleRepository;
import com.tros.hack.data.StateStore;
import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.AdvancedThemeConfig;
import com.tros.hack.model.AdvancedThemeSetting;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.SettingModel;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiView extends FrameLayout {
    private final List<CategoryModel> categories = DemoModuleRepository.create();
    private final List<CategoryPanelView> panels = new ArrayList<>();
    private final StateStore stateStore;
    private Arraylist hud;
    private float scale;
    private int panelWidth;
    private Notification notifications;

    public ClickGuiView(Context context) {
        super(context);
        setBackgroundColor(Color.WHITE);
        setClipChildren(false);
        stateStore = new StateStore(context);
        stateStore.restore(categories);
        setOnLongClickListener(view -> {
            resetLayout();
            return true;
        });
        setLongClickable(true);
        post(this::buildInterface);
    }

    private void buildInterface() {
        removeAllViews();
        panels.clear();
        applyThemeFromModel();
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int availableWidth = getWidth() == 0 ? metrics.widthPixels : getWidth();
        int availableHeight = getHeight() == 0 ? metrics.heightPixels : getHeight();
        scale = ClickGuiDimensions.uiScale(availableWidth, availableHeight, metrics.density);
        panelWidth = ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.PANEL_WIDTH, scale);
        int top = ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.TOP_MARGIN, scale);
        int maxContentHeight = Math.max(ClickGuiDimensions.dp(getContext(), 180, scale),
                availableHeight - top - ClickGuiDimensions.dp(getContext(), 24, scale));

        for (int index = 0; index < categories.size(); index++) {
            CategoryModel category = categories.get(index);
            CategoryPanelView panel = new CategoryPanelView(getContext(), category, index, scale,
                    this, stateStore, new CategoryPanelView.Listener() {
                        @Override
                        public void onStateChanged() {
                            refreshHud();
                        }

                        @Override
                        public void onModuleChanged(ModuleModel module) {
                            refreshHud();
                            if (notifications != null) {
                                notifications.showModuleToggle(module.getName(), module.isEnabled());
                            }
                        }

                        @Override
                        public void onSettingsChanged(ModuleModel module) {
                            if ("Theme".equals(module.getName())) {
                                handleThemeSettingsChanged();
                            }
                        }
                    }, maxContentHeight);
            addView(panel, new FrameLayout.LayoutParams(panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT));
            float defaultX = defaultXRatio(index, availableWidth) * availableWidth;
            float defaultY = defaultYRatio(availableHeight) * availableHeight;
            panel.setX(clampX(stateStore.panelX(category.getKey(), defaultX / availableWidth)
                    * availableWidth, availableWidth));
            panel.setY(clampY(stateStore.panelY(category.getKey(), defaultY / availableHeight)
                    * availableHeight, availableHeight));
            panels.add(panel);
        }

        hud = new Arraylist(getContext(), categories, scale);
        FrameLayout.LayoutParams hudParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        hudParams.topMargin = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.HUD_TOP_MARGIN, scale);
        hudParams.rightMargin = ClickGuiDimensions.dp(
                getContext(), ClickGuiDimensions.HUD_RIGHT_MARGIN, scale);
        addView(hud, hudParams);

        notifications = new Notification(getContext(), scale);
        FrameLayout.LayoutParams notificationParams = new FrameLayout.LayoutParams(
                ClickGuiDimensions.dp(getContext(), Notification.WIDTH, scale),
                ClickGuiDimensions.dp(getContext(), Notification.HEIGHT
                        * Notification.MAX_NOTIFICATIONS
                        + Notification.GAP
                        * (Notification.MAX_NOTIFICATIONS - 1), scale),
                Gravity.BOTTOM | Gravity.END);
        notificationParams.rightMargin = ClickGuiDimensions.dp(getContext(),
                Notification.RIGHT_MARGIN, scale);
        notificationParams.bottomMargin = ClickGuiDimensions.dp(getContext(),
                Notification.BOTTOM_MARGIN, scale);
        addView(notifications, notificationParams);
        notifications.bringToFront();
    }

    private float defaultXRatio(int index, int availableWidth) {
        return ClickGuiDimensions.panelXRatio(index, availableWidth);
    }

    private float defaultYRatio(int availableHeight) {
        return ClickGuiDimensions.topRatio(availableHeight);
    }

    public void resetLayout() {
        stateStore.resetLayout();
        for (CategoryModel category : categories) {
            String key = category.getKey();
            category.setExpanded(true);
        }
        buildInterface();
        Toast.makeText(getContext(), "Layout reset", Toast.LENGTH_SHORT).show();
    }

    private void refreshHud() {
        if (hud != null) {
            hud.notifyModuleToggled();
            hud.bringToFront();
        }
    }

    private float clampX(float value, int width) {
        int edge = ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.HEADER_HEIGHT, scale);
        return Math.max(-panelWidth + edge, Math.min(width - edge, value));
    }

    private float clampY(float value, int height) {
        int edge = ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.HEADER_HEIGHT, scale);
        return Math.max(0, Math.min(height - edge, value));
    }

    private void applyThemeFromModel() {
        String preset = PanelTheme.getActivePreset();
        AdvancedThemeConfig advanced = AdvancedThemeConfig.defaults();
        for (CategoryModel category : categories) {
            if (!"misc".equals(category.getKey())) continue;
            for (ModuleModel module : category.getModules()) {
                if (!"Theme".equals(module.getName())) continue;
                for (SettingModel setting : module.getSettings()) {
                    if (setting instanceof ModeSetting && "preset".equals(setting.getKey())) {
                        preset = ((ModeSetting) setting).getValue();
                    } else if (setting instanceof AdvancedThemeSetting) {
                        advanced = ((AdvancedThemeSetting) setting).snapshot();
                    }
                }
            }
        }
        PanelTheme.setActivePreset(preset);
        PanelTheme.setAdvancedConfig(advanced);
    }

    private void handleThemeSettingsChanged() {
        String previousPreset = PanelTheme.getActivePreset();
        AdvancedThemeConfig previousConfig = PanelTheme.getAdvancedConfig();
        applyThemeFromModel();
        AdvancedThemeConfig currentConfig = PanelTheme.getAdvancedConfig();
        boolean rendererChanged = previousConfig.isEnabled() != currentConfig.isEnabled()
                || !previousPreset.equals(PanelTheme.getActivePreset());
        if (rendererChanged) post(this::buildInterface);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ThemeAnimationController.get().setHostActive(getVisibility() == VISIBLE);
    }

    @Override
    protected void onDetachedFromWindow() {
        ThemeAnimationController.get().setHostActive(false);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (changedView == this && isAttachedToWindow()) {
            ThemeAnimationController.get().setHostActive(
                    visibility == VISIBLE && getWindowVisibility() == VISIBLE);
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (isAttachedToWindow()) {
            ThemeAnimationController.get().setHostActive(
                    visibility == VISIBLE && getVisibility() == VISIBLE);
        }
    }
}
