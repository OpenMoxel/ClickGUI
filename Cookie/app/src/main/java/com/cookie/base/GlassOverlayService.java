package com.cookie.base;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.pm.ServiceInfo;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;

import java.util.List;
import java.util.Map;

/** Hosts the user-visible floating orb and Liquid Glass overlay window. */
public final class GlassOverlayService extends Service {
    public static final String ACTION_SHOW = "com.cookie.base.action.SHOW_PANEL";
    public static final String ACTION_TOGGLE = "com.cookie.base.action.TOGGLE_PANEL";
    private static final String CHANNEL_ID = "cookie_control_panel";
    private static final int NOTIFICATION_ID = 4406;
    private static final String PREFS = "cookie_clickui_preferences";
    private static final String PREF_THEME = "theme_mode";
    private static final float PANEL_BACKDROP_DIM_AMOUNT = .045f;
    private static final int PANEL_BACKDROP_BLUR_DP = 32;

    private WindowManager windowManager;
    private SharedPreferences preferences;
    private GlassPalette.ThemeMode themeMode;
    private GlassOrbView orb;
    private WindowManager.LayoutParams orbParams;
    private LiquidGlassPanelView panel;
    private WindowManager.LayoutParams panelParams;
    private ValueAnimator panelResizeAnimator;
    private int panelResizeGeneration;
    private boolean panelExpanded;
    private final Map<String, List<ModuleSpec>> moduleCatalog = ModuleSpec.createCatalog();
    private final AccountSnapshot accountSnapshot = AccountSnapshot.unavailable();

