/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.gui.panel;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.Selection;
import android.text.Spanned;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputConnection;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.saopal.max.ui.epsilon.gui.UiRect;
import com.saopal.max.ui.epsilon.gui.animation.Animation;
import com.saopal.max.ui.epsilon.gui.color.ColorPickerState;
import com.saopal.max.ui.epsilon.gui.render.CanvasUiRenderer;
import com.saopal.max.ui.epsilon.gui.theme.MD3Theme;
import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;
import com.saopal.max.ui.epsilon.model.ReferenceSetting;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** reference PanelScreen、CategoryRailPanel、ModuleListPanel 和 ModuleDetailPanel 的 Canvas 端口。 */
public final class EpsilonPanelView extends View {
    private static final float CATEGORY_ITEM_HEIGHT = 34.0f;
    private static final float CATEGORY_ITEM_SPACING = 38.0f;
    private static final float CATEGORY_START_Y = 40.0f;
    private static final float MODULE_ROW_HEIGHT = 34.0f;
    private static final float SETTING_ROW_HEIGHT = 28.0f;
    private static final float ENUM_BUTTON_HEIGHT = 18.0f;
    private static final float ENUM_GRID_GAP = 3.0f;
    private static final float COLOR_PICKER_HEIGHT = 48.0f;
    private static final float COLOR_HUE_HEIGHT = 6.0f;
    private static final float COLOR_PICKER_TO_HUE_GAP = 3.0f;
    private static final float COLOR_HUE_TO_CHANNEL_GAP = 6.0f;
    private static final float COLOR_CHANNEL_ROW_HEIGHT = 15.0f;
    private static final float COLOR_CHANNEL_GAP = 2.0f;
    private static final float COLOR_CHANNEL_LABEL_WIDTH = 8.0f;
    private static final float COLOR_CHANNEL_BOX_WIDTH = 24.0f;
    private static final float COLOR_CHANNEL_BOX_HEIGHT = 12.0f;
    private static final float COLOR_CHANNEL_TRACK_HEIGHT = 4.0f;
    private static final float COLOR_BOTTOM_PADDING = 2.0f;

    private final CanvasUiRenderer renderer;
    private final ReferenceCatalog catalog;
    private final boolean overlayMode;
    private final Animation railAnimation = new Animation(Animation.Easing.EASE_OUT_CUBIC, 240L, 0.0f);
    private final Animation railContentAnimation = new Animation(Animation.Easing.EASE_OUT_CUBIC, 180L, 0.0f);
    private final Map<ReferenceModule, Animation> toggleAnimations = new IdentityHashMap<>();
    private final Map<ReferenceSetting, Animation> settingToggleAnimations =
            new IdentityHashMap<>();
    private final Map<ReferenceSetting, Animation> colorExpandAnimations =
            new IdentityHashMap<>();
    private final Map<ReferenceSetting, ColorPickerState> colorPickerStates =
            new IdentityHashMap<>();

