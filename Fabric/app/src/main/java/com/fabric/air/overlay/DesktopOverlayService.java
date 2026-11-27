package com.fabric.air;

import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;

/**
 * User-enabled foreground service that keeps a desktop control button and a separately hosted
 * ClickGUI panel. It never launches an Activity in response to a desktop-button tap.
 */
public final class DesktopOverlayService extends Service {

    public static final String ACTION_ACTIVITY_RESUMED =
            "com.fabric.air.action.CLICK_GUI_ACTIVITY_RESUMED";
    public static final String ACTION_ACTIVITY_PAUSED =
            "com.fabric.air.action.CLICK_GUI_ACTIVITY_PAUSED";
    private static final String CHANNEL_ID = "desktop_overlay_control";
    private static final int NOTIFICATION_ID = 4101;
    private static final String PREFS_NAME = "desktop_overlay_button";
    private static final String KEY_X = "button_x";
    private static final String KEY_Y = "button_y";
    private static final int BUTTON_SIZE_DP = 56;
    private static final int BUTTON_EDGE_GAP_DP = 20;
    private static final long BUTTON_PRESS_TRANSITION_MS = 80L;

    private WindowManager windowManager;
    private WindowManager.LayoutParams overlayParams;
    private DesktopOverlayButton overlayButton;
    private SharedPreferences preferences;
    private DesktopPanelOverlay desktopPanel;

    /** Starts or refreshes the service while the app's own Activity is in the foreground. */
    public static void startForForegroundActivity(Context context) {
        Intent intent = new Intent(context, DesktopOverlayService.class)
                .setAction(ACTION_ACTIVITY_RESUMED);
        context.startForegroundService(intent);
    }

