/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.util;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;

import com.tros.hack.R;

public final class UiUtils {
    public static final int PANEL = Color.rgb(35, 37, 42);
    public static final int SETTING = Color.rgb(49, 54, 61);
    public static final int TEXT = Color.WHITE;
    public static final int SECONDARY = Color.rgb(183, 183, 183);
    public static final int DISABLED = Color.rgb(122, 122, 122);

    private UiUtils() {}

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static float sp(Context context, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value,
                context.getResources().getDisplayMetrics());
    }

    public static Typeface font(Context context, int style) {
        return Typeface.create(context.getResources().getFont(R.font.tros_regular), style);
    }

    public static void setPadding(View view, float left, float top, float right, float bottom) {
        Context c = view.getContext();
        view.setPadding(dp(c, left), dp(c, top), dp(c, right), dp(c, bottom));
    }
}
