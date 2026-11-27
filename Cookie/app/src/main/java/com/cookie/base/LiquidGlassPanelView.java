package com.cookie.base;

import android.annotation.SuppressLint;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.liquidglass.LiquidGlassView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * THESIS: Cookie is a desktop-quality settings surface suspended above the
 * user's current Android context, never a game launcher.
 * OWN-WORLD: cool translucent panes, restrained blue activation, broad
 * rounded geometry, and a quiet Mac-style utility header.
 * STORY: choose a category, inspect the states, and long-press a module to
 * reveal only the controls needed to tune it.
 * FIRST VIEWPORT: a frosted left navigation pane (traffic lights and Cookie)
 * sits beside a liquid right workspace with its own compact search and Home row.
 * FORM: code-led native Android surface, fixed direction from user brief.
 * FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, and DESIGN.md
 */
@SuppressLint("ViewConstructor")
public final class LiquidGlassPanelView extends FrameLayout {

    public interface Host {
        void requestDismissPanel();

        void requestMovePanel(int deltaX, int deltaY);

        void requestTheme(GlassPalette.ThemeMode mode);

        void requestTogglePanelSize();
    }

    private static final String BOARD = "Board";
    private static final String[] CATEGORIES = {
            BOARD, "Combat", "Movement", "Render", "Player", "World", "Misc"
    };
    private static final float PANEL_CORNER_RADIUS_DP = 22f;
    private static final float SURFACE_CORNER_RADIUS_DP = 18f;
    private static final float CONTROL_CORNER_RADIUS_DP = 14f;
    private static final float INSET_CORNER_RADIUS_DP = 12f;

    private final Host host;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF borderBounds = new RectF();
    private final Map<String, List<ModuleSpec>> catalog;
    private final AccountSnapshot accountSnapshot;
    private final boolean compact;
    private final boolean narrow;
    private final Map<String, TextView> categoryViews = new LinkedHashMap<>();
    private LinearLayout categoryRows;
    private View categorySelectionHighlight;
    private GlassPalette palette;
    private GlassPalette previousPalette;
    private GlassPalette.ThemeMode themeMode;
    private GradientDrawable moduleSurfaceBackground;
    private GradientDrawable searchSurfaceBackground;
    private LiquidGlassView rightGlassMaterial;
    private float themeProgress = 1f;
    private FrameLayout contentLayer;
    private FrameLayout popupLayer;
    private FrameLayout moduleSlot;
    private EditText searchField;
    private ValueAnimator categorySelectionAnimator;
    private int categorySelectionTransitionGeneration;
    private ValueAnimator modulePageAnimator;
    private int modulePageTransitionGeneration;
    private String selectedCategory = "Combat";
    private String searchQuery = "";
    private boolean suppressSearchUpdates;
    private float titleLastX;
    private float titleLastY;
    private boolean titleDragging;
    private int glassOpacity = 86;

