/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import com.tros.hack.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** In-app notification stack matching the red/green module toggle cards. */
public class Notification extends ViewGroup {
    public static final float WIDTH = 370f;
    public static final float HEIGHT = 94f;
    public static final float GAP = 10f;
    public static final float RIGHT_MARGIN = 25f;
    public static final float BOTTOM_MARGIN = 56f;
    private static final long DISPLAY_MS = 2600L;
    public static final int MAX_NOTIFICATIONS = 7;
    private static final long ANIMATION_MS = 240L;

    private final float scale;
    private final List<Entry> notifications = new ArrayList<>();

    public Notification(Context context, float scale) {
        super(context);
        this.scale = scale;
        setClipChildren(false);
        setWillNotDraw(true);
        setVisibility(INVISIBLE);
    }

    public void showModuleToggle(String moduleName, boolean enabled) {
        Entry entry = new Entry(new CardView(getContext(),
                new NotificationItem(moduleName, enabled), scale));
        notifications.add(entry);
        while (notifications.size() > MAX_NOTIFICATIONS) {
            Entry oldest = notifications.remove(0);
            oldest.card.animate().cancel();
            removeView(oldest.card);
        }
        addView(entry.card);
        setVisibility(VISIBLE);
        entry.card.setAlpha(0f);
        entry.card.setTranslationX(UiUtils.dp(getContext(), 48f * scale));
        requestLayout();
        postDelayed(() -> {
            entry.card.animate().alpha(1f).translationX(0f).setDuration(ANIMATION_MS)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }, 0L);
        postDelayed(() -> {
            dismiss(entry);
        }, DISPLAY_MS);
    }

    private void dismiss(Entry entry) {
        if (!notifications.contains(entry) || entry.dismissing) return;
        entry.dismissing = true;
        entry.card.animate().cancel();
        entry.card.animate().alpha(0f)
                .translationX(UiUtils.dp(getContext(), 48f * scale))
                .setDuration(ANIMATION_MS)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    notifications.remove(entry);
                    removeView(entry.card);
                    if (notifications.isEmpty()) setVisibility(INVISIBLE);
                    requestLayout();
                }).start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = ClickGuiDimensions.dp(getContext(), WIDTH, scale);
        int cardHeight = ClickGuiDimensions.dp(getContext(), HEIGHT, scale);
        int height = ClickGuiDimensions.dp(getContext(), HEIGHT * MAX_NOTIFICATIONS
                + GAP * (MAX_NOTIFICATIONS - 1), scale);
        setMeasuredDimension(resolveSize(width, widthMeasureSpec), resolveSize(height, heightMeasureSpec));
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(cardHeight, MeasureSpec.EXACTLY));
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int cardHeight = ClickGuiDimensions.dp(getContext(), HEIGHT, scale);
        int gap = ClickGuiDimensions.dp(getContext(), GAP, scale);
        int y = getMeasuredHeight() - cardHeight;
        for (int i = getChildCount() - 1; i >= 0; i--) {
            View child = getChildAt(i);
            child.layout(0, y, getMeasuredWidth(), y + cardHeight);
            y -= cardHeight + gap;
        }
    }

    private static final class NotificationItem {
        final String moduleName;
        final boolean enabled;

        NotificationItem(String moduleName, boolean enabled) {
            this.moduleName = moduleName;
            this.enabled = enabled;
        }
    }

    private static final class Entry {
        final CardView card;
        boolean dismissing;

        Entry(CardView card) {
            this.card = card;
        }
    }

    private static final class CardView extends View {
        private final NotificationItem notification;
        private final float scale;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();

        CardView(Context context, NotificationItem notification, float scale) {
            super(context);
            this.notification = notification;
            this.scale = scale;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = UiUtils.dp(getContext(), 10f * scale);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(notification.enabled ? 0xE51BAF4B : 0xE5D3292F);
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), radius, radius, paint);

            float iconX = UiUtils.dp(getContext(), 39f * scale);
            float iconY = getHeight() / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(UiUtils.dp(getContext(), 6f * scale));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(notification.enabled ? 0xFF42F27D : 0xFFFF2C32);
            if (notification.enabled) {
                check.reset();
                check.moveTo(iconX - UiUtils.dp(getContext(), 13f * scale), iconY);
                check.lineTo(iconX - UiUtils.dp(getContext(), 3f * scale),
                        iconY + UiUtils.dp(getContext(), 10f * scale));
                check.lineTo(iconX + UiUtils.dp(getContext(), 16f * scale),
                        iconY - UiUtils.dp(getContext(), 14f * scale));
                canvas.drawPath(check, paint);
            } else {
                float arm = UiUtils.dp(getContext(), 13f * scale);
                canvas.drawLine(iconX - arm, iconY - arm, iconX + arm, iconY + arm, paint);
                canvas.drawLine(iconX + arm, iconY - arm, iconX - arm, iconY + arm, paint);
            }

            float textX = UiUtils.dp(getContext(), 78f * scale);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            paint.setTypeface(Typeface.create(UiUtils.font(getContext(), Typeface.BOLD), Typeface.BOLD));
            paint.setTextSize(UiUtils.sp(getContext(), 19f * scale));
            canvas.drawText("Module toggled", textX, UiUtils.dp(getContext(), 36f * scale), paint);
            paint.setTypeface(UiUtils.font(getContext(), Typeface.NORMAL));
            paint.setTextSize(UiUtils.sp(getContext(), 16f * scale));
            canvas.drawText(notification.moduleName + (notification.enabled
                    ? " was enabled" : " was disabled"), textX,
                    UiUtils.dp(getContext(), 68f * scale), paint);
        }
    }
}
