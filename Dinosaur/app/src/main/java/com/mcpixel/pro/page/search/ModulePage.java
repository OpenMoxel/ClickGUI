package com.mcpixel.pro.page.search;

import android.view.View;

/**
 * 可被全局搜索定位的分类页面。
 *
 * <p>五个功能分区（Combat / Motion / World / Render / Misc）各自实现该接口，
 * 以便搜索栏在命中结果后能够展开对应页面、横向滚动到该列并高亮命中模块。</p>
 */
public interface ModulePage {

    /** 分类名称（与顶部列标题保持一致，不翻译）。 */
    String category();

    /** 该列在内容容器中的下标（0 = Combat … 4 = Misc）。 */
    int pageIndex();

    /** 确保分类面板处于展开状态；已展开时为空操作。 */
    void expand();

    /** 当前已展开的模块列表容器；未展开时返回 null。 */
    View content();
}