    public LiquidGlassPanelView(
            Context context,
            GlassPalette.ThemeMode themeMode,
            Map<String, List<ModuleSpec>> catalog,
            AccountSnapshot accountSnapshot,
            boolean compact,
            boolean narrow,
            Host host
    ) {
        super(context);
        this.host = host;
        this.themeMode = themeMode;
        this.catalog = catalog;
        this.accountSnapshot = accountSnapshot;
        this.compact = compact;
        this.narrow = narrow;
        this.palette = GlassPalette.resolve(context, themeMode);
        this.previousPalette = palette;
        restoreGlassOpacity();
        syncAppearanceSelection();
        setFocusableInTouchMode(true);
        requestFocus();
        setWillNotDraw(false);
        setElevation(dp(22));
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        dp(PANEL_CORNER_RADIUS_DP));
            }
        });
        buildWindow(false);
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelCategorySelectionTransition();
        cancelModulePageTransition();
        super.onDetachedFromWindow();
    }

    public void applyTheme(GlassPalette.ThemeMode mode, boolean animate) {
        animate = animate && ValueAnimator.areAnimatorsEnabled();
        themeMode = mode;
        previousPalette = palette;
        palette = GlassPalette.resolve(getContext(), mode);
        syncAppearanceSelection();
        themeProgress = animate ? 0f : 1f;
        buildWindow(animate);
        if (!animate) {
            invalidate();
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(420L);
        animator.setInterpolator(new PathInterpolator(.2f, .8f, .2f, 1f));
        animator.addUpdateListener(animation -> {
            themeProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public void onSystemAppearanceChanged() {
        if (themeMode == GlassPalette.ThemeMode.ADAPTIVE) {
            applyTheme(themeMode, true);
        }
    }

    public boolean isCompactLayout() {
        return compact;
    }

    public boolean isNarrowLayout() {
        return narrow;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            View focused = findFocus();
            if (focused instanceof EditText) {
                InputMethodManager inputMethodManager = getContext().getSystemService(
                        InputMethodManager.class);
                if (inputMethodManager != null) {
                    inputMethodManager.hideSoftInputFromWindow(focused.getWindowToken(), 0);
                }
                focused.clearFocus();
                return true;
            }
            host.requestDismissPanel();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float radius = dp(PANEL_CORNER_RADIUS_DP);
        // The outer View deliberately has no fill. It is only the rounded
        // clipping boundary and edge highlight; visible glass belongs to the
        // left sidebar and right workspace, so no full-width rectangle leaks
        // through their gap.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(GlassPalette.withAlpha(
                GlassPalette.blend(previousPalette.glassStroke, palette.glassStroke, themeProgress),
                palette.dark ? 82 : 90));
        borderBounds.set(dp(.5f), dp(.5f), getWidth() - dp(.5f), getHeight() - dp(.5f));
        canvas.drawRoundRect(borderBounds, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void buildWindow(boolean animate) {
        cancelCategorySelectionTransition();
        cancelModulePageTransition();
        dismissPopup();
        categoryViews.clear();
        categoryRows = null;
        categorySelectionHighlight = null;
        removeAllViews();

        contentLayer = new FrameLayout(getContext());
        contentLayer.setPadding(dp(1), dp(1), dp(1), dp(1));
        addView(contentLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout window = new LinearLayout(getContext());
        window.setOrientation(LinearLayout.HORIZONTAL);
        contentLayer.addView(window, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        View sidebar = buildSidebarPane();
        LinearLayout.LayoutParams sidebarParams = new LinearLayout.LayoutParams(
                dp(compact ? (narrow ? 84 : 104) : 224), ViewGroup.LayoutParams.MATCH_PARENT);
        window.addView(sidebar, sidebarParams);

        View contentDivider = buildPaneDivider();
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(dp(1),
                ViewGroup.LayoutParams.MATCH_PARENT);
        dividerParams.topMargin = dp(narrow ? 8 : 14);
        dividerParams.bottomMargin = dp(narrow ? 8 : 14);
        window.addView(contentDivider, dividerParams);

        View moduleArea = buildModuleArea();
        int workspaceInset = dp(narrow ? 3 : 6);
        LinearLayout.LayoutParams moduleParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        moduleParams.setMargins(workspaceInset, workspaceInset, workspaceInset, workspaceInset);
        window.addView(moduleArea, moduleParams);

        popupLayer = new FrameLayout(getContext());
        popupLayer.setClipChildren(false);
        popupLayer.setClipToPadding(false);
        addView(popupLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        updateCategorySelection(false);
        showModulePage(selectedCategory, false);
        if (animate) {
            contentLayer.setAlpha(.52f);
            contentLayer.setScaleX(.985f);
            contentLayer.setScaleY(.985f);
            contentLayer.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(360L)
                    .setInterpolator(new PathInterpolator(.16f, .8f, .2f, 1f))
                    .start();
        }
    }

    private View buildSidebarPane() {
        LinearLayout pane = new LinearLayout(getContext());
        pane.setOrientation(LinearLayout.VERTICAL);
        pane.setBackground(solidShape(
                palette.sidebarSolid,
                0,
                Color.TRANSPARENT
        ));
        pane.addView(buildSidebarHeader(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ));

        pane.addView(buildSidebar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));
        return pane;
    }

    private View buildSidebarHeader() {
        DragTitleBar bar = new DragTitleBar(getContext());
        int inset = dp(narrow ? 6 : 12);

        View lights = createTrafficLights();
        FrameLayout.LayoutParams lightsParams = new FrameLayout.LayoutParams(dp(72), dp(48),
                Gravity.START | Gravity.CENTER_VERTICAL);
        lightsParams.leftMargin = inset;
        bar.addView(lights, lightsParams);

        if (!narrow) {
            TextView projectName = text(compact ? "C" : "Cookie", compact ? 14 : 16,
                    palette.sidebarTextPrimary, LiquidTypography.semibold(getContext()));
            projectName.setGravity(Gravity.CENTER_VERTICAL);
            projectName.setSingleLine(true);
            projectName.setEllipsize(android.text.TextUtils.TruncateAt.END);
            projectName.setContentDescription("Cookie");
            FrameLayout.LayoutParams nameParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48),
                    Gravity.START | Gravity.CENTER_VERTICAL);
            nameParams.leftMargin = inset + dp(72) + dp(compact ? 2 : 8);
            nameParams.rightMargin = dp(8);
            bar.addView(projectName, nameParams);
        }
        return bar;
    }

    private View buildPaneDivider() {
        View divider = new View(getContext());
        divider.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{
                Color.TRANSPARENT,
                palette.sidebarDivider,
                Color.TRANSPARENT
        }));
        return divider;
    }

    private View buildModuleHeader() {
        DragTitleBar bar = new DragTitleBar(getContext());
        int inset = dp(narrow ? 6 : 12);
        int homeWidth = dp(compact ? (narrow ? 56 : 62) : 70);

        FrameLayout searchTarget = new FrameLayout(getContext());
        View searchChrome = new View(getContext());
        searchSurfaceBackground = frostedShape(
                palette.controlSurfaceTop,
                palette.controlSurfaceBottom,
                dp(CONTROL_CORNER_RADIUS_DP),
                GlassPalette.withAlpha(palette.glassStroke, palette.dark ? 84 : 92)
        );
        searchSurfaceBackground.setAlpha(controlSurfaceAlpha());
        searchChrome.setBackground(searchSurfaceBackground);
        searchTarget.addView(searchChrome, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34), Gravity.CENTER_VERTICAL
        ));

        EditText search = new EditText(getContext());
        search.setTextSize(13);
        search.setTextColor(palette.textPrimary);
        search.setHintTextColor(GlassPalette.withAlpha(palette.textSecondary,
                palette.dark ? 214 : 186));
        search.setTypeface(LiquidTypography.medium(getContext()));
        search.setSingleLine(true);
        search.setMaxLines(1);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setIncludeFontPadding(false);
        search.setHint("Search");
        search.setContentDescription("Search modules in the current category");
        search.setInputType(InputType.TYPE_CLASS_TEXT);
        search.setImeOptions(EditorInfo.IME_ACTION_DONE);
        search.setPadding(dp(13), 0, dp(13), 0);
        search.setBackground(new ColorDrawable(Color.TRANSPARENT));
        search.setText(searchQuery);
        search.setSelection(search.length());
        searchField = search;
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
                // No pre-processing is needed.
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                // Filter after the editable has accepted the new text.
            }

            @Override
            public void afterTextChanged(Editable text) {
                if (suppressSearchUpdates) {
                    return;
                }
                String nextQuery = text.toString().trim().toLowerCase(Locale.ROOT);
                if (nextQuery.equals(searchQuery)) {
                    return;
                }
                searchQuery = nextQuery;
                showModulePage(selectedCategory, false);
            }
        });
        searchTarget.addView(search, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        FrameLayout.LayoutParams searchParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.CENTER_VERTICAL);
        searchParams.leftMargin = inset;
        searchParams.rightMargin = inset + homeWidth + dp(6);
        bar.addView(searchTarget, searchParams);

        TextView home = text("Home", 14, palette.textPrimary,
                LiquidTypography.semibold(getContext()));
        home.setGravity(Gravity.CENTER);
        home.setSingleLine(true);
        home.setContentDescription("Open Board");
        home.setClickable(true);
        home.setFocusable(true);
        applyAppleControlPressFeedback(home);
        home.setOnClickListener(v -> showBoard());
        FrameLayout.LayoutParams homeParams = new FrameLayout.LayoutParams(homeWidth, dp(48),
                Gravity.END | Gravity.CENTER_VERTICAL);
        homeParams.rightMargin = inset;
        bar.addView(home, homeParams);
        return bar;
    }

    private View createTrafficLights() {
        LinearLayout lights = new LinearLayout(getContext());
        lights.setGravity(Gravity.CENTER_VERTICAL);
        lights.setPadding(0, 0, dp(2), 0);
        addTrafficLight(lights, Color.rgb(255, 96, 92), "Close control panel",
                v -> host.requestDismissPanel());
        addTrafficLight(lights, Color.rgb(255, 189, 68), "Minimize to floating orb",
                v -> host.requestDismissPanel());
        addTrafficLight(lights, Color.rgb(40, 202, 96), "Resize control panel",
                v -> host.requestTogglePanelSize());
        return lights;
    }

    private void addTrafficLight(
            LinearLayout container,
            int color,
            String description,
            View.OnClickListener listener
    ) {
        TrafficLightDotView dot = new TrafficLightDotView(getContext(), color);
        dot.setContentDescription(description);
        dot.setOnClickListener(listener);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(20), dp(48));
        if (container.getChildCount() > 0) {
            dotParams.leftMargin = dp(1);
        }
        container.addView(dot, dotParams);
    }

    private View buildSidebar() {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        int inset = dp(narrow ? 5 : 9);
        scroll.setPadding(inset, dp(12), inset, dp(10));
        scroll.setBackground(new ColorDrawable(Color.TRANSPARENT));

        FrameLayout categoryStack = new FrameLayout(getContext());
        View selectionHighlight = new View(getContext());
        selectionHighlight.setBackground(createCategorySelectionHighlight());
        selectionHighlight.setAlpha(0f);
        categorySelectionHighlight = selectionHighlight;
        categoryStack.addView(selectionHighlight, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.TOP | Gravity.START
        ));

        LinearLayout sidebar = new LinearLayout(getContext());
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setPadding(0, dp(2), 0, dp(4));
        categoryRows = sidebar;
        for (String category : CATEGORIES) {
            TextView row = text(category, narrow ? 12 : 14, palette.sidebarTextSecondary,
                    LiquidTypography.medium(getContext()));
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(narrow ? 8 : 14), 0, dp(narrow ? 6 : 10), 0);
            row.setMinHeight(dp(48));
            row.setClickable(true);
            row.setFocusable(true);
            row.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.setSingleLine(true);
            row.setContentDescription("Show " + category + " modules");
            row.setOnClickListener(v -> selectCategory(category));
            row.setOnHoverListener((view, event) -> {
                if (!category.equals(selectedCategory) && ValueAnimator.areAnimatorsEnabled()) {
                    if (event.getActionMasked() == MotionEvent.ACTION_HOVER_ENTER) {
                        view.animate().alpha(.90f).setDuration(120L).start();
                    } else if (event.getActionMasked() == MotionEvent.ACTION_HOVER_EXIT) {
                        view.animate().alpha(.82f).setDuration(150L).start();
                    }
                }
                return false;
            });
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            rowParams.bottomMargin = dp(4);
            sidebar.addView(row, rowParams);
            categoryViews.put(category, row);
        }
        categoryStack.addView(sidebar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        scroll.addView(categoryStack, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private View buildModuleArea() {
        FrameLayout rightGlassHost = new FrameLayout(getContext());
        rightGlassHost.setClipChildren(true);
        rightGlassHost.setClipToPadding(true);
        rightGlassHost.setClipToOutline(true);
        rightGlassHost.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        dp(SURFACE_CORNER_RADIUS_DP));
            }
        });

        View frostUnderlay = new View(getContext());
        LinearLayout moduleArea = new LinearLayout(getContext());
        moduleArea.setOrientation(LinearLayout.VERTICAL);
        moduleSurfaceBackground = frostedShape(
                palette.liquidSurfaceTop,
                palette.liquidSurfaceBottom,
                dp(SURFACE_CORNER_RADIUS_DP),
                GlassPalette.withAlpha(palette.glassStroke, palette.dark ? 78 : 86)
        );
        moduleSurfaceBackground.setAlpha(surfaceAlpha());
        frostUnderlay.setBackground(moduleSurfaceBackground);
        rightGlassHost.addView(frostUnderlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        rightGlassMaterial = new LiquidGlassView(getContext());
        configureRightFrostedMaterial(rightGlassMaterial, frostUnderlay);
        rightGlassHost.addView(rightGlassMaterial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        moduleArea.setBackgroundColor(Color.TRANSPARENT);
        moduleArea.addView(buildModuleHeader(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ));

        moduleSlot = new FrameLayout(getContext());
        moduleSlot.setClipChildren(false);
        moduleSlot.setClipToPadding(false);
        int inset = dp(narrow ? 6 : 10);
        moduleSlot.setPadding(inset, dp(8), inset, dp(10));
        moduleArea.addView(moduleSlot, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));
        rightGlassHost.addView(moduleArea, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return rightGlassHost;
    }

    private void configureRightFrostedMaterial(LiquidGlassView glass, View backdropSource) {
        glass.setBackdropSource(backdropSource);
        glass.setCornerRadius(dp(SURFACE_CORNER_RADIUS_DP));
        glass.setEnableDynamicBackground(false);
        glass.setEnableBackdropBlur(true);
        glass.setBlurAmount(.10f);
        glass.setSaturation(112f);

        // This pane is intentionally frosted rather than liquid: retain a
        // restrained rim while removing lens distortion, dispersion and
        // container-wide press deformation. The original content is a later
        // sibling, so it is never part of the blurred backdrop.
        glass.setRefractionHeight(0f);
        glass.setDisplacementScale(0f);
        glass.setDispersionStrength(0f);
        glass.setEnableChromaticAberration(false);
        glass.setEnableChromaticDispersion(false);
        glass.setEnableSensorHighlight(false);
        glass.setEnableAdaptiveTint(false);
        glass.setEnablePressEffect(false);
        glass.setElasticity(0f);
        glass.setEnableShadow(false);
        glass.setEnableEdgeHighlight(true);
        glass.setEdgeHighlightBorderWidth(dp(1));
        glass.setEdgeHighlightOpacity(palette.dark ? 34f : 24f);
        glass.setCollectFrameStats(false);
    }

    private void selectCategory(String category) {
        if (BOARD.equals(category)) {
            showBoard();
            return;
        }
        if (category.equals(selectedCategory)) {
            return;
        }
        selectedCategory = category;
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        updateCategorySelection(animate);
        showModulePage(category, animate);
    }

    private void showBoard() {
        clearSearchForBoard();
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        if (BOARD.equals(selectedCategory)) {
            showModulePage(BOARD, false);
            return;
        }
        selectedCategory = BOARD;
        updateCategorySelection(animate);
        showModulePage(BOARD, animate);
    }

    private void clearSearchForBoard() {
        searchQuery = "";
        if (searchField == null) {
            return;
        }
        suppressSearchUpdates = true;
        searchField.setText("");
        suppressSearchUpdates = false;
        InputMethodManager inputMethodManager = getContext().getSystemService(
                InputMethodManager.class);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
        }
        searchField.clearFocus();
    }

    private void updateCategorySelection(boolean animate) {
        animate = animate && ValueAnimator.areAnimatorsEnabled();
        TextView selectedRow = categoryViews.get(selectedCategory);
        if (selectedRow == null) {
            return;
        }
        cancelCategorySelectionTransition();

        if (categorySelectionHighlight == null || categoryRows == null) {
            applyCategorySelectionImmediately();
            return;
        }
        View highlight = categorySelectionHighlight;
        if (!highlight.isLaidOut() || !selectedRow.isLaidOut()) {
            applyCategorySelectionImmediately();
            selectedRow.post(() -> {
                if (categorySelectionHighlight == highlight
                        && categoryViews.get(selectedCategory) == selectedRow) {
                    highlight.setTranslationY(categoryHighlightTop(selectedRow));
                    highlight.setAlpha(1f);
                }
            });
            return;
        }

        float highlightTargetY = categoryHighlightTop(selectedRow);
        if (!animate) {
            applyCategorySelectionImmediately();
            highlight.setTranslationY(highlightTargetY);
            highlight.setAlpha(1f);
            return;
        }

        List<CategoryRowState> states = new ArrayList<>();
        for (Map.Entry<String, TextView> entry : categoryViews.entrySet()) {
            TextView row = entry.getValue();
            boolean selected = entry.getKey().equals(selectedCategory);
            row.animate().cancel();
            states.add(new CategoryRowState(
                    row,
                    row.getCurrentTextColor(), selected
                            ? palette.sidebarTextPrimary : palette.sidebarTextSecondary,
                    row.getAlpha(), selected ? 1f : .82f,
                    row.getScaleX(), selected ? 1f : .985f,
                    row.getScaleY(), selected ? 1f : .985f
            ));
        }

        final int transitionGeneration = ++categorySelectionTransitionGeneration;
        float highlightStartY = highlight.getTranslationY();
        float highlightStartAlpha = highlight.getAlpha();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        categorySelectionAnimator = animator;
        animator.setDuration(300L);
        animator.setInterpolator(new PathInterpolator(.16f, .84f, .18f, 1f));
        animator.addUpdateListener(animation -> {
            if (transitionGeneration != categorySelectionTransitionGeneration) {
                return;
            }
            float progress = (float) animation.getAnimatedValue();
            highlight.setTranslationY(lerp(highlightStartY, highlightTargetY, progress));
            highlight.setAlpha(lerp(highlightStartAlpha, 1f, progress));
            for (CategoryRowState state : states) {
                state.row.setTextColor(GlassPalette.blend(
                        state.startTextColor, state.targetTextColor, progress));
                state.row.setAlpha(lerp(state.startAlpha, state.targetAlpha, progress));
                state.row.setScaleX(lerp(state.startScaleX, state.targetScaleX, progress));
                state.row.setScaleY(lerp(state.startScaleY, state.targetScaleY, progress));
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (transitionGeneration != categorySelectionTransitionGeneration) {
                    return;
                }
                highlight.setTranslationY(highlightTargetY);
                highlight.setAlpha(1f);
                for (CategoryRowState state : states) {
                    state.applyTarget();
                }
                categorySelectionAnimator = null;
            }
        });
        animator.start();
    }

    private GradientDrawable createCategorySelectionHighlight() {
        return solidShape(
                palette.sidebarSelection,
                dp(CONTROL_CORNER_RADIUS_DP),
                palette.sidebarSelectionStroke
        );
    }

    private float categoryHighlightTop(TextView row) {
        return categoryRows.getTop() + row.getTop();
    }

    private void applyCategorySelectionImmediately() {
        for (Map.Entry<String, TextView> entry : categoryViews.entrySet()) {
            TextView row = entry.getValue();
            boolean selected = entry.getKey().equals(selectedCategory);
            row.animate().cancel();
            row.setTextColor(selected
                    ? palette.sidebarTextPrimary : palette.sidebarTextSecondary);
            row.setAlpha(selected ? 1f : .82f);
            row.setScaleX(selected ? 1f : .985f);
            row.setScaleY(selected ? 1f : .985f);
        }
    }

    private void cancelCategorySelectionTransition() {
        categorySelectionTransitionGeneration++;
        if (categorySelectionAnimator != null) {
            categorySelectionAnimator.cancel();
            categorySelectionAnimator = null;
        }
    }

    private void showModulePage(String category, boolean animate) {
        animate = animate && ValueAnimator.areAnimatorsEnabled();
        View incoming = createModulePage(category);
        View outgoing = mostVisibleModulePage();
        cancelModulePageTransition();
        retainOnlyModulePage(outgoing);
        if (!animate || outgoing == null) {
            moduleSlot.removeAllViews();
            addModulePage(incoming);
            return;
        }

        float outgoingStartAlpha = outgoing.getAlpha();
        float outgoingStartTranslation = outgoing.getTranslationX();
        addModulePage(incoming);
        incoming.setAlpha(0f);
        incoming.setTranslationX(dp(24));

        final int transitionGeneration = ++modulePageTransitionGeneration;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        modulePageAnimator = animator;
        animator.setDuration(290L);
        animator.setInterpolator(new PathInterpolator(.16f, .84f, .2f, 1f));
        animator.addUpdateListener(animation -> {
            if (transitionGeneration != modulePageTransitionGeneration) {
                return;
            }
            float progress = (float) animation.getAnimatedValue();
            outgoing.setAlpha(lerp(outgoingStartAlpha, 0f, progress));
            outgoing.setTranslationX(lerp(outgoingStartTranslation, -dp(16), progress));
            incoming.setAlpha(progress);
            incoming.setTranslationX(lerp(dp(24), 0f, progress));
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (transitionGeneration != modulePageTransitionGeneration) {
                    return;
                }
                if (outgoing.getParent() == moduleSlot) {
                    moduleSlot.removeView(outgoing);
                }
                incoming.setAlpha(1f);
                incoming.setTranslationX(0f);
                modulePageAnimator = null;
            }
        });
        animator.start();
    }

    private void addModulePage(View page) {
        moduleSlot.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private View mostVisibleModulePage() {
        if (moduleSlot == null || moduleSlot.getChildCount() == 0) {
            return null;
        }
        View visible = null;
        float highestAlpha = -1f;
        for (int index = 0; index < moduleSlot.getChildCount(); index++) {
            View child = moduleSlot.getChildAt(index);
            if (child.getAlpha() >= highestAlpha) {
                visible = child;
                highestAlpha = child.getAlpha();
            }
        }
        return visible;
    }

    private void retainOnlyModulePage(View retained) {
        if (moduleSlot == null) {
            return;
        }
        for (int index = moduleSlot.getChildCount() - 1; index >= 0; index--) {
            View child = moduleSlot.getChildAt(index);
            if (child != retained) {
                child.animate().cancel();
                moduleSlot.removeView(child);
            }
        }
    }

    private void cancelModulePageTransition() {
        modulePageTransitionGeneration++;
        if (modulePageAnimator != null) {
            modulePageAnimator.cancel();
            modulePageAnimator = null;
        }
    }

    private float lerp(float start, float end, float progress) {
        return start + (end - start) * progress;
    }

    private View createModulePage(String category) {
        if (BOARD.equals(category)) {
            return createBoardPage();
        }
        ScrollView scrollView = new ScrollView(getContext());
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout rows = new LinearLayout(getContext());
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, 0, 0, dp(12));
        List<ModuleSpec> modules = catalog.get(category);
        boolean hasMatches = false;
        if (modules != null) {
            for (ModuleSpec module : modules) {
                if (!moduleMatches(module)) {
                    continue;
                }
                if (hasMatches) {
                    View divider = new View(getContext());
                    divider.setBackgroundColor(GlassPalette.withAlpha(palette.divider,
                            palette.dark ? 56 : 38));
                    LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                    dividerParams.leftMargin = dp(16);
                    rows.addView(divider, dividerParams);
                }
                ModuleCardView card = new ModuleCardView(getContext(), module);
                rows.addView(card, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                hasMatches = true;
            }
        }
        if (!hasMatches) {
            TextView empty = text("No matching modules", 13, palette.textSecondary,
                    LiquidTypography.medium(getContext()));
            empty.setGravity(Gravity.CENTER_HORIZONTAL);
            empty.setPadding(dp(12), dp(28), dp(12), dp(12));
            rows.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }
        scrollView.addView(rows, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return scrollView;
    }

    private View createBoardPage() {
        ScrollView scrollView = new ScrollView(getContext());
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout rows = new LinearLayout(getContext());
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(4), 0, dp(12));

        TextView heading = text("Account", 16, palette.textPrimary,
                LiquidTypography.semibold(getContext()));
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(16), dp(10), dp(12), dp(4));
        rows.addView(heading, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36)
        ));

        rows.addView(createBoardInfoRow("User ID", accountSnapshot.userId));
        rows.addView(createBoardDivider());
        rows.addView(createBoardInfoRow("Membership", accountSnapshot.membership));
        rows.addView(createBoardDivider());
        rows.addView(createBoardInfoRow("Expires", accountSnapshot.expiresOn));

        TextView status = text(accountSnapshot.statusMessage, 12, palette.textSecondary,
                LiquidTypography.regular(getContext()));
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setPadding(dp(16), dp(14), dp(12), dp(6));
        status.setContentDescription(accountSnapshot.statusMessage);
        rows.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        scrollView.addView(rows, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return scrollView;
    }

    private View createBoardInfoRow(String labelText, String valueText) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(12), 0);

        TextView label = text(labelText, 12, palette.textSecondary,
                LiquidTypography.medium(getContext()));
        row.addView(label, new LinearLayout.LayoutParams(0, dp(48), 1f));

        TextView value = text(valueText, 14, palette.textPrimary,
                LiquidTypography.semibold(getContext()));
        value.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        value.setSingleLine(true);
        value.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(value, new LinearLayout.LayoutParams(
                dp(compact ? (narrow ? 104 : 126) : 164), dp(48)
        ));
        return row;
    }

    private View createBoardDivider() {
        View divider = new View(getContext());
        divider.setBackgroundColor(GlassPalette.withAlpha(palette.divider,
                palette.dark ? 58 : 40));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
        );
        params.leftMargin = dp(16);
        divider.setLayoutParams(params);
        return divider;
    }

    private boolean moduleMatches(ModuleSpec module) {
        if (searchQuery.isEmpty()) {
            return true;
        }
        return module.title.toLowerCase(Locale.ROOT).contains(searchQuery)
                || module.sliderLabel.toLowerCase(Locale.ROOT).contains(searchQuery)
                || module.menuLabel.toLowerCase(Locale.ROOT).contains(searchQuery)
                || module.selectedOption.toLowerCase(Locale.ROOT).contains(searchQuery);
    }

    private String moduleSummary(ModuleSpec module) {
        if (module.appearanceControl) {
            return "Theme and glass preferences";
        }
        return module.sliderLabel + ", delay, and " + module.menuLabel;
    }

    private void showDropdown(View anchor, List<String> options, String selected, OptionListener listener) {
        dismissPopup();
        if (popupLayer == null) {
            return;
        }
        View dismissLayer = new View(getContext());
        dismissLayer.setBackgroundColor(Color.TRANSPARENT);
        dismissLayer.setClickable(true);
        dismissLayer.setOnClickListener(v -> dismissPopup());
        popupLayer.addView(dismissLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout menu = new LinearLayout(getContext());
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(5), dp(5), dp(5), dp(5));
        menu.setElevation(dp(12));
        menu.setBackground(frostedShape(palette.controlSurfaceTop, palette.controlSurfaceBottom,
                dp(SURFACE_CORNER_RADIUS_DP),
                GlassPalette.withAlpha(palette.glassStroke, palette.dark ? 88 : 96)));
        for (String option : options) {
            boolean selectedOption = option.equals(selected);
            TextView item = text(option, 13, palette.textPrimary,
                    selectedOption ? LiquidTypography.semibold(getContext())
                            : LiquidTypography.medium(getContext()));
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(13), 0, dp(12), 0);
            item.setClickable(true);
            Drawable itemBackground = selectedOption
                    ? glassShape(palette.controlSelection, palette.controlSelection,
                    dp(INSET_CORNER_RADIUS_DP),
                    Color.TRANSPARENT)
                    : new ColorDrawable(Color.TRANSPARENT);
            item.setBackground(itemBackground);
            applyAppleControlPressFeedback(item);
            item.setOnClickListener(v -> {
                listener.onSelected(option);
                dismissPopup();
            });
            menu.addView(item, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
            ));
        }
        int popupWidth = Math.max(1, Math.min(dp(212), getWidth() - dp(24)));
        int[] anchorLocation = new int[2];
        int[] rootLocation = new int[2];
        anchor.getLocationOnScreen(anchorLocation);
        getLocationOnScreen(rootLocation);
        int left = anchorLocation[0] - rootLocation[0] + anchor.getWidth() - popupWidth;
        left = Math.max(dp(12), Math.min(getWidth() - popupWidth - dp(12), left));
        int top = anchorLocation[1] - rootLocation[1] + anchor.getHeight() + dp(7);
        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(popupWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        menuParams.leftMargin = left;
        menuParams.topMargin = Math.max(dp(8), top);
        popupLayer.addView(menu, menuParams);
        if (!ValueAnimator.areAnimatorsEnabled()) {
            return;
        }
        menu.setAlpha(0f);
        menu.setScaleX(.94f);
        menu.setScaleY(.94f);
        menu.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180L)
                .setInterpolator(new PathInterpolator(.2f, .8f, .2f, 1f)).start();
    }

    private void dismissPopup() {
        if (popupLayer != null) {
            popupLayer.removeAllViews();
        }
    }

    private void syncAppearanceSelection() {
        List<ModuleSpec> modules = catalog.get("Misc");
        if (modules == null) {
            return;
        }
        for (ModuleSpec module : modules) {
            if (module.appearanceControl) {
                module.selectedOption = themeMode.label();
            }
        }
    }

    private GradientDrawable glassShape(int topColor, int bottomColor, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{topColor, bottomColor});
        drawable.setCornerRadius(radius);
        if (Color.alpha(strokeColor) > 0) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private GradientDrawable frostedShape(int topColor, int bottomColor, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, bottomColor});
        drawable.setCornerRadius(radius);
        if (Color.alpha(strokeColor) > 0) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private GradientDrawable solidShape(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (Color.alpha(strokeColor) > 0) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    /**
     * Keeps Settings controls out of Android's radial-ripple language. The
     * press is a short, interruptible material compression that returns with
     * the same soft release as the reference controls.
     */
    private void applyAppleControlPressFeedback(View control) {
        control.setOnTouchListener((view, event) -> {
            if (!ValueAnimator.areAnimatorsEnabled()) {
                return false;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.animate().cancel();
                view.animate().scaleX(.985f).scaleY(.985f).alpha(.78f)
                        .setDuration(90L)
                        .setInterpolator(new PathInterpolator(.28f, .74f, .24f, 1f))
                        .start();
            } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                view.animate().cancel();
                view.animate().scaleX(1f).scaleY(1f).alpha(1f)
                        .setDuration(190L)
                        .setInterpolator(new PathInterpolator(.18f, .82f, .24f, 1f))
                        .start();
            }
            return false;
        });
    }

    private TextView text(String text, float size, int color, Typeface typeface) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(typeface);
        view.setIncludeFontPadding(false);
        return view;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private interface OptionListener {
        void onSelected(String option);
    }

    private static final class CategoryRowState {
        private final TextView row;
        private final int startTextColor;
        private final int targetTextColor;
        private final float startAlpha;
        private final float targetAlpha;
        private final float startScaleX;
        private final float targetScaleX;
        private final float startScaleY;
        private final float targetScaleY;

        CategoryRowState(
                TextView row,
                int startTextColor,
                int targetTextColor,
                float startAlpha,
                float targetAlpha,
                float startScaleX,
                float targetScaleX,
                float startScaleY,
                float targetScaleY
        ) {
            this.row = row;
            this.startTextColor = startTextColor;
            this.targetTextColor = targetTextColor;
            this.startAlpha = startAlpha;
            this.targetAlpha = targetAlpha;
            this.startScaleX = startScaleX;
            this.targetScaleX = targetScaleX;
            this.startScaleY = startScaleY;
            this.targetScaleY = targetScaleY;
        }

        void applyTarget() {
            row.setTextColor(targetTextColor);
            row.setAlpha(targetAlpha);
            row.setScaleX(targetScaleX);
            row.setScaleY(targetScaleY);
        }
    }

    private final class ModuleCardView extends LinearLayout {
        private final ModuleSpec module;
        private final LinearLayout details;
        private ValueAnimator detailsAnimator;
        private int detailsTransitionGeneration;

        ModuleCardView(Context context, ModuleSpec module) {
            super(context);
            this.module = module;
            setOrientation(VERTICAL);
            // Modules deliberately share one quiet list surface. Per-row glass fills,
            // shadows, and hover lifts made the panel read as stacked windows.
            setPadding(dp(16), 0, dp(12), 0);
            setBackground(new ColorDrawable(Color.TRANSPARENT));
            setElevation(0f);

            FrameLayout header = new FrameLayout(getContext());
            // The held 60dp liquid lens intentionally exceeds the switch's
            // 72dp touch box by a few dp at either endpoint. The card already
            // provides outer padding, so allow that optical edge to draw into
            // it instead of clipping the lens at the header child boundary.
            header.setClipChildren(false);
            header.setClipToPadding(false);
            header.setClickable(true);
            header.setContentDescription("Show settings for " + module.title);
            header.setOnClickListener(v -> {
                setExpanded(!module.expanded);
            });
            addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(60)
            ));

            LinearLayout textColumn = new LinearLayout(getContext());
            textColumn.setOrientation(VERTICAL);
            textColumn.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = text(module.title, 15, palette.textPrimary,
                    LiquidTypography.semibold(getContext()));
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            textColumn.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(23)
            ));
            TextView summary = text(moduleSummary(module), 12, palette.textSecondary,
                    LiquidTypography.regular(getContext()));
            summary.setSingleLine(true);
            summary.setEllipsize(android.text.TextUtils.TruncateAt.END);
            textColumn.addView(summary, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(19)
            ));
            FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.START | Gravity.CENTER_VERTICAL);
            textParams.rightMargin = dp(82);
            header.addView(textColumn, textParams);

            LiquidSwitch toggle = new LiquidSwitch(getContext(), palette);
            toggle.setAccessibilityLabel(module.title);
            toggle.setChecked(module.enabled, false);
            toggle.setOnCheckedChangeListener((view, checked) -> {
                module.enabled = checked;
            });
            FrameLayout.LayoutParams toggleParams = new FrameLayout.LayoutParams(dp(72), dp(48),
                    Gravity.END | Gravity.CENTER_VERTICAL);
            header.addView(toggle, toggleParams);

            details = new LinearLayout(getContext());
            details.setOrientation(VERTICAL);
            details.setPadding(0, dp(5), 0, dp(8));
            View divider = new View(getContext());
            divider.setBackgroundColor(GlassPalette.withAlpha(palette.divider,
                    palette.dark ? 58 : 40));
            details.addView(divider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
            ));
            if (module.appearanceControl) {
                addAppearanceControls();
            } else {
                addStandardControls();
            }
            details.setVisibility(module.expanded ? VISIBLE : GONE);
            if (!module.expanded) {
                details.setAlpha(0f);
                details.setTranslationY(-dp(4));
            }
            addView(details, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        private void addStandardControls() {
            details.addView(createSliderRow(module.sliderLabel, module.minimum, module.maximum,
                    module.value, value -> module.value = value));
            details.addView(createSliderRow("Delay", 0, 100, module.delayValue,
                    value -> module.delayValue = value));
            details.addView(createDropdownRow(module.menuLabel, module.selectedOption, module.options,
                    option -> module.selectedOption = option));
        }

        private void addAppearanceControls() {
            details.addView(createThemeRow());
            details.addView(createSliderRow("Glass opacity", 30, 100, module.value,
                    value -> {
                        module.value = value;
                        setGlassOpacity(value);
                    }));
        }

        private View createThemeRow() {
            LinearLayout container = new LinearLayout(getContext());
            container.setOrientation(VERTICAL);
            container.setPadding(0, dp(13), 0, dp(4));
            TextView label = text("Theme", 12, palette.textSecondary,
                    LiquidTypography.medium(getContext()));
            container.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(19)
            ));
            LinearLayout choices = new LinearLayout(getContext());
            choices.setOrientation(LinearLayout.HORIZONTAL);
            choices.setPadding(dp(3), dp(3), dp(3), dp(3));
            choices.setBackground(frostedShape(palette.controlTray, palette.controlTray,
                    dp(INSET_CORNER_RADIUS_DP), Color.TRANSPARENT));
            for (GlassPalette.ThemeMode mode : GlassPalette.ThemeMode.values()) {
                boolean selected = themeMode == mode;
                TextView choice = text(mode.label(), 12, selected ? palette.textPrimary : palette.textSecondary,
                        selected ? LiquidTypography.semibold(getContext())
                                : LiquidTypography.medium(getContext()));
                choice.setGravity(Gravity.CENTER);
                choice.setClickable(true);
                choice.setContentDescription("Use " + mode.label() + " theme");
                Drawable choiceBackground = selected
                        ? glassShape(palette.controlSelection, palette.controlSelection,
                        dp(INSET_CORNER_RADIUS_DP),
                        Color.TRANSPARENT)
                        : new ColorDrawable(Color.TRANSPARENT);
                choice.setBackground(choiceBackground);
                choice.setElevation(selected ? dp(2) : 0f);
                applyAppleControlPressFeedback(choice);
                choice.setOnClickListener(v -> host.requestTheme(mode));
                LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(0, dp(38), 1f);
                if (mode != GlassPalette.ThemeMode.LIGHT) {
                    choiceParams.leftMargin = dp(3);
                }
                choices.addView(choice, choiceParams);
            }
            container.addView(choices, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
            ));
            return container;
        }

        private View createSliderRow(
                String labelText,
                int minimum,
                int maximum,
                int initial,
                SliderListener listener
        ) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(VERTICAL);
            row.setPadding(0, dp(13), 0, 0);
            LinearLayout labels = new LinearLayout(getContext());
            labels.setGravity(Gravity.CENTER_VERTICAL);
            TextView label = text(labelText, 12, palette.textSecondary,
                    LiquidTypography.medium(getContext()));
            labels.addView(label, new LinearLayout.LayoutParams(0, dp(18), 1f));
            TextView value = text(String.valueOf(initial), 12, palette.textPrimary,
                    LiquidTypography.semibold(getContext()));
            value.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            value.setSingleLine(true);
            value.setFontFeatureSettings("tnum");
            labels.addView(value, new LinearLayout.LayoutParams(dp(48), dp(18)));
            row.addView(labels, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(18)
            ));
            GlassSlider slider = new GlassSlider(getContext(), palette, minimum, maximum, initial);
            slider.setAccessibilityLabel(labelText);
            slider.setOnValueChangeListener((view, next, fromUser) -> {
                value.setText(String.valueOf(next));
                listener.onValue(next);
            });
            row.addView(slider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
            ));
            return row;
        }

        private View createDropdownRow(
                String labelText,
                String valueText,
                List<String> options,
                OptionListener listener
        ) {
            LinearLayout row = new LinearLayout(getContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(13), 0, dp(2));
            TextView label = text(labelText, 12, palette.textPrimary,
                    LiquidTypography.medium(getContext()));
            row.addView(label, new LinearLayout.LayoutParams(0, dp(46), 1f));

            FrameLayout selection = new FrameLayout(getContext());
            selection.setClickable(true);
            selection.setContentDescription(labelText + ", " + valueText + ". Open menu");
            selection.setBackground(new ColorDrawable(Color.TRANSPARENT));
            applyAppleControlPressFeedback(selection);
            TextView selected = text(valueText, 12, palette.textSecondary,
                    LiquidTypography.medium(getContext()));
            selected.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            FrameLayout.LayoutParams selectedParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER_VERTICAL);
            selectedParams.rightMargin = dp(28);
            selection.addView(selected, selectedParams);
            ChevronView chevron = new ChevronView(getContext(), palette);
            FrameLayout.LayoutParams chevronParams = new FrameLayout.LayoutParams(dp(26), dp(46),
                    Gravity.END | Gravity.CENTER_VERTICAL);
            selection.addView(chevron, chevronParams);
            selection.setOnClickListener(v -> showDropdown(selection, options, selected.getText().toString(), option -> {
                selected.setText(option);
                selection.setContentDescription(labelText + ", " + option + ". Open menu");
                listener.onSelected(option);
            }));
            LinearLayout.LayoutParams selectionParams = new LinearLayout.LayoutParams(
                    dp(compact ? (narrow ? 98 : 122) : 158), dp(46));
            row.addView(selection, selectionParams);
            return row;
        }

        private void setExpanded(boolean expanded) {
            module.expanded = expanded;
            cancelDetailsTransition();
            if (!ValueAnimator.areAnimatorsEnabled()) {
                settleDetails(expanded);
                return;
            }

            if (expanded) {
                details.setVisibility(VISIBLE);
            }
            int startHeight = currentDetailsHeight();
            int targetHeight = expanded ? measuredDetailsHeight() : 0;
            float startAlpha = details.getAlpha();
            float startTranslationY = details.getTranslationY();
            float targetAlpha = expanded ? 1f : 0f;
            float targetTranslationY = expanded ? 0f : -dp(4);
            if (startHeight == targetHeight
                    && Math.abs(startAlpha - targetAlpha) < .001f
                    && Math.abs(startTranslationY - targetTranslationY) < .001f) {
                settleDetails(expanded);
                return;
            }

            setDetailsHeight(startHeight);
            final int transitionGeneration = ++detailsTransitionGeneration;
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            detailsAnimator = animator;
            animator.setDuration(expanded ? 340L : 250L);
            animator.setInterpolator(new PathInterpolator(.16f, .84f, .18f, 1f));
            animator.addUpdateListener(animation -> {
                if (transitionGeneration != detailsTransitionGeneration) {
                    return;
                }
                float progress = (float) animation.getAnimatedValue();
                setDetailsHeight(Math.round(lerp(startHeight, targetHeight, progress)));
                details.setAlpha(lerp(startAlpha, targetAlpha, progress));
                details.setTranslationY(lerp(startTranslationY, targetTranslationY, progress));
            });
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (transitionGeneration != detailsTransitionGeneration) {
                        return;
                    }
                    detailsAnimator = null;
                    settleDetails(expanded);
                }
            });
            animator.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            cancelDetailsTransition();
            super.onDetachedFromWindow();
        }

        private int currentDetailsHeight() {
            ViewGroup.LayoutParams params = details.getLayoutParams();
            if (params != null && params.height >= 0) {
                return params.height;
            }
            return Math.max(0, details.getHeight());
        }

        private int measuredDetailsHeight() {
            int width = Math.max(1, getWidth() - getPaddingLeft() - getPaddingRight());
            int widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
            int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            details.measure(widthSpec, heightSpec);
            return details.getMeasuredHeight();
        }

        private void setDetailsHeight(int height) {
            ViewGroup.LayoutParams params = details.getLayoutParams();
            if (params == null || params.height == height) {
                return;
            }
            params.height = height;
            details.setLayoutParams(params);
        }

        private void settleDetails(boolean expanded) {
            ViewGroup.LayoutParams params = details.getLayoutParams();
            if (params != null && params.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                details.setLayoutParams(params);
            }
            details.setVisibility(expanded ? VISIBLE : GONE);
            details.setAlpha(expanded ? 1f : 0f);
            details.setTranslationY(expanded ? 0f : -dp(4));
        }

        private void cancelDetailsTransition() {
            detailsTransitionGeneration++;
            if (detailsAnimator != null) {
                detailsAnimator.cancel();
                detailsAnimator = null;
            }
        }

    }

    private interface SliderListener {
        void onValue(int value);
    }

    private void restoreGlassOpacity() {
        List<ModuleSpec> modules = catalog.get("Misc");
        if (modules == null) {
            return;
        }
        for (ModuleSpec module : modules) {
            if (module.appearanceControl) {
                glassOpacity = module.value;
                return;
            }
        }
    }

    private void setGlassOpacity(int value) {
        glassOpacity = Math.max(30, Math.min(100, value));
        applySurfaceOpacity();
        invalidate();
    }

    private int surfaceAlpha() {
        return materialAlpha(92, 142);
    }

    private int controlSurfaceAlpha() {
        return materialAlpha(226, 244);
    }

    private int materialAlpha(int minimum, int maximum) {
        float normalizedOpacity = (glassOpacity - 30f) / 70f;
        float clampedOpacity = Math.max(0f, Math.min(1f, normalizedOpacity));
        return Math.round(minimum + (maximum - minimum) * clampedOpacity);
    }

    private void applySurfaceOpacity() {
        int alpha = surfaceAlpha();
        if (moduleSurfaceBackground != null) {
            moduleSurfaceBackground.setAlpha(alpha);
        }
        if (searchSurfaceBackground != null) {
            searchSurfaceBackground.setAlpha(controlSurfaceAlpha());
        }
        if (rightGlassMaterial != null) {
            rightGlassMaterial.invalidate();
        }
    }

    private final class DragTitleBar extends FrameLayout {
        DragTitleBar(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    titleLastX = event.getRawX();
                    titleLastY = event.getRawY();
                    titleDragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - titleLastX;
                    float dy = event.getRawY() - titleLastY;
                    if (Math.abs(dx) > 0f || Math.abs(dy) > 0f) {
                        titleDragging = true;
                        host.requestMovePanel(Math.round(dx), Math.round(dy));
                    }
                    titleLastX = event.getRawX();
                    titleLastY = event.getRawY();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!titleDragging) {
                        performClick();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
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
    }

    private final class TrafficLightDotView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;

        TrafficLightDotView(Context context, int color) {
            super(context);
            this.color = color;
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = dp(5.5f);
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            int alpha = isPressed() ? (palette.dark ? 168 : 178) : (palette.dark ? 214 : 230);
            dotPaint.setColor(GlassPalette.withAlpha(color, alpha));
            canvas.drawCircle(centerX, centerY, radius, dotPaint);
            dotPaint.setStyle(Paint.Style.STROKE);
            dotPaint.setStrokeWidth(dp(1));
            dotPaint.setColor(GlassPalette.withAlpha(Color.WHITE, 82));
            canvas.drawCircle(centerX, centerY, radius, dotPaint);
            dotPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
    }

    private static final class ChevronView extends View {
        private final Paint chevronPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final GlassPalette palette;

        ChevronView(Context context, GlassPalette palette) {
            super(context);
            this.palette = palette;
            chevronPaint.setStyle(Paint.Style.STROKE);
            chevronPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float centerX = getWidth() / 2f - .5f * density;
            float centerY = getHeight() / 2f;
            chevronPaint.setColor(GlassPalette.withAlpha(palette.textSecondary,
                    palette.dark ? 172 : 150));
            chevronPaint.setStrokeWidth(1.7f * density);
            canvas.drawLine(centerX - 3.1f * density, centerY - 5.3f * density,
                    centerX + 3.1f * density, centerY, chevronPaint);
            canvas.drawLine(centerX + 3.1f * density, centerY,
                    centerX - 3.1f * density, centerY + 5.3f * density, chevronPaint);
        }
    }
}
