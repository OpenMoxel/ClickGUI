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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tros.hack.data.StateStore;
import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.util.AnimationUtils;
import com.tros.hack.util.GradientDrawableFactory;
import com.tros.hack.util.UiUtils;

public class CategoryPanelView extends LinearLayout {
    public interface Listener {
        void onStateChanged();
        void onModuleChanged(ModuleModel module);
        void onSettingsChanged(ModuleModel module);
    }

    private final CategoryModel category;
    private final StateStore stateStore;
    private final MaxHeightScrollView scrollView;

    public CategoryPanelView(Context context, CategoryModel category, int categoryIndex,
                             float scale, ViewGroup dragBounds, StateStore stateStore,
                             Listener listener, int maxContentHeight) {
        super(context);
        this.category = category;
        this.stateStore = stateStore;
        PanelTheme theme = PanelTheme.forCategory(categoryIndex);
        setOrientation(VERTICAL);
        int radius = ClickGuiDimensions.dp(context, ClickGuiDimensions.OUTER_RADIUS, scale);
        int shellInset = ClickGuiDimensions.dp(
                context, ClickGuiDimensions.SHELL_INSET_HORIZONTAL, scale);
        int shellBottom = ClickGuiDimensions.dp(
                context, ClickGuiDimensions.SHELL_INSET_BOTTOM, scale);
        int innerRadius = ClickGuiDimensions.dp(context, ClickGuiDimensions.INNER_RADIUS, scale);
        setPadding(shellInset, 0, shellInset, shellBottom);
        float density = getResources().getDisplayMetrics().density;
        if (theme.isAdvanced()) {
            setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.OUTLINE,
                    theme.controlSurface(), radius, density));
            setClipToOutline(false);
        } else {
            setBackground(GradientDrawableFactory.gradient(theme.frameGradient(), radius,
                    GradientDrawable.Orientation.TOP_BOTTOM));
            setClipToOutline(true);
        }
        setElevation(ClickGuiDimensions.dp(context, 1f, scale));

        TextView header = new TextView(context);
        header.setText(displayTitle(category));
        header.setTextColor(Color.WHITE);
        header.setTextSize(ClickGuiDimensions.sp(ClickGuiDimensions.HEADER_TEXT_SIZE, scale));
        header.setTypeface(UiUtils.font(context, Typeface.NORMAL));
        header.setGravity(Gravity.CENTER);
        header.setIncludeFontPadding(false);
        if (theme.isAdvanced()) {
            header.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.HEADER,
                    theme.controlSurface(), radius, density));
        }
        addView(header, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ClickGuiDimensions.dp(context, ClickGuiDimensions.HEADER_HEIGHT, scale)));

        LinearLayout moduleContainer = new LinearLayout(context);
        moduleContainer.setOrientation(VERTICAL);
        int moduleCount = category.getModules().size();
        for (int moduleIndex = 0; moduleIndex < moduleCount; moduleIndex++) {
            ModuleModel module = category.getModules().get(moduleIndex);
            moduleContainer.addView(new ModuleRowView(context, module, scale, theme, this,
                    new ModuleRowView.Listener() {
                        @Override
                        public void onModuleChanged(ModuleModel changed) {
                            stateStore.saveModule(changed);
                            listener.onStateChanged();
                            listener.onModuleChanged(changed);
                        }

                        @Override
                        public void onSettingsChanged(ModuleModel changed) {
                            stateStore.saveModule(changed);
                            listener.onStateChanged();
                            listener.onSettingsChanged(changed);
                        }
                    }), new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        scrollView = new MaxHeightScrollView(context, maxContentHeight);
        scrollView.setClipToOutline(true);
        if (theme.isAdvanced()) {
            scrollView.setBackground(new CustomThemeDrawable(CustomThemeDrawable.Layer.BODY,
                    theme.controlSurface(), innerRadius, density));
        } else {
            scrollView.setBackground(GradientDrawableFactory.solid(theme.panelSurface(), innerRadius,
                    0, Color.TRANSPARENT));
        }
        scrollView.addView(moduleContainer);
        scrollView.setVisibility(category.isExpanded() ? VISIBLE : GONE);
        addView(scrollView, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        header.setOnTouchListener(new DragTouchListener(this, dragBounds,
                new DragTouchListener.Callback() {
                    @Override
                    public void onDragFinished() {
                        savePosition();
                    }

                    @Override
                    public void onHeaderClicked() {
                        category.setExpanded(!category.isExpanded());
                        if (category.isExpanded()) AnimationUtils.show(scrollView);
                        else AnimationUtils.hide(scrollView);
                        savePosition();
                    }
                }));
    }

    public CategoryModel getCategory() {
        return category;
    }

    private String displayTitle(CategoryModel model) {
        return model.getName();
    }

    public void savePosition() {
        float xRatio = getParentWidth() == 0 ? 0 : getX() / getParentWidth();
        float yRatio = getParentHeight() == 0 ? 0 : getY() / getParentHeight();
        stateStore.savePanel(category.getKey(), category.isExpanded(), xRatio, yRatio);
    }

    private float getParentWidth() {
        return getParent() instanceof ViewGroup ? ((ViewGroup) getParent()).getWidth() : 0;
    }

    private float getParentHeight() {
        return getParent() instanceof ViewGroup ? ((ViewGroup) getParent()).getHeight() : 0;
    }
}