    private float renderScale = 1.0f;
    private float virtualWidth;
    private float virtualHeight;
    private int safeInsetLeft;
    private int safeInsetTop;
    private int safeInsetRight;
    private int safeInsetBottom;
    private float pointerX = -1.0f;
    private float pointerY = -1.0f;
    private float downX;
    private float downY;
    private float lastY;
    private boolean moved;
    private boolean sidebarExpanded;
    private boolean clientSettingMode;
    private int clientTab;
    private ReferenceCatalog.Category selectedCategory = ReferenceCatalog.Category.COMBAT;
    private ReferenceModule selectedModule;
    private String searchQuery = "";
    private final Editable searchInput = new SpannableStringBuilder();
    private final TextWatcher searchInputWatcher = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }

        @Override
        public void afterTextChanged(Editable text) {
            if (searchInputActive) applySearchQuery(text.toString());
        }
    };
    private boolean searchInputActive;
    private float moduleScroll;
    private float detailScroll;
    private float clientScroll;
    private final boolean[] clientGroupsExpanded = new boolean[4];
    private TouchArea pressedArea = TouchArea.NONE;
    private ReferenceSetting draggedSlider;
    private float draggedSliderTrackX;
    private float draggedSliderTrackWidth;
    private ReferenceSetting draggedColor;
    private ColorDragTarget colorDragTarget = ColorDragTarget.NONE;
    private PanelLayout.Layout layout;
    private AlertDialog editorDialog;

    public EpsilonPanelView(Context context) {
        this(context, null, false);
    }

    public EpsilonPanelView(Context context, boolean overlayMode) {
        this(context, null, overlayMode);
    }

    public EpsilonPanelView(Context context, AttributeSet attrs) {
        this(context, attrs, false);
    }

    private EpsilonPanelView(Context context, AttributeSet attrs, boolean overlayMode) {
        super(context, attrs);
        this.overlayMode = overlayMode;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setFocusable(true);
        setFocusableInTouchMode(true);
        if (overlayMode) setBackgroundColor(Color.TRANSPARENT);
        renderer = new CanvasUiRenderer(context);
        catalog = ReferenceCatalog.getShared(context);
        searchInput.setSpan(searchInputWatcher, 0, 0, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        ensureSelectedModule();
    }

    /**
     * Returns this panel to its initial session state without touching persisted module settings,
     * theme values or other user configuration.
     */
    public void resetToDefault() {
        if (editorDialog != null) {
            editorDialog.dismiss();
            editorDialog = null;
        }
        searchInputActive = false;
        searchInput.replace(0, searchInput.length(), "");
        Selection.setSelection(searchInput, 0);
        InputMethodManager inputManager = (InputMethodManager) getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputManager != null && getWindowToken() != null) {
            inputManager.hideSoftInputFromWindow(getWindowToken(), 0);
        }

        sidebarExpanded = false;
        clientSettingMode = false;
        clientTab = 0;
        selectedCategory = ReferenceCatalog.Category.COMBAT;
        selectedModule = null;
        searchQuery = "";
        moduleScroll = 0.0f;
        detailScroll = 0.0f;
        clientScroll = 0.0f;
        Arrays.fill(clientGroupsExpanded, false);
        pointerX = -1.0f;
        pointerY = -1.0f;
        downX = 0.0f;
        downY = 0.0f;
        lastY = 0.0f;
        moved = false;
        pressedArea = TouchArea.NONE;
        draggedSlider = null;
        draggedColor = null;
        colorDragTarget = ColorDragTarget.NONE;
        layout = null;
        toggleAnimations.clear();
        settingToggleAnimations.clear();
        colorExpandAnimations.clear();
        colorPickerStates.clear();
        railAnimation.setStartValue(0.0f);
        railContentAnimation.setStartValue(0.0f);
        ensureSelectedModule();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (editorDialog != null) {
            editorDialog.dismiss();
            editorDialog = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        applyPanelTheme();
        updateScale();
        canvas.save();
        canvas.translate(safeInsetLeft, safeInsetTop);
        canvas.scale(renderScale, renderScale);
        if (!overlayMode) {
            renderer.rect(canvas, 0, 0, virtualWidth, virtualHeight, MD3Theme.BACKGROUND);
        }

        float railProgress = railAnimation.run(sidebarExpanded ? 1.0f : 0.0f);
        float railWidth = MD3Theme.RAIL_COLLAPSED_WIDTH
                + (MD3Theme.RAIL_EXPANDED_WIDTH - MD3Theme.RAIL_COLLAPSED_WIDTH) * railProgress;
        float contentProgress = railContentAnimation.run(sidebarExpanded ? 1.0f : 0.0f);
        layout = overlayMode
                ? PanelLayout.computeOverlay(Math.round(virtualWidth), Math.round(virtualHeight), railWidth)
                : PanelLayout.compute(Math.round(virtualWidth), Math.round(virtualHeight), railWidth);
        drawChrome(canvas);
        drawRail(canvas, contentProgress);
        if (clientSettingMode) drawClientSettings(canvas);
        else {
            drawModuleList(canvas);
            drawModuleDetail(canvas);
        }

        canvas.restore();
        postInvalidateOnAnimation();
    }

    private void applyPanelTheme() {
        ReferenceSetting setting = catalog.settingByKey("Theme", "panel_theme");
        MD3Theme.applyPanelTheme(setting == null ? "Dark" : String.valueOf(setting.value));
    }

    private void updateScale() {
        int availableWidth = Math.max(1, getWidth() - safeInsetLeft - safeInsetRight);
        int availableHeight = Math.max(1, getHeight() - safeInsetTop - safeInsetBottom);
        renderScale = PanelLayout.computeRenderScale(availableWidth, availableHeight,
                getResources().getDisplayMetrics().density);
        virtualWidth = availableWidth / renderScale;
        virtualHeight = availableHeight / renderScale;
    }

    @Override
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        DisplayCutout cutout = insets.getDisplayCutout();
        int left = cutout == null ? 0 : cutout.getSafeInsetLeft();
        int top = cutout == null ? 0 : cutout.getSafeInsetTop();
        int right = cutout == null ? 0 : cutout.getSafeInsetRight();
        int bottom = cutout == null ? 0 : cutout.getSafeInsetBottom();
        if (safeInsetLeft != left || safeInsetTop != top
                || safeInsetRight != right || safeInsetBottom != bottom) {
            safeInsetLeft = left;
            safeInsetTop = top;
            safeInsetRight = right;
            safeInsetBottom = bottom;
            invalidate();
        }
        return insets;
    }

    private void drawChrome(Canvas canvas) {
        UiRect panel = layout.panel;
        renderer.shadow(canvas, panel.x, panel.y, panel.width, panel.height,
                MD3Theme.PANEL_RADIUS, MD3Theme.PANEL_SHADOW_BLUR,
                MD3Theme.withAlpha(MD3Theme.SHADOW, MD3Theme.PANEL_SHADOW_ALPHA));
        renderer.roundRect(canvas, panel.x, panel.y, panel.width, panel.height,
                MD3Theme.PANEL_RADIUS, MD3Theme.SURFACE);
        renderer.roundRect(canvas, layout.rail.x, layout.rail.y, layout.rail.width,
                layout.rail.height, MD3Theme.SECTION_RADIUS, MD3Theme.SURFACE_DIM);
        if (clientSettingMode) {
            float width = layout.detail.right() - layout.modules.x;
            renderer.roundRect(canvas, layout.modules.x, layout.modules.y, width,
                    layout.modules.height, MD3Theme.SECTION_RADIUS, MD3Theme.SURFACE_DIM);
        } else {
            renderer.roundRect(canvas, layout.modules.x, layout.modules.y, layout.modules.width,
                    layout.modules.height, MD3Theme.SECTION_RADIUS, MD3Theme.SURFACE_DIM);
            renderer.roundRect(canvas, layout.detail.x, layout.detail.y, layout.detail.width,
                    layout.detail.height, MD3Theme.SECTION_RADIUS, MD3Theme.SURFACE_DIM);
        }
    }

    private void drawRail(Canvas canvas, float contentProgress) {
        UiRect rail = layout.rail;
        UiRect menu = menuBounds();
        boolean menuHovered = menu.contains(pointerX, pointerY);
        renderer.roundRect(canvas, menu.x, menu.y, menu.width, menu.height, MD3Theme.CARD_RADIUS,
                menuHovered ? MD3Theme.SURFACE_CONTAINER : Color.TRANSPARENT);
        float glyphX = menu.centerX() - 6.0f;
        float glyphY = menu.centerY() - 5.0f;
        renderer.rect(canvas, glyphX, glyphY, 12.0f, 1.6f, MD3Theme.TEXT_PRIMARY);
        renderer.rect(canvas, glyphX, glyphY + 4.0f, 12.0f, 1.6f, MD3Theme.TEXT_PRIMARY);
        renderer.rect(canvas, glyphX, glyphY + 8.0f, 12.0f, 1.6f, MD3Theme.TEXT_PRIMARY);

        if (contentProgress > 0.02f) {
            float alpha = contentProgress;
            renderer.text(canvas, "Sapphire", rail.x + 38.0f + (1.0f - alpha) * 5.0f,
                    rail.y + 7.0f, 0.78f, withProgressAlpha(MD3Theme.TEXT_PRIMARY, alpha));
            renderer.text(canvas, "2026.8.2", rail.x + 38.0f + (1.0f - alpha) * 5.0f,
                    rail.y + 20.0f, 0.52f, withProgressAlpha(MD3Theme.TEXT_MUTED, alpha));
        }

        float itemY = rail.y + CATEGORY_START_Y;
        float itemHeight = categoryItemHeight();
        float itemSpacing = categoryItemSpacing();
        for (ReferenceCatalog.Category category : ReferenceCatalog.Category.values()) {
            UiRect item = new UiRect(rail.x + 5.0f, itemY, rail.width - 10.0f,
                    itemHeight);
            boolean selected = !clientSettingMode && selectedCategory == category;
            boolean hovered = item.contains(pointerX, pointerY);
            if (selected) {
                renderer.roundRect(canvas, item.x, item.y, item.width, item.height,
                        MD3Theme.CARD_RADIUS, MD3Theme.SECONDARY_CONTAINER);
            } else if (hovered) {
                renderer.roundRect(canvas, item.x, item.y, item.width, item.height,
                        MD3Theme.CARD_RADIUS, MD3Theme.SURFACE_CONTAINER);
            }
            drawRailItem(canvas, menu, item, category.icon, catalog.categoryName(category),
                    catalog.modules(category, "").size(), selected, contentProgress);
            itemY += itemSpacing;
        }

        UiRect settings = settingsBounds();
        boolean settingsHovered = settings.contains(pointerX, pointerY);
        if (clientSettingMode) {
            renderer.roundRect(canvas, settings.x, settings.y, settings.width, settings.height,
                    MD3Theme.CARD_RADIUS, MD3Theme.SECONDARY_CONTAINER);
        } else if (settingsHovered) {
            renderer.roundRect(canvas, settings.x, settings.y, settings.width, settings.height,
                    MD3Theme.CARD_RADIUS, MD3Theme.SURFACE_CONTAINER);
        }
        drawRailItem(canvas, menu, settings, "\ue8b8", catalog.text("Client Settings"), -1,
                clientSettingMode, contentProgress);
    }

    private void drawRailItem(Canvas canvas, UiRect menu, UiRect item, String icon, String label,
                              int count, boolean selected, float contentProgress) {
        float iconScale = 1.02f;
        float iconWidth = renderer.iconWidth(icon, iconScale);
        float iconCenter = menu.centerX();
        float iconY = item.y + (item.height - renderer.textHeight(iconScale)) * 0.5f - 2.0f;
        int iconColor = selected ? MD3Theme.ON_SECONDARY_CONTAINER : MD3Theme.TEXT_SECONDARY;
        renderer.icon(canvas, icon, iconCenter - iconWidth * 0.5f, iconY, iconScale, iconColor);
        if (contentProgress > 0.02f) {
            int labelColor = selected ? MD3Theme.ON_SECONDARY_CONTAINER : MD3Theme.TEXT_PRIMARY;
            renderer.text(canvas, label, item.x + 30.0f + (1.0f - contentProgress) * 5.0f,
                    item.y + (item.height - renderer.textHeight(0.62f)) * 0.5f,
                    0.62f, withProgressAlpha(labelColor, contentProgress));
            if (count >= 0) {
                String value = Integer.toString(count);
                renderer.text(canvas, value, item.right() - 12.0f - renderer.textWidth(value, 0.58f),
                        item.y + (item.height - renderer.textHeight(0.58f)) * 0.5f,
                        0.58f, withProgressAlpha(selected ? MD3Theme.ON_SECONDARY_CONTAINER
                                : MD3Theme.TEXT_SECONDARY, contentProgress * 0.86f));
            }
        }
    }

    private void drawModuleList(Canvas canvas) {
        UiRect bounds = layout.modules;
        renderer.text(canvas, catalog.categoryName(selectedCategory),
                bounds.x + MD3Theme.PANEL_TITLE_INSET,
                bounds.y + 10.0f, 0.78f, MD3Theme.TEXT_PRIMARY);
        renderer.text(canvas, catalog.text("Modules"), bounds.x + MD3Theme.PANEL_TITLE_INSET,
                bounds.y + 21.0f, 0.56f, MD3Theme.TEXT_MUTED);
        UiRect search = moduleSearchBounds();
        renderer.roundRect(canvas, search.x, search.y, search.width, search.height, 8.0f,
                MD3Theme.SURFACE_CONTAINER_HIGH);
        if (searchInputActive) {
            renderer.outline(canvas, search.x, search.y, search.width, search.height, 8.0f,
                    0.75f, MD3Theme.PRIMARY);
        }
        String activeSearch = searchInputActive ? searchInput.toString() : searchQuery;
        String searchText = activeSearch.isEmpty() ? catalog.text("Search ...") : activeSearch;
        float searchTextWidth = search.width - 14.0f - (activeSearch.isEmpty() ? 0.0f : 13.0f);
        searchText = ellipsize(searchText, 0.52f, searchTextWidth);
        canvas.save();
        canvas.clipRect(search.x + 5.0f, search.y, search.right() - 5.0f, search.bottom());
        renderer.text(canvas, searchText, search.x + 7.0f,
                search.y + (search.height - renderer.textHeight(0.52f)) * 0.5f,
                0.52f, activeSearch.isEmpty() ? MD3Theme.TEXT_MUTED : MD3Theme.TEXT_PRIMARY);
        if (searchInputActive && android.os.SystemClock.uptimeMillis() % 1000L < 500L) {
            float caretX = search.x + 7.0f + renderer.textWidth(searchText, 0.52f);
            renderer.rect(canvas, caretX, search.y + 4.0f, 1.0f, search.height - 8.0f,
                    MD3Theme.TEXT_PRIMARY);
        }
        canvas.restore();
        if (!activeSearch.isEmpty()) drawSearchClear(canvas, searchClearBounds());

        UiRect viewport = moduleViewport();
        List<ReferenceModule> modules = catalog.modules(selectedCategory, currentSearchQuery());
        float contentHeight = modules.size() * (MODULE_ROW_HEIGHT + MD3Theme.ROW_GAP);
        float maxScroll = Math.max(0.0f, contentHeight - viewport.height);
        moduleScroll = MD3Theme.clamp(moduleScroll, 0.0f, maxScroll);
        float rowWidth = maxScroll > 0.0f ? viewport.width - 4.0f : viewport.width;
        canvas.save();
        canvas.clipRect(viewport.x, viewport.y, viewport.right(), viewport.bottom());
        float rowY = viewport.y - moduleScroll;
        if (modules.isEmpty()) {
            String emptyText = catalog.text("No matching modules");
            renderer.text(canvas, emptyText,
                    viewport.x + (viewport.width - renderer.textWidth(emptyText, 0.56f)) * 0.5f,
                    viewport.y + 12.0f, 0.56f, MD3Theme.TEXT_MUTED);
        }
        for (ReferenceModule module : modules) {
            drawModuleRow(canvas, module, new UiRect(viewport.x, rowY, rowWidth, MODULE_ROW_HEIGHT));
            rowY += MODULE_ROW_HEIGHT + MD3Theme.ROW_GAP;
        }
        canvas.restore();
        drawScrollbar(canvas, viewport, moduleScroll, maxScroll, contentHeight);
    }

    private void drawModuleRow(Canvas canvas, ReferenceModule module, UiRect row) {
        boolean selected = module == selectedModule;
        boolean hovered = row.contains(pointerX, pointerY);
        renderer.roundRect(canvas, row.x, row.y, row.width, row.height, MD3Theme.CARD_RADIUS,
                MD3Theme.rowSurface(hovered ? 1.0f : 0.0f));
        if (selected) {
            renderer.roundRect(canvas, row.x, row.y, row.width, row.height, MD3Theme.CARD_RADIUS,
                    MD3Theme.PRIMARY_CONTAINER);
        }
        float titleHeight = renderer.textHeight(0.70f);
        float subHeight = renderer.textHeight(0.60f);
        float titleY = row.y + (row.height - titleHeight - 2.0f - subHeight) * 0.5f;
        renderer.text(canvas, catalog.moduleName(module), row.x + 9.0f, titleY, 0.70f,
                selected ? MD3Theme.ON_PRIMARY_CONTAINER : MD3Theme.TEXT_PRIMARY);
        renderer.text(canvas, module.addonId, row.x + 9.0f, titleY + titleHeight + 2.0f,
                0.60f, selected ? MD3Theme.withAlpha(MD3Theme.ON_PRIMARY_CONTAINER, 180)
                        : MD3Theme.TEXT_SECONDARY);
        UiRect toggle = moduleToggleBounds(row);
        Animation toggleAnimation = toggleAnimations.computeIfAbsent(module,
                ignored -> new Animation(Animation.Easing.EASE_OUT_ELASTIC, 620L,
                        module.enabled ? 1.0f : 0.0f));
        drawSwitch(canvas, toggle, toggleAnimation.run(module.enabled ? 1.0f : 0.0f));
        String key = module.keybind;
        float keyWidth = renderer.textWidth(key, 0.60f);
        float clipRight = toggle.x - 8.0f;
        renderer.text(canvas, key, clipRight - Math.min(keyWidth, 40.0f),
                row.y + (row.height - renderer.textHeight(0.60f)) * 0.5f,
                0.60f, MD3Theme.TEXT_MUTED);
    }

    private void drawModuleDetail(Canvas canvas) {
        UiRect bounds = layout.detail;
        ReferenceModule module = selectedModule;
        String title = module == null ? catalog.text("No Module") : catalog.moduleName(module);
        float titleY = bounds.y + 10.0f + (MD3Theme.CONTROL_HEIGHT
                - renderer.textHeight(0.78f)) * 0.5f;
        renderer.text(canvas, title, bounds.x + MD3Theme.PANEL_TITLE_INSET,
                titleY, 0.78f, MD3Theme.TEXT_PRIMARY);
        if (module == null) return;

        UiRect header = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                bounds.y + 34.0f, bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f, 36.0f);
        renderer.roundRect(canvas, header.x, header.y, header.width, header.height,
                MD3Theme.CARD_RADIUS, MD3Theme.SURFACE_CONTAINER);
        drawHeaderControls(canvas, module, header);

        UiRect viewport = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                header.bottom() + 6.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f,
                bounds.bottom() - header.bottom() - 10.0f);
        float contentHeight = 0.0f;
        for (ReferenceSetting setting : module.settings) {
            if (setting.visible) contentHeight += settingRowHeight(setting) + MD3Theme.ROW_GAP;
        }
        float maxScroll = Math.max(0.0f, contentHeight - viewport.height);
        detailScroll = MD3Theme.clamp(detailScroll, 0.0f, maxScroll);
        canvas.save();
        canvas.clipRect(viewport.x, viewport.y, viewport.right(), viewport.bottom());
        float settingY = viewport.y - detailScroll;
        for (ReferenceSetting setting : module.settings) {
            if (!setting.visible) continue;
            float rowHeight = settingRowHeight(setting);
            drawDetailSetting(canvas, setting, new UiRect(viewport.x, settingY,
                    maxScroll > 0.0f ? viewport.width - 4.0f : viewport.width, rowHeight));
            settingY += rowHeight + MD3Theme.ROW_GAP;
        }
        canvas.restore();
        drawScrollbar(canvas, viewport, detailScroll, maxScroll, contentHeight);
    }

    private void drawHeaderControls(Canvas canvas, ReferenceModule module, UiRect header) {
        float controlY = header.y + (header.height - MD3Theme.CONTROL_HEIGHT) * 0.5f;
        UiRect key = new UiRect(header.x + MD3Theme.PANEL_TITLE_INSET + 2.0f,
                controlY, 18.0f, 18.0f);
        UiRect bind = new UiRect(key.right() + 6.0f, controlY, 72.0f, 18.0f);
        UiRect hidden = new UiRect(header.right() - MD3Theme.PANEL_TITLE_INSET - 2.0f - 72.0f,
                controlY, 72.0f, 18.0f);
        renderer.roundRect(canvas, key.x, key.y, key.width, key.height, 8.0f,
                MD3Theme.SECONDARY_CONTAINER);
        String keyLabel = module.keybind.equals("NONE") ? catalog.text("None") : module.keybind;
        float keyScale = keyLabel.length() >= 3 ? 0.42f : 0.50f;
        renderer.text(canvas, keyLabel, key.x + (key.width - renderer.textWidth(keyLabel, keyScale)) * 0.5f,
                key.y + (key.height - renderer.textHeight(keyScale)) * 0.5f,
                keyScale, MD3Theme.ON_SECONDARY_CONTAINER);
        drawSegmented(canvas, bind, catalog.text("Toggle"), catalog.text("Hold"),
                module.holdBind ? 1.0f : 0.0f);
        drawSegmented(canvas, hidden, catalog.text("Visible"), catalog.text("Hidden"),
                module.hidden ? 1.0f : 0.0f);
    }

    private void drawDetailSetting(Canvas canvas, ReferenceSetting setting, UiRect row) {
        boolean hovered = row.contains(pointerX, pointerY);
        renderer.roundRect(canvas, row.x, row.y, row.width, row.height,
                MD3Theme.CARD_RADIUS, MD3Theme.rowSurface(hovered ? 1.0f : 0.0f));
        UiRect header = new UiRect(row.x, row.y, row.width, SETTING_ROW_HEIGHT);
        renderer.text(canvas, catalog.settingName(selectedModule, setting),
                header.x + MD3Theme.ROW_CONTENT_INSET,
                header.y + (header.height - renderer.textHeight(0.68f)) * 0.5f,
                0.68f, MD3Theme.TEXT_PRIMARY);
        switch (setting.type) {
            case BOOL:
                Animation animation = settingToggleAnimations.computeIfAbsent(setting,
                        ignored -> new Animation(Animation.Easing.EASE_OUT_CUBIC, 220L,
                                Boolean.TRUE.equals(setting.value) ? 1.0f : 0.0f));
                drawSwitch(canvas, new UiRect(header.right() - MD3Theme.ROW_TRAILING_INSET
                        - MD3Theme.SWITCH_WIDTH,
                        header.y + (header.height - MD3Theme.SWITCH_HEIGHT) * 0.5f,
                        MD3Theme.SWITCH_WIDTH, MD3Theme.SWITCH_HEIGHT),
                        animation.run(Boolean.TRUE.equals(setting.value) ? 1.0f : 0.0f));
                break;
            case INT:
            case DOUBLE:
                drawDetailSlider(canvas, setting, header);
                break;
            case ENUM:
                drawAssistChip(canvas, catalog.optionName(String.valueOf(setting.value)),
                        header, setting.expanded);
                if (setting.expanded) drawEnumGrid(canvas, setting, row);
                break;
            case COLOR:
                drawColorField(canvas, setting, header);
                drawColorPicker(canvas, setting, row, colorExpandProgress(setting));
                break;
            case STRING:
            case KEYBIND:
                drawTextField(canvas, setting, header);
                break;
            default:
                break;
        }
    }

    private void drawDetailSlider(Canvas canvas, ReferenceSetting setting, UiRect row) {
        float fieldW = 40.0f;
        float fieldX = row.right() - MD3Theme.ROW_TRAILING_INSET - fieldW;
        UiRect track = sliderTrackBounds(row);
        float ratio = (((Number) setting.value).floatValue() - setting.min)
                / Math.max(0.0001f, setting.max - setting.min);
        renderer.roundRect(canvas, track.x, track.y, track.width, track.height, 3.0f,
                MD3Theme.SECONDARY_CONTAINER);
        renderer.roundRect(canvas, track.x, track.y, track.width * ratio, track.height, 3.0f,
                MD3Theme.PRIMARY);
        float thumbX = track.x + track.width * ratio;
        renderer.roundRect(canvas, thumbX - 3.5f, track.centerY() - 3.5f,
                7.0f, 7.0f, 3.5f, MD3Theme.PRIMARY);
        renderer.roundRect(canvas, fieldX, row.y + 4.0f, fieldW, 18.0f,
                MD3Theme.CONTROL_RADIUS, MD3Theme.SURFACE_CONTAINER_HIGH);
        String value = formatNumber(((Number) setting.value).floatValue());
        renderer.text(canvas, value, fieldX + (fieldW - renderer.textWidth(value, 0.56f)) * 0.5f,
                row.y + 4.0f + (18.0f - renderer.textHeight(0.56f)) * 0.5f,
                0.56f, MD3Theme.TEXT_PRIMARY);
    }

    private void drawAssistChip(Canvas canvas, String value, UiRect row, boolean expanded) {
        float scale = 0.60f;
        float width = Math.min(96.0f, renderer.textWidth(value, scale) + 28.0f);
        float x = row.right() - MD3Theme.ROW_TRAILING_INSET - width;
        float y = row.y + (row.height - MD3Theme.COMPACT_CHIP_HEIGHT) * 0.5f;
        renderer.roundRect(canvas, x, y, width, MD3Theme.COMPACT_CHIP_HEIGHT,
                MD3Theme.CONTROL_RADIUS, MD3Theme.SURFACE_CONTAINER_HIGH);
        renderer.text(canvas, value, x + 8.0f,
                y + (MD3Theme.COMPACT_CHIP_HEIGHT - renderer.textHeight(scale)) * 0.5f,
                scale, MD3Theme.TEXT_PRIMARY);
        renderer.triangle(canvas, x + width - 9.0f, y + MD3Theme.COMPACT_CHIP_HEIGHT * 0.5f,
                2.5f, expanded ? 1.0f : 0.0f, MD3Theme.TEXT_MUTED);
    }

    private void drawEnumGrid(Canvas canvas, ReferenceSetting setting, UiRect row) {
        for (int index = 0; index < setting.options.size(); index++) {
            UiRect button = enumOptionBounds(row, index, setting.options.size());
            String option = setting.options.get(index);
            String displayOption = catalog.optionName(option);
            boolean selected = option.equals(String.valueOf(setting.value));
            renderer.roundRect(canvas, button.x, button.y, button.width, button.height,
                    MD3Theme.CONTROL_RADIUS,
                    selected ? MD3Theme.PRIMARY_CONTAINER : MD3Theme.SURFACE_CONTAINER_HIGH);
            float scale = 0.54f;
            float maxTextWidth = button.width - 6.0f;
            while (scale > 0.36f && renderer.textWidth(displayOption, scale) > maxTextWidth) {
                scale -= 0.02f;
            }
            float textX = button.x + Math.max(3.0f,
                    (button.width - renderer.textWidth(displayOption, scale)) * 0.5f);
            renderer.text(canvas, displayOption, textX,
                    button.y + (button.height - renderer.textHeight(scale)) * 0.5f,
                    scale, selected ? MD3Theme.ON_PRIMARY_CONTAINER : MD3Theme.TEXT_SECONDARY);
        }
    }

    private void drawColorField(Canvas canvas, ReferenceSetting setting, UiRect row) {
        int color = (Integer) setting.value;
        UiRect preview = colorPreviewBounds(row);
        renderer.roundRect(canvas, preview.x, preview.y, preview.width, preview.height,
                2.0f, color);
    }

    private void drawColorPicker(Canvas canvas, ReferenceSetting setting, UiRect row,
                                 float progress) {
        if (progress < 0.01f) return;
        ColorPickerState colorState = colorPickerState(setting);
        UiRect picker = colorPickerBounds(row, progress);
        int hueColor = ColorPickerState.toColor(colorState.getHue(), 1.0f, 1.0f);
        renderer.outline(canvas, picker.x - 1.0f, picker.y - 1.0f,
                picker.width + 2.0f, picker.height + 2.0f, 4.0f, 1.0f,
                MD3Theme.withAlpha(Color.WHITE, 45));
        renderer.horizontalGradient(canvas, picker.x, picker.y, picker.width, picker.height,
                4.0f, Color.WHITE, hueColor);
        renderer.verticalGradient(canvas, picker.x, picker.y, picker.width, picker.height,
                4.0f, Color.TRANSPARENT, Color.BLACK);

        UiRect hue = colorHueBounds(row, progress);
        drawHueStrip(canvas, hue);
        float hueX = hue.x + colorState.getHue() * hue.width;
        renderer.rect(canvas, hueX - 2.5f, hue.y - 2.0f, 5.0f, hue.height + 4.0f,
                MD3Theme.withAlpha(Color.BLACK, 145));
        renderer.rect(canvas, hueX - 1.5f, hue.y - 1.0f, 3.0f, hue.height + 2.0f,
                Color.WHITE);

        float pickerX = picker.x + picker.width * colorState.getSaturation();
        float pickerY = picker.y + picker.height * (1.0f - colorState.getBrightness());
        renderer.rect(canvas, pickerX - 3.0f, pickerY - 3.0f, 6.0f, 6.0f,
                MD3Theme.withAlpha(Color.BLACK, 135));
        renderer.rect(canvas, pickerX - 2.0f, pickerY - 2.0f, 4.0f, 4.0f, Color.WHITE);

        float channelY = hue.bottom() + COLOR_HUE_TO_CHANNEL_GAP;
        for (int index = 0; index < ColorChannel.values().length; index++) {
            ColorChannel channel = ColorChannel.values()[index];
            drawColorChannel(canvas, setting, row, channel,
                    channelY + index * (COLOR_CHANNEL_ROW_HEIGHT + COLOR_CHANNEL_GAP) * progress,
                    progress);
        }
    }

    private void drawHueStrip(Canvas canvas, UiRect hue) {
        int segments = Math.max(1, (int) hue.width);
        float width = hue.width / segments;
        for (int index = 0; index < segments; index++) {
            int color = ColorPickerState.toColor(index / (float) segments, 1.0f, 1.0f);
            renderer.rect(canvas, hue.x + index * width, hue.y, width + 0.5f, hue.height, color);
        }
        renderer.outline(canvas, hue.x, hue.y, hue.width, hue.height, 3.0f, 0.5f,
                MD3Theme.withAlpha(Color.WHITE, 45));
    }

    private void drawColorChannel(Canvas canvas, ReferenceSetting setting, UiRect row,
                                  ColorChannel channel, float y, float progress) {
        int color = (Integer) setting.value;
        int value = colorChannelValue(color, channel);
        renderer.text(canvas, channel.label, row.x + MD3Theme.ROW_CONTENT_INSET,
                y + (COLOR_CHANNEL_ROW_HEIGHT - renderer.textHeight(0.48f)) * 0.5f,
                0.48f, withProgressAlpha(MD3Theme.TEXT_PRIMARY, progress));
        UiRect track = colorChannelTrackBounds(row, y);
        renderer.horizontalGradient(canvas, track.x, track.y, track.width, track.height,
                track.height * 0.5f,
                withProgressAlpha(colorChannelStart(color, channel), progress),
                withProgressAlpha(colorChannelEnd(color, channel), progress));
        float knobX = track.x + track.width * value / 255.0f;
        renderer.roundRect(canvas, knobX - 2.75f, track.y + track.height * 0.5f - 2.75f,
                5.5f, 5.5f, 2.75f, MD3Theme.ON_PRIMARY);

        UiRect valueBox = colorChannelValueBounds(row, y);
        renderer.roundRect(canvas, valueBox.x, valueBox.y, valueBox.width, valueBox.height,
                3.0f, MD3Theme.SURFACE_CONTAINER_HIGHEST);
        renderer.outline(canvas, valueBox.x, valueBox.y, valueBox.width, valueBox.height,
                3.0f, 0.5f, MD3Theme.withAlpha(MD3Theme.OUTLINE, 60));
        String text = Integer.toString(value);
        renderer.text(canvas, text,
                valueBox.x + (valueBox.width - renderer.textWidth(text, 0.48f)) * 0.5f,
                valueBox.y + (valueBox.height - renderer.textHeight(0.48f)) * 0.5f,
                0.48f, withProgressAlpha(MD3Theme.TEXT_PRIMARY, progress));
    }

    private void drawTextField(Canvas canvas, ReferenceSetting setting, UiRect row) {
        float width = 96.0f;
        float x = row.right() - MD3Theme.ROW_TRAILING_INSET - width;
        float y = row.y + (row.height - 18.0f) * 0.5f;
        renderer.roundRect(canvas, x, y, width, 18.0f, MD3Theme.CONTROL_RADIUS,
                MD3Theme.SURFACE_CONTAINER_HIGH);
        String value = String.valueOf(setting.value);
        String lowerName = setting.name.toLowerCase(Locale.ROOT);
        if (!value.isEmpty() && (lowerName.contains("password") || lowerName.contains("cookie"))) {
            value = "••••••";
        } else if (value.length() > 13) {
            value = value.substring(0, 12) + "…";
        }
        if (value.isEmpty()) value = catalog.text("Tap to edit");
        renderer.text(canvas, value, x + 6.0f,
                y + (18.0f - renderer.textHeight(0.50f)) * 0.5f,
                0.50f, MD3Theme.TEXT_SECONDARY);
    }

    private void drawClientSettings(Canvas canvas) {
        UiRect bounds = new UiRect(layout.modules.x, layout.modules.y,
                layout.detail.right() - layout.modules.x, layout.modules.height);
        renderer.text(canvas, catalog.text("Client Settings"),
                bounds.x + MD3Theme.PANEL_TITLE_INSET,
                bounds.y + 10.0f, 0.78f, MD3Theme.TEXT_PRIMARY);
        UiRect tabBar = clientTabBounds(bounds);
        float segment = tabBar.width / 4.0f;
        String[] tabs = {"General", "Friend", "Config", "Addon"};
        for (int i = 0; i < tabs.length; i++) {
            String tabLabel = catalog.text(tabs[i]);
            float labelX = tabBar.x + segment * i
                    + (segment - renderer.textWidth(tabLabel, 0.62f)) * 0.5f;
            renderer.text(canvas, tabLabel, labelX,
                    tabBar.y + (tabBar.height - 2.5f - renderer.textHeight(0.62f)) * 0.5f,
                    0.62f, i == clientTab ? MD3Theme.PRIMARY : MD3Theme.TEXT_MUTED);
        }
        renderer.rect(canvas, tabBar.x, tabBar.bottom() - 1.0f, tabBar.width, 1.0f,
                MD3Theme.withAlpha(MD3Theme.OUTLINE, 40));
        float indicatorW = Math.min(56.0f, segment - 24.0f);
        renderer.roundRect(canvas, tabBar.x + clientTab * segment + (segment - indicatorW) * 0.5f,
                tabBar.bottom() - 2.5f, indicatorW, 2.5f, 1.25f, MD3Theme.PRIMARY);
        UiRect content = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                bounds.y + 58.0f, bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f,
                bounds.bottom() - (bounds.y + 58.0f) - 6.0f);
        if (clientTab == 0) drawGeneralClientSettings(canvas, content);
        else drawEmptyClientTab(canvas, content, clientTab);
    }

    private void drawGeneralClientSettings(Canvas canvas, UiRect content) {
        String[] groups = {"General", "Anti Cheat", "Appearance", "Notification"};
        int[] counts = {9, 3, 7, 6};
        float contentHeight = 28.0f + MD3Theme.ROW_GAP;
        for (int i = 0; i < groups.length; i++) {
            contentHeight += clientGroupHeight(i, counts[i]) + MD3Theme.ROW_GAP;
        }
        float maxScroll = Math.max(0.0f, contentHeight - content.height);
        clientScroll = MD3Theme.clamp(clientScroll, 0.0f, maxScroll);
        canvas.save();
        canvas.clipRect(content.x, content.y, content.right(), content.bottom());
        float y = content.y - clientScroll;
        UiRect openHud = new UiRect(content.x, y, content.width,
                28.0f);
        renderer.roundRect(canvas, openHud.x, openHud.y, openHud.width, openHud.height,
                MD3Theme.CARD_RADIUS, MD3Theme.rowSurface(openHud.contains(pointerX, pointerY) ? 1.0f : 0.0f));
        renderer.text(canvas, catalog.text("Open HUD Editor"),
                openHud.x + MD3Theme.ROW_CONTENT_INSET,
                openHud.y + (openHud.height - renderer.textHeight(0.68f)) * 0.5f,
                0.68f, MD3Theme.TEXT_PRIMARY);
        y += openHud.height + MD3Theme.ROW_GAP;
        for (int i = 0; i < groups.length; i++) {
            float groupHeight = clientGroupHeight(i, counts[i]);
            UiRect group = new UiRect(content.x, y, content.width, groupHeight);
            drawClientGroup(canvas, group, catalog.text(groups[i]), counts[i], i);
            y += groupHeight + MD3Theme.ROW_GAP;
        }
        canvas.restore();
        drawScrollbar(canvas, content, clientScroll, maxScroll, contentHeight);
    }

    private void drawEmptyClientTab(Canvas canvas, UiRect content, int tab) {
        String label = tab == 1 ? catalog.text("No Friends Added")
                : tab == 2 ? catalog.text("No Configs Found") : catalog.text("No Addons Found");
        renderer.text(canvas, label, content.x + 6.0f, content.y + 8.0f,
                0.62f, MD3Theme.TEXT_MUTED);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = (event.getX() - safeInsetLeft) / renderScale;
        float y = (event.getY() - safeInsetTop) / renderScale;
        pointerX = x;
        pointerY = y;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = x;
                downY = lastY = y;
                moved = false;
                pressedArea = resolveTouchArea(x, y);
                SettingHit sliderHit = findSettingHit(x, y);
                if (sliderHit != null && isSlider(sliderHit.setting)
                        && sliderTouchBounds(sliderHit.row).contains(x, y)) {
                    UiRect track = sliderTrackBounds(new UiRect(sliderHit.row.x,
                            sliderHit.row.y, sliderHit.row.width, SETTING_ROW_HEIGHT));
                    draggedSlider = sliderHit.setting;
                    draggedSliderTrackX = track.x;
                    draggedSliderTrackWidth = track.width;
                    pressedArea = TouchArea.SLIDER;
                    updateSliderFromX(draggedSlider, x, draggedSliderTrackX,
                            draggedSliderTrackWidth);
                }
                SettingHit colorHit = findSettingHit(x, y);
                if (colorHit != null && colorHit.setting.type == ReferenceSetting.Type.COLOR
                        && beginColorDrag(colorHit, x, y)) {
                    pressedArea = TouchArea.COLOR_PICKER;
                    updateDraggedColor(x, y);
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.hypot(x - downX, y - downY) > 3.0f) moved = true;
                float dy = y - lastY;
                if (moved && pressedArea == TouchArea.MODULE_LIST) moduleScroll -= dy;
                if (moved && pressedArea == TouchArea.DETAIL) detailScroll -= dy;
                if (moved && pressedArea == TouchArea.CLIENT_SETTINGS) clientScroll -= dy;
                if (pressedArea == TouchArea.SLIDER && draggedSlider != null) {
                    updateSliderFromX(draggedSlider, x, draggedSliderTrackX,
                            draggedSliderTrackWidth);
                    if (selectedModule != null) {
                        catalog.saveSetting(selectedModule, draggedSlider);
                    }
                }
                if (pressedArea == TouchArea.COLOR_PICKER && draggedColor != null) {
                    updateDraggedColor(x, y);
                    if (selectedModule != null) catalog.saveSetting(selectedModule, draggedColor);
                }
                lastY = y;
                return true;
            case MotionEvent.ACTION_UP:
                if (pressedArea == TouchArea.SLIDER && draggedSlider != null) {
                    updateSliderFromX(draggedSlider, x, draggedSliderTrackX,
                            draggedSliderTrackWidth);
                } else if (pressedArea == TouchArea.COLOR_PICKER && draggedColor != null) {
                    updateDraggedColor(x, y);
                    if (selectedModule != null) catalog.saveSetting(selectedModule, draggedColor);
                } else if (!moved) {
                    handleClick(x, y);
                }
                draggedSlider = null;
                draggedColor = null;
                colorDragTarget = ColorDragTarget.NONE;
                pressedArea = TouchArea.NONE;
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                draggedSlider = null;
                draggedColor = null;
                colorDragTarget = ColorDragTarget.NONE;
                pressedArea = TouchArea.NONE;
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        pointerX = (event.getX() - safeInsetLeft) / renderScale;
        pointerY = (event.getY() - safeInsetTop) / renderScale;
        return true;
    }

    private TouchArea resolveTouchArea(float x, float y) {
        if (layout == null) return TouchArea.NONE;
        if (!clientSettingMode && moduleViewport().contains(x, y)) return TouchArea.MODULE_LIST;
        if (!clientSettingMode && layout.detail.contains(x, y)) return TouchArea.DETAIL;
        if (clientSettingMode && layout.modules.contains(x, y)) return TouchArea.CLIENT_SETTINGS;
        return TouchArea.NONE;
    }

    private void handleClick(float x, float y) {
        if (layout == null) return;
        if (menuBounds().contains(x, y)) {
            sidebarExpanded = !sidebarExpanded;
            return;
        }
        float categoryY = layout.rail.y + CATEGORY_START_Y;
        float itemHeight = categoryItemHeight();
        float itemSpacing = categoryItemSpacing();
        for (ReferenceCatalog.Category category : ReferenceCatalog.Category.values()) {
            UiRect item = new UiRect(layout.rail.x + 5.0f, categoryY,
                    layout.rail.width - 10.0f, itemHeight);
            if (item.contains(x, y)) {
                clientSettingMode = false;
                selectedCategory = category;
                applySearchQuery(searchQuery);
                return;
            }
            categoryY += itemSpacing;
        }
        if (settingsBounds().contains(x, y)) {
            clientSettingMode = true;
            return;
        }
        if (clientSettingMode) {
            UiRect clientBounds = new UiRect(layout.modules.x, layout.modules.y,
                    layout.detail.right() - layout.modules.x, layout.modules.height);
            UiRect tabs = clientTabBounds(clientBounds);
            if (tabs.contains(x, y)) {
                clientTab = Math.max(0, Math.min(3, (int) ((x - tabs.x) / (tabs.width / 4.0f))));
                return;
            }
            if (clientTab == 0) handleClientGeneralClick(x, y,
                    new UiRect(clientBounds.x + 3.0f, clientBounds.y + 58.0f,
                            clientBounds.width - 6.0f, clientBounds.height - 64.0f));
            return;
        }
        if (moduleSearchBounds().contains(x, y)) {
            String activeSearch = searchInputActive ? searchInput.toString() : searchQuery;
            if (!activeSearch.isEmpty() && searchClearBounds().contains(x, y)) {
                setSearchInput("");
            } else {
                beginSearchInput();
            }
            return;
        }
        if (moduleViewport().contains(x, y)) {
            List<ReferenceModule> modules = catalog.modules(selectedCategory, currentSearchQuery());
            float rowY = moduleViewport().y - moduleScroll;
            for (ReferenceModule module : modules) {
                UiRect row = new UiRect(moduleViewport().x, rowY, moduleViewport().width,
                        MODULE_ROW_HEIGHT);
                if (row.contains(x, y)) {
                    UiRect toggle = moduleToggleBounds(row);
                    if (toggle.contains(x, y)) {
                        catalog.toggleModule(module);
                    } else {
                        selectedModule = module;
                        detailScroll = 0.0f;
                    }
                    return;
                }
                rowY += MODULE_ROW_HEIGHT + MD3Theme.ROW_GAP;
            }
        }
        if (selectedModule != null) handleDetailClick(x, y);
    }

    private void handleDetailClick(float x, float y) {
        UiRect bounds = layout.detail;
        UiRect header = new UiRect(bounds.x + 3.0f, bounds.y + 34.0f,
                bounds.width - 6.0f, 36.0f);
        float controlY = header.y + 9.0f;
        UiRect bind = new UiRect(header.x + 8.0f + 18.0f + 6.0f, controlY, 72.0f, 18.0f);
        UiRect hidden = new UiRect(header.right() - 8.0f - 72.0f, controlY, 72.0f, 18.0f);
        if (bind.contains(x, y)) {
            selectedModule.holdBind = x >= bind.centerX();
            catalog.save(selectedModule);
            return;
        }
        if (hidden.contains(x, y)) {
            selectedModule.hidden = x >= hidden.centerX();
            catalog.save(selectedModule);
            return;
        }
        SettingHit hit = findSettingHit(x, y);
        if (hit == null) return;
        ReferenceSetting setting = hit.setting;
        UiRect row = hit.row;
        UiRect rowHeader = new UiRect(row.x, row.y, row.width, SETTING_ROW_HEIGHT);
        if (setting.type == ReferenceSetting.Type.BOOL && rowHeader.contains(x, y)) {
            setting.value = !Boolean.TRUE.equals(setting.value);
            catalog.saveSetting(selectedModule, setting);
        } else if (setting.type == ReferenceSetting.Type.ENUM && !setting.options.isEmpty()) {
            if (setting.expanded && y >= row.y + SETTING_ROW_HEIGHT) {
                for (int index = 0; index < setting.options.size(); index++) {
                    if (enumOptionBounds(row, index, setting.options.size()).contains(x, y)) {
                        setting.value = setting.options.get(index);
                        setting.expanded = false;
                        catalog.saveSetting(selectedModule, setting);
                        return;
                    }
                }
            } else if (rowHeader.contains(x, y)) {
                boolean expand = !setting.expanded;
                collapseOtherEnums(setting);
                setting.expanded = expand;
            }
        } else if (isSlider(setting) && sliderTouchBounds(rowHeader).contains(x, y)) {
            UiRect track = sliderTrackBounds(rowHeader);
            updateSliderFromX(setting, x, track.x, track.width);
            catalog.saveSetting(selectedModule, setting);
        } else if (setting.type == ReferenceSetting.Type.COLOR
                && colorPreviewBounds(rowHeader).contains(x, y)) {
            setting.expanded = !setting.expanded;
        } else if ((setting.type == ReferenceSetting.Type.STRING
                || setting.type == ReferenceSetting.Type.KEYBIND) && rowHeader.contains(x, y)) {
            showTextEditor(setting);
        }
    }

    private UiRect menuBounds() {
        return new UiRect(layout.rail.x + 6.0f, layout.rail.y + 4.0f, 28.0f, 28.0f);
    }

    private UiRect settingsBounds() {
        return new UiRect(layout.rail.x + 5.0f,
                layout.rail.bottom() - CATEGORY_ITEM_HEIGHT - 5.0f,
                layout.rail.width - 10.0f, CATEGORY_ITEM_HEIGHT);
    }

    private float categoryItemSpacing() {
        int count = ReferenceCatalog.Category.values().length;
        float available = settingsBounds().y - (layout.rail.y + CATEGORY_START_Y) - 2.0f;
        return Math.min(CATEGORY_ITEM_SPACING, available / count);
    }

    private float categoryItemHeight() {
        return Math.max(22.0f, Math.min(CATEGORY_ITEM_HEIGHT, categoryItemSpacing() - 2.0f));
    }

    private boolean beginColorDrag(SettingHit hit, float x, float y) {
        if (!hit.setting.expanded || colorExpandProgress(hit.setting) < 0.5f) return false;
        UiRect picker = colorPickerBounds(hit.row, colorExpandProgress(hit.setting));
        if (picker.contains(x, y)) {
            draggedColor = hit.setting;
            colorDragTarget = ColorDragTarget.SATURATION_BRIGHTNESS;
            return true;
        }
        UiRect hue = colorHueBounds(hit.row, colorExpandProgress(hit.setting));
        if (hue.contains(x, y)) {
            draggedColor = hit.setting;
            colorDragTarget = ColorDragTarget.HUE;
            return true;
        }
        float channelY = hue.bottom() + COLOR_HUE_TO_CHANNEL_GAP;
        for (int index = 0; index < ColorChannel.values().length; index++) {
            ColorChannel channel = ColorChannel.values()[index];
            UiRect track = colorChannelTrackBounds(hit.row,
                    channelY + index * (COLOR_CHANNEL_ROW_HEIGHT + COLOR_CHANNEL_GAP));
            UiRect touch = new UiRect(track.x, track.y - 3.0f, track.width,
                    track.height + 6.0f);
            if (touch.contains(x, y)) {
                draggedColor = hit.setting;
                colorDragTarget = ColorDragTarget.forChannel(channel);
                return true;
            }
        }
        return false;
    }

    private void updateDraggedColor(float x, float y) {
        if (draggedColor == null || colorDragTarget == ColorDragTarget.NONE) return;
        SettingHit hit = findSettingHit(x, y);
        UiRect row = hit != null && hit.setting == draggedColor ? hit.row : findSettingRow(draggedColor);
        if (row == null) return;
        int current = (Integer) draggedColor.value;
        ColorPickerState colorState = colorPickerState(draggedColor);
        float progress = colorExpandProgress(draggedColor);
        if (colorDragTarget == ColorDragTarget.SATURATION_BRIGHTNESS) {
            UiRect picker = colorPickerBounds(row, progress);
            colorState.setSaturation(MD3Theme.clamp((x - picker.x) / picker.width, 0.0f, 1.0f));
            colorState.setBrightness(1.0f - MD3Theme.clamp((y - picker.y) / picker.height,
                    0.0f, 1.0f));
            draggedColor.value = colorState.toColor();
        } else if (colorDragTarget == ColorDragTarget.HUE) {
            UiRect hue = colorHueBounds(row, progress);
            colorState.setHue(MD3Theme.clamp((x - hue.x) / hue.width, 0.0f, 1.0f));
            draggedColor.value = colorState.toColor();
        } else {
            ColorChannel channel = colorDragTarget.channel;
            UiRect track = colorChannelTrackBounds(row, colorChannelY(row, channel, progress));
            int value = Math.round(MD3Theme.clamp((x - track.x) / track.width, 0.0f, 1.0f) * 255.0f);
            draggedColor.value = setColorChannel(current, channel, value);
            colorState.syncFromColor((Integer) draggedColor.value);
        }
    }

    private ColorPickerState colorPickerState(ReferenceSetting setting) {
        ColorPickerState state = colorPickerStates.computeIfAbsent(setting,
                ignored -> new ColorPickerState());
        state.syncFromColor((Integer) setting.value);
        return state;
    }

    private UiRect findSettingRow(ReferenceSetting target) {
        if (layout == null || selectedModule == null || clientSettingMode) return null;
        UiRect bounds = layout.detail;
        UiRect header = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                bounds.y + 34.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f, 36.0f);
        UiRect viewport = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                header.bottom() + 6.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f,
                bounds.bottom() - header.bottom() - 10.0f);
        float rowY = viewport.y - detailScroll;
        for (ReferenceSetting setting : selectedModule.settings) {
            if (!setting.visible) continue;
            float height = settingRowHeight(setting);
            if (setting == target) return new UiRect(viewport.x, rowY, viewport.width, height);
            rowY += height + MD3Theme.ROW_GAP;
        }
        return null;
    }

    private static int setColorChannel(int color, ColorChannel channel, int value) {
        switch (channel) {
            case RED: return Color.argb(Color.alpha(color), value, Color.green(color), Color.blue(color));
            case GREEN: return Color.argb(Color.alpha(color), Color.red(color), value, Color.blue(color));
            case BLUE: return Color.argb(Color.alpha(color), Color.red(color), Color.green(color), value);
            case ALPHA: return Color.argb(value, Color.red(color), Color.green(color), Color.blue(color));
            default: return color;
        }
    }

    private float colorChannelY(UiRect row, ColorChannel channel, float progress) {
        return colorHueBounds(row, progress).bottom() + COLOR_HUE_TO_CHANNEL_GAP
                + channel.ordinal() * (COLOR_CHANNEL_ROW_HEIGHT + COLOR_CHANNEL_GAP) * progress;
    }

    private float settingRowHeight(ReferenceSetting setting) {
        if (setting.type == ReferenceSetting.Type.COLOR) {
            return SETTING_ROW_HEIGHT + colorExpandedHeight() * colorExpandProgress(setting);
        }
        if (setting.type == ReferenceSetting.Type.ENUM && setting.expanded) {
            int columns = PanelLayout.enumGridColumns(setting.options.size());
            int rows = (setting.options.size() + columns - 1) / columns;
            return SETTING_ROW_HEIGHT + ENUM_GRID_GAP
                    + rows * (ENUM_BUTTON_HEIGHT + ENUM_GRID_GAP);
        }
        return SETTING_ROW_HEIGHT;
    }

    private float colorExpandProgress(ReferenceSetting setting) {
        Animation animation = colorExpandAnimations.computeIfAbsent(setting,
                ignored -> new Animation(Animation.Easing.EASE_OUT_CUBIC, 220L,
                        setting.expanded ? 1.0f : 0.0f));
        return animation.run(setting.expanded ? 1.0f : 0.0f);
    }

    private static float colorExpandedHeight() {
        return COLOR_PICKER_HEIGHT + COLOR_PICKER_TO_HUE_GAP + COLOR_HUE_HEIGHT
                + COLOR_HUE_TO_CHANNEL_GAP
                + ColorChannel.values().length * COLOR_CHANNEL_ROW_HEIGHT
                + (ColorChannel.values().length - 1) * COLOR_CHANNEL_GAP
                + COLOR_BOTTOM_PADDING;
    }

    private UiRect enumOptionBounds(UiRect row, int index, int optionCount) {
        int columns = PanelLayout.enumGridColumns(optionCount);
        float availableWidth = row.width - MD3Theme.ROW_CONTENT_INSET * 2.0f;
        float buttonWidth = (availableWidth
                - ENUM_GRID_GAP * (columns - 1)) / columns;
        int column = index % columns;
        int gridRow = index / columns;
        return new UiRect(
                row.x + MD3Theme.ROW_CONTENT_INSET
                        + column * (buttonWidth + ENUM_GRID_GAP),
                row.y + SETTING_ROW_HEIGHT + ENUM_GRID_GAP
                        + gridRow * (ENUM_BUTTON_HEIGHT + ENUM_GRID_GAP),
                buttonWidth,
                ENUM_BUTTON_HEIGHT);
    }

    private UiRect sliderTrackBounds(UiRect row) {
        float fieldX = row.right() - MD3Theme.ROW_TRAILING_INSET - 40.0f;
        return new UiRect(fieldX - 4.0f - 72.0f, row.y + 11.0f, 72.0f, 6.0f);
    }

    private UiRect colorPreviewBounds(UiRect row) {
        float size = 12.0f;
        return new UiRect(row.right() - MD3Theme.ROW_TRAILING_INSET - size,
                row.y + (row.height - size) * 0.5f, size, size);
    }

    private UiRect colorPickerBounds(UiRect row, float progress) {
        float x = row.x + MD3Theme.ROW_CONTENT_INSET;
        float y = row.y + SETTING_ROW_HEIGHT + 2.0f;
        return new UiRect(x, y, row.width - MD3Theme.ROW_CONTENT_INSET * 2.0f,
                COLOR_PICKER_HEIGHT * progress);
    }

    private UiRect colorHueBounds(UiRect row, float progress) {
        UiRect picker = colorPickerBounds(row, progress);
        return new UiRect(picker.x, picker.bottom() + COLOR_PICKER_TO_HUE_GAP,
                picker.width, COLOR_HUE_HEIGHT * progress);
    }

    private UiRect colorChannelTrackBounds(UiRect row, float y) {
        float x = row.x + MD3Theme.ROW_CONTENT_INSET + COLOR_CHANNEL_LABEL_WIDTH + 4.0f;
        float width = row.width - MD3Theme.ROW_CONTENT_INSET * 2.0f
                - COLOR_CHANNEL_LABEL_WIDTH - 4.0f - COLOR_CHANNEL_BOX_WIDTH - 5.0f;
        return new UiRect(x, y + (COLOR_CHANNEL_ROW_HEIGHT - COLOR_CHANNEL_TRACK_HEIGHT) * 0.5f,
                width, COLOR_CHANNEL_TRACK_HEIGHT);
    }

    private UiRect colorChannelValueBounds(UiRect row, float y) {
        return new UiRect(row.right() - MD3Theme.ROW_CONTENT_INSET - COLOR_CHANNEL_BOX_WIDTH,
                y + (COLOR_CHANNEL_ROW_HEIGHT - COLOR_CHANNEL_BOX_HEIGHT) * 0.5f,
                COLOR_CHANNEL_BOX_WIDTH, COLOR_CHANNEL_BOX_HEIGHT);
    }

    private static int colorChannelValue(int color, ColorChannel channel) {
        switch (channel) {
            case RED: return Color.red(color);
            case GREEN: return Color.green(color);
            case BLUE: return Color.blue(color);
            case ALPHA: return Color.alpha(color);
            default: return 0;
        }
    }

    private static int colorChannelStart(int color, ColorChannel channel) {
        switch (channel) {
            case RED: return Color.argb(255, 0, Color.green(color), Color.blue(color));
            case GREEN: return Color.argb(255, Color.red(color), 0, Color.blue(color));
            case BLUE: return Color.argb(255, Color.red(color), Color.green(color), 0);
            case ALPHA: return Color.argb(0, Color.red(color), Color.green(color), Color.blue(color));
            default: return color;
        }
    }

    private static int colorChannelEnd(int color, ColorChannel channel) {
        switch (channel) {
            case RED: return Color.argb(255, 255, Color.green(color), Color.blue(color));
            case GREEN: return Color.argb(255, Color.red(color), 255, Color.blue(color));
            case BLUE: return Color.argb(255, Color.red(color), Color.green(color), 255);
            case ALPHA: return Color.argb(255, Color.red(color), Color.green(color), Color.blue(color));
            default: return color;
        }
    }

    private UiRect sliderTouchBounds(UiRect row) {
        UiRect track = sliderTrackBounds(row);
        return new UiRect(track.x - 4.0f, row.y + 3.0f,
                track.width + 8.0f, SETTING_ROW_HEIGHT - 6.0f);
    }

    private static boolean isSlider(ReferenceSetting setting) {
        return setting.type == ReferenceSetting.Type.INT
                || setting.type == ReferenceSetting.Type.DOUBLE;
    }

    private void updateSliderFromX(ReferenceSetting setting, float x,
                                   float trackX, float trackWidth) {
        float ratio = MD3Theme.clamp((x - trackX) / trackWidth, 0.0f, 1.0f);
        float value = setting.min + (setting.max - setting.min) * ratio;
        value = Math.round(value / setting.step) * setting.step;
        value = MD3Theme.clamp(value, setting.min, setting.max);
        setting.value = setting.type == ReferenceSetting.Type.INT
                ? Math.round(value) : (double) value;
    }

    private SettingHit findSettingHit(float x, float y) {
        if (layout == null || selectedModule == null || clientSettingMode) return null;
        UiRect bounds = layout.detail;
        UiRect header = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                bounds.y + 34.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f, 36.0f);
        UiRect viewport = new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET,
                header.bottom() + 6.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f,
                bounds.bottom() - header.bottom() - 10.0f);
        if (!viewport.contains(x, y)) return null;
        float rowY = viewport.y - detailScroll;
        for (ReferenceSetting setting : selectedModule.settings) {
            if (!setting.visible) continue;
            float height = settingRowHeight(setting);
            UiRect row = new UiRect(viewport.x, rowY, viewport.width, height);
            if (row.contains(x, y)) return new SettingHit(setting, row);
            rowY += height + MD3Theme.ROW_GAP;
        }
        return null;
    }

    private void collapseOtherEnums(ReferenceSetting selected) {
        if (selectedModule == null) return;
        for (ReferenceSetting setting : selectedModule.settings) {
            if (setting != selected && setting.type == ReferenceSetting.Type.ENUM) {
                setting.expanded = false;
            }
        }
    }

    private void beginSearchInput() {
        if (!searchInputActive) setSearchInput(searchQuery);
        searchInputActive = true;
        applySearchQuery(searchInput.toString());
        requestFocus();
        InputMethodManager manager = (InputMethodManager) getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.restartInput(this);
            manager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT);
        }
        invalidate();
    }

    private void finishSearchInput() {
        searchInputActive = false;
        applySearchQuery(searchInput.toString());
        InputMethodManager manager = (InputMethodManager) getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(getWindowToken(), 0);
    }

    private void setSearchInput(String text) {
        searchInput.replace(0, searchInput.length(), text == null ? "" : text);
        Selection.setSelection(searchInput, searchInput.length());
        applySearchQuery(searchInput.toString());
    }

    private String currentSearchQuery() {
        return searchInputActive ? searchInput.toString() : searchQuery;
    }

    @Override
    public boolean onCheckIsTextEditor() {
        return searchInputActive;
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
        if (!searchInputActive) return null;
        outAttrs.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES;
        outAttrs.imeOptions = EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI;
        outAttrs.initialSelStart = Selection.getSelectionStart(searchInput);
        outAttrs.initialSelEnd = Selection.getSelectionEnd(searchInput);
        return new BaseInputConnection(this, true) {
            @Override
            public Editable getEditable() {
                return searchInput;
            }

            @Override
            public boolean performEditorAction(int actionCode) {
                if (actionCode == EditorInfo.IME_ACTION_SEARCH) {
                    finishSearchInput();
                    return true;
                }
                return super.performEditorAction(actionCode);
            }
        };
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (searchInputActive && keyCode == KeyEvent.KEYCODE_DEL) {
            int start = Selection.getSelectionStart(searchInput);
            int end = Selection.getSelectionEnd(searchInput);
            if (start != end) searchInput.delete(Math.min(start, end), Math.max(start, end));
            else if (start > 0) searchInput.delete(start - 1, start);
            applySearchQuery(searchInput.toString());
            return true;
        }
        if (searchInputActive && keyCode == KeyEvent.KEYCODE_ENTER) {
            finishSearchInput();
            return true;
        }
        if (searchInputActive && event != null && event.getUnicodeChar() != 0) {
            int start = Math.max(0, Selection.getSelectionStart(searchInput));
            int end = Math.max(start, Selection.getSelectionEnd(searchInput));
            searchInput.replace(start, end, String.valueOf((char) event.getUnicodeChar()));
            applySearchQuery(searchInput.toString());
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void applySearchQuery(String query) {
        searchQuery = query == null ? "" : query.trim();
        moduleScroll = 0.0f;
        detailScroll = 0.0f;
        List<ReferenceModule> matches = catalog.modules(selectedCategory, searchQuery);
        if (matches.isEmpty()) {
            selectedModule = null;
        } else if (selectedModule == null || !matches.contains(selectedModule)) {
            selectedModule = matches.get(0);
        }
        invalidate();
    }

    private void drawSearchClear(Canvas canvas, UiRect bounds) {
        canvas.save();
        canvas.rotate(45.0f, bounds.centerX(), bounds.centerY());
        renderer.roundRect(canvas, bounds.centerX() - 3.5f, bounds.centerY() - 0.6f,
                7.0f, 1.2f, 0.6f, MD3Theme.TEXT_MUTED);
        renderer.roundRect(canvas, bounds.centerX() - 0.6f, bounds.centerY() - 3.5f,
                1.2f, 7.0f, 0.6f, MD3Theme.TEXT_MUTED);
        canvas.restore();
    }

    private String ellipsize(String text, float scale, float maxWidth) {
        if (renderer.textWidth(text, scale) <= maxWidth) return text;
        String suffix = "…";
        int length = text.length();
        while (length > 0
                && renderer.textWidth(text.substring(0, length) + suffix, scale) > maxWidth) {
            length--;
        }
        return length == 0 ? suffix : text.substring(0, length) + suffix;
    }

    private void showTextEditor(ReferenceSetting setting) {
        EditText input = new EditText(getContext());
        input.setSingleLine(true);
        input.setText(String.valueOf(setting.value));
        input.setSelection(input.length());
        String lowerName = setting.name.toLowerCase(Locale.ROOT);
        if (lowerName.contains("password") || lowerName.contains("cookie")) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle(catalog.settingName(selectedModule, setting))
                .setView(input)
                .setNegativeButton(catalog.text("Cancel"), null)
                .setPositiveButton(catalog.text("OK"), (dialogInterface, which) ->
                        setting.value = input.getText().toString())
                .create();
        showEditorDialog(dialog);
    }

    private void showEditorDialog(AlertDialog dialog) {
        if (overlayMode && dialog.getWindow() != null) {
            dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        }
        dialog.setOnDismissListener(ignored -> {
            if (editorDialog == dialog) editorDialog = null;
        });
        editorDialog = dialog;
        dialog.show();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private UiRect moduleSearchBounds() {
        return new UiRect(layout.modules.right() - 6.0f - 94.0f,
                layout.modules.y + 8.0f, 94.0f, 18.0f);
    }

    private UiRect searchClearBounds() {
        UiRect search = moduleSearchBounds();
        return new UiRect(search.right() - 16.0f, search.y, 16.0f, search.height);
    }

    private UiRect moduleViewport() {
        return new UiRect(layout.modules.x + MD3Theme.PANEL_VIEWPORT_INSET,
                layout.modules.y + 34.0f,
                layout.modules.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f,
                layout.modules.height - 40.0f);
    }

    private UiRect moduleToggleBounds(UiRect row) {
        return new UiRect(row.right() - MD3Theme.ROW_TRAILING_INSET - MD3Theme.SWITCH_WIDTH,
                row.y + (row.height - MD3Theme.SWITCH_HEIGHT) * 0.5f,
                MD3Theme.SWITCH_WIDTH, MD3Theme.SWITCH_HEIGHT);
    }

    private UiRect clientTabBounds(UiRect bounds) {
        return new UiRect(bounds.x + MD3Theme.PANEL_VIEWPORT_INSET, bounds.y + 28.0f,
                bounds.width - MD3Theme.PANEL_VIEWPORT_INSET * 2.0f, 26.0f);
    }

    private float clientGroupHeight(int groupIndex, int count) {
        return clientGroupsExpanded[groupIndex] ? 30.0f + 8.0f + count * 31.0f : 30.0f;
    }

    private void drawClientGroup(Canvas canvas, UiRect bounds, String label, int count, int groupIndex) {
        boolean expanded = clientGroupsExpanded[groupIndex];
        renderer.roundRect(canvas, bounds.x, bounds.y, bounds.width, bounds.height,
                MD3Theme.CARD_RADIUS, MD3Theme.OUTLINE_SOFT);
        renderer.roundRect(canvas, bounds.x + 1.0f, bounds.y + 1.0f,
                bounds.width - 2.0f, bounds.height - 2.0f,
                MD3Theme.CARD_RADIUS - 1.0f,
                expanded ? MD3Theme.SURFACE_CONTAINER : MD3Theme.SURFACE_CONTAINER_LOW);
        float labelY = bounds.y + (30.0f - renderer.textHeight(0.66f)) * 0.5f;
        renderer.text(canvas, label, bounds.x + MD3Theme.ROW_CONTENT_INSET + 2.0f,
                labelY, 0.66f, MD3Theme.TEXT_PRIMARY);
        String countLabel = Integer.toString(count);
        float countWidth = renderer.textWidth(countLabel, 0.46f) + 10.0f;
        float countX = bounds.right() - MD3Theme.ROW_TRAILING_INSET - 20.0f - countWidth;
        float countY = bounds.y + 8.0f;
        renderer.roundRect(canvas, countX, countY, countWidth, 14.0f, 7.0f,
                MD3Theme.withAlpha(MD3Theme.SECONDARY_CONTAINER, 210));
        renderer.text(canvas, countLabel,
                countX + (countWidth - renderer.textWidth(countLabel, 0.46f)) * 0.5f,
                countY + (14.0f - renderer.textHeight(0.46f)) * 0.5f,
                0.46f, MD3Theme.ON_SECONDARY_CONTAINER);
        renderer.triangle(canvas, bounds.right() - MD3Theme.ROW_TRAILING_INSET - 6.0f,
                bounds.y + 15.0f, 3.0f, expanded ? 1.0f : 0.0f, MD3Theme.TEXT_MUTED);
        if (!expanded) return;
        String[] rows = clientRows(groupIndex);
        float rowY = bounds.y + 34.0f;
        for (String rowLabel : rows) {
            UiRect row = new UiRect(bounds.x + 4.0f, rowY, bounds.width - 8.0f, 28.0f);
            renderer.roundRect(canvas, row.x, row.y, row.width, row.height,
                    MD3Theme.CARD_RADIUS, MD3Theme.rowSurface(row.contains(pointerX, pointerY) ? 1.0f : 0.0f));
            renderer.text(canvas, catalog.text(rowLabel), row.x + MD3Theme.ROW_CONTENT_INSET,
                    row.y + (row.height - renderer.textHeight(0.68f)) * 0.5f,
                    0.68f, MD3Theme.TEXT_PRIMARY);
            rowY += 31.0f;
        }
    }

    private void handleClientGeneralClick(float x, float y, UiRect content) {
        String[] groups = {"General", "Anti Cheat", "Appearance", "Notification"};
        int[] counts = {9, 3, 7, 6};
        float rowY = content.y - clientScroll + 28.0f + MD3Theme.ROW_GAP;
        for (int i = 0; i < groups.length; i++) {
            float height = clientGroupHeight(i, counts[i]);
            UiRect header = new UiRect(content.x, rowY, content.width, 30.0f);
            if (header.contains(x, y)) {
                clientGroupsExpanded[i] = !clientGroupsExpanded[i];
                return;
            }
            rowY += height + MD3Theme.ROW_GAP;
        }
    }

    private String[] clientRows(int groupIndex) {
        switch (groupIndex) {
            case 0:
                return new String[] {"Gui Keybind", "Module Sort", "Language",
                        "Render Scale", "I18n Fallback", "Font Anti Aliasing", "Font",
                        "Font Glyphs Per Frame", "Replace Minecraft Font"};
            case 1:
                return new String[] {"Rotation Mode", "Modify Crosshair", "Hide Mode"};
            case 2:
                return new String[] {"Theme Preset", "Custom Icon", "Custom Title",
                        "Use MainMenu", "MainMenu Background", "Show Welcome Screen"};
            case 3:
                return new String[] {"Sound Notify", "Chat Notify", "Animated Chat Prefix",
                        "Chat Prefix Color Start", "Chat Prefix Color End", "Chat Prefix Gradient Speed"};
            default:
                return new String[0];
        }
    }

    private void drawSwitch(Canvas canvas, UiRect bounds, float progress) {
        renderer.roundRect(canvas, bounds.x, bounds.y, bounds.width, bounds.height,
                bounds.height * 0.5f, MD3Theme.switchTrack(progress));
        float knobSize = MD3Theme.SWITCH_HANDLE_SIZE_OFF
                + (MD3Theme.SWITCH_HANDLE_SIZE_ON - MD3Theme.SWITCH_HANDLE_SIZE_OFF) * progress;
        float inset = MD3Theme.SWITCH_HANDLE_INSET_OFF
                + (MD3Theme.SWITCH_HANDLE_INSET_ON - MD3Theme.SWITCH_HANDLE_INSET_OFF) * progress;
        float centerX = bounds.x + inset + knobSize * 0.5f
                + (bounds.width - inset * 2.0f - knobSize) * progress;
        renderer.roundRect(canvas, centerX - knobSize * 0.5f,
                bounds.centerY() - knobSize * 0.5f, knobSize, knobSize,
                knobSize * 0.5f, MD3Theme.switchKnob(progress));
    }

    private void drawSegmented(Canvas canvas, UiRect bounds, String left, String right, float progress) {
        float innerX = bounds.x + 1.0f;
        float innerY = bounds.y + 1.0f;
        float innerW = bounds.width - 2.0f;
        float innerH = bounds.height - 2.0f;
        float segment = innerW * 0.5f;
        renderer.roundRect(canvas, bounds.x, bounds.y, bounds.width, bounds.height,
                MD3Theme.CONTROL_RADIUS, MD3Theme.OUTLINE_SOFT);
        renderer.roundRect(canvas, innerX, innerY, innerW, innerH,
                MD3Theme.CONTROL_RADIUS - 1.0f, MD3Theme.SURFACE_CONTAINER_HIGH);
        renderer.rect(canvas, innerX + segment - 0.5f, innerY + 3.0f,
                1.0f, innerH - 6.0f, MD3Theme.OUTLINE_SOFT);
        renderer.roundRect(canvas, innerX + 1.5f + segment * progress,
                innerY + 1.5f, segment - 3.0f, innerH - 3.0f,
                Math.max(4.0f, MD3Theme.CONTROL_RADIUS - 2.0f), MD3Theme.SECONDARY_CONTAINER);
        float textY = innerY + (innerH - renderer.textHeight(0.52f)) * 0.5f;
        renderer.text(canvas, left, innerX + (segment - renderer.textWidth(left, 0.52f)) * 0.5f,
                textY, 0.52f, MD3Theme.lerp(MD3Theme.ON_SECONDARY_CONTAINER,
                        MD3Theme.TEXT_MUTED, progress));
        renderer.text(canvas, right, innerX + segment
                        + (segment - renderer.textWidth(right, 0.52f)) * 0.5f,
                textY, 0.52f, MD3Theme.lerp(MD3Theme.TEXT_MUTED,
                        MD3Theme.ON_SECONDARY_CONTAINER, progress));
    }

    private void drawScrollbar(Canvas canvas, UiRect viewport, float scroll,
                               float maxScroll, float contentHeight) {
        if (maxScroll <= 0.0f || contentHeight <= 0.0f) return;
        float thumbHeight = Math.max(14.0f, viewport.height * viewport.height / contentHeight);
        float thumbY = viewport.y + (viewport.height - thumbHeight) * (scroll / maxScroll);
        renderer.roundRect(canvas, viewport.right() - 2.0f, thumbY, 1.5f,
                thumbHeight, 0.75f, MD3Theme.withAlpha(MD3Theme.OUTLINE, 64));
    }

    private void ensureSelectedModule() {
        List<ReferenceModule> modules = catalog.modules(selectedCategory, "");
        if (modules.isEmpty()) selectedModule = null;
        else if (selectedModule == null || selectedModule.category != selectedCategory) {
            selectedModule = modules.get(0);
        }
    }

    private static int withProgressAlpha(int color, float progress) {
        return MD3Theme.withAlpha(color,
                Math.round(android.graphics.Color.alpha(color) * MD3Theme.clamp(progress, 0.0f, 1.0f)));
    }

    private static String formatNumber(float number) {
        if (Math.abs(number - Math.round(number)) < 0.0001f) return Integer.toString(Math.round(number));
        return String.format(Locale.ROOT, "%.2f", number).replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    private static final class SettingHit {
        final ReferenceSetting setting;
        final UiRect row;

        SettingHit(ReferenceSetting setting, UiRect row) {
            this.setting = setting;
            this.row = row;
        }
    }

    private enum ColorChannel {
        RED("R"),
        GREEN("G"),
        BLUE("B"),
        ALPHA("A");

        final String label;

        ColorChannel(String label) {
            this.label = label;
        }
    }

    private enum ColorDragTarget {
        NONE(null),
        SATURATION_BRIGHTNESS(null),
        HUE(null),
        RED(ColorChannel.RED),
        GREEN(ColorChannel.GREEN),
        BLUE(ColorChannel.BLUE),
        ALPHA(ColorChannel.ALPHA);

        final ColorChannel channel;

        ColorDragTarget(ColorChannel channel) {
            this.channel = channel;
        }

        static ColorDragTarget forChannel(ColorChannel channel) {
            switch (channel) {
                case RED: return RED;
                case GREEN: return GREEN;
                case BLUE: return BLUE;
                case ALPHA: return ALPHA;
                default: return NONE;
            }
        }
    }

    private enum TouchArea { NONE, MODULE_LIST, DETAIL, CLIENT_SETTINGS, SLIDER, COLOR_PICKER }
}
