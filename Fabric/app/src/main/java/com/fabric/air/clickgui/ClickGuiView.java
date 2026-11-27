package com.fabric.air;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.OverScroller;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * A single Canvas-rendered ClickGUI surface. Its reference coordinate system is 1920 x 886 and
 * every pointer coordinate is transformed back into that space before hit testing.
 */
public final class ClickGuiView extends View {

    public interface HostCallbacks {
        void onRequestExit();

        void onSearchBoundsChanged(Rect boundsInPixels);

        /** Physical bounds of the visible panel, used by the desktop host's touch window. */
        void onPanelBoundsChanged(Rect boundsInPixels);

        void onSearchRequested();

        void onSearchModeChanged(boolean musicSearch);

        void onSearchSessionEnded();

        /** Clears the native input after the local IRC page accepts a message. */
        void onClientIrcMessageSent();

        void onModuleSettingTextRequested(ModuleSetting setting);

        void onModuleSettingTextSessionEnded();

        void onBlurStateChanged(boolean enabled, float intensity);

        void onPanelVisibilityChanged(boolean visible);

        /** Fired after the opening or closing container transition reaches its target. */
        void onPanelTransitionFinished(boolean visible);

        void onShortcutConfigurationChanged();

        void onShortcutThemeChanged();
    }

    private enum Gesture {
        NONE,
        MODULE,
        CATEGORY,
        NAVIGATION,
        SETTINGS_ROW,
        LANGUAGE,
        MODULE_LAYOUT,
        UI_STYLE,
        COLOR,
        COLOR_PRESET,
        CONFIG_ACTION,
        DARK_SWITCH,
        BLUR_SWITCH,
        BLUR_INTENSITY,
        MUSIC,
        CLIENT_IRC_ENTRY,
        CLIENT_IRC_INPUT,
        CLIENT_IRC_SEND,
        MODULE_SETTINGS,
        HOME_NOW_PLAYING,
        ABOUT,
        SCROLL
    }

    private static final ClickGuiState.NavItem[] NAV_ITEMS = {
            ClickGuiState.NavItem.HOME,
            ClickGuiState.NavItem.MODS,
            ClickGuiState.NavItem.MISC,
            ClickGuiState.NavItem.HUD,
            ClickGuiState.NavItem.MUSIC,
            ClickGuiState.NavItem.SETTINGS
    };
    private static final float NAV_LEFT = 369f;
    private static final float NAV_RIGHT = 450f;
    private static final float NAV_ICON_CENTER_X = 409.5f;
    private static final float NAV_START_CENTER_Y = 222f;
    private static final float NAV_ROW_PITCH = 93f;
    private static final float NAV_SELECTION_HALF_HEIGHT = 19f;
    private static final float NAV_LABEL_BASELINE_OFFSET = 38f;
    private static final float NAV_ICON_SIZE = 27f;
    private static final float NAV_LABEL_SIZE = 16f;

    /** Drawable glyphs are cropped to their alpha bounds and fit to this share of the slot. */
    private static final float ICON_GLYPH_FILL = 0.90f;

    private static final String CONFIG_FILE_NAME = "clickgui_config.txt";
    private static final float FLOATING_BUTTON_DIAMETER_DP = 56f;
    private static final float FLOATING_BUTTON_EDGE_GAP_DP = 20f;
    private static final float CATEGORY_CONTENT_TRANSLATION_X = 12f;
    private static final long PANEL_OPEN_TRANSITION_MS = 280L;
    private static final long PANEL_CLOSE_TRANSITION_MS = 190L;
    private static final float PANEL_HIDDEN_SCALE = 0.94f;
    private static final float PANEL_MAX_SOURCE_SHIFT_DP = 24f;
    private static final float PANEL_CONTENT_DELAY = 0.08f;

