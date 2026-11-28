package com.mcpixel.pro.page;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Tpopup;
import com.mcpixel.pro.library.local;

/**
 * 悬浮入口按钮。实例由 {@link UiCoordinator} 复用，
 * 关闭主面板后回到这里，按钮位置（opMPX/opMPY）保持不变。
 */
public class Suspended {

    private int opMPX = (int) (local.W() * 0.925);
    private int opMPY = (int) (local.H() * 0.1);
    private final TView s1;
    private final Tpopup tpopup;

    @SuppressLint("ClickableViewAccessibility")
    public Suspended(final Context context) {
        s1 = new TView(context).gravity("CC").ori(1)
                .setBgD("#22000000", 90, "TB", 0)
                .WH(local.dip2px(30), local.dip2px(30));
        new TView(context).gravity("CC").ori(1)
                .setBgD("#ffffff", 90, "TB", 0)
                .WH(local.dip2px(20), local.dip2px(20)).children(s1);

        tpopup = new Tpopup().SC(false).SO(false).SF(false).ST(true)
                .WH(local.dip2px(30), local.dip2px(30)).Anim("Di");

        s1.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                UiCoordinator.get().openPanel(context);
            }
        });
        s1.setOnTouchListener(new View.OnTouchListener() {
            private float lastX; //上一次位置的X.Y坐标
            private float lastY;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getAction();
                if (action == MotionEvent.ACTION_DOWN) {
                    lastX = (int) event.getRawX();
                    lastY = (int) event.getRawY();
                } else if (action == MotionEvent.ACTION_MOVE) {
                    float nowX = (int) event.getRawX();
                    float nowY = (int) event.getRawY();
                    float tranX = (int) (nowX) - (int) (lastX);
                    float tranY = (int) (nowY) - (int) (lastY);
                    opMPX += tranX;
                    opMPY += tranY;
                    tpopup.update(opMPX, opMPY, -1, -1);
                    lastX = (int) nowX;
                    lastY = (int) nowY;
                }
                return false;
            }
        });

        show();
    }

    /** 显示悬浮按钮（首次创建与面板关闭后都走这里）。 */
    public void show() {
        tpopup.gravity(s1, "LT", opMPX, opMPY);
    }

    /** 只隐藏弹窗，保留实例与位置。 */
    public void hide() {
        tpopup.dismiss();
    }
}
