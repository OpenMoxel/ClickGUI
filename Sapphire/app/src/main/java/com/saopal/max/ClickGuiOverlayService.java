/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PixelFormat;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import com.saopal.max.ui.epsilon.hud.ArrayListOverlayView;
import com.saopal.max.ui.epsilon.hud.CloverWatermark;
import com.saopal.max.ui.epsilon.hud.shortcut.ModuleShortcutOverlay;
import com.saopal.max.ui.epsilon.hud.solar.NotificationOverlayView;
import com.saopal.max.ui.epsilon.gui.panel.EpsilonPanelView;
import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;
import com.saopal.max.ui.epsilon.model.ReferenceSetting;

/** Owns the small system-overlay windows that keep ClickGUI visible above other apps. */
public final class ClickGuiOverlayService extends Service implements ReferenceCatalog.Listener {
    public static final String ACTION_STOP = "com.saopal.max.action.STOP_CLICKGUI_OVERLAY";

    private static final String CHANNEL_ID = "clickgui_overlay";
    private static final int NOTIFICATION_ID = 2401;
    private static final int BUTTON_SIZE_DP = 44;
    private static final int EDGE_MARGIN_DP = 12;
    private static final int BOTTOM_INFO_BACKGROUND_ALPHA = 51;
    private static final float TOUCH_PASSTHROUGH_SAFETY_RATIO = 0.95f;

    private WindowManager windowManager;
    private EpsilonPanelView panelView;
    private View arrayListView;
    private NotificationOverlayView notificationView;
    private ModuleShortcutOverlay moduleShortcutOverlay;
    private CloverWatermark watermarkView;
    private View bottomInfoBarView;
    private OverlayImageButton floatingButton;
    private WindowManager.LayoutParams panelParams;
    private WindowManager.LayoutParams arrayListParams;
    private WindowManager.LayoutParams notificationParams;
    private WindowManager.LayoutParams buttonParams;
    private boolean panelVisible;
    private boolean windowsAttached;
    private ReferenceCatalog catalog;
    private String arrayListStyle;

