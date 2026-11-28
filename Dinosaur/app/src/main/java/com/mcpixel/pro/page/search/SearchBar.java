package com.mcpixel.pro.page.search;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Ttext;
import com.mcpixel.pro.library.local;
import com.mcpixel.pro.manager.LangManager;

import java.util.Collections;
import java.util.List;

/**
 * 顶部导航栏与内容区之间的模块搜索框。
 *
 * <p>输入时内容列整体切换为搜索结果列表；点击结果会展开命中的分类、
 * 横向滚动到对应列并高亮模块行。清空输入后恢复原有内容区。</p>
 */
public final class SearchBar {

    private static final String COLOR_FIELD = "#1e1e1e";
    private static final String COLOR_ROW = "#1e1e1e";
    private static final String COLOR_TEXT = "#ffffff";
    private static final String COLOR_SUB = "#8a8a8a";
    private static final String COLOR_HINT = "#666666";
    private static final String COLOR_ACCENT = "#319a8e";
    private static final String COLOR_BADGE = "#15302c";

    private final Context context;
    private final int barWidth;
    private final int barHeight;

    private final TView barHolder;
    private final TView resultsPanel;
    private final LinearLayout resultList;
    private final Ttext resultHeader;
    private final EditText input;
    private final Ttext clearButton;

    private List<ModulePage> pages = Collections.emptyList();
    private View contentHost;
    private View contentScroll;

