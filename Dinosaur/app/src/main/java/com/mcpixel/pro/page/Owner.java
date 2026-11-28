package com.mcpixel.pro.page;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.WindowManager;
import android.widget.PopupWindow;

import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Tpopup;
import com.mcpixel.pro.library.Ttext;
import com.mcpixel.pro.library.local;
import com.mcpixel.pro.page.partition.Combat;
import com.mcpixel.pro.page.partition.Motion;
import com.mcpixel.pro.page.partition.Render;
import com.mcpixel.pro.page.partition.Misc;
import com.mcpixel.pro.page.partition.World;
import com.mcpixel.pro.page.search.ModulePage;
import com.mcpixel.pro.page.search.SearchBar;

import java.util.ArrayList;
import java.util.List;

/**
 * 主面板。构造一次后由 {@link UiCoordinator} 复用：
 * 关闭只 dismiss 弹窗（View 树与全部交互状态保留），再次打开直接重新显示。
 */
public class Owner {

    private final TView o1;
    private final Tpopup op;
    private final SearchBar searchBar;

    public Owner(final Context context) {
        o1 = new TView(context).gravity("CT").ori(1)
                .setBgD("#00000000", 0, "TB", 0).WH(local.W(), -1);
        o1.setPadding(0, local.dip2px(16), 0, 0);

        // 顶部导航栏：默认选中 ClickGUI，其余分类先占位，后续再接入功能。
        // 宽度跟随内容，保持紧凑居中。
        final int columnsW = local.dip2px(160) * 5;
        TView nav = new TView(context).WH(-2, local.dip2px(24))
                .setBgD("#000000", local.dip2px(2), "TB", 0)
                .ori(0).gravity("CC").children(o1);
        addNavTab(nav, "ClickGUI", true);
        addNavTab(nav, "HUD Editor", false);
        addNavTab(nav, "Music", false);
        addNavTab(nav, "Setting", false);
        addNavTab(nav, "User", false);

        // 搜索框：位于顶部导航栏与内容区之间
        searchBar = new SearchBar(context);
        o1.addView(searchBar.bar());

        TView o2 = new TView(context).TViewHSV(o1, local.W(), -1, "#00000000", 0,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // 点击空白区域：只隐藏面板，保留状态，回到悬浮入口
                        UiCoordinator.get().closePanel();
                    }
                });

        // 左侧 Vape 导航列（logo 标题栏 + 5 个分类按钮）已移除，
        // 仅保留 Combat / Motion / World / Render / Misc 五个页面列。
        List<ModulePage> pages = new ArrayList<>();
        pages.add(new Combat(context, o2));
        pages.add(new Motion(context, o2));
        pages.add(new World(context, o2));
        pages.add(new Render(context, o2));
        pages.add(new Misc(context, o2));

        searchBar.bind(pages, o2);
        o1.addView(searchBar.resultsView());

        // 五个页面列整体水平居中（每列 160dp），屏幕不够宽时不加边距；
        // 顶部留出空间，避免与搜索框贴得太近。
        final int sidePadding = Math.max(0, (local.W() - columnsW) / 2);
        o2.setPadding(sidePadding, local.dip2px(10), sidePadding, 0);

        // 搜索框需要输入法输入，因此弹窗必须可获取焦点；
        // 默认隐藏输入法，避免打开面板时键盘自动弹出。
        op = new Tpopup().SC(false).ST(true).SF(true).SO(false)
                .WH(local.W(), -1).Anim("Di");
        op.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        op.setOutsideTouchable(false);
        op.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        op.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                // 返回键 / 系统取消等非主动关闭路径：回到悬浮入口
                UiCoordinator.get().onPanelDismissed();
            }
        });
        show();
    }

    /** 顶部导航分类按钮；选中为白色文字 + 文字下方白色下划线，其余先占位。 */
    private void addNavTab(TView parent, String label, boolean selected) {
        final Context context = parent.getContext();
        TView tab = new TView(context).WH(-2, local.dip2px(24))
                .setBgD("#00000000", 0, "TB", 0)
                .ori(1).gravity("CC").children(parent);
        tab.setPadding(local.dip2px(14), 0, local.dip2px(14), 0);
        Ttext text = new Ttext(context).Text(label).gravity("CC")
                .Color(selected ? "#ffffff" : "#c1c1c1")
                .Size(10).children(tab);
        // 文字下方的下划线（未选中时透明，保持文字位置一致）
        int textW = Math.max(1, (int) Math.ceil(text.getPaint().measureText(label)));
        new TView(context).WH(textW, local.dip2px(2))
                .setBgD(selected ? "#ffffff" : "#00000000", local.dip2px(1), "TB", 0)
                .children(tab);
        if (!selected) {
            // 预留分类：功能后续接入，先吞掉点击避免误触关闭面板
            tab.onClick(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                }
            });
        }
    }

    /** 显示面板：首次创建与关闭后重新打开都走这里，不重建任何 View。 */
    public void show() {
        local.UIFadein(o1, 0, 100, 500);
        local.UIPlumb(o1, 20, 0, 500);
        local.UIZoom(o1, "TP", 1.05f, 1, 500);
        op.gravity(o1, "CC", 0, 0);
    }

    /** 只隐藏弹窗，View 树、滚动位置与展开状态全部保留。 */
    public void hide() {
        searchBar.resetFocus();
        op.dismiss();
    }

    /** 当前是否处于显示状态。 */
    public boolean isShowing() {
        return op.isShowing();
    }
}
