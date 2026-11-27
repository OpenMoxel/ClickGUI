package com.fabric.air;

/** UI-only module record. It intentionally has no hook, client, or game-side behavior. */
public final class ModuleItem {

    public final String id;
    public final String name;
    public final ClickGuiState.Category category;
    private boolean enabled;
    private int stripStartColor;
    private int stripTargetColor;
    private long stripTransitionStartMs;
    private boolean stripTransitionActive;
    private boolean stripInitialized;

    public ModuleItem(String id, String name, ClickGuiState.Category category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled, long nowMs, int currentStripColor, int targetStripColor, boolean animate) {
        this.enabled = enabled;
        stripStartColor = currentStripColor;
        stripTargetColor = targetStripColor;
        stripTransitionStartMs = nowMs;
        stripTransitionActive = animate;
    }

    public int stripColorAt(long nowMs, int desiredTarget) {
        if (!stripInitialized) {
            stripInitialized = true;
            stripStartColor = desiredTarget;
            stripTargetColor = desiredTarget;
            return desiredTarget;
        }
        if (stripTargetColor != desiredTarget) {
            int current = stripTransitionActive ? stripColorAtInternal(nowMs) : stripTargetColor;
            stripStartColor = current;
            stripTargetColor = desiredTarget;
            stripTransitionStartMs = nowMs;
            stripTransitionActive = true;
        }
        return stripColorAtInternal(nowMs);
    }

    public boolean isStripAnimating(long nowMs) {
        return stripTransitionActive && nowMs - stripTransitionStartMs < ReferenceMetrics.STRIP_TRANSITION_MS;
    }

    private int stripColorAtInternal(long nowMs) {
        if (!stripTransitionActive) {
            return stripTargetColor;
        }
        float amount = (nowMs - stripTransitionStartMs) / (float) ReferenceMetrics.STRIP_TRANSITION_MS;
        if (amount >= 1f) {
            stripTransitionActive = false;
            return stripTargetColor;
        }
        float eased = 1f - (1f - Math.max(0f, amount)) * (1f - Math.max(0f, amount));
        return ThemePalette.colorLerp(stripStartColor, stripTargetColor, eased);
    }
}