    private final TextWatcher watcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onQueryChanged(s == null ? "" : s.toString());
        }
    };

    public SearchBar(Context context) {
        this.context = context;
        this.barWidth = Math.min(local.dip2px(200),
                Math.max(local.dip2px(140), local.W() - local.dip2px(64)));
        this.barHeight = local.dip2px(22);

        barHolder = new TView(context).WH(-1, -2).ori(1);
        barHolder.setGravity(Gravity.CENTER_HORIZONTAL);
        barHolder.setPadding(0, local.dip2px(10), 0, 0);

        TView field = new TView(context).WH(barWidth, barHeight)
                .setBgD(COLOR_FIELD, local.dip2px(5), "TB", 0)
                .ori(0).gravity("LC");
        field.setPadding(local.dip2px(7), 0, local.dip2px(2), 0);
        field.setElevation(local.dip2px(2));
        field.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                focusInput();
            }
        });
        barHolder.addView(field);

        SearchIconView icon = new SearchIconView(context);
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(local.dip2px(11), local.dip2px(11));
        iconParams.rightMargin = local.dip2px(5);
        field.addView(icon, iconParams);

        input = new EditText(context);
        input.setBackground(null);
        input.setHint(LangManager.tr("搜索模块"));
        input.setHintTextColor(local.hexColor(COLOR_HINT));
        input.setTextColor(local.hexColor(COLOR_TEXT));
        input.setTextSize(10);
        input.setTypeface(Typeface.DEFAULT);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setPadding(0, 0, 0, 0);
        // 默认不可获取焦点：避免面板一打开就弹出输入法；
        // 点击搜索框时再切换为可聚焦并主动唤起输入法。
        input.setFocusable(false);
        input.setFocusableInTouchMode(false);
        input.addTextChangedListener(watcher);
        input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                focusInput();
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            boolean search = actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (search) {
                List<ModuleSearch.Result> results = ModuleSearch.query(input.getText().toString());
                if (!results.isEmpty()) jumpTo(results.get(0));
                return true;
            }
            return false;
        });
        field.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        clearButton = new Ttext(context).Text("✕").gravity("CC").Size(10).Color(COLOR_SUB);
        clearButton.setLayoutParams(new LinearLayout.LayoutParams(local.dip2px(20), local.dip2px(20)));
        clearButton.setVisibility(View.GONE);
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                input.setText("");
                focusInput();
            }
        });
        field.addView(clearButton);

        // 搜索结果面板：占据内容区剩余高度，默认隐藏
        resultsPanel = new TView(context);
        resultsPanel.setOrientation(LinearLayout.VERTICAL);
        resultsPanel.setGravity(Gravity.CENTER_HORIZONTAL);
        resultsPanel.setPadding(0, local.dip2px(8), 0, 0);
        resultsPanel.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        resultsPanel.setVisibility(View.GONE);

        resultHeader = new Ttext(context).Text("").gravity("LC").Size(9).Color(COLOR_SUB);
        resultHeader.setPadding(local.dip2px(2), 0, 0, 0);
        resultsPanel.addView(resultHeader, new LinearLayout.LayoutParams(barWidth, local.dip2px(22)));

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(barWidth, 0, 1f));
        resultsPanel.addView(scroll);

        resultList = new LinearLayout(context);
        resultList.setOrientation(LinearLayout.VERTICAL);
        resultList.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        scroll.addView(resultList);

        LangManager.getInstance().addLanguageChangeListener(new Runnable() {
            @Override
            public void run() {
                input.setHint(LangManager.tr("搜索模块"));
                if (!input.getText().toString().trim().isEmpty()) {
                    renderResults(ModuleSearch.query(input.getText().toString()));
                }
            }
        });
    }

    /** 搜索栏本体，插入到顶部导航栏与内容区之间。 */
    public View bar() {
        return barHolder;
    }

    /** 搜索结果面板，追加在内容区之后（高度权重 1，默认 GONE）。 */
    public View resultsView() {
        return resultsPanel;
    }

    /** 绑定分类页面与内容容器；同时让内容区按剩余高度布局。 */
    public void bind(List<ModulePage> pages, View contentHost) {
        this.pages = pages == null ? Collections.<ModulePage>emptyList() : pages;
        this.contentHost = contentHost;
        this.contentScroll = contentHost == null ? null : (View) contentHost.getParent();
        if (contentScroll != null) {
            ViewGroup.LayoutParams params = contentScroll.getLayoutParams();
            if (params instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) params;
                lp.height = 0;
                lp.weight = 1f;
                contentScroll.setLayoutParams(lp);
            }
        }
    }

    /** 面板隐藏时收起输入焦点，避免再次打开时自动弹出输入法。 */
    public void resetFocus() {
        input.clearFocus();
        input.setFocusable(false);
        input.setFocusableInTouchMode(false);
        hideKeyboard();
    }

    private void onQueryChanged(String raw) {
        boolean hasText = raw.trim().length() > 0;
        clearButton.setVisibility(hasText ? View.VISIBLE : View.GONE);
        if (!hasText) {
            resultList.removeAllViews();
            showContent();
        } else {
            renderResults(ModuleSearch.query(raw));
            showResults();
        }
    }

    private void showResults() {
        if (contentScroll != null) contentScroll.setVisibility(View.GONE);
        resultsPanel.setVisibility(View.VISIBLE);
    }

    private void showContent() {
        if (contentScroll != null) contentScroll.setVisibility(View.VISIBLE);
        resultsPanel.setVisibility(View.GONE);
    }

    private void renderResults(List<ModuleSearch.Result> results) {
        resultList.removeAllViews();
        resultHeader.setText(LangManager.tr("搜索结果") + " · " + results.size());

        if (results.isEmpty()) {
            Ttext empty = new Ttext(context).Text(LangManager.tr("未找到匹配模块")).gravity("LC")
                    .Size(11).Color(COLOR_SUB);
            empty.setPadding(0, local.dip2px(12), 0, 0);
            resultList.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, local.dip2px(36)));
            return;
        }
        for (ModuleSearch.Result result : results) {
            resultList.addView(createRow(result));
        }
    }

    private View createRow(final ModuleSearch.Result result) {
        TView row = new TView(context).WH(barWidth, local.dip2px(38))
                .setBgD(COLOR_ROW, local.dip2px(4), "TB", 0)
                .ori(0).gravity("LC");
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(barWidth, local.dip2px(38));
        params.bottomMargin = local.dip2px(5);
        row.setLayoutParams(params);
        row.setPadding(local.dip2px(10), 0, local.dip2px(8), 0);

        Ttext badge = new Ttext(context).Text(result.category).gravity("CC").Size(9).Color(COLOR_ACCENT);
        badge.setPadding(local.dip2px(6), local.dip2px(2), local.dip2px(6), local.dip2px(2));
        badge.setBackground(local.roundBGS(local.hexColor(COLOR_BADGE), local.dip2px(2), "TB", 0));
        LinearLayout.LayoutParams badgeParams =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        badgeParams.rightMargin = local.dip2px(8);
        row.addView(badge, badgeParams);

        Ttext name = new Ttext(context).Text(result.displayName()).gravity("LC").Size(11).Color(COLOR_TEXT);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(name, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        Ttext arrow = new Ttext(context).Text("›").gravity("CC").Size(16).Color("#555555");
        row.addView(arrow, new LinearLayout.LayoutParams(local.dip2px(18),
                LinearLayout.LayoutParams.MATCH_PARENT));

        row.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                jumpTo(result);
            }
        });
        return row;
    }

    /** 跳转到命中模块：收起搜索、展开分类、横向滚动并高亮模块行。 */
    private void jumpTo(final ModuleSearch.Result result) {
        ModulePage page = null;
        for (ModulePage candidate : pages) {
            if (candidate.category().equals(result.category)) {
                page = candidate;
                break;
            }
        }
        clearSearch();
        if (page == null) return;

        page.expand();
        final View content = page.content();
        final int pageIndex = result.pageIndex;
        if (contentScroll == null) return;
        contentScroll.post(new Runnable() {
            @Override
            public void run() {
                if (contentHost instanceof ViewGroup) {
                    ViewGroup host = (ViewGroup) contentHost;
                    if (pageIndex >= 0 && pageIndex < host.getChildCount()) {
                        View column = host.getChildAt(pageIndex);
                        if (column != null && contentScroll instanceof HorizontalScrollView) {
                            ((HorizontalScrollView) contentScroll).smoothScrollTo(column.getLeft(), 0);
                        }
                    }
                }
                if (content != null) {
                    View row = ModuleSearch.findRow(content, result.key);
                    if (row != null) highlight(row);
                }
            }
        });
    }

    private void clearSearch() {
        input.setText("");
        input.clearFocus();
        input.setFocusable(false);
        input.setFocusableInTouchMode(false);
        hideKeyboard();
    }

    /** 命中模块行短暂高亮（不改变模块开关状态）。 */
    private void highlight(final View row) {
        final Drawable original = row.getBackground();
        final GradientDrawable accent = local.roundBGS(local.hexColor(COLOR_ACCENT),
                local.dip2px(3), "TB", 0);
        row.setBackground(accent);
        row.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (row.getBackground() == accent) {
                    row.setBackground(original);
                }
            }
        }, 1400);
    }

    private void focusInput() {
        input.setFocusable(true);
        input.setFocusableInTouchMode(true);
        input.requestFocus();
        input.setSelection(input.getText().length());
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideKeyboard() {
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }
}
