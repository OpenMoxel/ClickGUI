/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.util;

import android.view.View;

public final class AnimationUtils {
    private static final long DURATION = 180L;

    private AnimationUtils() {}

    public static void show(View view) {
        view.animate().cancel();
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setTranslationY(-UiUtils.dp(view.getContext(), 6));
        view.animate().alpha(1f).translationY(0f).setDuration(DURATION).start();
    }

    public static void hide(View view) {
        view.animate().cancel();
        view.animate().alpha(0f).translationY(-UiUtils.dp(view.getContext(), 6))
                .setDuration(DURATION)
                .withEndAction(() -> {
                    view.setVisibility(View.GONE);
                    view.setAlpha(1f);
                    view.setTranslationY(0f);
                }).start();
    }
}