    public static void show(Context context) {
        Intent intent = new Intent(context, GlassOverlayService.class).setAction(ACTION_SHOW);
        context.startForegroundService(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        themeMode = GlassPalette.ThemeMode.fromStorage(
                preferences.getString(PREF_THEME, GlassPalette.ThemeMode.ADAPTIVE.name())
        );
        startAsForegroundService();
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        addOrb();
        new Handler(getMainLooper()).postDelayed(this::showPanel, 120L);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_SHOW : intent.getAction();
        if (ACTION_TOGGLE.equals(action)) {
            if (panel == null) {
                showPanel();
            } else {
                hidePanel();
            }
        } else {
            showPanel();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (themeMode == GlassPalette.ThemeMode.ADAPTIVE) {
            GlassPalette palette = GlassPalette.resolve(this, themeMode);
            if (orb != null) {
                orb.setPalette(palette);
            }
            if (panel != null) {
                panel.onSystemAppearanceChanged();
                updatePanelMaterial(palette);
            }
        }
        resizePanelIfNeeded();
    }

    @Override
    public void onDestroy() {
        cancelPanelResizeAnimation();
        safelyRemove(panel);
        panel = null;
        panelParams = null;
        safelyRemove(orb);
        orb = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void startAsForegroundService() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription(getString(R.string.overlay_channel_description));
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_status_overlay)
                .setContentTitle(getString(R.string.overlay_notification_title))
                .setContentText(getString(R.string.overlay_notification_text))
                .setCategory(Notification.CATEGORY_SERVICE)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void addOrb() {
        if (orb != null) {
            return;
        }
        GlassPalette palette = GlassPalette.resolve(this, themeMode);
        orb = new GlassOrbView(this, palette, new GlassOrbView.Listener() {
            @Override
            public void onOrbDragged(int deltaX, int deltaY) {
                moveOrb(deltaX, deltaY);
            }

            @Override
            public void onOrbTapped() {
                if (panel == null) {
                    showPanel();
                } else {
                    hidePanel();
                }
            }
        });
        int size = dp(66);
        orbParams = new WindowManager.LayoutParams(
                size,
                size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        orbParams.gravity = Gravity.TOP | Gravity.START;
        DisplaySize display = displaySize();
        orbParams.x = display.left + Math.max(dp(10), display.width - size - dp(18));
        orbParams.y = display.top + Math.max(dp(76), display.height / 3);
        orbParams.setTitle("Cookie control orb");
        try {
            windowManager.addView(orb, orbParams);
            orb.post(() -> {
                if (orb == null || orbParams == null) {
                    return;
                }
                if (panel == null) {
                    moveOrb(0, 0);
                } else {
                    placeOrbOutsidePanel();
                }
            });
        } catch (WindowManager.BadTokenException error) {
            orb = null;
            stopSelf();
        }
    }

    private void showPanel() {
        if (panel != null || !Settings.canDrawOverlays(this)) {
            return;
        }
        GlassPalette palette = GlassPalette.resolve(this, themeMode);
        PanelSize size = calculatePanelSize();
        panel = new LiquidGlassPanelView(this, themeMode, moduleCatalog, accountSnapshot,
                size.compact, size.narrow,
                new LiquidGlassPanelView.Host() {
            @Override
            public void requestDismissPanel() {
                hidePanel();
            }

            @Override
            public void requestMovePanel(int deltaX, int deltaY) {
                movePanel(deltaX, deltaY);
            }

            @Override
            public void requestTheme(GlassPalette.ThemeMode mode) {
                applyTheme(mode);
            }

            @Override
            public void requestTogglePanelSize() {
                togglePanelSize();
            }
        });
        panelParams = createPanelParams(size, palette);
        DisplaySize display = displaySize();
        panelParams.x = display.left + Math.max(dp(8), (display.width - size.width) / 2);
        panelParams.y = size.compact
                ? display.top + dp(88)
                : display.top + Math.max(dp(24), (display.height - size.height) / 2);
        panelParams.setTitle("Cookie Liquid Glass control panel");
        try {
            windowManager.addView(panel, panelParams);
            placeOrbOutsidePanel();
            if (!ValueAnimator.areAnimatorsEnabled()) {
                return;
            }
            panel.setAlpha(0f);
            panel.setScaleX(.92f);
            panel.setScaleY(.92f);
            panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(360L)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(.52f))
                    .start();
        } catch (WindowManager.BadTokenException error) {
            panel = null;
            panelParams = null;
        }
    }

    private void hidePanel() {
        if (panel == null) {
            return;
        }
        cancelPanelResizeAnimation();
        LiquidGlassPanelView closingPanel = panel;
        panel = null;
        panelParams = null;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            safelyRemove(closingPanel);
            return;
        }
        closingPanel.animate().alpha(0f).scaleX(.94f).scaleY(.94f).setDuration(200L)
                .setInterpolator(new android.view.animation.PathInterpolator(.3f, 0f, .8f, 1f))
                .withEndAction(() -> safelyRemove(closingPanel))
                .start();
    }

    private void applyTheme(GlassPalette.ThemeMode mode) {
        if (mode == themeMode) {
            return;
        }
        themeMode = mode;
        preferences.edit().putString(PREF_THEME, mode.name()).apply();
        GlassPalette palette = GlassPalette.resolve(this, mode);
        if (orb != null) {
            orb.setPalette(palette);
        }
        if (panel != null) {
            panel.applyTheme(mode, true);
            updatePanelMaterial(palette);
        }
    }

    private WindowManager.LayoutParams createPanelParams(PanelSize size, GlassPalette palette) {
        int windowFlags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            windowFlags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        }
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size.width,
                size.height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                windowFlags,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        params.dimAmount = PANEL_BACKDROP_DIM_AMOUNT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setBlurBehindRadius(dp(PANEL_BACKDROP_BLUR_DP));
        }
        return params;
    }

    private void updatePanelMaterial(GlassPalette palette) {
        if (panel == null || panelParams == null) {
            return;
        }
        panelParams.dimAmount = PANEL_BACKDROP_DIM_AMOUNT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            panelParams.setBlurBehindRadius(dp(PANEL_BACKDROP_BLUR_DP));
        }
        try {
            windowManager.updateViewLayout(panel, panelParams);
            placeOrbOutsidePanel();
        } catch (IllegalArgumentException ignored) {
            // The panel can finish its close animation while a theme change is in flight.
        }
    }

    private void moveOrb(int deltaX, int deltaY) {
        if (orb == null || orbParams == null) {
            return;
        }
        DisplaySize display = displaySize();
        orbParams.x = clamp(orbParams.x + deltaX, display.left + dp(8),
                display.left + display.width - orbParams.width - dp(8));
        orbParams.y = clamp(orbParams.y + deltaY, display.top + dp(24),
                display.top + display.height - orbParams.height - dp(16));
        try {
            windowManager.updateViewLayout(orb, orbParams);
        } catch (IllegalArgumentException ignored) {
            // The service is being torn down.
        }
    }

    private void movePanel(int deltaX, int deltaY) {
        if (panel == null || panelParams == null) {
            return;
        }
        cancelPanelResizeAnimation();
        DisplaySize display = displaySize();
        int minX = display.left + dp(8);
        int minY = display.top + dp(24);
        int maxX = Math.max(minX, display.left + display.width - panelParams.width - dp(8));
        int maxY = Math.max(minY, display.top + display.height - panelParams.height - dp(16));
        panelParams.x = clamp(panelParams.x + deltaX, minX, maxX);
        panelParams.y = clamp(panelParams.y + deltaY, minY, maxY);
        try {
            windowManager.updateViewLayout(panel, panelParams);
            placeOrbOutsidePanel();
        } catch (IllegalArgumentException ignored) {
            // The close animation has already detached the panel.
        }
    }

    private void resizePanelIfNeeded() {
        resizePanelTo(calculatePanelSize(), false);
    }

    private void resizePanelTo(PanelSize size, boolean animate) {
        if (panel == null || panelParams == null) {
            return;
        }
        cancelPanelResizeAnimation();
        if (panel.isCompactLayout() != size.compact || panel.isNarrowLayout() != size.narrow) {
            LiquidGlassPanelView replacingPanel = panel;
            panel = null;
            panelParams = null;
            safelyRemove(replacingPanel);
            showPanel();
            return;
        }

        PanelFrame start = new PanelFrame(
                panelParams.x, panelParams.y, panelParams.width, panelParams.height
        );
        PanelFrame target = targetPanelFrame(size);
        if (start.matches(target) || !animate || !ValueAnimator.areAnimatorsEnabled()) {
            applyPanelFrame(panel, target);
            return;
        }

        final LiquidGlassPanelView resizingPanel = panel;
        final int resizeGeneration = ++panelResizeGeneration;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        panelResizeAnimator = animator;
        animator.setDuration(360L);
        animator.setInterpolator(new android.view.animation.PathInterpolator(.16f, .84f, .2f, 1f));
        animator.addUpdateListener(animation -> {
            if (resizeGeneration != panelResizeGeneration || panel != resizingPanel) {
                return;
            }
            float progress = (float) animation.getAnimatedValue();
            applyPanelFrame(resizingPanel, new PanelFrame(
                    Math.round(lerp(start.x, target.x, progress)),
                    Math.round(lerp(start.y, target.y, progress)),
                    Math.round(lerp(start.width, target.width, progress)),
                    Math.round(lerp(start.height, target.height, progress))
            ));
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (resizeGeneration != panelResizeGeneration || panel != resizingPanel) {
                    return;
                }
                applyPanelFrame(resizingPanel, target);
                panelResizeAnimator = null;
            }
        });
        animator.start();
    }

    private PanelFrame targetPanelFrame(PanelSize size) {
        DisplaySize display = displaySize();
        int minX = display.left + dp(8);
        int minY = display.top + dp(24);
        int maxX = Math.max(minX, display.left + display.width - size.width - dp(8));
        int maxY = Math.max(minY, display.top + display.height - size.height - dp(16));
        float centerX = panelParams.x + panelParams.width / 2f;
        float centerY = panelParams.y + panelParams.height / 2f;
        return new PanelFrame(
                clamp(Math.round(centerX - size.width / 2f), minX, maxX),
                clamp(Math.round(centerY - size.height / 2f), minY, maxY),
                size.width,
                size.height
        );
    }

    private boolean applyPanelFrame(LiquidGlassPanelView targetPanel, PanelFrame frame) {
        if (targetPanel == null || targetPanel != panel || panelParams == null) {
            return false;
        }
        panelParams.x = frame.x;
        panelParams.y = frame.y;
        panelParams.width = frame.width;
        panelParams.height = frame.height;
        try {
            windowManager.updateViewLayout(targetPanel, panelParams);
            placeOrbOutsidePanel();
            return true;
        } catch (IllegalArgumentException ignored) {
            // The panel can finish closing while a resize frame is in flight.
            return false;
        }
    }

    private void cancelPanelResizeAnimation() {
        panelResizeGeneration++;
        if (panelResizeAnimator != null) {
            panelResizeAnimator.cancel();
            panelResizeAnimator = null;
        }
    }

    private void togglePanelSize() {
        if (panel == null || panelParams == null) {
            return;
        }
        panelExpanded = !panelExpanded;
        resizePanelTo(calculatePanelSize(), true);
    }

    private PanelSize calculatePanelSize() {
        DisplaySize display = displaySize();
        int horizontalMargin = dp(24);
        int verticalMargin = dp(38);
        int availableWidth = Math.max(1, display.width - horizontalMargin);
        int availableHeight = Math.max(1, display.height - verticalMargin);
        int idealWidth = dp(panelExpanded ? 860 : 780);
        int idealHeight = dp(panelExpanded ? 520 : 450);
        if (availableWidth >= dp(720) && availableHeight >= dp(420)) {
            float scale = Math.min(1f, Math.min(
                    availableWidth / (float) idealWidth,
                    availableHeight / (float) idealHeight
            ));
            return new PanelSize(Math.round(idealWidth * scale), Math.round(idealHeight * scale),
                    false, false);
        }
        // Reserve a safe strip above compact panels so the orb remains visibly independent.
        return new PanelSize(availableWidth, Math.max(1, availableHeight - dp(72)), true,
                availableWidth < dp(430));
    }

    @SuppressWarnings("deprecation")
    private DisplaySize displaySize() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics metrics = windowManager.getCurrentWindowMetrics();
            Rect bounds = metrics.getBounds();
            Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
            );
            return new DisplaySize(
                    insets.left,
                    insets.top,
                    Math.max(1, bounds.width() - insets.left - insets.right),
                    Math.max(1, bounds.height() - insets.top - insets.bottom)
            );
        }
        if (orb != null && orb.isAttachedToWindow()) {
            WindowInsets insets = orb.getRootWindowInsets();
            if (insets != null) {
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int left = insets.getSystemWindowInsetLeft();
                int top = insets.getSystemWindowInsetTop();
                int right = insets.getSystemWindowInsetRight();
                int bottom = insets.getSystemWindowInsetBottom();
                return new DisplaySize(left, top,
                        Math.max(1, metrics.widthPixels - left - right),
                        Math.max(1, metrics.heightPixels - top - bottom));
            }
        }
        Point appSize = new Point();
        windowManager.getDefaultDisplay().getSize(appSize);
        return new DisplaySize(0, 0, Math.max(1, appSize.x), Math.max(1, appSize.y));
    }

    private void placeOrbOutsidePanel() {
        if (orb == null || orbParams == null || panelParams == null) {
            return;
        }
        DisplaySize display = displaySize();
        int gap = dp(10);
        int minX = display.left + dp(8);
        int maxX = Math.max(minX, display.left + display.width - orbParams.width - dp(8));
        int minY = display.top + dp(8);
        int maxY = Math.max(minY, display.top + display.height - orbParams.height - dp(8));
        int right = panelParams.x + panelParams.width + gap;
        int left = panelParams.x - orbParams.width - gap;
        boolean horizontallySeparated;
        if (right <= maxX) {
            orbParams.x = right;
            horizontallySeparated = true;
        } else if (left >= minX) {
            orbParams.x = left;
            horizontallySeparated = true;
        } else {
            orbParams.x = maxX;
            horizontallySeparated = false;
        }
        int above = panelParams.y - orbParams.height - gap;
        int below = panelParams.y + panelParams.height + gap;
        if (above >= minY) {
            orbParams.y = above;
        } else if (!horizontallySeparated && below <= maxY) {
            orbParams.y = below;
        } else {
            orbParams.y = clamp(orbParams.y, minY, maxY);
        }
        try {
            windowManager.updateViewLayout(orb, orbParams);
        } catch (IllegalArgumentException ignored) {
            // The orb can be detached while the panel is being removed.
        }
    }

    private void safelyRemove(android.view.View view) {
        if (view == null || windowManager == null) {
            return;
        }
        try {
            windowManager.removeViewImmediate(view);
        } catch (IllegalArgumentException ignored) {
            // Already detached.
        }
    }

    private float lerp(float start, float end, float progress) {
        return start + (end - start) * progress;
    }

    private int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.max(minimum, Math.min(maximum, value)));
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class DisplaySize {
        final int left;
        final int top;
        final int width;
        final int height;

        DisplaySize(int left, int top, int width, int height) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
        }
    }

    private static final class PanelFrame {
        final int x;
        final int y;
        final int width;
        final int height;

        PanelFrame(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        boolean matches(PanelFrame other) {
            return x == other.x && y == other.y && width == other.width && height == other.height;
        }
    }

    private static final class PanelSize {
        final int width;
        final int height;
        final boolean compact;
        final boolean narrow;

        PanelSize(int width, int height, boolean compact, boolean narrow) {
            this.width = width;
            this.height = height;
            this.compact = compact;
            this.narrow = narrow;
        }
    }
}
