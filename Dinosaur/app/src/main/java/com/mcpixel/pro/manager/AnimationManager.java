package com.mcpixel.pro.manager;

import android.view.View;

import com.mcpixel.pro.animation.Animation;

import java.util.HashSet;
import java.util.Set;

/**
 * Singleton registry for all Animation instances.
 * Drives the render loop by calling postInvalidateOnAnimation() while animations are active.
 */
public final class AnimationManager {

    private static final AnimationManager INSTANCE = new AnimationManager();

    private final Set<Animation> animations = new HashSet<>();

    private AnimationManager() {
    }

    public static AnimationManager getInstance() {
        return INSTANCE;
    }

    public void register(Animation animation) {
        if (animation != null) {
            animations.add(animation);
        }
    }

    public boolean hasActiveAnimations() {
        for (Animation animation : animations) {
            if (!animation.isFinished()) {
                return true;
            }
        }
        return false;
    }

    public void invalidateIfNeeded(View view) {
        if (view != null && hasActiveAnimations()) {
            view.postInvalidateOnAnimation();
        }
    }
}
