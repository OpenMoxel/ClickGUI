/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

public class DragTouchListener implements View.OnTouchListener {
    public interface Callback {
        void onDragFinished();
        void onHeaderClicked();
    }

    private final View panel;
    private final View bounds;
    private final Callback callback;
    private final int touchSlop;
    private int pointerId = MotionEvent.INVALID_POINTER_ID;
    private float downRawX;
    private float downRawY;
    private float startX;
    private float startY;
    private boolean dragging;

    public DragTouchListener(View panel, View bounds, Callback callback) {
        this.panel = panel;
        this.bounds = bounds;
        this.callback = callback;
        touchSlop = ViewConfiguration.get(panel.getContext()).getScaledTouchSlop();
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pointerId = event.getPointerId(0);
                downRawX = event.getRawX();
                downRawY = event.getRawY();
                startX = panel.getX();
                startY = panel.getY();
                dragging = false;
                panel.bringToFront();
                View hud = bounds.findViewWithTag("clickgui_hud");
                if (hud != null) hud.bringToFront();
                return true;
            case MotionEvent.ACTION_MOVE:
                int index = event.findPointerIndex(pointerId);
                if (index < 0) return false;
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;
                if (!dragging && Math.hypot(dx, dy) > touchSlop) dragging = true;
                if (dragging) {
                    float keep = view.getHeight();
                    float minX = -panel.getWidth() + keep;
                    float maxX = Math.max(0, bounds.getWidth() - keep);
                    float maxY = Math.max(0, bounds.getHeight() - keep);
                    panel.setX(Math.max(minX, Math.min(maxX, startX + dx)));
                    panel.setY(Math.max(0, Math.min(maxY, startY + dy)));
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging) callback.onDragFinished();
                else {
                    view.performClick();
                    callback.onHeaderClicked();
                }
                pointerId = MotionEvent.INVALID_POINTER_ID;
                return true;
            case MotionEvent.ACTION_CANCEL:
                pointerId = MotionEvent.INVALID_POINTER_ID;
                return true;
            default:
                return true;
        }
    }
}