    private final ClickGuiState state;
    private final ClickGuiPages pages;
    private final HostCallbacks callbacks;
    private final ModuleSettingsPanel moduleSettingsPanel = new ModuleSettingsPanel();
    private final AboutDialog aboutDialog = new AboutDialog();
    private final ModuleToggleSoundPlayer moduleToggleSoundPlayer;
    private final Bitmap avatarBitmap;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint avatarPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint iconBitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final SparseArray<Bitmap> iconBitmaps = new SparseArray<>();
    private final SparseArray<Rect> iconBounds = new SparseArray<>();
    private final SparseArray<PorterDuffColorFilter> iconTintFilters = new SparseArray<>();
    private final Rect iconSourceRect = new Rect();
    private final RectF iconDestinationRect = new RectF();
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF workingRect = new RectF();
    private final RectF moduleItemBounds = new RectF();
    private final Path clipPath = new Path();
    private final Path navigationIconPath = new Path();
    private final Rect lastSearchBounds = new Rect();
    private final Rect nextSearchBounds = new Rect();
    private final Rect avatarSource = new Rect();
    private final RectF avatarDestination = new RectF();
    private final Rect lastPanelBounds = new Rect();
    private final Rect nextPanelBounds = new Rect();
    private final int[] viewLocationOnScreen = new int[2];
    private final OverScroller scroller;
    private final Typeface normalTypeface;
    private final Typeface boldTypeface;
    private final float density;
    private final float fontScaleCompensation;
    private final float touchSlopPixels;
    private final long longPressTimeoutMs;
    private final Runnable floatingLongPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (floatingButtonPressed && floatingButtonTapEligible) {
                floatingButtonLongPressed = true;
                floatingButtonDragging = true;
                invalidate();
            }
        }
    };
    private final Runnable moduleLongPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (gesture == Gesture.MODULE && pressedModule != null && !movedBeyondSlop) {
                openModuleSettings(pressedModule, SystemClock.uptimeMillis());
            }
        }
    };

    private float scale = 1f;
    private float offsetX;
    private float offsetY;
    private int insetLeft;
    private int insetTop;
    private int insetRight;
    private int insetBottom;

    private Gesture gesture = Gesture.NONE;
    private ModuleItem pressedModule;
    private ClickGuiState.Category pressedCategory;
    private ClickGuiState.NavItem pressedNavigation;
    private ClickGuiState.Language pressedLanguage;
    private ClickGuiState.ModuleLayout pressedModuleLayout;
    private ClickGuiState.UiStyle pressedUiStyle;
    private ClickGuiState.ThemePreset pressedColorPreset;
    private SettingPage.ConfigAction pressedConfigAction;
    private int pressedSettingsRow = -1;
    private float downX;
    private float downY;
    private float lastY;
    private boolean movedBeyondSlop;
    private VelocityTracker velocityTracker;

    private boolean pressVisible;
    private float pressLeft;
    private float pressTop;
    private float pressRight;
    private float pressBottom;

    private long pageTransitionStartMs;
    private boolean pageTransitionActive;
    private long categoryTransitionStartMs;
    private boolean categoryTransitionActive;
    private float categoryTransitionDirection;
    private float categoryTransitionStartProgress;
    private boolean categoryDragActive;

    private float darkSwitchFrom;
    private boolean darkSwitchTarget;
    private long darkSwitchStartMs;
    private boolean darkSwitchActive;
    private float blurSwitchFrom;
    private boolean blurSwitchTarget;
    private long blurSwitchStartMs;
    private boolean blurSwitchActive;
    private boolean panelVisible = true;
    private float panelTransitionProgress = 1f;
    private float panelTransitionFrom = 1f;
    private float panelTransitionTarget = 1f;
    private long panelTransitionStartMs;
    private long panelTransitionDurationMs;
    private int panelTransitionGeneration;
    private boolean panelTransitionActive;
    private boolean panelTransitionOriginAvailable;
    private float panelTransitionOriginX;
    private float panelTransitionOriginY;
    private boolean hostVisible = true;
    private boolean desktopOverlayButtonActive;
    private boolean floatingButtonPositionInitialized;
    private float floatingButtonX;
    private float floatingButtonY;
    private boolean floatingButtonPressed;
    private boolean floatingButtonTapEligible;
    private boolean floatingButtonLongPressed;
    private boolean floatingButtonDragging;
    private float floatingButtonDownX;
    private float floatingButtonDownY;
    private float floatingButtonGrabOffsetX;
    private float floatingButtonGrabOffsetY;

    public ClickGuiView(Context context, ClickGuiState state, HostCallbacks callbacks) {
        this(context, null, state, callbacks);
    }

    public ClickGuiView(Context context, AttributeSet attrs, ClickGuiState state, HostCallbacks callbacks) {
        super(context, attrs);
        this.state = state;
        pages = state.getPages();
        this.callbacks = callbacks;
        moduleToggleSoundPlayer = new ModuleToggleSoundPlayer(context.getApplicationContext());
        avatarBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.fabric);
        density = getResources().getDisplayMetrics().density;
        float systemFontScale = getResources().getConfiguration().fontScale;
        fontScaleCompensation = systemFontScale > 1f
                ? Math.min(1f, 1.16f / Math.min(1.3f, systemFontScale))
                : 1f;
        touchSlopPixels = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        longPressTimeoutMs = android.view.ViewConfiguration.getLongPressTimeout();
        scroller = new OverScroller(context);
        normalTypeface = Typeface.create("sans-serif", Typeface.NORMAL);
        boldTypeface = Typeface.create("sans-serif", Typeface.BOLD);
        textPaint.setTypeface(normalTypeface);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeJoin(Paint.Join.MITER);
        setFocusable(true);
        setWillNotDraw(false);
    }

    public void setSafeInsets(int left, int top, int right, int bottom) {
        if (insetLeft == left && insetTop == top && insetRight == right && insetBottom == bottom) {
            return;
        }
        insetLeft = left;
        insetTop = top;
        insetRight = right;
        insetBottom = bottom;
        updateReferenceTransform();
        ensureFloatingButtonInBounds();
        invalidate();
    }

    public void onSearchTextChanged(String text) {
        if (state.getPage() == ClickGuiState.Page.MUSIC) {
            pages.getMusicPage().onSearchTextChanged(text);
        } else if (state.getPage() == ClickGuiState.Page.CLIENT_IRC) {
            pages.getClientIrcPage().setDraft(text);
        } else {
            state.setSearchQuery(text);
        }
        invalidate();
    }

    /** Sends only to the in-memory Client IRC transcript; no transport is attached. */
    public boolean submitClientIrcMessage() {
        if (state.getPage() != ClickGuiState.Page.CLIENT_IRC
                || !pages.getClientIrcPage().submitDraft()) {
            return false;
        }
        callbacks.onClientIrcMessageSent();
        invalidate();
        return true;
    }

    /** Receives native keyboard text for the active module setting field. */
    public void onModuleSettingTextChanged(String text) {
        moduleSettingsPanel.onTextChanged(state.getModuleSettingsStore(), text);
        invalidate();
    }

    ClickGuiState getState() {
        return state;
    }

    Paint getFillPaint() {
        return fillPaint;
    }

    public void persistState() {
        state.persist();
    }

    /** Exposes only the presentation boundary used by an eventual playback controller. */
    public MusicPanel getMusicPanel() {
        return pages.getMusicPage().getPanel();
    }

    /** Releases page-owned listeners and animation state before an overlay host is destroyed. */
    public void release() {
        cancelGesture();
        clearFloatingButtonGesture();
        moduleSettingsPanel.endTextEditing(state.getModuleSettingsStore());
        moduleSettingsPanel.dismissImmediately();
        moduleToggleSoundPlayer.release();
        scroller.forceFinished(true);
        panelTransitionActive = false;
        pages.release();
    }

    /** Used by the desktop button while this Activity owns the visible ClickGUI surface. */
    public void togglePanelFromDesktopOverlay() {
        setPanelVisibility(!panelVisible);
    }

    /** Anchors the next panel transition to the separate desktop button's screen position. */
    public void setPanelTransitionOriginOnScreen(float screenX, float screenY) {
        getLocationOnScreen(viewLocationOnScreen);
        panelTransitionOriginX = screenX - viewLocationOnScreen[0];
        panelTransitionOriginY = screenY - viewLocationOnScreen[1];
        panelTransitionOriginAvailable = true;
    }

    /** Lets the service-owned desktop host show or hide only the ClickGUI panel layer. */
    public void setPanelVisibilityFromDesktopOverlay(boolean visible) {
        setPanelVisibility(visible);
    }

    /** Used when an overlay host must hand ownership to an Activity without playing an exit. */
    void setPanelVisibilityImmediatelyFromDesktopOverlay(boolean visible) {
        setPanelVisibility(visible, false, true);
    }

    /** Establishes a host's initial state before its window is made visible. */
    void initializePanelVisibility(boolean visible) {
        panelVisible = visible;
        panelTransitionProgress = visible ? 1f : 0f;
        panelTransitionFrom = panelTransitionProgress;
        panelTransitionTarget = panelTransitionProgress;
        panelTransitionActive = false;
        pages.onPanelVisibilityChanged(state, visible && hostVisible,
                SystemClock.uptimeMillis());
    }

    boolean isPanelFullyVisible() {
        float progress = panelTransitionProgressAt(SystemClock.uptimeMillis());
        return panelVisible && !panelTransitionActive && progress >= 1f;
    }

    /** Keeps the in-app control as a fallback until the system desktop button is authorized. */
    public void setDesktopOverlayButtonActive(boolean active) {
        if (desktopOverlayButtonActive == active) {
            return;
        }
        desktopOverlayButtonActive = active;
        if (active) {
            clearFloatingButtonGesture();
        }
        invalidate();
    }

    /** Lets each Activity or system-overlay host pause page-owned animation while hidden. */
    public void setHostVisible(boolean visible) {
        if (hostVisible == visible) {
            return;
        }
        hostVisible = visible;
        pages.onPanelVisibilityChanged(state, panelVisible && hostVisible,
                SystemClock.uptimeMillis());
        if (hostVisible) {
            invalidate();
        }
    }

    /** Re-delivers the native EditText placement after the host attaches it above this view. */
    public void refreshSearchBounds() {
        lastSearchBounds.setEmpty();
        notifySearchBoundsChanged();
    }

    /** Returns true when this view consumed Back; false allows the Activity to finish. */
    public boolean handleBack() {
        if (!isPanelFullyVisible()) {
            return false;
        }
        long now = SystemClock.uptimeMillis();
        if (aboutDialog.isVisible()) {
            aboutDialog.dismiss(now, animationsEnabled());
            invalidate();
            return true;
        }
        if (moduleSettingsPanel.isVisible()) {
            dismissModuleSettings(now);
            return true;
        }
        if (state.getPage() == ClickGuiState.Page.MOD_MENU
                || state.getPage() == ClickGuiState.Page.SETTINGS_APPEARANCE
                || state.getPage() == ClickGuiState.Page.SETTINGS_CONFIG) {
            requestPage(ClickGuiState.Page.SETTINGS_OVERVIEW, now);
            return true;
        }
        if (state.getPage() == ClickGuiState.Page.MODULE_CATEGORY) {
            state.showMods();
            startPageTransition(now);
            invalidate();
            return true;
        }
        if (state.getPage() == ClickGuiState.Page.CLIENT_IRC) {
            pages.getClientIrcPage().close(state);
            callbacks.onSearchModeChanged(false);
            startPageTransition(now);
            invalidate();
            return true;
        }
        if (state.getPage() == ClickGuiState.Page.MUSIC) {
            if (pages.getMusicPage().closeBrowseIfOpen()) {
                callbacks.onSearchSessionEnded();
                invalidate();
                return true;
            }
            pages.getMusicPage().close(state);
            callbacks.onSearchModeChanged(false);
            startPageTransition(now);
            invalidate();
            return true;
        }
        if (state.getPage() == ClickGuiState.Page.SETTINGS_OVERVIEW) {
            callbacks.onRequestExit();
            return true;
        }
        return false;
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        updateReferenceTransform();
        ensureFloatingButtonInBounds();
    }

    @Override
    protected void onDetachedFromWindow() {
        pages.onHostDetached();
        clearFloatingButtonGesture();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long now = SystemClock.uptimeMillis();
        ThemePalette palette = state.getThemeState().paletteAt(now);

        float panelProgress = panelTransitionProgressAt(now);
        if (panelProgress > 0f) {
            drawPanelWithTransition(canvas, palette, now, panelProgress);
        }
        if (!desktopOverlayButtonActive) {
            drawFloatingButton(canvas, palette);
        }

        if (shouldContinueAnimating(now)) {
            postInvalidateOnAnimation();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!desktopOverlayButtonActive && handleFloatingButtonTouch(event)) {
            return true;
        }
        if (!isPanelFullyVisible()) {
            return true;
        }
        float x = toReferenceX(event.getX());
        float y = toReferenceY(event.getY());
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            beginGesture(event, x, y);
            return true;
        }
        if (velocityTracker != null) {
            velocityTracker.addMovement(event);
        }
        if (action == MotionEvent.ACTION_MOVE) {
            moveGesture(x, y);
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            endGesture(x, y);
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            cancelGesture();
            return true;
        }
        return true;
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            state.setScrollY(scroller.getCurrY());
            postInvalidateOnAnimation();
        }
    }

    private void drawSoftPanelShadow(Canvas canvas, ThemePalette palette) {
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT - 12f, ReferenceMetrics.PANEL_TOP + 13f,
                ReferenceMetrics.PANEL_RIGHT + 12f, ReferenceMetrics.PANEL_BOTTOM + 17f,
                ReferenceMetrics.PANEL_RADIUS + 12f, withAlpha(palette.panelShadow, 14));
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT - 7f, ReferenceMetrics.PANEL_TOP + 9f,
                ReferenceMetrics.PANEL_RIGHT + 7f, ReferenceMetrics.PANEL_BOTTOM + 12f,
                ReferenceMetrics.PANEL_RADIUS + 7f, withAlpha(palette.panelShadow, 26));
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT - 3f, ReferenceMetrics.PANEL_TOP + 6f,
                ReferenceMetrics.PANEL_RIGHT + 3f, ReferenceMetrics.PANEL_BOTTOM + 7f,
                ReferenceMetrics.PANEL_RADIUS + 3f, withAlpha(palette.panelShadow, 42));
    }

    private void drawPanelWithTransition(Canvas canvas, ThemePalette palette, long now,
                                         float progress) {
        float clampedProgress = clamp(progress);
        if (clampedProgress >= 0.999f) {
            drawPanelAtRest(canvas, palette, now);
            return;
        }
        float panelLeft = offsetX + ReferenceMetrics.PANEL_LEFT * scale;
        float panelTop = offsetY + ReferenceMetrics.PANEL_TOP * scale;
        float panelRight = offsetX + ReferenceMetrics.PANEL_RIGHT * scale;
        float panelBottom = offsetY + ReferenceMetrics.PANEL_BOTTOM * scale;
        float panelCenterX = (panelLeft + panelRight) * 0.5f;
        float panelCenterY = (panelTop + panelBottom) * 0.5f;

        float sourceX = panelCenterX;
        float sourceY = panelCenterY;
        if (!desktopOverlayButtonActive && floatingButtonPositionInitialized) {
            sourceX = floatingButtonX;
            sourceY = floatingButtonY;
        } else if (panelTransitionOriginAvailable) {
            sourceX = panelTransitionOriginX;
            sourceY = panelTransitionOriginY;
        }
        float pivotX = clampToRange(sourceX, panelLeft, panelRight);
        float pivotY = clampToRange(sourceY, panelTop, panelBottom);
        float sourceVectorX = sourceX - panelCenterX;
        float sourceVectorY = sourceY - panelCenterY;
        float sourceDistance = (float) Math.hypot(sourceVectorX, sourceVectorY);
        float hiddenShiftX = 0f;
        float hiddenShiftY = 0f;
        if (sourceDistance > 0.001f) {
            float shift = Math.min(PANEL_MAX_SOURCE_SHIFT_DP * density, sourceDistance);
            hiddenShiftX = sourceVectorX / sourceDistance * shift;
            hiddenShiftY = sourceVectorY / sourceDistance * shift;
        }

        float hiddenAmount = 1f - clampedProgress;
        float containerScale = PANEL_HIDDEN_SCALE
                + (1f - PANEL_HIDDEN_SCALE) * clampedProgress;
        int save = canvas.save();
        canvas.translate(hiddenShiftX * hiddenAmount, hiddenShiftY * hiddenAmount);
        canvas.scale(containerScale, containerScale, pivotX, pivotY);

        float layerPadding = 36f * density;
        int surfaceLayer = canvas.saveLayerAlpha(
                panelLeft - layerPadding, panelTop - layerPadding,
                panelRight + layerPadding, panelBottom + layerPadding,
                Math.round(255f * clampedProgress));
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);

        drawSoftPanelShadow(canvas, palette);
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS, palette.root);
        int panelSave = canvas.save();
        clipRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS);
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.SIDEBAR_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                0f, palette.sidebar);
        fillRect(canvas, ReferenceMetrics.SIDEBAR_RIGHT - 1f, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.SIDEBAR_RIGHT, ReferenceMetrics.PANEL_BOTTOM, palette.divider);

        float contentProgress = clamp((clampedProgress - PANEL_CONTENT_DELAY)
                / (1f - PANEL_CONTENT_DELAY));
        int contentLayer = canvas.saveLayerAlpha(
                ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                Math.round(255f * contentProgress));
        drawSidebar(canvas, palette);
        drawPage(canvas, palette, now);
        drawPressOverlay(canvas, palette);
        moduleSettingsPanel.draw(this, canvas, palette, state.getModuleSettingsStore(), now);
        aboutDialog.draw(this, canvas, palette, now);
        canvas.restoreToCount(contentLayer);
        canvas.restoreToCount(panelSave);
        canvas.restoreToCount(surfaceLayer);
        canvas.restoreToCount(save);
    }

    private void drawPanelAtRest(Canvas canvas, ThemePalette palette, long now) {
        int save = canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);
        drawSoftPanelShadow(canvas, palette);
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS, palette.root);
        int panelSave = canvas.save();
        clipRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.PANEL_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                ReferenceMetrics.PANEL_RADIUS);
        fillRoundRect(canvas, ReferenceMetrics.PANEL_LEFT, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.SIDEBAR_RIGHT, ReferenceMetrics.PANEL_BOTTOM,
                0f, palette.sidebar);
        fillRect(canvas, ReferenceMetrics.SIDEBAR_RIGHT - 1f, ReferenceMetrics.PANEL_TOP,
                ReferenceMetrics.SIDEBAR_RIGHT, ReferenceMetrics.PANEL_BOTTOM, palette.divider);
        drawSidebar(canvas, palette);
        drawPage(canvas, palette, now);
        drawPressOverlay(canvas, palette);
        moduleSettingsPanel.draw(this, canvas, palette, state.getModuleSettingsStore(), now);
        aboutDialog.draw(this, canvas, palette, now);
        canvas.restoreToCount(panelSave);
        canvas.restoreToCount(save);
    }

    private void drawFloatingButton(Canvas canvas, ThemePalette palette) {
        if (!floatingButtonPositionInitialized) {
            ensureFloatingButtonInBounds();
        }
        float radius = floatingButtonRadius();
        int buttonColor = panelVisible ? palette.cardBody : palette.accent;
        fillPaint.setColor(buttonColor);
        canvas.drawCircle(floatingButtonX, floatingButtonY, radius, fillPaint);
        drawIcon(canvas, GuiIcons.Icon.MENU, floatingButtonX, floatingButtonY, 26f * density,
                panelVisible ? palette.accent : palette.text);
        if (floatingButtonPressed) {
            fillPaint.setColor(withAlpha(palette.text, floatingButtonLongPressed ? 34 : 20));
            canvas.drawCircle(floatingButtonX, floatingButtonY, radius, fillPaint);
        }
    }

    private boolean handleFloatingButtonTouch(MotionEvent event) {
        int action = event.getActionMasked();
        float rawX = event.getX();
        float rawY = event.getY();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!isFloatingButtonHit(rawX, rawY)) {
                return false;
            }
            if (!scroller.isFinished()) {
                scroller.forceFinished(true);
            }
            cancelGesture();
            floatingButtonPressed = true;
            floatingButtonTapEligible = true;
            floatingButtonLongPressed = false;
            floatingButtonDragging = false;
            floatingButtonDownX = rawX;
            floatingButtonDownY = rawY;
            floatingButtonGrabOffsetX = floatingButtonX - rawX;
            floatingButtonGrabOffsetY = floatingButtonY - rawY;
            postDelayed(floatingLongPressRunnable, longPressTimeoutMs);
            invalidate();
            return true;
        }
        if (!floatingButtonPressed) {
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float distanceX = rawX - floatingButtonDownX;
            float distanceY = rawY - floatingButtonDownY;
            if (!floatingButtonLongPressed) {
                if (distanceX * distanceX + distanceY * distanceY > touchSlopPixels * touchSlopPixels) {
                    floatingButtonTapEligible = false;
                    removeCallbacks(floatingLongPressRunnable);
                }
                return true;
            }
            floatingButtonDragging = true;
            updateFloatingButtonPosition(rawX, rawY);
            invalidate();
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            removeCallbacks(floatingLongPressRunnable);
            if (floatingButtonTapEligible && !floatingButtonLongPressed) {
                performClick();
                togglePanelVisibility();
            }
            clearFloatingButtonGesture();
            invalidate();
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            clearFloatingButtonGesture();
            invalidate();
            return true;
        }
        return true;
    }

    private void togglePanelVisibility() {
        setPanelVisibility(!panelVisible);
    }

    private void setPanelVisibility(boolean visible) {
        setPanelVisibility(visible, true, false);
    }

    private void setPanelVisibility(boolean visible, boolean animate, boolean force) {
        long now = SystemClock.uptimeMillis();
        float currentProgress = panelTransitionProgressAt(now);
        float targetProgress = visible ? 1f : 0f;
        if (!force && panelVisible == visible
                && Math.abs(panelTransitionTarget - targetProgress) < 0.001f) {
            return;
        }
        panelTransitionGeneration++;
        panelVisible = visible;
        if (!panelVisible) {
            cancelGesture();
            moduleSettingsPanel.endTextEditing(state.getModuleSettingsStore());
            moduleSettingsPanel.dismissImmediately();
            aboutDialog.dismissImmediately();
            callbacks.onModuleSettingTextSessionEnded();
        }
        pages.onPanelVisibilityChanged(state, panelVisible && hostVisible,
                now);
        callbacks.onPanelVisibilityChanged(panelVisible);

        float remainingDistance = Math.abs(targetProgress - currentProgress);
        boolean shouldAnimate = animate && hostVisible && animationsEnabled()
                && remainingDistance > 0.001f;
        if (shouldAnimate) {
            panelTransitionFrom = currentProgress;
            panelTransitionProgress = currentProgress;
            panelTransitionTarget = targetProgress;
            panelTransitionStartMs = now;
            long baseDuration = visible ? PANEL_OPEN_TRANSITION_MS : PANEL_CLOSE_TRANSITION_MS;
            panelTransitionDurationMs = Math.max(1L,
                    Math.round(baseDuration * remainingDistance * ValueAnimator.getDurationScale()));
            panelTransitionActive = true;
        } else {
            panelTransitionFrom = targetProgress;
            panelTransitionProgress = targetProgress;
            panelTransitionTarget = targetProgress;
            panelTransitionActive = false;
            callbacks.onPanelTransitionFinished(panelVisible);
        }
        invalidate();
    }

    private void clearFloatingButtonGesture() {
        removeCallbacks(floatingLongPressRunnable);
        floatingButtonPressed = false;
        floatingButtonTapEligible = false;
        floatingButtonLongPressed = false;
        floatingButtonDragging = false;
    }

    private void ensureFloatingButtonInBounds() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        float radius = floatingButtonRadius();
        float gap = FLOATING_BUTTON_EDGE_GAP_DP * density;
        float minimumX = insetLeft + gap + radius;
        float maximumX = getWidth() - insetRight - gap - radius;
        float minimumY = insetTop + gap + radius;
        float maximumY = getHeight() - insetBottom - gap - radius;
        if (minimumX > maximumX) {
            minimumX = maximumX = getWidth() * 0.5f;
        }
        if (minimumY > maximumY) {
            minimumY = maximumY = getHeight() * 0.5f;
        }
        if (!floatingButtonPositionInitialized) {
            floatingButtonX = maximumX;
            floatingButtonY = (minimumY + maximumY) * 0.5f;
            floatingButtonPositionInitialized = true;
            return;
        }
        floatingButtonX = clampToRange(floatingButtonX, minimumX, maximumX);
        floatingButtonY = clampToRange(floatingButtonY, minimumY, maximumY);
    }

    private void updateFloatingButtonPosition(float rawX, float rawY) {
        ensureFloatingButtonInBounds();
        float radius = floatingButtonRadius();
        float gap = FLOATING_BUTTON_EDGE_GAP_DP * density;
        float minimumX = insetLeft + gap + radius;
        float maximumX = getWidth() - insetRight - gap - radius;
        float minimumY = insetTop + gap + radius;
        float maximumY = getHeight() - insetBottom - gap - radius;
        if (minimumX > maximumX) {
            minimumX = maximumX = getWidth() * 0.5f;
        }
        if (minimumY > maximumY) {
            minimumY = maximumY = getHeight() * 0.5f;
        }
        floatingButtonX = clampToRange(rawX + floatingButtonGrabOffsetX, minimumX, maximumX);
        floatingButtonY = clampToRange(rawY + floatingButtonGrabOffsetY, minimumY, maximumY);
    }

    private boolean isFloatingButtonHit(float rawX, float rawY) {
        if (!floatingButtonPositionInitialized) {
            ensureFloatingButtonInBounds();
        }
        float distanceX = rawX - floatingButtonX;
        float distanceY = rawY - floatingButtonY;
        float hitRadius = floatingButtonRadius();
        return distanceX * distanceX + distanceY * distanceY <= hitRadius * hitRadius;
    }

    private float floatingButtonRadius() {
        return FLOATING_BUTTON_DIAMETER_DP * density * 0.5f;
    }

    private void drawSidebar(Canvas canvas, ThemePalette palette) {
        fillRoundRect(canvas, 369f, 102f, 450f, 183f, 20f, palette.root);
        drawAvatar(canvas, 373f, 106f, 446f, 179f, 18f, palette);

        for (int index = 0; index < NAV_ITEMS.length; index++) {
            ClickGuiState.NavItem item = NAV_ITEMS[index];
            float iconCenterY = navigationCenterY(index);
            if (item == state.getSelectedNav()) {
                fillRoundRect(canvas, NAV_LEFT, iconCenterY - NAV_SELECTION_HALF_HEIGHT,
                        NAV_RIGHT, iconCenterY + NAV_SELECTION_HALF_HEIGHT,
                        NAV_SELECTION_HALF_HEIGHT, palette.selectedBackground);
            }
            drawNavigationIcon(canvas, item, NAV_ICON_CENTER_X, iconCenterY, NAV_ICON_SIZE,
                    item == state.getSelectedNav() ? palette.text : palette.mutedText);
            drawCenteredText(canvas, state.getNavigationLabel(item), NAV_ICON_CENTER_X,
                    iconCenterY + NAV_LABEL_BASELINE_OFFSET, NAV_LABEL_SIZE,
                    item == state.getSelectedNav() ? palette.text : palette.mutedText, false);
        }
    }

    private void drawPage(Canvas canvas, ThemePalette palette, long now) {
        int pageLayer = 0;
        float pageAlpha = pageTransitionAlpha(now);
        if (pageAlpha < 0.999f) {
            pageLayer = canvas.saveLayerAlpha(ReferenceMetrics.CONTENT_LEFT, 93f,
                    ReferenceMetrics.CONTENT_RIGHT, ReferenceMetrics.CONTENT_BOTTOM,
                    Math.round(255f * pageAlpha));
        }
        pages.drawCurrent(this, canvas, palette, now);
        if (pageLayer != 0) {
            canvas.restoreToCount(pageLayer);
        }
    }

    void drawModuleGrid(Canvas canvas, ThemePalette palette, long now) {
        int contentSave = canvas.save();
        clipRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, ReferenceMetrics.MODULE_GRID_TOP,
                ReferenceMetrics.CONTENT_RIGHT, ReferenceMetrics.CONTENT_BOTTOM, 0f);
        float categoryProgress = categoryTransitionProgress(now);
        int categoryLayer = 0;
        float categoryAlpha = 0.56f + 0.44f * categoryProgress;
        if (categoryAlpha < 0.999f) {
            categoryLayer = canvas.saveLayerAlpha(ReferenceMetrics.CONTENT_LEFT, ReferenceMetrics.MODULE_GRID_TOP,
                    ReferenceMetrics.CONTENT_RIGHT, ReferenceMetrics.CONTENT_BOTTOM,
                    Math.round(255f * categoryAlpha));
        }
        float categoryTranslationX = categoryTransitionDirection
                * CATEGORY_CONTENT_TRANSLATION_X * (1f - categoryProgress);
        if (Math.abs(categoryTranslationX) > 0.001f) {
            canvas.translate(categoryTranslationX, 0f);
        }
        List<ModuleItem> modules = state.getFilteredModules();
        for (int index = 0; index < modules.size(); index++) {
            if (state.getModuleLayout() == ClickGuiState.ModuleLayout.LIST) {
                drawModuleListItem(canvas, modules.get(index), index, palette);
            } else if (state.getModuleLayout() == ClickGuiState.ModuleLayout.GRID) {
                drawModuleGridItem(canvas, modules.get(index), index, palette);
            } else {
                drawModuleCard(canvas, modules.get(index), index, palette, now);
            }
        }
        if (categoryLayer != 0) {
            canvas.restoreToCount(categoryLayer);
        }
        canvas.restoreToCount(contentSave);
    }

    private void drawModuleCard(Canvas canvas, ModuleItem module, int index, ThemePalette palette, long now) {
        moduleBoundsForIndex(index, moduleItemBounds);
        float left = moduleItemBounds.left;
        float top = moduleItemBounds.top;
        float right = moduleItemBounds.right;
        float bottom = moduleItemBounds.bottom;
        if (bottom < ReferenceMetrics.MODULE_GRID_TOP || top > ReferenceMetrics.CONTENT_BOTTOM) {
            return;
        }

        // Card body and bottom strip are intentionally separate rendering regions.
        fillRoundRect(canvas, left, top, right, bottom, ReferenceMetrics.CARD_RADIUS, palette.cardBody);
        // This is the central strip rule: enabled cards alone inherit the current theme accent.
        int desiredStripColor = module.isEnabled() ? palette.accent : palette.disabledModuleStrip;
        int bottomStripColor = module.stripColorAt(now, desiredStripColor);
        int stripSave = canvas.save();
        clipRoundRect(canvas, left, top, right, bottom, ReferenceMetrics.CARD_RADIUS);
        fillRect(canvas, left, top + ReferenceMetrics.CARD_BODY_HEIGHT, right, bottom, bottomStripColor);
        canvas.restoreToCount(stripSave);

        drawIcon(canvas, GuiIcons.forCategory(module.category), (left + right) * 0.5f, top + 67f,
                54f, palette.mutedText);
        drawCenteredText(canvas, state.getModuleLabel(module), (left + right) * 0.5f, top + 169f, 25f,
                palette.text, true);
    }

    /** A compact, one-module-per-row alternative that preserves the card grid's interactions. */
    private void drawModuleListItem(Canvas canvas, ModuleItem module, int index,
                                    ThemePalette palette) {
        moduleBoundsForIndex(index, moduleItemBounds);
        float left = moduleItemBounds.left;
        float top = moduleItemBounds.top;
        float right = moduleItemBounds.right;
        float bottom = moduleItemBounds.bottom;
        if (bottom < ReferenceMetrics.MODULE_GRID_TOP || top > ReferenceMetrics.CONTENT_BOTTOM) {
            return;
        }

        fillRoundRect(canvas, left, top, right, bottom, ReferenceMetrics.MODULE_LIST_RADIUS,
                palette.cardBody);
        float centerY = (top + bottom) * 0.5f;
        float iconCenterX = left + ReferenceMetrics.MODULE_LIST_HORIZONTAL_INSET
                + ReferenceMetrics.MODULE_LIST_ICON_SIZE * 0.5f;
        drawIcon(canvas, GuiIcons.forCategory(module.category), iconCenterX, centerY,
                ReferenceMetrics.MODULE_LIST_ICON_SIZE, palette.mutedText);

        float titleLeft = iconCenterX + ReferenceMetrics.MODULE_LIST_ICON_SIZE * 0.5f + 18f;
        drawText(canvas, state.getModuleLabel(module), titleLeft, centerY + 8f,
                24f, palette.text, true);
        float switchRight = right - ReferenceMetrics.MODULE_LIST_HORIZONTAL_INSET;
        float switchLeft = switchRight - ReferenceMetrics.MODULE_LIST_SWITCH_WIDTH;
        float switchTop = centerY - ReferenceMetrics.MODULE_LIST_SWITCH_HEIGHT * 0.5f;
        drawSwitch(canvas, switchLeft, switchTop, switchRight,
                switchTop + ReferenceMetrics.MODULE_LIST_SWITCH_HEIGHT,
                module.isEnabled() ? 1f : 0f, palette);
    }

    /** Wide two-column treatment that follows the supplied reference's compact module rows. */
    private void drawModuleGridItem(Canvas canvas, ModuleItem module, int index,
                                    ThemePalette palette) {
        moduleBoundsForIndex(index, moduleItemBounds);
        float left = moduleItemBounds.left;
        float top = moduleItemBounds.top;
        float right = moduleItemBounds.right;
        float bottom = moduleItemBounds.bottom;
        if (bottom < ReferenceMetrics.MODULE_GRID_TOP || top > ReferenceMetrics.CONTENT_BOTTOM) {
            return;
        }

        // 网格卡片背景：开启时相对关闭状态做克制“微变化”以形成层次——
        // 暗色主题：向 controlThumb（现有最亮中性色）略微提亮；
        // 亮色主题：向 mutedText（现有较暗中性色）略微加深，避免亮色下差异不明显。
        // 关闭时保持现有背景。均基于现有 token 用 colorLerp 计算，不新增主题色。
        int cardColor = palette.cardBody;
        if (module.isEnabled()) {
            cardColor = state.getThemeState().isDark()
                    ? ThemePalette.colorLerp(palette.cardBody, palette.controlThumb, 0.06f)
                    : ThemePalette.colorLerp(palette.cardBody, palette.mutedText, 0.16f);
        }
        fillRoundRect(canvas, left, top, right, bottom, ReferenceMetrics.GRID_CARD_RADIUS,
                cardColor);

        float titleBaseline = top + 46f;
        float detailBaseline = top + 84f;
        float textLeft = left + ReferenceMetrics.GRID_CARD_HORIZONTAL_INSET
                + ReferenceMetrics.GRID_STATUS_DOT_SIZE + 14f;
        fillPaint.setColor(module.isEnabled() ? palette.accent : palette.mutedText);
        canvas.drawCircle(left + ReferenceMetrics.GRID_CARD_HORIZONTAL_INSET,
                titleBaseline - 7f, ReferenceMetrics.GRID_STATUS_DOT_SIZE * 0.5f, fillPaint);
        // 功能标题：开启时相对关闭状态更醒目——
        // 暗色主题：提亮至 controlThumb（现有最亮中性色）；
        // 亮色主题：向中性黑做克制加深（text 已是现有最暗中性 token，故以 BLACK 为锚点
        // 仅做派生插值，不新增主题色），提高与浅色卡片的对比度。
        // 关闭时保持现有 text。仅改颜色，不改字体/字号/字重/位置。
        int titleColor = palette.text;
        if (module.isEnabled()) {
            titleColor = state.getThemeState().isDark()
                    ? palette.controlThumb
                    : ThemePalette.colorLerp(palette.text, Color.BLACK, 0.25f);
        }
        drawText(canvas, state.getModuleLabel(module), textLeft, titleBaseline,
                24f, titleColor, true);

        String status = module.isEnabled() ? state.text("Enabled") : state.text("Disabled");
        float statusRight = right - ReferenceMetrics.GRID_CARD_HORIZONTAL_INSET;
        float statusWidth = measureText(status, 18f, false);
        float statusLeft = statusRight - statusWidth;
        String description = ellipsize(state.getModuleDescription(module),
                Math.max(0f, statusLeft - textLeft - 14f), 18f, false);
        drawText(canvas, description, textLeft, detailBaseline, 18f, palette.mutedText, false);
        drawText(canvas, status, statusLeft, detailBaseline, 18f, palette.mutedText, false);
    }

    void drawSearchField(Canvas canvas, ThemePalette palette) {
        fillRoundRect(canvas, ReferenceMetrics.SEARCH_LEFT, ReferenceMetrics.SEARCH_TOP,
                ReferenceMetrics.SEARCH_RIGHT, ReferenceMetrics.SEARCH_BOTTOM, 26.5f, palette.input);
        drawIcon(canvas, GuiIcons.Icon.SEARCH, 1228f, 129.5f, 20f, palette.mutedText);
        String visible = state.getSearchQuery().isEmpty() ? state.text("Search") : state.getSearchQuery();
        drawText(canvas, visible, 1252f, 137.5f, 21f,
                state.getSearchQuery().isEmpty() ? palette.mutedText : palette.text, false);
    }

    void drawPageTitleAndSearch(Canvas canvas, String title, ThemePalette palette) {
        drawText(canvas, title, ReferenceMetrics.CONTENT_LEFT, 142f, 40f, palette.text, true);
        drawSearchField(canvas, palette);
    }

    /** Draws the visible module scope and the number of cards currently shown in the grid. */
    void drawModuleContextHeader(Canvas canvas, ThemePalette palette) {
        String categoryLabel = state.getCategoryLabel(state.getCategory());
        int count = state.getFilteredModules().size();
        String countLabel = state.getModuleCountLabel(count);
        float baseline = ReferenceMetrics.MODULE_CONTEXT_BASELINE;

        drawText(canvas, categoryLabel, ReferenceMetrics.CONTENT_LEFT, baseline,
                ReferenceMetrics.MODULE_CONTEXT_TITLE_SIZE, palette.text, true);
        float countLeft = ReferenceMetrics.CONTENT_LEFT
                + measureText(categoryLabel, ReferenceMetrics.MODULE_CONTEXT_TITLE_SIZE, true)
                + ReferenceMetrics.MODULE_CONTEXT_COUNT_GAP;
        drawText(canvas, countLabel, countLeft, baseline,
                ReferenceMetrics.MODULE_CONTEXT_COUNT_SIZE, palette.mutedText, false);
    }

    void drawSwitch(Canvas canvas, float left, float top, float right, float bottom,
                    float progress, ThemePalette palette) {
        float clampedProgress = clamp(progress);
        int trackColor = ThemePalette.colorLerp(palette.inactiveTrack, palette.controlTrack, clampedProgress);
        int trackAlpha = Math.round(184f + 71f * clampedProgress);
        fillRoundRect(canvas, left, top, right, bottom, (bottom - top) * 0.5f,
                withAlpha(trackColor, trackAlpha));
        float radius = (bottom - top) * 0.5f - 4.5f;
        float centerX = left + (bottom - top) * 0.5f
                + (right - left - (bottom - top)) * clampedProgress;
        float centerY = (top + bottom) * 0.5f;
        fillPaint.setColor(palette.controlThumb);
        canvas.drawCircle(centerX, centerY, radius, fillPaint);
    }

    private void drawPressOverlay(Canvas canvas, ThemePalette palette) {
        if (!pressVisible || gesture == Gesture.SCROLL) {
            return;
        }
        fillRoundRect(canvas, pressLeft, pressTop, pressRight, pressBottom, 16f, palette.pressOverlay);
    }

    /** Reusable icon treatment for every semantic icon slot in this ClickGUI. */
    /**
     * Single entry point for the shared icon set. Drawable assets (when present) take priority and
     * are tinted to the palette color; everything else falls back to the Canvas vector glyph.
     */
    void drawIcon(Canvas canvas, GuiIcons.Icon icon, float centerX, float centerY, float size,
                  int color) {
        int resource = drawableForIcon(icon);
        if (resource != 0 && drawTintedResource(canvas, resource, centerX, centerY, size, color)) {
            return;
        }
        GuiIcons.draw(canvas, icon, centerX, centerY, size, color);
    }

    /** Assets provided for specific glyphs; icons without an asset keep the vector rendering. */
    private int drawableForIcon(GuiIcons.Icon icon) {
        switch (icon) {
            case COMBAT:
                return R.drawable.combat;
            case PLAYER:
                return R.drawable.player;
            case RENDER:
                return R.drawable.render;
            case WORLD:
                return R.drawable.world;
            case MISC:
                return R.drawable.misc;
            case MODULES:
                return R.drawable.modes;
            default:
                return 0;
        }
    }

    private int drawableForNavigation(ClickGuiState.NavItem item) {
        switch (item) {
            case MODS:
                return R.drawable.modes;
            case SETTINGS:
                return R.drawable.setting;
            default:
                return 0;
        }
    }

    /**
     * Draws a monochrome asset cropped to its own alpha bounds and tinted with the palette color,
     * so each glyph fills ~90% of its slot regardless of the source image padding and adapts to
     * both light and dark themes. Returns false when the asset cannot be decoded.
     */
    private boolean drawTintedResource(Canvas canvas, int resource, float centerX, float centerY,
                                       float size, int color) {
        Bitmap bitmap = iconBitmaps.get(resource);
        if (bitmap == null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            bitmap = BitmapFactory.decodeResource(getResources(), resource, options);
            if (bitmap == null) {
                return false;
            }
            iconBitmaps.put(resource, bitmap);
            iconBounds.put(resource, alphaBounds(bitmap));
        }
        Rect bounds = iconBounds.get(resource);
        if (bounds == null || bounds.isEmpty()) {
            return false;
        }
        float scale = size * ICON_GLYPH_FILL / Math.max(bounds.width(), bounds.height());
        float width = bounds.width() * scale;
        float height = bounds.height() * scale;
        float left = centerX - width * 0.5f;
        float top = centerY - height * 0.5f;
        iconSourceRect.set(bounds);
        iconDestinationRect.set(left, top, left + width, top + height);
        PorterDuffColorFilter filter = iconTintFilters.get(color);
        if (filter == null) {
            filter = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            iconTintFilters.put(color, filter);
        }
        iconBitmapPaint.setColorFilter(filter);
        canvas.drawBitmap(bitmap, iconSourceRect, iconDestinationRect, iconBitmapPaint);
        return true;
    }

    private static Rect alphaBounds(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            bitmap.getPixels(row, 0, width, 0, y, width, 1);
            for (int x = 0; x < width; x++) {
                if ((row[x] >>> 24) > 16) {
                    if (x < left) {
                        left = x;
                    }
                    if (x > right) {
                        right = x;
                    }
                    if (y < top) {
                        top = y;
                    }
                    if (y > bottom) {
                        bottom = y;
                    }
                }
            }
        }
        if (right < left || bottom < top) {
            return new Rect(0, 0, width, height);
        }
        return new Rect(left, top, right + 1, bottom + 1);
    }

    /** Draws the bundled user avatar with center-crop semantics at either profile size. */
    void drawAvatar(Canvas canvas, float left, float top, float right, float bottom, float radius,
                    ThemePalette palette) {
        if (avatarBitmap == null || avatarBitmap.isRecycled()) {
            drawIcon(canvas, GuiIcons.Icon.USER, (left + right) * 0.5f, (top + bottom) * 0.5f,
                    Math.min(right - left, bottom - top) * 0.64f, palette.accent);
            return;
        }
        float destinationWidth = right - left;
        float destinationHeight = bottom - top;
        float sourceWidth = avatarBitmap.getWidth();
        float sourceHeight = avatarBitmap.getHeight();
        float destinationAspect = destinationWidth / Math.max(0.001f, destinationHeight);
        float sourceAspect = sourceWidth / Math.max(0.001f, sourceHeight);
        float sourceLeft = 0f;
        float sourceTop = 0f;
        if (sourceAspect > destinationAspect) {
            sourceWidth = sourceHeight * destinationAspect;
            sourceLeft = (avatarBitmap.getWidth() - sourceWidth) * 0.5f;
        } else {
            sourceHeight = sourceWidth / destinationAspect;
            sourceTop = (avatarBitmap.getHeight() - sourceHeight) * 0.5f;
        }
        avatarSource.set(Math.round(sourceLeft), Math.round(sourceTop),
                Math.round(sourceLeft + sourceWidth), Math.round(sourceTop + sourceHeight));
        avatarDestination.set(left, top, right, bottom);
        int save = canvas.save();
        clipRoundRect(canvas, left, top, right, bottom, radius);
        canvas.drawBitmap(avatarBitmap, avatarSource, avatarDestination, avatarPaint);
        canvas.restoreToCount(save);
    }

    private void drawNavigationIcon(Canvas canvas, ClickGuiState.NavItem item, float centerX,
                                    float centerY, float size, int color) {
        int resource = drawableForNavigation(item);
        if (resource != 0 && drawTintedResource(canvas, resource, centerX, centerY, size, color)) {
            return;
        }
        prepareNavigationIconPaint(color, size);
        switch (item) {
            case HOME:
                drawHomeNavigationIcon(canvas, centerX, centerY, size);
                break;
            case MODS:
                drawCreeperNavigationIcon(canvas, centerX, centerY, size);
                break;
            case MISC:
                drawCubeNavigationIcon(canvas, centerX, centerY, size);
                break;
            case HUD:
                drawBrushNavigationIcon(canvas, centerX, centerY, size);
                break;
            case MUSIC:
                drawMusicNavigationIcon(canvas, centerX, centerY, size);
                break;
            case SETTINGS:
                drawSettingsNavigationIcon(canvas, centerX, centerY, size);
                break;
            default:
                break;
        }
    }

    private void prepareNavigationIconPaint(int color, float size) {
        iconPaint.setColor(color);
        iconPaint.setStrokeWidth(Math.max(2.1f, size * 0.135f));
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeJoin(Paint.Join.ROUND);
    }

    private void drawHomeNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        float half = size * 0.5f;
        navigationIconPath.reset();
        navigationIconPath.moveTo(centerX - half * 0.86f, centerY - half * 0.08f);
        navigationIconPath.lineTo(centerX, centerY - half * 0.84f);
        navigationIconPath.lineTo(centerX + half * 0.86f, centerY - half * 0.08f);
        navigationIconPath.moveTo(centerX - half * 0.58f, centerY - half * 0.08f);
        navigationIconPath.lineTo(centerX - half * 0.58f, centerY + half * 0.76f);
        navigationIconPath.lineTo(centerX + half * 0.58f, centerY + half * 0.76f);
        navigationIconPath.lineTo(centerX + half * 0.58f, centerY - half * 0.08f);
        canvas.drawPath(navigationIconPath, iconPaint);
        canvas.drawLine(centerX - half * 0.17f, centerY + half * 0.76f,
                centerX - half * 0.17f, centerY + half * 0.25f, iconPaint);
        canvas.drawLine(centerX + half * 0.17f, centerY + half * 0.76f,
                centerX + half * 0.17f, centerY + half * 0.25f, iconPaint);
    }

    private void drawCreeperNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        float half = size * 0.5f;
        float faceHalf = half * 0.76f;
        canvas.drawRect(centerX - faceHalf, centerY - faceHalf,
                centerX + faceHalf, centerY + faceHalf, iconPaint);
        iconPaint.setStyle(Paint.Style.FILL);
        float eyeSize = size * 0.18f;
        canvas.drawRect(centerX - size * 0.31f, centerY - size * 0.30f,
                centerX - size * 0.31f + eyeSize, centerY - size * 0.30f + eyeSize, iconPaint);
        canvas.drawRect(centerX + size * 0.13f, centerY - size * 0.30f,
                centerX + size * 0.13f + eyeSize, centerY - size * 0.30f + eyeSize, iconPaint);
        canvas.drawRect(centerX - size * 0.10f, centerY - size * 0.06f,
                centerX + size * 0.10f, centerY + size * 0.19f, iconPaint);
        canvas.drawRect(centerX - size * 0.29f, centerY + size * 0.13f,
                centerX - size * 0.10f, centerY + size * 0.33f, iconPaint);
        canvas.drawRect(centerX + size * 0.10f, centerY + size * 0.13f,
                centerX + size * 0.29f, centerY + size * 0.33f, iconPaint);
    }

    private void drawCubeNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        float faceSize = size * 0.58f;
        float faceHalf = faceSize * 0.5f;
        float frontLeft = centerX - faceHalf - size * 0.10f;
        float frontTop = centerY - faceHalf + size * 0.10f;
        float frontRight = frontLeft + faceSize;
        float frontBottom = frontTop + faceSize;
        float depthX = size * 0.20f;
        float depthY = size * 0.20f;
        navigationIconPath.reset();
        navigationIconPath.moveTo(frontLeft, frontTop);
        navigationIconPath.lineTo(frontLeft + depthX, frontTop - depthY);
        navigationIconPath.lineTo(frontRight + depthX, frontTop - depthY);
        navigationIconPath.lineTo(frontRight, frontTop);
        navigationIconPath.close();
        navigationIconPath.moveTo(frontRight, frontTop);
        navigationIconPath.lineTo(frontRight + depthX, frontTop - depthY);
        navigationIconPath.lineTo(frontRight + depthX, frontBottom - depthY);
        navigationIconPath.lineTo(frontRight, frontBottom);
        navigationIconPath.close();
        canvas.drawPath(navigationIconPath, iconPaint);
        canvas.drawRect(frontLeft, frontTop, frontRight, frontBottom, iconPaint);
    }

    private void drawBrushNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        int save = canvas.save();
        canvas.rotate(-42f, centerX, centerY);
        float handleTop = centerY - size * 0.03f;
        float handleBottom = centerY + size * 0.43f;
        canvas.drawLine(centerX, handleTop, centerX, handleBottom, iconPaint);
        canvas.drawLine(centerX - size * 0.11f, handleBottom,
                centerX + size * 0.11f, handleBottom, iconPaint);
        canvas.drawLine(centerX - size * 0.16f, centerY - size * 0.09f,
                centerX + size * 0.16f, centerY - size * 0.09f, iconPaint);
        navigationIconPath.reset();
        navigationIconPath.moveTo(centerX - size * 0.23f, centerY - size * 0.13f);
        navigationIconPath.lineTo(centerX + size * 0.23f, centerY - size * 0.13f);
        navigationIconPath.lineTo(centerX + size * 0.16f, centerY - size * 0.46f);
        navigationIconPath.lineTo(centerX - size * 0.16f, centerY - size * 0.46f);
        navigationIconPath.close();
        canvas.drawPath(navigationIconPath, iconPaint);
        canvas.restoreToCount(save);
    }

    private void drawMusicNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        float half = size * 0.5f;
        iconPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(centerX - half * 0.34f, centerY + half * 0.45f, size * 0.14f, iconPaint);
        canvas.drawCircle(centerX + half * 0.36f, centerY + half * 0.23f, size * 0.14f, iconPaint);
        iconPaint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(centerX - half * 0.20f, centerY + half * 0.38f,
                centerX - half * 0.20f, centerY - half * 0.67f, iconPaint);
        canvas.drawLine(centerX + half * 0.50f, centerY + half * 0.16f,
                centerX + half * 0.50f, centerY - half * 0.88f, iconPaint);
        canvas.drawLine(centerX - half * 0.20f, centerY - half * 0.67f,
                centerX + half * 0.50f, centerY - half * 0.88f, iconPaint);
    }

    private void drawSettingsNavigationIcon(Canvas canvas, float centerX, float centerY, float size) {
        int save = canvas.save();
        iconPaint.setStrokeCap(Paint.Cap.SQUARE);
        for (int index = 0; index < 8; index++) {
            canvas.drawLine(centerX + size * 0.30f, centerY,
                    centerX + size * 0.46f, centerY, iconPaint);
            canvas.rotate(45f, centerX, centerY);
        }
        canvas.restoreToCount(save);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawCircle(centerX, centerY, size * 0.30f, iconPaint);
        canvas.drawCircle(centerX, centerY, size * 0.10f, iconPaint);
    }

    void drawText(Canvas canvas, String value, float x, float baseline, float size,
                  int color, boolean bold) {
        textPaint.setColor(color);
        textPaint.setTextSize(size * fontScaleCompensation);
        textPaint.setTypeface(bold ? boldTypeface : normalTypeface);
        canvas.drawText(value, x, baseline, textPaint);
    }

    float measureText(String value, float size, boolean bold) {
        textPaint.setTextSize(size * fontScaleCompensation);
        textPaint.setTypeface(bold ? boldTypeface : normalTypeface);
        return textPaint.measureText(value == null ? "" : value);
    }

    void configureTextPaint(Paint paint, float size, boolean bold) {
        paint.setTextSize(size * fontScaleCompensation);
        paint.setTypeface(bold ? boldTypeface : normalTypeface);
        paint.setStyle(Paint.Style.FILL);
    }

    String ellipsize(String value, float maxWidth, float size, boolean bold) {
        String source = value == null ? "" : value;
        if (measureText(source, size, bold) <= maxWidth) {
            return source;
        }
        final String suffix = "...";
        float suffixWidth = measureText(suffix, size, bold);
        if (suffixWidth >= maxWidth) {
            return suffix;
        }
        int end = source.length();
        while (end > 0 && measureText(source.substring(0, end), size, bold) + suffixWidth > maxWidth) {
            end--;
        }
        return source.substring(0, end).trim() + suffix;
    }

    void drawCenteredText(Canvas canvas, String value, float centerX, float baseline,
                          float size, int color, boolean bold) {
        textPaint.setTextSize(size * fontScaleCompensation);
        textPaint.setTypeface(bold ? boldTypeface : normalTypeface);
        float left = centerX - textPaint.measureText(value) * 0.5f;
        drawText(canvas, value, left, baseline, size, color, bold);
    }

    void fillRoundRect(Canvas canvas, float left, float top, float right, float bottom,
                       float radius, int color) {
        workingRect.set(left, top, right, bottom);
        fillPaint.setColor(color);
        fillPaint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(workingRect, radius, radius, fillPaint);
    }

    private void fillRect(Canvas canvas, float left, float top, float right, float bottom, int color) {
        fillPaint.setColor(color);
        fillPaint.setStyle(Paint.Style.FILL);
        canvas.drawRect(left, top, right, bottom, fillPaint);
    }

    void clipRoundRect(Canvas canvas, float left, float top, float right, float bottom, float radius) {
        workingRect.set(left, top, right, bottom);
        clipPath.reset();
        clipPath.addRoundRect(workingRect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);
    }

    private void beginGesture(MotionEvent event, float x, float y) {
        requestFocus();
        removeCallbacks(moduleLongPressRunnable);
        if (!scroller.isFinished()) {
            scroller.forceFinished(true);
        }
        obtainVelocityTracker();
        velocityTracker.addMovement(event);
        gesture = Gesture.NONE;
        pressedModule = null;
        pressedCategory = null;
        pressedNavigation = null;
        pressedLanguage = null;
        pressedModuleLayout = null;
        pressedUiStyle = null;
        pressedColorPreset = null;
        pressedConfigAction = null;
        pressedSettingsRow = -1;
        downX = x;
        downY = y;
        lastY = y;
        movedBeyondSlop = false;
        categoryDragActive = false;
        clearPress();

        if (aboutDialog.isVisible()) {
            gesture = Gesture.ABOUT;
            aboutDialog.onTouchDown();
            invalidate();
            return;
        }

        if (moduleSettingsPanel.isVisible()) {
            gesture = Gesture.MODULE_SETTINGS;
            moduleSettingsPanel.onTouchDown(this, state.getModuleSettingsStore(), x, y);
            invalidate();
            return;
        }

        if (pages.showsSearch(state)
                && isHit(x, y, ReferenceMetrics.SEARCH_LEFT, ReferenceMetrics.SEARCH_TOP,
                ReferenceMetrics.SEARCH_RIGHT, ReferenceMetrics.SEARCH_BOTTOM)) {
            callbacks.onSearchRequested();
            return;
        }

        if (state.getPage() == ClickGuiState.Page.MUSIC
                && pages.getMusicPage().isBrowseSearchFieldHit(this, x, y)) {
            callbacks.onSearchRequested();
            return;
        }

        ClickGuiState.NavItem navItem = findNavigationAt(x, y);
        if (navItem != null) {
            gesture = Gesture.NAVIGATION;
            pressedNavigation = navItem;
            int navIndex = navigationIndex(navItem);
            float iconCenterY = navigationCenterY(navIndex);
            setPress(NAV_LEFT, iconCenterY - NAV_SELECTION_HALF_HEIGHT,
                    NAV_RIGHT, iconCenterY + NAV_SELECTION_HALF_HEIGHT);
            invalidate();
            return;
        }

        if (state.getPage() == ClickGuiState.Page.MUSIC) {
            gesture = Gesture.MUSIC;
            pages.getMusicPage().onTouchDown(this, x, y, SystemClock.uptimeMillis());
            return;
        }

        if (state.getPage() == ClickGuiState.Page.HOME) {
            HomePage homePage = pages.getHomePage();
            if (homePage.isClientIrcHit(this, x, y)) {
                gesture = Gesture.CLIENT_IRC_ENTRY;
                homePage.showClientIrcPress(this);
                invalidate();
                return;
            }
            if (homePage.isNowPlayingHit(this, x, y)) {
                gesture = Gesture.HOME_NOW_PLAYING;
                homePage.showNowPlayingPress(this);
                invalidate();
                return;
            }
        }

        if (state.getPage() == ClickGuiState.Page.CLIENT_IRC) {
            ClientIrcPage.Action action = pages.getClientIrcPage().findActionAt(this, x, y);
            if (action == ClientIrcPage.Action.INPUT) {
                gesture = Gesture.CLIENT_IRC_INPUT;
                pages.getClientIrcPage().showPress(this, action);
                callbacks.onSearchRequested();
                invalidate();
                return;
            }
            if (action == ClientIrcPage.Action.SEND) {
                gesture = Gesture.CLIENT_IRC_SEND;
                pages.getClientIrcPage().showPress(this, action);
                invalidate();
                return;
            }
            return;
        }

        if (state.getPage() == ClickGuiState.Page.MODS
                || state.getPage() == ClickGuiState.Page.MODULE_CATEGORY) {
            if (state.getPage() == ClickGuiState.Page.MODS) {
                ModsPage modsPage = pages.getModsPage();
                ClickGuiState.Category category = modsPage.findFilterAt(x, y);
                if (category != null) {
                    gesture = Gesture.CATEGORY;
                    pressedCategory = category;
                    int categoryIndex = modsPage.filterIndex(category);
                    setPress(modsPage.filterLeft(categoryIndex), ReferenceMetrics.MODS_FILTER_TOP,
                            modsPage.filterRight(categoryIndex), ReferenceMetrics.MODS_FILTER_BOTTOM);
                    selectModsCategory(category, SystemClock.uptimeMillis());
                    invalidate();
                    return;
                }
            }
            ModuleItem module = findModuleAt(x, y);
            if (module != null) {
                gesture = Gesture.MODULE;
                pressedModule = module;
                setPressForModule(module);
                postDelayed(moduleLongPressRunnable, longPressTimeoutMs);
                invalidate();
                return;
            }
            if (isWithinModuleGrid(x, y)) {
                gesture = Gesture.SCROLL;
                return;
            }
        } else if (state.getPage() == ClickGuiState.Page.SETTINGS_OVERVIEW) {
            int row = pages.getSettingPage().findOverviewRowAt(this, x, y);
            if (row >= 0) {
                gesture = Gesture.SETTINGS_ROW;
                pressedSettingsRow = row;
                float top = pages.getSettingPage().overviewRowTop(row);
                setPress(ReferenceMetrics.CONTENT_LEFT, top, ReferenceMetrics.CONTENT_RIGHT, top + 88f);
                invalidate();
            }
        } else if (state.getPage() == ClickGuiState.Page.SETTINGS_APPEARANCE) {
            SettingPage settingPage = pages.getSettingPage();
            ClickGuiState.UiStyle uiStyle = settingPage.findUiStyleAt(x, y);
            if (uiStyle != null) {
                gesture = Gesture.UI_STYLE;
                pressedUiStyle = uiStyle;
                settingPage.showUiStylePress(this, uiStyle);
                invalidate();
                return;
            }
        } else if (state.getPage() == ClickGuiState.Page.SETTINGS_CONFIG) {
            SettingPage settingPage = pages.getSettingPage();
            SettingPage.ConfigAction action = settingPage.findConfigActionAt(x, y);
            if (action != null) {
                gesture = Gesture.CONFIG_ACTION;
                pressedConfigAction = action;
                settingPage.showConfigPress(this, action);
                invalidate();
                return;
            }
        } else if (state.getPage() == ClickGuiState.Page.MOD_MENU) {
            SettingPage settingPage = pages.getSettingPage();
            ClickGuiState.Language language = settingPage.findLanguageAt(x, y);
            if (language != null) {
                gesture = Gesture.LANGUAGE;
                pressedLanguage = language;
                settingPage.showLanguagePress(this, language);
                invalidate();
                return;
            }
            ClickGuiState.ModuleLayout moduleLayout = settingPage.findModuleLayoutAt(x, y);
            if (moduleLayout != null) {
                gesture = Gesture.MODULE_LAYOUT;
                pressedModuleLayout = moduleLayout;
                settingPage.showModuleLayoutPress(this, moduleLayout);
                invalidate();
                return;
            }
            if (settingPage.isHueHit(this, x, y)) {
                gesture = Gesture.COLOR;
                updateHueFromX(x);
                return;
            }
            ClickGuiState.ThemePreset preset = settingPage.findColorPresetAt(x, y);
            if (preset != null) {
                gesture = Gesture.COLOR_PRESET;
                pressedColorPreset = preset;
                settingPage.showColorPresetPress(this, preset);
                invalidate();
                return;
            }
            if (settingPage.isDarkSwitchHit(this, x, y)) {
                gesture = Gesture.DARK_SWITCH;
                settingPage.showDarkSwitchPress(this);
                invalidate();
                return;
            }
            if (settingPage.isBlurSwitchHit(this, x, y)) {
                gesture = Gesture.BLUR_SWITCH;
                settingPage.showBlurSwitchPress(this);
                invalidate();
                return;
            }
            if (settingPage.isBlurIntensityHit(this, x, y)) {
                gesture = Gesture.BLUR_INTENSITY;
                updateBlurIntensityFromX(x);
            }
        }
    }

    private void moveGesture(float x, float y) {
        if (gesture == Gesture.MUSIC) {
            pages.getMusicPage().onTouchMove(x, y);
            return;
        }
        if (gesture == Gesture.MODULE_SETTINGS) {
            moduleSettingsPanel.onTouchMove(this, state.getModuleSettingsStore(), x, y);
            postInvalidateOnAnimation();
            return;
        }
        if (gesture == Gesture.CATEGORY) {
            updateModsCategoryDrag(x, y, SystemClock.uptimeMillis());
            return;
        }
        float movement = Math.max(Math.abs(x - downX), Math.abs(y - downY));
        if (movement > touchSlopPixels / Math.max(0.001f, scale)) {
            movedBeyondSlop = true;
        }
        if (gesture == Gesture.COLOR) {
            updateHueFromX(x);
            return;
        }
        if (gesture == Gesture.BLUR_INTENSITY) {
            updateBlurIntensityFromX(x);
            return;
        }
        if (gesture == Gesture.MODULE && movedBeyondSlop && isWithinModuleGrid(downX, downY)) {
            removeCallbacks(moduleLongPressRunnable);
            gesture = Gesture.SCROLL;
            clearPress();
        }
        if (gesture == Gesture.SCROLL) {
            float delta = lastY - y;
            state.setScrollY(clampToRange(state.getScrollY() + delta, 0f, maxScrollY()));
            lastY = y;
            invalidate();
        } else if (movedBeyondSlop) {
            clearPress();
            invalidate();
        }
    }

    private void endGesture(float x, float y) {
        long now = SystemClock.uptimeMillis();
        removeCallbacks(moduleLongPressRunnable);
        if (gesture == Gesture.MODULE_SETTINGS) {
            ModuleSettingsPanel.Result result = moduleSettingsPanel.onTouchUp(this,
                    state.getModuleSettingsStore(), x, y, now);
            if (result == ModuleSettingsPanel.Result.DISMISS) {
                dismissModuleSettings(now);
            } else if (result == ModuleSettingsPanel.Result.EDIT_TEXT) {
                ModuleSetting setting = moduleSettingsPanel.getTextEditingSetting();
                if (setting != null) {
                    callbacks.onModuleSettingTextRequested(setting);
                }
            }
            callbacks.onShortcutConfigurationChanged();
            cancelGesture();
            invalidate();
            return;
        }
        if (gesture == Gesture.MUSIC) {
            boolean browseWasVisible = pages.getMusicPage().getPanel().isBrowseVisible();
            boolean dismiss = pages.getMusicPage().onTouchUp(this, x, y, now);
            if (browseWasVisible && !pages.getMusicPage().getPanel().isBrowseVisible()) {
                callbacks.onSearchSessionEnded();
            }
            if (dismiss) {
                pages.getMusicPage().close(state);
                callbacks.onSearchModeChanged(false);
                startPageTransition(now);
            }
            cancelGesture();
            invalidate();
            return;
        }
        if (gesture == Gesture.ABOUT) {
            aboutDialog.onTouchUp(this, x, y, now);
            cancelGesture();
            invalidate();
            return;
        }
        if (gesture == Gesture.CATEGORY) {
            updateModsCategorySelection(x, y, now, categoryDragActive);
            if (categoryDragActive) {
                pages.getModsPage().endCategoryDrag(state.getCategory(), now, animationsEnabled());
                categoryDragActive = false;
            }
        } else if (gesture == Gesture.SCROLL) {
            flingScroll();
        } else if (!movedBeyondSlop) {
            if (gesture == Gesture.MODULE && pressedModule != null) {
                toggleModule(pressedModule, now);
            } else if (gesture == Gesture.CLIENT_IRC_ENTRY) {
                pages.getClientIrcPage().open(state);
                callbacks.onSearchModeChanged(false);
                startPageTransition(now);
            } else if (gesture == Gesture.CLIENT_IRC_SEND) {
                submitClientIrcMessage();
            } else if (gesture == Gesture.HOME_NOW_PLAYING) {
                ClickGuiState.Page before = state.getPage();
                if (state.handleNav(ClickGuiState.NavItem.MUSIC) && before != state.getPage()) {
                    callbacks.onSearchModeChanged(state.getPage() == ClickGuiState.Page.MUSIC);
                    startPageTransition(now);
                }
            } else if (gesture == Gesture.NAVIGATION && pressedNavigation != null) {
                ClickGuiState.Page before = state.getPage();
                ClickGuiState.NavItem beforeNav = state.getSelectedNav();
                ClickGuiState.Category beforeCategory = state.getCategory();
                if (state.handleNav(pressedNavigation)
                        && (before != state.getPage()
                        || beforeNav != state.getSelectedNav()
                        || beforeCategory != state.getCategory())) {
                    callbacks.onSearchModeChanged(state.getPage() == ClickGuiState.Page.MUSIC);
                    startPageTransition(now);
                }
            } else if (gesture == Gesture.SETTINGS_ROW && pressedSettingsRow == 0) {
                requestPage(ClickGuiState.Page.MOD_MENU, now);
            } else if (gesture == Gesture.SETTINGS_ROW && pressedSettingsRow == 1) {
                pages.getSettingPage().openAppearance(state);
                startPageTransition(now);
                invalidate();
            } else if (gesture == Gesture.SETTINGS_ROW && pressedSettingsRow == 2) {
                aboutDialog.show(now, animationsEnabled());
                invalidate();
            } else if (gesture == Gesture.SETTINGS_ROW && pressedSettingsRow == 3) {
                pages.getSettingPage().openConfig(state);
                startPageTransition(now);
                invalidate();
            } else if (gesture == Gesture.UI_STYLE && pressedUiStyle != null) {
                state.setUiStyle(pressedUiStyle);
            } else if (gesture == Gesture.LANGUAGE && pressedLanguage != null) {
                state.setLanguage(pressedLanguage);
            } else if (gesture == Gesture.MODULE_LAYOUT && pressedModuleLayout != null) {
                state.setModuleLayout(pressedModuleLayout);
            } else if (gesture == Gesture.COLOR_PRESET && pressedColorPreset != null) {
                applyColorPreset(pressedColorPreset, now);
            } else if (gesture == Gesture.CONFIG_ACTION && pressedConfigAction != null) {
                runConfigAction(pressedConfigAction, now);
            } else if (gesture == Gesture.DARK_SWITCH) {
                toggleDarkMode(now);
            } else if (gesture == Gesture.BLUR_SWITCH) {
                toggleBlur(now);
            }
        }
        cancelGesture();
        invalidate();
    }

    private void cancelGesture() {
        removeCallbacks(moduleLongPressRunnable);
        if (gesture == Gesture.MUSIC) {
            pages.getMusicPage().cancelTouch();
        }
        if (gesture == Gesture.MODULE_SETTINGS) {
            moduleSettingsPanel.cancelTouch();
        }
        if (gesture == Gesture.CATEGORY && categoryDragActive) {
            pages.getModsPage().cancelCategoryDrag(state.getCategory());
        }
        clearPress();
        gesture = Gesture.NONE;
        pressedModule = null;
        pressedCategory = null;
        pressedNavigation = null;
        pressedLanguage = null;
        pressedModuleLayout = null;
        pressedUiStyle = null;
        pressedColorPreset = null;
        pressedConfigAction = null;
        pressedSettingsRow = -1;
        movedBeyondSlop = false;
        categoryDragActive = false;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
        invalidate();
    }

    private void openModuleSettings(ModuleItem module, long now) {
        removeCallbacks(moduleLongPressRunnable);
        callbacks.onSearchSessionEnded();
        moduleSettingsPanel.show(module, now, animationsEnabled());
        gesture = Gesture.MODULE_SETTINGS;
        clearPress();
        invalidate();
    }

    private void dismissModuleSettings(long now) {
        moduleSettingsPanel.endTextEditing(state.getModuleSettingsStore());
        moduleSettingsPanel.dismiss(now, animationsEnabled());
        callbacks.onModuleSettingTextSessionEnded();
        invalidate();
    }

    /** Shared by module cards and desktop shortcuts so ModuleItem remains the only active state. */
    public void toggleModuleFromShortcut(ModuleItem module) {
        toggleModule(module, SystemClock.uptimeMillis());
    }

    private void toggleModule(ModuleItem module, long now) {
        if (module == null) {
            return;
        }
        ThemePalette palette = state.getThemeState().paletteAt(now);
        int beforeTarget = module.isEnabled() ? palette.accent : palette.disabledModuleStrip;
        int current = module.stripColorAt(now, beforeTarget);
        int target = module.isEnabled() ? palette.disabledModuleStrip : palette.accent;
        state.toggleModule(module, now, current, target, animationsEnabled());
        moduleToggleSoundPlayer.play(module.isEnabled());
        callbacks.onShortcutConfigurationChanged();
        invalidate();
    }

    private void toggleDarkMode(long now) {
        boolean current = state.getThemeState().isDark();
        darkSwitchFrom = darkSwitchProgress(now);
        darkSwitchTarget = !current;
        darkSwitchStartMs = now;
        darkSwitchActive = animationsEnabled();
        state.setDark(!current, now, animationsEnabled());
        callbacks.onShortcutThemeChanged();
    }

    private void toggleBlur(long now) {
        boolean current = state.getThemeState().isBlurEnabled();
        blurSwitchFrom = blurSwitchProgress(now);
        blurSwitchTarget = !current;
        blurSwitchStartMs = now;
        blurSwitchActive = animationsEnabled();
        state.setBlurEnabled(!current);
        callbacks.onBlurStateChanged(!current, state.getThemeState().getBlurIntensity());
    }

    private void updateHueFromX(float x) {
        pages.getSettingPage().updateHue(state, x, SystemClock.uptimeMillis());
        callbacks.onShortcutThemeChanged();
        invalidate();
    }

    private void applyColorPreset(ClickGuiState.ThemePreset preset, long now) {
        if (preset == null) {
            return;
        }
        state.setThemeHue(preset.hue, now, animationsEnabled());
        callbacks.onShortcutThemeChanged();
        invalidate();
    }

    private void runConfigAction(SettingPage.ConfigAction action, long now) {
        if (action == SettingPage.ConfigAction.EXPORT) {
            exportConfig();
        } else {
            importConfig(now);
        }
    }

    /** Writes every ClickGUI preference to a simple tab-separated text file. */
    private void exportConfig() {
        Context context = getContext();
        File file = new File(context.getFilesDir(), CONFIG_FILE_NAME);
        Map<String, ?> entries = context
                .getSharedPreferences(ClickGuiState.PREFS_NAME, Context.MODE_PRIVATE).getAll();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Map.Entry<String, ?> entry : entries.entrySet()) {
                Object value = entry.getValue();
                String type = configType(value);
                if (type == null) {
                    continue;
                }
                String text = String.valueOf(value).replace("\r", "").replace("\n", "\\n");
                writer.write(type + "\t" + entry.getKey() + "\t" + text);
                writer.newLine();
            }
        } catch (IOException exception) {
            showToast(state.text("Export failed"));
            return;
        }
        showToast(state.text("Exported to") + " " + file.getAbsolutePath());
    }

    /** Applies a previously exported file and refreshes the live UI to match. */
    private void importConfig(long now) {
        Context context = getContext();
        File file = new File(context.getFilesDir(), CONFIG_FILE_NAME);
        if (!file.exists()) {
            showToast(state.text("Config file not found"));
            return;
        }
        SharedPreferences.Editor editor = context
                .getSharedPreferences(ClickGuiState.PREFS_NAME, Context.MODE_PRIVATE).edit();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\t", 3);
                if (parts.length < 3) {
                    continue;
                }
                applyConfigEntry(editor, parts[0], parts[1], parts[2]);
            }
        } catch (IOException exception) {
            showToast(state.text("Import failed"));
            return;
        }
        editor.apply();
        state.reload(now);
        callbacks.onBlurStateChanged(state.getThemeState().isBlurEnabled(),
                state.getThemeState().getBlurIntensity());
        callbacks.onShortcutThemeChanged();
        callbacks.onShortcutConfigurationChanged();
        invalidate();
        showToast(state.text("Config imported"));
    }

    private static String configType(Object value) {
        if (value instanceof Boolean) {
            return "b";
        }
        if (value instanceof Float) {
            return "f";
        }
        if (value instanceof Integer) {
            return "i";
        }
        if (value instanceof Long) {
            return "l";
        }
        if (value instanceof String) {
            return "s";
        }
        return null;
    }

    private static void applyConfigEntry(SharedPreferences.Editor editor, String type, String key,
                                         String raw) {
        try {
            switch (type) {
                case "b":
                    editor.putBoolean(key, Boolean.parseBoolean(raw));
                    break;
                case "f":
                    editor.putFloat(key, Float.parseFloat(raw));
                    break;
                case "i":
                    editor.putInt(key, Integer.parseInt(raw));
                    break;
                case "l":
                    editor.putLong(key, Long.parseLong(raw));
                    break;
                case "s":
                    editor.putString(key, raw.replace("\\n", "\n"));
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ignored) {
            // Skip malformed lines instead of failing the whole import.
        }
    }

    private void showToast(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    private void updateBlurIntensityFromX(float x) {
        float amount = pages.getSettingPage().blurIntensityFromX(x);
        state.setBlurIntensity(amount);
        callbacks.onBlurStateChanged(state.getThemeState().isBlurEnabled(), amount);
        invalidate();
    }

    private void requestPage(ClickGuiState.Page target, long now) {
        if (state.getPage() == target) {
            return;
        }
        state.setPage(target);
        startPageTransition(now);
        invalidate();
    }

    private void startPageTransition(long now) {
        pageTransitionStartMs = now;
        pageTransitionActive = animationsEnabled();
    }

    private float pageTransitionAlpha(long now) {
        if (!pageTransitionActive) {
            return 1f;
        }
        float amount = (now - pageTransitionStartMs) / (float) ReferenceMetrics.PAGE_TRANSITION_MS;
        if (amount >= 1f) {
            pageTransitionActive = false;
            return 1f;
        }
        return 0.58f + 0.42f * easeOut(amount);
    }

    private void updateModsCategoryDrag(float x, float y, long now) {
        float horizontalMovement = Math.abs(x - downX);
        float verticalMovement = Math.abs(y - downY);
        if (!categoryDragActive
                && horizontalMovement > touchSlopPixels / Math.max(0.001f, scale)
                && horizontalMovement >= verticalMovement) {
            categoryDragActive = true;
            clearPress();
            cancelCategoryTransition();
            pages.getModsPage().beginCategoryDrag(downX);
        }
        if (categoryDragActive
                && pages.getModsPage().findFilterForDrag(x, y) != null) {
            pages.getModsPage().updateCategoryDrag(x);
        }
        updateModsCategorySelection(x, y, now, categoryDragActive);
        postInvalidateOnAnimation();
    }

    private void updateModsCategorySelection(float x, float y, long now, boolean dragging) {
        if (state.getPage() != ClickGuiState.Page.MODS) {
            return;
        }
        ModsPage modsPage = pages.getModsPage();
        ClickGuiState.Category category = dragging
                ? modsPage.findFilterForDrag(x, y)
                : modsPage.findFilterAt(x, y);
        if (category == null) {
            return;
        }
        if (category != pressedCategory) {
            pressedCategory = category;
            if (!dragging) {
                int categoryIndex = modsPage.filterIndex(category);
                setPress(modsPage.filterLeft(categoryIndex), ReferenceMetrics.MODS_FILTER_TOP,
                        modsPage.filterRight(categoryIndex), ReferenceMetrics.MODS_FILTER_BOTTOM);
            }
        }
        selectModsCategory(category, now);
    }

    private void selectModsCategory(ClickGuiState.Category category, long now) {
        if (category == null || category == state.getCategory()) {
            return;
        }
        ModsPage modsPage = pages.getModsPage();
        int previousIndex = modsPage.filterIndex(state.getCategory());
        int nextIndex = modsPage.filterIndex(category);
        if (categoryDragActive) {
            state.setCategory(category);
            cancelCategoryTransition();
            postInvalidateOnAnimation();
            return;
        }
        float startProgress = categoryTransitionActive ? categoryTransitionProgress(now) : 0f;
        state.setCategory(category);
        categoryTransitionDirection = nextIndex > previousIndex ? 1f : -1f;
        categoryTransitionStartMs = now;
        categoryTransitionStartProgress = startProgress;
        categoryTransitionActive = animationsEnabled() && startProgress < 0.999f;
        if (!categoryTransitionActive) {
            categoryTransitionDirection = 0f;
            categoryTransitionStartProgress = 1f;
        }
        postInvalidateOnAnimation();
    }

    private void cancelCategoryTransition() {
        categoryTransitionActive = false;
        categoryTransitionDirection = 0f;
        categoryTransitionStartProgress = 1f;
    }

    private float categoryTransitionProgress(long now) {
        if (!categoryTransitionActive) {
            return 1f;
        }
        float amount = (now - categoryTransitionStartMs) / (float) ReferenceMetrics.CATEGORY_TRANSITION_MS;
        if (amount >= 1f) {
            categoryTransitionActive = false;
            categoryTransitionDirection = 0f;
            categoryTransitionStartProgress = 1f;
            return 1f;
        }
        return categoryTransitionStartProgress
                + (1f - categoryTransitionStartProgress) * easeOut(amount);
    }

    float darkSwitchProgress(long now) {
        if (!darkSwitchActive) {
            return state.getThemeState().isDark() ? 1f : 0f;
        }
        float amount = (now - darkSwitchStartMs) / (float) ReferenceMetrics.SWITCH_TRANSITION_MS;
        if (amount >= 1f) {
            darkSwitchActive = false;
            return darkSwitchTarget ? 1f : 0f;
        }
        return darkSwitchFrom + ((darkSwitchTarget ? 1f : 0f) - darkSwitchFrom) * easeOut(amount);
    }

    float blurSwitchProgress(long now) {
        if (!blurSwitchActive) {
            return state.getThemeState().isBlurEnabled() ? 1f : 0f;
        }
        float amount = (now - blurSwitchStartMs) / (float) ReferenceMetrics.SWITCH_TRANSITION_MS;
        if (amount >= 1f) {
            blurSwitchActive = false;
            return blurSwitchTarget ? 1f : 0f;
        }
        return blurSwitchFrom + ((blurSwitchTarget ? 1f : 0f) - blurSwitchFrom) * easeOut(amount);
    }

    private ModuleItem findModuleAt(float x, float y) {
        if (!isWithinModuleGrid(x, y)) {
            return null;
        }
        List<ModuleItem> modules = state.getFilteredModules();
        for (int index = 0; index < modules.size(); index++) {
            moduleBoundsForIndex(index, moduleItemBounds);
            if (isHit(x, y, moduleItemBounds.left, moduleItemBounds.top,
                    moduleItemBounds.right, moduleItemBounds.bottom)) {
                return modules.get(index);
            }
        }
        return null;
    }

    private ClickGuiState.NavItem findNavigationAt(float x, float y) {
        ClickGuiState.NavItem closest = null;
        float closestDistance = Float.MAX_VALUE;
        for (int index = 0; index < NAV_ITEMS.length; index++) {
            float iconCenterY = navigationCenterY(index);
            if (isHit(x, y, NAV_LEFT, iconCenterY - NAV_SELECTION_HALF_HEIGHT,
                    NAV_RIGHT, iconCenterY + NAV_SELECTION_HALF_HEIGHT)) {
                float distance = Math.abs(y - iconCenterY);
                if (distance < closestDistance) {
                    closest = NAV_ITEMS[index];
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }

    private void setPressForModule(ModuleItem module) {
        List<ModuleItem> modules = state.getFilteredModules();
        int index = modules.indexOf(module);
        if (index < 0) {
            return;
        }
        moduleBoundsForIndex(index, moduleItemBounds);
        setPress(moduleItemBounds.left, moduleItemBounds.top,
                moduleItemBounds.right, moduleItemBounds.bottom);
    }

    private float maxScrollY() {
        int count = state.getFilteredModules().size();
        boolean listLayout = state.getModuleLayout() == ClickGuiState.ModuleLayout.LIST;
        boolean gridLayout = state.getModuleLayout() == ClickGuiState.ModuleLayout.GRID;
        int columns = gridLayout ? ReferenceMetrics.MODULE_GRID_TWO_COLUMNS
                : ReferenceMetrics.MODULE_GRID_COLUMNS;
        int rows = listLayout ? count : (count + columns - 1) / columns;
        if (rows == 0) {
            return 0f;
        }
        float itemHeight = listLayout ? ReferenceMetrics.MODULE_LIST_ROW_HEIGHT
                : gridLayout ? ReferenceMetrics.GRID_CARD_HEIGHT : ReferenceMetrics.CARD_HEIGHT;
        float itemGap = listLayout ? ReferenceMetrics.MODULE_LIST_ROW_GAP_Y
                : gridLayout ? ReferenceMetrics.GRID_CARD_GAP_Y : ReferenceMetrics.CARD_GAP_Y;
        float bottom = ReferenceMetrics.CARD_FIRST_Y + (rows - 1) * (itemHeight + itemGap)
                + itemHeight;
        return Math.max(0f, bottom - ReferenceMetrics.CONTENT_BOTTOM + 24f);
    }

    /** Single source of truth for drawing, touch hit tests, pressed state, and scrolling geometry. */
    private void moduleBoundsForIndex(int index, RectF outBounds) {
        if (state.getModuleLayout() == ClickGuiState.ModuleLayout.LIST) {
            float top = ReferenceMetrics.CARD_FIRST_Y + index
                    * (ReferenceMetrics.MODULE_LIST_ROW_HEIGHT + ReferenceMetrics.MODULE_LIST_ROW_GAP_Y)
                    - state.getScrollY();
            outBounds.set(ReferenceMetrics.CONTENT_LEFT, top, ReferenceMetrics.CONTENT_RIGHT,
                    top + ReferenceMetrics.MODULE_LIST_ROW_HEIGHT);
            return;
        }
        if (state.getModuleLayout() == ClickGuiState.ModuleLayout.GRID) {
            int column = index % ReferenceMetrics.MODULE_GRID_TWO_COLUMNS;
            int row = index / ReferenceMetrics.MODULE_GRID_TWO_COLUMNS;
            float left = ReferenceMetrics.CARD_FIRST_X
                    + column * (ReferenceMetrics.GRID_CARD_WIDTH + ReferenceMetrics.GRID_CARD_GAP_X);
            float top = ReferenceMetrics.CARD_FIRST_Y
                    + row * (ReferenceMetrics.GRID_CARD_HEIGHT + ReferenceMetrics.GRID_CARD_GAP_Y)
                    - state.getScrollY();
            outBounds.set(left, top, left + ReferenceMetrics.GRID_CARD_WIDTH,
                    top + ReferenceMetrics.GRID_CARD_HEIGHT);
            return;
        }
        int column = index % ReferenceMetrics.MODULE_GRID_COLUMNS;
        int row = index / ReferenceMetrics.MODULE_GRID_COLUMNS;
        float left = ReferenceMetrics.CARD_FIRST_X
                + column * (ReferenceMetrics.CARD_WIDTH + ReferenceMetrics.CARD_GAP_X);
        float top = ReferenceMetrics.CARD_FIRST_Y
                + row * (ReferenceMetrics.CARD_HEIGHT + ReferenceMetrics.CARD_GAP_Y)
                - state.getScrollY();
        outBounds.set(left, top, left + ReferenceMetrics.CARD_WIDTH,
                top + ReferenceMetrics.CARD_HEIGHT);
    }

    private void flingScroll() {
        if (velocityTracker == null) {
            return;
        }
        velocityTracker.computeCurrentVelocity(1000);
        float velocityReferenceY = -velocityTracker.getYVelocity() / Math.max(0.001f, scale);
        int max = Math.round(maxScrollY());
        scroller.fling(0, Math.round(state.getScrollY()), 0, Math.round(velocityReferenceY),
                0, 0, 0, max);
        postInvalidateOnAnimation();
    }

    private void obtainVelocityTracker() {
        if (velocityTracker == null) {
            velocityTracker = VelocityTracker.obtain();
        } else {
            velocityTracker.clear();
        }
    }

    private void updateReferenceTransform() {
        int availableWidth = Math.max(1, getWidth() - insetLeft - insetRight);
        int availableHeight = Math.max(1, getHeight() - insetTop - insetBottom);
        scale = Math.min(availableWidth / ReferenceMetrics.REFERENCE_WIDTH,
                availableHeight / ReferenceMetrics.REFERENCE_HEIGHT);
        offsetX = insetLeft + (availableWidth - ReferenceMetrics.REFERENCE_WIDTH * scale) * 0.5f;
        offsetY = insetTop + (availableHeight - ReferenceMetrics.REFERENCE_HEIGHT * scale) * 0.5f;
        notifyPanelBoundsChanged();
        notifySearchBoundsChanged();
    }

    private void notifyPanelBoundsChanged() {
        nextPanelBounds.set(
                Math.round(offsetX + ReferenceMetrics.PANEL_LEFT * scale),
                Math.round(offsetY + ReferenceMetrics.PANEL_TOP * scale),
                Math.round(offsetX + ReferenceMetrics.PANEL_RIGHT * scale),
                Math.round(offsetY + ReferenceMetrics.PANEL_BOTTOM * scale));
        if (!nextPanelBounds.equals(lastPanelBounds)) {
            lastPanelBounds.set(nextPanelBounds);
            callbacks.onPanelBoundsChanged(new Rect(nextPanelBounds));
        }
    }

    private void notifySearchBoundsChanged() {
        nextSearchBounds.set(
                Math.round(offsetX + ReferenceMetrics.SEARCH_LEFT * scale),
                Math.round(offsetY + ReferenceMetrics.SEARCH_TOP * scale),
                Math.round(offsetX + ReferenceMetrics.SEARCH_RIGHT * scale),
                Math.round(offsetY + ReferenceMetrics.SEARCH_BOTTOM * scale));
        if (!nextSearchBounds.equals(lastSearchBounds)) {
            lastSearchBounds.set(nextSearchBounds);
            callbacks.onSearchBoundsChanged(new Rect(nextSearchBounds));
        }
    }

    private float toReferenceX(float x) {
        return (x - offsetX) / Math.max(0.001f, scale);
    }

    private float toReferenceY(float y) {
        return (y - offsetY) / Math.max(0.001f, scale);
    }

    private boolean isWithinModuleGrid(float x, float y) {
        return x >= ReferenceMetrics.CONTENT_LEFT && x <= ReferenceMetrics.CONTENT_RIGHT
                && y >= ReferenceMetrics.MODULE_GRID_TOP && y <= ReferenceMetrics.CONTENT_BOTTOM;
    }

    boolean isHit(float x, float y, float left, float top, float right, float bottom) {
        float minTouchReference = 48f * density / Math.max(0.001f, scale);
        float extendX = Math.max(0f, minTouchReference - (right - left)) * 0.5f;
        float extendY = Math.max(0f, minTouchReference - (bottom - top)) * 0.5f;
        return x >= left - extendX && x <= right + extendX
                && y >= top - extendY && y <= bottom + extendY;
    }

    void setPress(float left, float top, float right, float bottom) {
        pressVisible = true;
        pressLeft = left;
        pressTop = top;
        pressRight = right;
        pressBottom = bottom;
    }

    private void clearPress() {
        pressVisible = false;
    }

    private int navigationIndex(ClickGuiState.NavItem item) {
        for (int index = 0; index < NAV_ITEMS.length; index++) {
            if (NAV_ITEMS[index] == item) {
                return index;
            }
        }
        return 0;
    }

    private float navigationCenterY(int index) {
        return NAV_START_CENTER_Y + index * NAV_ROW_PITCH;
    }

    private boolean shouldContinueAnimating(long now) {
        if (panelTransitionActive || pageTransitionActive || categoryTransitionActive
                || darkSwitchActive || blurSwitchActive
                || state.getThemeState().isAnimating(now) || !scroller.isFinished()
                || pages.isAnimating(now) || moduleSettingsPanel.isAnimating(now)
                || aboutDialog.isAnimating(now)) {
            return true;
        }
        List<ModuleItem> modules = state.getFilteredModules();
        for (int index = 0; index < modules.size(); index++) {
            if (modules.get(index).isStripAnimating(now)) {
                return true;
            }
        }
        return false;
    }

    private float panelTransitionProgressAt(long now) {
        if (!panelTransitionActive) {
            return panelTransitionProgress;
        }
        float amount = clamp((now - panelTransitionStartMs)
                / (float) Math.max(1L, panelTransitionDurationMs));
        panelTransitionProgress = panelTransitionFrom
                + (panelTransitionTarget - panelTransitionFrom) * easeOut(amount);
        if (amount >= 1f) {
            panelTransitionProgress = panelTransitionTarget;
            panelTransitionFrom = panelTransitionTarget;
            panelTransitionActive = false;
            boolean completedVisible = panelTransitionTarget >= 1f;
            int completedGeneration = panelTransitionGeneration;
            post(() -> {
                if (panelTransitionGeneration == completedGeneration
                        && !panelTransitionActive && panelVisible == completedVisible
                        && Math.abs(panelTransitionProgress - panelTransitionTarget) < 0.001f) {
                    callbacks.onPanelTransitionFinished(completedVisible);
                }
            });
        }
        return panelTransitionProgress;
    }

    boolean areAnimationsEnabled() {
        return animationsEnabled();
    }

    private boolean animationsEnabled() {
        return ValueAnimator.getDurationScale() != 0f;
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float clampToRange(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float easeOut(float amount) {
        float inverse = 1f - clamp(amount);
        return 1f - inverse * inverse * inverse;
    }
}