    private float downRawX;
    private float downRawY;
    private int downWindowX;
    private int downWindowY;
    private boolean buttonMoved;
    private int touchSlop;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startAsForeground();
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        catalog = ReferenceCatalog.getShared(this);
        catalog.addListener(this);
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        attachOverlayWindows();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!windowsAttached && Settings.canDrawOverlays(this)) attachOverlayWindows();
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (!windowsAttached) return;
        updatePanelSize();
        if (arrayListView != null) arrayListView.invalidate();
        if (notificationView != null) notificationView.invalidate();
        clampButtonToScreen();
        safelyUpdate(floatingButton, buttonParams);
        if (moduleShortcutOverlay != null) moduleShortcutOverlay.onConfigurationChanged();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        UiSessionReset.onTaskRemoved(this);
        if (windowsAttached) {
            // Rebuild every overlay with default UI/settings state after the full session reset.
            removeOverlayWindows();
            if (Settings.canDrawOverlays(this)) attachOverlayWindows();
        }
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        if (catalog != null) catalog.removeListener(this);
        removeOverlayWindows();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }

    private void attachOverlayWindows() {
        if (windowsAttached || windowManager == null) return;
        ContextThemeWrapper themedContext = new ContextThemeWrapper(this, R.style.Theme_Sapphire);
        moduleShortcutOverlay = new ModuleShortcutOverlay(themedContext, windowManager, catalog);

        panelView = new EpsilonPanelView(themedContext, true);
        panelView.setVisibility(View.GONE);
        panelParams = createPanelParams();

        floatingButton = new OverlayImageButton(themedContext);
        floatingButton.setImageResource(R.drawable.clickgui);
        floatingButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        floatingButton.setContentDescription(getString(R.string.clickgui_floating_button_description));
        floatingButton.setElevation(dp(8));
        floatingButton.setOnClickListener(ignored -> togglePanel());
        floatingButton.setOnTouchListener(this::handleButtonTouch);
        buttonParams = createButtonParams();

        try {
            // HUD first, then panel and floating control, matching reference HUD layering.
            addNotificationWindow();
            attachArrayListStyle(themedContext, currentArrayListStyle());
            syncWatermarkWindow();
            addBottomInfoBar(themedContext);
            windowManager.addView(panelView, panelParams);
            windowManager.addView(floatingButton, buttonParams);
            moduleShortcutOverlay.sync();
            windowsAttached = true;
        } catch (RuntimeException error) {
            removeOverlayWindows();
            stopSelf();
        }
    }

    private WindowManager.LayoutParams createPanelParams() {
        int[] size = desiredPanelWindowSize();
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size[0], size[1],
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_FULLSCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        params.windowAnimations = android.R.style.Animation_Dialog;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return params;
    }

    private WindowManager.LayoutParams createButtonParams() {
        int size = dp(BUTTON_SIZE_DP);
        int[] screen = screenSize();
        int margin = dp(EDGE_MARGIN_DP);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = Math.max(margin, screen[0] - size - margin);
        params.y = Math.max(margin, Math.round(screen[1] * 0.36f));
        return params;
    }

    private WindowManager.LayoutParams createOriginalArrayListParams() {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                1, 1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 0;
        params.y = 0;
        params.alpha = touchPassthroughAlpha(0.8f);
        return params;
    }

    private WindowManager.LayoutParams createNotificationParams() {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                1,
                1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.BOTTOM | Gravity.END;
        // TRANS cards carry their own lifecycle alpha. Capping this window alpha would make a
        // fully opaque card blend with the game scene even while it is stably displayed.
        params.alpha = 1f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return params;
    }

    private void updateArrayListWindow(int width, int height, int blurRadius) {
        if (arrayListParams == null || arrayListView == null || windowManager == null) return;
        int[] screen = screenSize();
        arrayListParams.width = Math.max(1, Math.min(width, screen[0]));
        arrayListParams.height = Math.max(1, Math.min(height, screen[1]));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (blurRadius > 0) {
                arrayListParams.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                arrayListParams.setBlurBehindRadius(blurRadius);
            } else {
                arrayListParams.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                arrayListParams.setBlurBehindRadius(0);
            }
        }
        safelyUpdate(arrayListView, arrayListParams);
    }

    private void addNotificationWindow() {
        if (notificationView != null || windowManager == null) return;
        notificationView = new NotificationOverlayView(this);
        notificationView.setWindowListener(this::updateNotificationWindow);
        notificationParams = createNotificationParams();
        windowManager.addView(notificationView, notificationParams);
    }

    private void updateNotificationWindow(int width, int height) {
        if (notificationParams == null || notificationView == null || windowManager == null) return;
        int[] screen = screenSize();
        notificationParams.width = Math.max(1, Math.min(width, screen[0]));
        notificationParams.height = Math.max(1, Math.min(height, screen[1]));
        notificationParams.gravity = Gravity.BOTTOM | Gravity.END;
        notificationParams.x = 0;
        notificationParams.y = 0;
        safelyUpdate(notificationView, notificationParams);
    }

    private boolean handleButtonTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                downWindowX = buttonParams.x;
                downWindowY = buttonParams.y;
                buttonMoved = false;
                view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(90L).start();
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;
                if (!buttonMoved && Math.hypot(dx, dy) > touchSlop) buttonMoved = true;
                if (buttonMoved) {
                    buttonParams.x = downWindowX + Math.round(dx);
                    buttonParams.y = downWindowY + Math.round(dy);
                    clampButtonToScreen();
                    safelyUpdate(floatingButton, buttonParams);
                }
                return true;
            case MotionEvent.ACTION_UP:
                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start();
                if (!buttonMoved) view.performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start();
                return true;
            default:
                return false;
        }
    }

    private void togglePanel() {
        if (panelView == null) return;
        panelVisible = !panelVisible;
        if (panelVisible) {
            setPanelFocusable(true);
            panelView.setVisibility(View.VISIBLE);
            syncBottomInfoBarVisibility();
            panelView.requestFocus();
            panelView.post(this::enterPanelImmersiveMode);
        } else {
            exitPanelImmersiveMode();
            panelView.setVisibility(View.GONE);
            setPanelFocusable(false);
            syncBottomInfoBarVisibility();
        }
    }

    private void setPanelFocusable(boolean focusable) {
        if (panelParams == null || panelView == null) return;
        if (focusable) {
            panelParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        } else {
            panelParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        }
        safelyUpdate(panelView, panelParams);
    }

    @SuppressWarnings("deprecation")
    private void enterPanelImmersiveMode() {
        if (panelView == null || !panelVisible) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = panelView.getWindowInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
        panelView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @SuppressWarnings("deprecation")
    private void exitPanelImmersiveMode() {
        if (panelView == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = panelView.getWindowInsetsController();
            if (controller != null) {
                controller.show(WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars());
            }
        }
        panelView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
    }

    @Override
    public void onCatalogChanged() {
        syncModuleShortcutWindows();
        syncArrayListStyle();
        syncWatermarkWindow();
        syncBottomInfoBarVisibility();
    }

    private void syncModuleShortcutWindows() {
        if (moduleShortcutOverlay != null) moduleShortcutOverlay.sync();
    }

    private void syncArrayListStyle() {
        if (windowManager == null || catalog == null) return;
        String style = currentArrayListStyle();
        if (!style.equals(arrayListStyle)) {
            removeView(arrayListView);
            cleanupArrayListView();
            attachArrayListStyle(new ContextThemeWrapper(this, R.style.Theme_Sapphire), style);
            return;
        }
        if (arrayListView != null) {
            arrayListView.requestLayout();
            arrayListView.postInvalidateOnAnimation();
        }
    }

    private void attachArrayListStyle(Context context, String style) {
        arrayListStyle = style;
        arrayListParams = createOriginalArrayListParams();
        ArrayListOverlayView view = new ArrayListOverlayView(context);
        view.setWindowListener(this::updateArrayListWindow);
        arrayListView = view;
        windowManager.addView(arrayListView, arrayListParams);
    }

    private String currentArrayListStyle() {
        ReferenceSetting setting = catalog == null ? null
                : catalog.settingByKey("ArrayList", "style");
        String style = setting == null ? "Compact" : String.valueOf(setting.value);
        return "Open".equals(style) ? "Open" : "Compact";
    }

    private void cleanupArrayListView() {
        arrayListView = null;
    }

    private void syncWatermarkWindow() {
        if (windowManager == null || catalog == null) return;
        ReferenceModule watermark = catalog.module(ReferenceCatalog.Category.MISC, "Watermark");
        boolean enabled = watermark != null && watermark.enabled;
        if (enabled && watermarkView == null) {
            CloverWatermark view = new CloverWatermark(this);
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.TOP | Gravity.START;
            params.x = dp(8);
            params.y = statusBarHeight() + dp(4);
            params.alpha = touchPassthroughAlpha(1f);
            watermarkView = view;
            windowManager.addView(view, params);
        } else if (!enabled && watermarkView != null) {
            removeView(watermarkView);
            watermarkView = null;
        }
    }

    private void addBottomInfoBar(Context context) {
        if (bottomInfoBarView != null || windowManager == null) return;
        View view = LayoutInflater.from(context).inflate(R.layout.layout_bottom_info_bar, null);
        if (view.getBackground() != null) {
            view.getBackground().mutate().setAlpha(BOTTOM_INFO_BACKGROUND_ALPHA);
        }
        ImageView footerAvatar = view.findViewById(R.id.footerAvatar);
        Bitmap avatarBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.clover_user);
        RoundedBitmapDrawable roundedAvatar = RoundedBitmapDrawableFactory.create(
                getResources(), avatarBitmap);
        roundedAvatar.setCircular(true);
        footerAvatar.setImageDrawable(roundedAvatar);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                dp(45),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.BOTTOM;
        params.x = 0;
        params.y = 0;
        params.alpha = touchPassthroughAlpha(1f);
        bottomInfoBarView = view;
        windowManager.addView(view, params);
        syncBottomInfoBarVisibility();
    }

    /** Bottom project information belongs to the ClickGUI surface. */
    private void syncBottomInfoBarVisibility() {
        if (bottomInfoBarView != null) {
            bottomInfoBarView.setVisibility(isBottomInfoBarEnabled() && panelVisible
                    ? View.VISIBLE : View.GONE);
        }
    }

    private boolean isBottomInfoBarEnabled() {
        ReferenceModule bottomInfoBar = catalog == null ? null
                : catalog.module(ReferenceCatalog.Category.MISC, "BottomInfoBar");
        return bottomInfoBar != null && bottomInfoBar.enabled;
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : dp(24);
    }

    private void updatePanelSize() {
        int[] size = desiredPanelWindowSize();
        panelParams.width = size[0];
        panelParams.height = size[1];
        safelyUpdate(panelView, panelParams);
    }

    private int[] desiredPanelWindowSize() {
        int[] screen = screenSize();
        boolean tablet = getResources().getConfiguration().smallestScreenWidthDp >= 600;
        int horizontalMargin = dp(tablet ? 48 : 24);
        int verticalMargin = dp(tablet ? 72 : 64);
        int maxWidth = dp(tablet ? 704 : 728);
        int maxHeight = dp(tablet ? 424 : 380);
        return new int[] {
                Math.max(dp(280), Math.min(screen[0] - horizontalMargin, maxWidth)),
                Math.max(dp(260), Math.min(screen[1] - verticalMargin, maxHeight))
        };
    }

    @SuppressWarnings("deprecation")
    private int[] screenSize() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Rect bounds = windowManager.getCurrentWindowMetrics().getBounds();
            return new int[] {bounds.width(), bounds.height()};
        }
        DisplayMetrics metrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getRealMetrics(metrics);
        return new int[] {metrics.widthPixels, metrics.heightPixels};
    }

    private void clampButtonToScreen() {
        if (buttonParams == null || windowManager == null) return;
        int[] screen = screenSize();
        int margin = dp(EDGE_MARGIN_DP);
        buttonParams.x = Math.max(margin,
                Math.min(buttonParams.x, screen[0] - buttonParams.width - margin));
        buttonParams.y = Math.max(margin,
                Math.min(buttonParams.y, screen[1] - buttonParams.height - margin));
    }

    private void safelyUpdate(View view, WindowManager.LayoutParams params) {
        if (view == null || !view.isAttachedToWindow()) return;
        try {
            windowManager.updateViewLayout(view, params);
        } catch (RuntimeException ignored) {
            stopSelf();
        }
    }

    private void removeOverlayWindows() {
        if (moduleShortcutOverlay != null) moduleShortcutOverlay.destroy();
        if (windowManager != null) {
            removeView(arrayListView);
            removeView(notificationView);
            removeView(watermarkView);
            removeView(bottomInfoBarView);
            removeView(panelView);
            removeView(floatingButton);
        }
        cleanupArrayListView();
        arrayListStyle = null;
        notificationView = null;
        moduleShortcutOverlay = null;
        notificationParams = null;
        watermarkView = null;
        bottomInfoBarView = null;
        panelView = null;
        floatingButton = null;
        windowsAttached = false;
        panelVisible = false;
    }

    private void removeView(View view) {
        if (view == null || !view.isAttachedToWindow()) return;
        try {
            windowManager.removeViewImmediate(view);
        } catch (RuntimeException ignored) {
            // The system may already have removed overlays after permission revocation.
        }
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_notification_channel),
                NotificationManager.IMPORTANCE_LOW);
        channel.setDescription(getString(R.string.overlay_notification_channel_description));
        channel.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    private void startAsForeground() {
        Notification notification = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private Notification buildNotification() {
        PendingIntent openApp = PendingIntent.getActivity(
                this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent stopIntent = new Intent(this, ClickGuiOverlayService.class).setAction(ACTION_STOP);
        PendingIntent stopOverlay = PendingIntent.getService(
                this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trans_settings)
                .setContentTitle(getString(R.string.overlay_notification_title))
                .setContentText(getString(R.string.overlay_notification_text))
                .setContentIntent(openApp)
                .setOngoing(true)
                .setSilent(true)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .addAction(0, getString(R.string.overlay_notification_stop), stopOverlay)
                .build();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private float touchPassthroughAlpha(float preAndroid12Alpha) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return preAndroid12Alpha;
        }
        InputManager inputManager = getSystemService(InputManager.class);
        float maximumOpacity = inputManager == null ? 0.8f
                : inputManager.getMaximumObscuringOpacityForTouch();
        return Math.max(0f, Math.min(preAndroid12Alpha,
                maximumOpacity * TOUCH_PASSTHROUGH_SAFETY_RATIO));
    }

    private static final class OverlayImageButton extends AppCompatImageView {
        OverlayImageButton(Context context) {
            super(context);
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }
    }
}