    /** Keeps the desktop HUD visible while the app's Activity is backgrounded. */
    public static void startForBackground(Context context) {
        Intent intent = new Intent(context, DesktopOverlayService.class)
                .setAction(ACTION_ACTIVITY_PAUSED);
        context.startForegroundService(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        desktopPanel = new DesktopPanelOverlay(this, windowManager);
        createNotificationChannel();
        startAsForeground();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!desktopPanel.attach()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        showDesktopButton();
        if (intent != null && ACTION_ACTIVITY_RESUMED.equals(intent.getAction())) {
            desktopPanel.hideForForegroundActivity();
        } else if (intent != null && ACTION_ACTIVITY_PAUSED.equals(intent.getAction())) {
            desktopPanel.showVisualHost();
        }
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        if (desktopPanel != null) {
            desktopPanel.destroy();
            desktopPanel = null;
        }
        if (overlayButton != null) {
            try {
                windowManager.removeViewImmediate(overlayButton);
            } catch (IllegalArgumentException ignored) {
                // The system already detached this overlay window.
            }
            overlayButton = null;
        }
        super.onDestroy();
    }

    private void showDesktopButton() {
        if (overlayButton != null) {
            return;
        }
        int buttonSize = dp(BUTTON_SIZE_DP);
        int edgeGap = dp(BUTTON_EDGE_GAP_DP);
        int maximumX = Math.max(edgeGap, getResources().getDisplayMetrics().widthPixels - buttonSize - edgeGap);
        int maximumY = Math.max(edgeGap, getResources().getDisplayMetrics().heightPixels - buttonSize - edgeGap);
        int defaultY = Math.max(edgeGap,
                (getResources().getDisplayMetrics().heightPixels - buttonSize) / 2);
        overlayParams = new WindowManager.LayoutParams(
                buttonSize,
                buttonSize,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        overlayParams.gravity = Gravity.TOP | Gravity.START;
        overlayParams.x = clamp(preferences.getInt(KEY_X, maximumX), edgeGap, maximumX);
        overlayParams.y = clamp(preferences.getInt(KEY_Y, defaultY), edgeGap, maximumY);
        overlayButton = new DesktopOverlayButton(this);
        try {
            windowManager.addView(overlayButton, overlayParams);
        } catch (SecurityException exception) {
            overlayButton = null;
            stopSelf();
        }
    }

    private void moveDesktopButton(int targetX, int targetY) {
        if (overlayButton == null || overlayParams == null) {
            return;
        }
        int buttonSize = dp(BUTTON_SIZE_DP);
        int edgeGap = dp(BUTTON_EDGE_GAP_DP);
        int maximumX = Math.max(edgeGap, getResources().getDisplayMetrics().widthPixels - buttonSize - edgeGap);
        int maximumY = Math.max(edgeGap, getResources().getDisplayMetrics().heightPixels - buttonSize - edgeGap);
        overlayParams.x = clamp(targetX, edgeGap, maximumX);
        overlayParams.y = clamp(targetY, edgeGap, maximumY);
        windowManager.updateViewLayout(overlayButton, overlayParams);
    }

    private void persistDesktopButtonPosition() {
        if (overlayParams == null) {
            return;
        }
        preferences.edit()
                .putInt(KEY_X, overlayParams.x)
                .putInt(KEY_Y, overlayParams.y)
                .apply();
    }

    private void handleDesktopButtonTap() {
        float buttonCenterX = overlayParams.x + overlayParams.width * 0.5f;
        float buttonCenterY = overlayParams.y + overlayParams.height * 0.5f;
        if (!DesktopOverlayCoordinator.dispatchDesktopButtonTap(buttonCenterX, buttonCenterY)) {
            // No Activity launch: when the app is not foregrounded, the service toggles its own
            // overlay-hosted Canvas panel directly above the desktop.
            desktopPanel.toggle(buttonCenterX, buttonCenterY);
        }
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Desktop ClickGUI control",
                NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Keeps the user-enabled desktop ClickGUI button available.");
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private void startAsForeground() {
        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("ClickGUI desktop control")
                .setContentText("Tap the floating button to open or close the ClickGUI panel.")
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private final class DesktopOverlayButton extends View {

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int touchSlop;
        private final Runnable longPressRunnable = new Runnable() {
            @Override
            public void run() {
                if (pressed && tapEligible) {
                    longPressed = true;
                    invalidate();
                }
            }
        };
        private boolean pressed;
        private boolean tapEligible;
        private boolean longPressed;
        private float pressProgress;
        private float pressFrom;
        private float pressTarget;
        private long pressStartMs;
        private long pressDurationMs;
        private boolean pressTransitionActive;
        private float downRawX;
        private float downRawY;
        private int downWindowX;
        private int downWindowY;

        DesktopOverlayButton(Context context) {
            super(context);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeJoin(Paint.Join.MITER);
            setContentDescription("Toggle ClickGUI panel");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float centerX = getWidth() * 0.5f;
            float centerY = getHeight() * 0.5f;
            float radius = getWidth() * 0.5f;
            float pressAmount = pressProgressAt(SystemClock.uptimeMillis());
            int save = canvas.save();
            canvas.scale(1f - 0.06f * pressAmount, 1f - 0.06f * pressAmount,
                    centerX, centerY);
            fillPaint.setColor(Color.rgb(242, 246, 250));
            canvas.drawCircle(centerX, centerY, radius - dp(1), fillPaint);
            iconPaint.setColor(Color.rgb(42, 113, 128));
            iconPaint.setStrokeWidth(Math.max(dp(2), radius * 0.13f));
            float half = radius * 0.34f;
            canvas.drawRect(centerX - half, centerY - half, centerX + half, centerY + half, iconPaint);
            if (pressed) {
                fillPaint.setColor(Color.argb(longPressed ? 34 : 20, 20, 42, 62));
                canvas.drawCircle(centerX, centerY, radius - dp(1), fillPaint);
            }
            canvas.restoreToCount(save);
            if (pressTransitionActive) {
                postInvalidateOnAnimation();
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                pressed = true;
                startPressTransition(true);
                tapEligible = true;
                longPressed = false;
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                downWindowX = overlayParams.x;
                downWindowY = overlayParams.y;
                postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                invalidate();
                return true;
            }
            if (!pressed) {
                return false;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float distanceX = event.getRawX() - downRawX;
                float distanceY = event.getRawY() - downRawY;
                if (!longPressed) {
                    if (distanceX * distanceX + distanceY * distanceY > touchSlop * touchSlop) {
                        tapEligible = false;
                        removeCallbacks(longPressRunnable);
                    }
                    return true;
                }
                moveDesktopButton(downWindowX + Math.round(distanceX),
                        downWindowY + Math.round(distanceY));
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                removeCallbacks(longPressRunnable);
                if (tapEligible && !longPressed) {
                    performClick();
                    handleDesktopButtonTap();
                }
                if (longPressed) {
                    // Position is persisted exactly as released; there is intentionally no edge snap.
                    persistDesktopButtonPosition();
                }
                clearGesture();
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                clearGesture();
                return true;
            }
            return true;
        }

        private void clearGesture() {
            removeCallbacks(longPressRunnable);
            pressed = false;
            startPressTransition(false);
            tapEligible = false;
            longPressed = false;
            invalidate();
        }

        private void startPressTransition(boolean targetPressed) {
            long now = SystemClock.uptimeMillis();
            float current = pressProgressAt(now);
            pressFrom = current;
            pressProgress = current;
            pressTarget = targetPressed ? 1f : 0f;
            float durationScale = ValueAnimator.getDurationScale();
            if (durationScale == 0f || Math.abs(pressTarget - current) < 0.001f) {
                pressProgress = pressTarget;
                pressTransitionActive = false;
                return;
            }
            pressStartMs = now;
            pressDurationMs = Math.max(1L, Math.round(BUTTON_PRESS_TRANSITION_MS
                    * Math.abs(pressTarget - current) * durationScale));
            pressTransitionActive = true;
            postInvalidateOnAnimation();
        }

        private float pressProgressAt(long now) {
            if (!pressTransitionActive) {
                return pressProgress;
            }
            float amount = Math.max(0f, Math.min(1f,
                    (now - pressStartMs) / (float) Math.max(1L, pressDurationMs)));
            float inverse = 1f - amount;
            float eased = 1f - inverse * inverse * inverse;
            pressProgress = pressFrom + (pressTarget - pressFrom) * eased;
            if (amount >= 1f) {
                pressProgress = pressTarget;
                pressTransitionActive = false;
            }
            return pressProgress;
        }
    }
}
