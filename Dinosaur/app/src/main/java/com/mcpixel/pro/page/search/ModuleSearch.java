package com.mcpixel.pro.page.search;

import android.view.View;

import com.mcpixel.pro.manager.LangManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 全局模块搜索索引。
 *
 * <p>目录在五个分区构造时登记（只登记稳定的中文 key），搜索时借助
 * {@link LangManager#namesOf(String)} 同时匹配中 / 英 / 日 / 韩四种名称；
 * 模块行视图由 {@link com.mcpixel.pro.vapelibrary.NewButton} 构建时登记，
 * 用于搜索结果跳转后的定位与高亮。</p>
 */
public final class ModuleSearch {

    /** 一条搜索命中结果。 */
    public static final class Result {
        public final String category;
        public final int pageIndex;
        public final String key;
        public final int score;

        Result(String category, int pageIndex, String key, int score) {
            this.category = category;
            this.pageIndex = pageIndex;
            this.key = key;
            this.score = score;
        }

        /** 当前语言下的模块名称。 */
        public String displayName() {
            return LangManager.tr(key);
        }
    }

    private static final class PageRef {
        final int pageIndex;
        final LinkedHashSet<String> keys = new LinkedHashSet<>();

        PageRef(int pageIndex) {
            this.pageIndex = pageIndex;
        }
    }

    private static final class RowRef {
        final WeakReference<View> container;
        final WeakReference<View> row;
        final String text;

        RowRef(View container, View row, String text) {
            this.container = new WeakReference<>(container);
            this.row = new WeakReference<>(row);
            this.text = text;
        }
    }

    private static final Map<String, PageRef> CATALOG = new LinkedHashMap<>();
    private static final List<RowRef> ROWS = new ArrayList<>();

    private ModuleSearch() {
    }

    /** 登记某个分类下的模块名称（重复登记会自动去重）。 */
    public static void register(String category, int pageIndex, String... keys) {
        if (category == null || keys == null) return;
        PageRef page = CATALOG.get(category);
        if (page == null) {
            page = new PageRef(pageIndex);
            CATALOG.put(category, page);
        }
        for (String key : keys) {
            if (key != null && !key.isEmpty()) page.keys.add(key);
        }
    }

    /** 按关键词搜索全部模块；空关键词返回空列表。 */
    public static List<Result> query(String input) {
        String query = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return Collections.emptyList();

        List<Result> results = new ArrayList<>();
        for (Map.Entry<String, PageRef> entry : CATALOG.entrySet()) {
            String category = entry.getKey();
            PageRef page = entry.getValue();
            boolean categoryMatched = category.toLowerCase(Locale.ROOT).contains(query);
            for (String key : page.keys) {
                int score = scoreOf(key, query);
                if (score < 0 && categoryMatched) score = 2;
                if (score >= 0) results.add(new Result(category, page.pageIndex, key, score));
            }
        }
        // 稳定排序：前缀命中优先，其次是包含命中，最后是仅分类命中
        Collections.sort(results, (a, b) -> Integer.compare(a.score, b.score));
        return results;
    }

    private static int scoreOf(String key, String query) {
        int best = -1;
        for (String name : LangManager.namesOf(key)) {
            String lower = name.toLowerCase(Locale.ROOT);
            if (lower.startsWith(query)) return 0;
            if (lower.contains(query)) best = 1;
        }
        return best;
    }

    /** NewButton 构建模块行时登记，供搜索结果跳转定位。 */
    public static void registerRow(View container, View row, CharSequence text) {
        if (container == null || row == null || text == null) return;
        ROWS.add(new RowRef(container, row, text.toString()));
    }

    /** 在指定模块列表中查找名称匹配的模块行视图。 */
    public static View findRow(View container, String key) {
        if (container == null || key == null) return null;
        List<String> names = LangManager.namesOf(key);
        Iterator<RowRef> iterator = ROWS.iterator();
        while (iterator.hasNext()) {
            RowRef ref = iterator.next();
            View containerView = ref.container.get();
            View rowView = ref.row.get();
            if (containerView == null || rowView == null) {
                iterator.remove();
                continue;
            }
            if (containerView == container && names.contains(ref.text)) {
                return rowView;
            }
        }
        return null;
    }
}
