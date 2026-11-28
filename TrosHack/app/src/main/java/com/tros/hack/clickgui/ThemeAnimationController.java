/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.view.Choreographer;

import com.tros.hack.model.AdvancedThemeConfig;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/** One fixed-speed frame clock and palette transition shared by every themed view. */
public final class ThemeAnimationController implements Choreographer.FrameCallback {
    public interface Listener {
        void onThemeAnimationFrame();
    }

    public static final long CYCLE_DURATION_MS = 10_000L;
    public static final long PALETTE_TRANSITION_MS = 220L;
    private static final ThemeAnimationController INSTANCE = new ThemeAnimationController();
    private static final float[] POSITIONS = {0f, 0.25f, 0.5f, 0.75f, 1f};

    private final List<WeakReference<Listener>> listeners = new ArrayList<>();
    private final int[] fromColors = new int[5];
    private final int[] toColors = new int[5];
    private final int[] blendedColors = new int[5];
    private float phase;
    private float transitionProgress = 1f;
    private long lastFrameNanos;
    private int paletteGeneration;
    private boolean advancedEnabled;
    private boolean hostActive;
    private boolean framePosted;

    private ThemeAnimationController() {
        int[] defaults = AdvancedThemeConfig.defaults().createClosedGradientColors();
        System.arraycopy(defaults, 0, fromColors, 0, fromColors.length);
        System.arraycopy(defaults, 0, toColors, 0, toColors.length);
        System.arraycopy(defaults, 0, blendedColors, 0, blendedColors.length);
    }

    public static ThemeAnimationController get() { return INSTANCE; }
    public float getPhase() { return phase; }
    public float getTransitionProgress() { return transitionProgress; }
    public int getPaletteGeneration() { return paletteGeneration; }
    public int[] getFromColors() { return fromColors; }
    public int[] getToColors() { return toColors; }
    public float[] getPositions() { return POSITIONS; }

    public int colorAt(float localProgress) {
        float progress = wrap(localProgress + phase);
        float scaled = progress * 4f;
        int index = Math.min(3, (int) scaled);
        float amount = scaled - index;
        int from = AdvancedThemeConfig.interpolateArgb(
                fromColors[index], fromColors[index + 1], amount);
        int to = AdvancedThemeConfig.interpolateArgb(toColors[index], toColors[index + 1], amount);
        return AdvancedThemeConfig.interpolateArgb(from, to, transitionProgress);
    }

    public void addListener(Listener listener) {
        if (listener == null || contains(listener)) return;
        listeners.add(new WeakReference<>(listener));
        updateScheduling();
    }

    public void removeListener(Listener listener) {
        Iterator<WeakReference<Listener>> iterator = listeners.iterator();
        while (iterator.hasNext()) {
            Listener current = iterator.next().get();
            if (current == null || current == listener) iterator.remove();
        }
        updateScheduling();
    }

    public void configure(AdvancedThemeConfig config) {
        AdvancedThemeConfig safe = config == null ? AdvancedThemeConfig.defaults() : config;
        advancedEnabled = safe.isEnabled();
        int[] target = safe.createClosedGradientColors();
        if (!Arrays.equals(target, toColors)) {
            updateBlendedColors();
            System.arraycopy(blendedColors, 0, fromColors, 0, fromColors.length);
            System.arraycopy(target, 0, toColors, 0, toColors.length);
            transitionProgress = 0f;
            paletteGeneration++;
        }
        lastFrameNanos = 0L;
        notifyListeners();
        updateScheduling();
    }

    public void setHostActive(boolean active) {
        hostActive = active;
        lastFrameNanos = 0L;
        updateScheduling();
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        framePosted = false;
        if (!shouldAnimate()) return;
        if (lastFrameNanos != 0L) {
            float seconds = Math.min(0.1f, (frameTimeNanos - lastFrameNanos) / 1_000_000_000f);
            phase = wrap(phase + seconds / (CYCLE_DURATION_MS / 1000f));
            if (transitionProgress < 1f) {
                transitionProgress = Math.min(1f,
                        transitionProgress + seconds / (PALETTE_TRANSITION_MS / 1000f));
            }
        }
        lastFrameNanos = frameTimeNanos;
        updateBlendedColors();
        notifyListeners();
        updateScheduling();
    }

    private void updateBlendedColors() {
        for (int i = 0; i < blendedColors.length; i++) {
            blendedColors[i] = AdvancedThemeConfig.interpolateArgb(
                    fromColors[i], toColors[i], transitionProgress);
        }
    }

    private boolean contains(Listener listener) {
        for (WeakReference<Listener> reference : listeners) {
            if (reference.get() == listener) return true;
        }
        return false;
    }

    private void notifyListeners() {
        Iterator<WeakReference<Listener>> iterator = listeners.iterator();
        while (iterator.hasNext()) {
            Listener listener = iterator.next().get();
            if (listener == null) iterator.remove();
            else listener.onThemeAnimationFrame();
        }
    }

    private boolean shouldAnimate() {
        return advancedEnabled && hostActive && !listeners.isEmpty();
    }

    private void updateScheduling() {
        if (shouldAnimate()) {
            if (!framePosted) {
                framePosted = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
        } else if (framePosted) {
            Choreographer.getInstance().removeFrameCallback(this);
            framePosted = false;
        }
    }

    private static float wrap(float value) {
        return value - (float) Math.floor(value);
    }
}
