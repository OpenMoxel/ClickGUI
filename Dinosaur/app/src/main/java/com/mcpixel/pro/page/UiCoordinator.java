package com.mcpixel.pro.page;

import android.content.Context;

import com.mcpixel.pro.ui.backdrop.BlurBackdrop;

/**
 * 主面板 / 悬浮入口的唯一持有者。
 *
 * <p>UI 只在第一次打开时构建一次；关闭时仅仅 dismiss 弹窗（隐藏），
 * 再次打开直接复用同一套 View，因此分类展开状态、二级设置面板、
 * 滚动位置、选中等交互状态全部原样保留，不依赖任何重建恢复逻辑。</p>
 */
public final class UiCoordinator {

    private static final UiCoordinator INSTANCE = new UiCoordinator();

    private Context context;
    private Suspended launcher;
    private Owner panel;
    private BlurBackdrop backdrop;

    private UiCoordinator() {
    }

    public static UiCoordinator get() {
        return INSTANCE;
    }

    /** 显示悬浮入口按钮（首次调用时创建）。 */
    public void showLauncher(Context context) {
        this.context = context;
        if (panel != null && panel.isShowing()) {
            // 面板还开着（如 Activity 重建后再次进入），保持原样，不叠加悬浮按钮
            return;
        }
        // 只有悬浮入口时不应残留背景层（例如快速开关/异常路径后的兜底）
        if (backdrop != null) {
            backdrop.hide();
        }
        if (launcher == null) {
            launcher = new Suspended(context);
        } else {
            launcher.show();
        }
    }

    /** 打开主面板；已构建过则直接重新显示，不重建 View。 */
    public void openPanel(Context context) {
        this.context = context;
        if (panel != null && panel.isShowing()) {
            return;
        }
        if (launcher != null) {
            launcher.hide();
        }
        // 必须先加背景层，再加主面板 PopupWindow：
        // 同类型 overlay 窗口按添加顺序叠放，背景层才会位于 UI 下方。
        if (backdrop == null) {
            backdrop = new BlurBackdrop(context);
        }
        backdrop.show();
        if (panel == null) {
            panel = new Owner(context);
        } else {
            panel.show();
        }
    }

    /** 关闭主面板，回到悬浮入口；只隐藏，不销毁、不重置状态。 */
    public void closePanel() {
        if (panel != null) {
            panel.hide();
        }
        // 与 UI 同步隐藏背景层；淡出结束后 BlurBackdrop 会自行移除窗口。
        if (backdrop != null) {
            backdrop.hide();
        }
        if (launcher == null && context != null) {
            launcher = new Suspended(context);
        } else if (launcher != null) {
            launcher.show();
        }
    }

    /**
     * 主面板被系统关闭（返回键等）时的回调：
     * 保证悬浮入口重新出现，避免入口丢失。
     */
    public void onPanelDismissed() {
        if (context == null) return;
        if (context instanceof android.app.Activity) {
            android.app.Activity activity = (android.app.Activity) context;
            if (activity.isFinishing() || activity.isDestroyed()) return;
        }
        // 返回键 / 系统取消等非主动关闭路径同样隐藏背景层
        if (backdrop != null) {
            backdrop.hide();
        }
        if (launcher == null) {
            launcher = new Suspended(context);
        } else {
            launcher.show();
        }
    }
}
