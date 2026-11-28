package com.mcpixel.pro.ui.backdrop;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import com.mcpixel.pro.library.local;

/**
 * ClickGUI 的独立模糊背景层。
 *
 * <p>这是一个单独的全屏 WindowManager 窗口，永远位于 ClickGUI 的 PopupWindow 之下：</p>
 * <ul>
 *     <li>API 31+ 且系统跨窗口模糊可用：请求 {@code FLAG_BLUR_BEHIND}，
 *     真实背景模糊由 SurfaceFlinger 合成，App 侧不做逐帧模糊计算；</li>
 *     <li>API 24–30、低内存设备或系统关闭窗口模糊：退化为半透明暗色遮罩
 *     + 极淡的静态磨砂渐变，不做跨应用截图。</li>
 * </ul>
 *
 * <p>只在面板打开期间 attach；关闭动画结束后立即 removeView，空闲时零开销。
 * 只持有 applicationContext，不持有 Activity。</p>
 *
 * <p>z-order 约定：{@link #show()} 必须在 ClickGUI PopupWindow show 之前调用，
 * 这样同类型 overlay 窗口按添加顺序叠放时背景层才会位于 UI 下方。</p>
 */
public final class BlurBackdrop {

    private static final String TAG = "BlurBackdrop";
    private static final String WINDOW_TITLE = "DinosaurBlurBackdrop";

    private static final long SHOW_DURATION_MS = 200L;
    private static final long HIDE_DURATION_MS = 160L;

    /** 模糊半径动画的量化步数：避免每帧 updateViewLayout，同时保留渐变观感。 */
    private static final int RADIUS_STEPS = 8;

    private static final int BLUR_RADIUS_DP = 20;
    private static final int MAX_RADIUS_PX = 96;

    private final Context context;
    private final WindowManager windowManager;
    private final boolean systemBlur;
    private final int maxRadiusPx;

    private WindowManager.LayoutParams params;
    private BackdropView view;
    private ValueAnimator animator;
    private boolean attached;
    private float progress;
    private float targetProgress;
    private int appliedRadius = -1;

    public BlurBackdrop(Context context) {
        Context app = context.getApplicationContext();
        this.context = app != null ? app : context;
        this.windowManager = (WindowManager) this.context.getSystemService(Context.WINDOW_SERVICE);
        this.systemBlur = detectSystemBlur(this.context);
        this.maxRadiusPx = Math.min(local.dip2px(BLUR_RADIUS_DP), MAX_RADIUS_PX);
        Log.d(TAG, "mode=" + (systemBlur ? "system-blur" : "static-frost")
                + ", radiusPx=" + maxRadiusPx);
    }

    /** 显示背景层；首次调用会创建窗口，之后复用同一个窗口淡入。 */
    public void show() {
        if (windowManager == null || !canDrawOverlays()) {
            return;
        }
        if (!attached) {
            if (!attachWindow()) {
                return;
            }
        }
        if (animator != null && targetProgress >= 1f) {
            return;
        }
        if (progress >= 1f && animator == null) {
            return;
        }
        animateTo(1f, SHOW_DURATION_MS, true);
    }

    /** 淡出背景层，结束后移除窗口，释放全部窗口资源。 */
    public void hide() {
        if (!attached) {
            return;
        }
        if (animator != null && targetProgress <= 0f) {
            return;
        }
        animateTo(0f, HIDE_DURATION_MS, false);
    }

    private boolean attachWindow() {
        try {
            int type;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
            } else {
                type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
            }

            int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                    | WindowManager.LayoutParams.FLAG_FULLSCREEN;

            if (systemBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            }

            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    type,
                    flags,
                    PixelFormat.TRANSLUCENT);
            params.gravity = Gravity.TOP | Gravity.START;
            params.setTitle(WINDOW_TITLE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    params.layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                } else {
                    params.layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                }
            }

            if (systemBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // 从 0 开始，随后由淡入动画逐步升到目标半径。
                params.setBlurBehindRadius(0);
            }

            view = new BackdropView(this.context, !systemBlur);
            progress = 0f;
            appliedRadius = systemBlur ? 0 : -1;
            view.setProgress(0f);
            windowManager.addView(view, params);
            attached = true;
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "cannot attach blur backdrop", t);
            view = null;
            params = null;
            attached = false;
            progress = 0f;
            appliedRadius = -1;
            return false;
        }
    }

    private void animateTo(final float target, long fullDurationMs, boolean decelerate) {
        cancelAnimator();
        if (!attached || view == null) {
            return;
        }

        final float start = progress;
        if (Math.abs(target - start) < 0.0005f) {
            applyProgress(target);
            if (target <= 0f) {
                detachWindow();
            }
            return;
        }

        final ValueAnimator anim = ValueAnimator.ofFloat(start, target);
        anim.setDuration(Math.max(1L, (long) (fullDurationMs * Math.abs(target - start))));
        anim.setInterpolator(decelerate
                ? new DecelerateInterpolator()
                : new AccelerateInterpolator());
        anim.addUpdateListener(animation -> applyProgress((Float) animation.getAnimatedValue()));
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (animator != anim) {
                    return;
                }
                animator = null;
                applyProgress(target);
                if (target <= 0f) {
                    detachWindow();
                }
            }
        });
        animator = anim;
        anim.start();
    }

    private void applyProgress(float value) {
        float next = Math.max(0f, Math.min(1f, value));
        progress = next;
        if (view != null) {
            view.setProgress(next);
        }

        if (!systemBlur || !attached || params == null || view == null
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }

        int step = Math.round(next * RADIUS_STEPS);
        int radius = Math.round(maxRadiusPx * (step / (float) RADIUS_STEPS));
        if (radius == appliedRadius) {
            return;
        }
        appliedRadius = radius;
        try {
            params.setBlurBehindRadius(radius);
            windowManager.updateViewLayout(view, params);
        } catch (Throwable t) {
            Log.w(TAG, "update blur radius failed", t);
        }
    }

    private void cancelAnimator() {
        ValueAnimator running = animator;
        animator = null;
        if (running != null) {
            running.cancel();
        }
    }

    private void detachWindow() {
        cancelAnimator();
        if (!attached) {
            view = null;
            params = null;
            progress = 0f;
            appliedRadius = -1;
            return;
        }
        try {
            if (view != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && systemBlur && params != null) {
                params.setBlurBehindRadius(0);
                windowManager.updateViewLayout(view, params);
            }
        } catch (Throwable ignored) {
            // 窗口可能已经不可更新，继续执行 remove。
        }
        try {
            if (view != null) {
                windowManager.removeViewImmediate(view);
            }
        } catch (Throwable t) {
            Log.w(TAG, "remove blur backdrop failed", t);
        }
        attached = false;
        view = null;
        params = null;
        progress = 0f;
        appliedRadius = -1;
    }

    private boolean canDrawOverlays() {
        try {
            return Settings.canDrawOverlays(context);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean detectSystemBlur(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return false;
        }
        try {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null || !wm.isCrossWindowBlurEnabled()) {
                return false;
            }
            ActivityManager am =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null && am.isLowRamDevice()) {
                return false;
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "system blur probe failed", t);
            return false;
        }
    }
}
