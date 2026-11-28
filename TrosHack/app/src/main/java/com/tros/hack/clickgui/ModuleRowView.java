/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.SettingModel;
import com.tros.hack.util.AnimationUtils;
import com.tros.hack.util.GradientDrawableFactory;
import com.tros.hack.util.UiUtils;

public class ModuleRowView extends LinearLayout implements ThemeAnimationController.Listener {
    public interface Listener {
        void onModuleChanged(ModuleModel module);
        void onSettingsChanged(ModuleModel module);
    }

    private final ModuleModel module;
    private final float scale;
    private final Listener listener;
    private final PanelTheme theme;
    private final View gradientHost;
    private final LinearLayout header;
    private final LinearLayout settings;
    private final TextView name;
    private final ChevronView arrow;
    private int activeColor;
    private int currentColor;

    public ModuleRowView(Context context, ModuleModel module, float scale,
                         PanelTheme theme, View gradientHost, Listener listener) {
        super(context);
        this.module = module;
        this.scale = scale;
        this.theme = theme;
        this.gradientHost = gradientHost;
        this.listener = listener;
        setOrientation(VERTICAL);

        header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        name = text(module.getName(), ClickGuiDimensions.MODULE_TEXT_SIZE,
                module.isEnabled() ? Color.WHITE : 0xFF9C9C9C);
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setPadding(dp(ClickGuiDimensions.MODULE_PADDING_HORIZONTAL), 0, dp(3), 0);
        header.addView(name, new LayoutParams(0, rowHeight(), 1f));

        arrow = new ChevronView(context, scale);
        arrow.setExpanded(module.hasSettings() && module.isSettingsExpanded());
        arrow.setColor(module.isEnabled() ? Color.WHITE : 0xFF9C9C9C);
        header.addView(arrow, new LayoutParams(dp(ClickGuiDimensions.ARROW_TOUCH_WIDTH), rowHeight()));
        addView(header);

        settings = new LinearLayout(context);
        settings.setOrientation(VERTICAL);
        settings.setPadding(dp(ClickGuiDimensions.SETTING_PADDING_HORIZONTAL),
                dp(ClickGuiDimensions.SETTING_PADDING_TOP),
                dp(ClickGuiDimensions.SETTING_PADDING_HORIZONTAL),
                dp(ClickGuiDimensions.SETTING_PADDING_BOTTOM));
        // The reference secondary menu is a flush charcoal tray. Cyan outlines belong to the
        // individual controls (dropdowns and option groups), never to the whole settings block.
        if (theme.isAdvanced()) {
            settings.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.BODY,
                    theme.settingSurface(), dp(ClickGuiDimensions.SETTING_RADIUS),
                    getResources().getDisplayMetrics().density));
        } else {
            settings.setBackground(GradientDrawableFactory.solid(theme.settingSurface(),
                    dp(ClickGuiDimensions.SETTING_RADIUS), 0, Color.TRANSPARENT));
        }
        SettingViewFactory factory = new SettingViewFactory(context, scale, theme, module, () -> {
            listener.onSettingsChanged(module);
        });
        for (SettingModel setting : module.getSettings()) {
            View settingView = factory.create(setting);
            settings.addView(settingView, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        settings.setVisibility(module.isSettingsExpanded() && module.hasSettings() ? VISIBLE : GONE);
        addView(settings);

        activeColor = theme.frameColorAt(0.5f);
        currentColor = module.isEnabled() ? activeColor : theme.panelSurface();
        header.setBackground(new ColorDrawable(currentColor));
        gradientHost.addOnLayoutChangeListener((view, left, top, right, bottom,
                                                oldLeft, oldTop, oldRight, oldBottom) ->
                refreshActiveColor());
        header.addOnLayoutChangeListener((view, left, top, right, bottom,
                                          oldLeft, oldTop, oldRight, oldBottom) ->
                refreshActiveColor());
        name.setOnClickListener(view -> toggleEnabled());
        arrow.setOnClickListener(view -> toggleSettings());
        if (!module.hasSettings()) header.setOnClickListener(view -> toggleEnabled());
    }

    private void toggleEnabled() {
        module.setEnabled(!module.isEnabled());
        refreshActiveColor();
        int target = module.isEnabled() ? activeColor : theme.panelSurface();
        name.setTextColor(module.isEnabled() ? Color.WHITE : 0xFF9C9C9C);
        arrow.setColor(module.isEnabled() ? Color.WHITE : 0xFF9C9C9C);
        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(), currentColor, target);
        animator.setDuration(160);
        animator.addUpdateListener(value -> {
            currentColor = (int) value.getAnimatedValue();
            header.setBackground(new ColorDrawable(currentColor));
        });
        animator.start();
        listener.onModuleChanged(module);
    }

    private void refreshActiveColor() {
        if (theme.isAdvanced()) {
            activeColor = theme.frameColorAt(0.5f);
            if (module.isEnabled()) {
                currentColor = activeColor;
                header.setBackground(new ColorDrawable(currentColor));
            }
            return;
        }
        if (gradientHost.getHeight() == 0 || header.getHeight() == 0) return;
        int[] hostLocation = new int[2];
        int[] headerLocation = new int[2];
        gradientHost.getLocationInWindow(hostLocation);
        header.getLocationInWindow(headerLocation);
        float center = headerLocation[1] - hostLocation[1] + header.getHeight() / 2f;
        activeColor = theme.frameColorAt(center / gradientHost.getHeight());
        if (module.isEnabled()) {
            currentColor = activeColor;
            header.setBackground(new ColorDrawable(currentColor));
        }
    }

    private void toggleSettings() {
        if (!module.hasSettings()) return;
        module.setSettingsExpanded(!module.isSettingsExpanded());
        arrow.setExpanded(module.isSettingsExpanded());
        if (module.isSettingsExpanded()) AnimationUtils.show(settings);
        else AnimationUtils.hide(settings);
        listener.onSettingsChanged(module);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (theme.isAdvanced()) ThemeAnimationController.get().addListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (theme.isAdvanced()) ThemeAnimationController.get().removeListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    public void onThemeAnimationFrame() {
        if (module.isEnabled()) refreshActiveColor();
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(size * scale);
        view.setTypeface(UiUtils.font(getContext(), Typeface.NORMAL));
        view.setIncludeFontPadding(false);
        return view;
    }

    private int rowHeight() {
        return dp(ClickGuiDimensions.MODULE_ROW_HEIGHT);
    }

    private int dp(float value) {
        return UiUtils.dp(getContext(), value * scale);
    }
}
