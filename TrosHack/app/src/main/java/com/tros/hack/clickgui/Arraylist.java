/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.clickgui;

import android.animation.LayoutTransition;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.view.View;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tros.hack.model.CategoryModel;
import com.tros.hack.model.ModeSetting;
import com.tros.hack.model.ModuleModel;
import com.tros.hack.model.NumberSetting;
import com.tros.hack.model.SettingModel;
import com.tros.hack.util.GradientDrawableFactory;
import com.tros.hack.util.UiUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Arraylist extends LinearLayout {
    private static final long ENTER_DURATION_MS = 180L;
    private static final long EXIT_DURATION_MS = 140L;
    private static final long MOVE_DURATION_MS = 180L;
    private final List<CategoryModel> categories;
    private final Map<String, TextView> rows = new LinkedHashMap<>();
    private final Set<String> exitingKeys = new HashSet<>();
    private final float scale;

    /** Keys whose numeric value is shown in the HUD label alongside the module name. */
    private static final Set<String> HUD_DISPLAY_KEYS = new HashSet<>(Arrays.asList(
            "range", "speed", "cps", "distance", "reach", "height", "blocks",
            "radius", "delay", "latency", "damage", "reduction", "zoomLevel",
            "zoom", "scale"
    ));

    public Arraylist(Context context, List<CategoryModel> categories, float scale) {
        super(context);
        this.categories = categories;
        this.scale = scale;
        setTag("clickgui_hud");
        setOrientation(VERTICAL);
        setGravity(Gravity.END);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setLayoutTransition(createLayoutTransition());
        // 初始化时立即刷新一次，保证列表按规则排序
        refresh();
    }

    /**
     * 【外部通知接口】当任意模块的启用/禁用状态发生变化时，外部（如 ClickGuiView
     * 或其他模块管理类）必须调用此方法，以触发 HUD 列表重新排序并刷新显示。
     * refresh() 内部已通过 post 保障主线程执行，因此本方法直接调用 refresh() 即可。
     */
    public void notifyModuleToggled() {
        refresh();
    }

    public void refresh() {
        // 将所有 UI 更新操作通过 post 投递到主线程执行，避免子线程并发修改导致的异常
        post(this::updateRows);
    }

    private void updateRows() {
        List<HudEntry> entries = activeEntries();
        Set<String> activeKeys = new HashSet<>();
        for (HudEntry entry : entries) activeKeys.add(entry.key);

        for (String key : new ArrayList<>(rows.keySet())) {
            if (!activeKeys.contains(key)) animateExit(key);
        }

        for (int index = 0; index < entries.size(); index++) {
            HudEntry entry = entries.get(index);
            TextView row = rows.get(entry.key);
            if (row == null) {
                row = createRow(entry);
                rows.put(entry.key, row);
                placeRow(row, index);
                animateEnter(row);
                continue;
            }
            boolean wasExiting = exitingKeys.remove(entry.key);
            if (!entry.label.contentEquals(row.getText())) row.setText(entry.label);
            placeRow(row, index);
            if (wasExiting) animateEnter(row);
        }
    }

    private List<HudEntry> activeEntries() {
        TextPaint textPaint = createTextPaint();
        List<HudEntry> entries = new ArrayList<>();
        for (CategoryModel category : categories) {
            for (ModuleModel module : category.getModules()) {
                if (!module.isEnabled()) continue;
                String label = label(module);
                entries.add(new HudEntry(module.getKey(), label, textPaint.measureText(label)));
            }
        }
        entries.sort((left, right) -> Float.compare(right.width, left.width));
        return entries;
    }

    private TextView createRow(HudEntry entry) {
        TextView item = new TextView(getContext());
        item.setTag(entry.key);
        item.setText(entry.label);
        item.setTextColor(Color.WHITE);
        item.setTextSize(ClickGuiDimensions.sp(ClickGuiDimensions.HUD_TEXT_SIZE, scale));
        item.setTypeface(UiUtils.font(getContext(), Typeface.NORMAL));
        item.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        item.setPadding(dp(7), 0, dp(5), 0);
        item.setBackground(GradientDrawableFactory.solid(
                0xB09AA0A7, 0, 0, Color.TRANSPARENT));
        item.setLayoutParams(rowLayoutParams());
        return item;
    }

    private TextPaint createTextPaint() {
        TextPaint textPaint = new TextPaint();
        textPaint.setTypeface(UiUtils.font(getContext(), Typeface.NORMAL));
        textPaint.setTextSize(UiUtils.sp(getContext(),
                ClickGuiDimensions.sp(ClickGuiDimensions.HUD_TEXT_SIZE, scale)));
        return textPaint;
    }

    private void placeRow(TextView row, int activeIndex) {
        int targetIndex = childIndexForActiveIndex(activeIndex, row);
        int currentIndex = indexOfChild(row);
        if (currentIndex >= 0 && currentIndex < targetIndex) targetIndex--;
        if (currentIndex == targetIndex) return;
        if (currentIndex >= 0) removeView(row);
        addView(row, Math.min(targetIndex, getChildCount()));
    }

    private int childIndexForActiveIndex(int activeIndex, TextView movingRow) {
        int activeSeen = 0;
        for (int childIndex = 0; childIndex < getChildCount(); childIndex++) {
            View child = getChildAt(childIndex);
            if (child == movingRow) continue;
            Object tag = child.getTag();
            if (tag instanceof String && exitingKeys.contains(tag)) continue;
            if (activeSeen == activeIndex) return childIndex;
            activeSeen++;
        }
        return getChildCount();
    }

    private void animateEnter(TextView row) {
        row.animate().cancel();
        row.setAlpha(0f);
        row.setTranslationX(dp(18));
        row.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(ENTER_DURATION_MS)
                .setInterpolator(new PathInterpolator(0.16f, 1f, 0.3f, 1f))
                .start();
    }

    private void animateExit(String key) {
        if (!exitingKeys.add(key)) return;
        TextView row = rows.get(key);
        if (row == null) return;
        row.animate().cancel();
        row.animate()
                .alpha(0f)
                .translationX(dp(18))
                .setDuration(EXIT_DURATION_MS)
                .setInterpolator(new PathInterpolator(0.4f, 0f, 1f, 1f))
                .withEndAction(() -> {
                    if (!exitingKeys.remove(key)) return;
                    rows.remove(key);
                    removeView(row);
                    row.setAlpha(1f);
                    row.setTranslationX(0f);
                })
                .start();
    }

    private LayoutTransition createLayoutTransition() {
        LayoutTransition transition = new LayoutTransition();
        transition.setAnimator(LayoutTransition.APPEARING, null);
        transition.setAnimator(LayoutTransition.DISAPPEARING, null);
        transition.setDuration(LayoutTransition.CHANGE_APPEARING, MOVE_DURATION_MS);
        transition.setDuration(LayoutTransition.CHANGE_DISAPPEARING, MOVE_DURATION_MS);
        transition.setDuration(LayoutTransition.CHANGING, MOVE_DURATION_MS);
        transition.enableTransitionType(LayoutTransition.CHANGING);
        transition.setAnimateParentHierarchy(false);
        return transition;
    }

    private LayoutParams rowLayoutParams() {
        return new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ClickGuiDimensions.dp(getContext(), ClickGuiDimensions.HUD_ROW_HEIGHT, scale));
    }

    private String label(ModuleModel module) {
        StringBuilder sb = new StringBuilder(module.getName());
        for (SettingModel setting : module.getSettings()) {
            if (!HUD_DISPLAY_KEYS.contains(setting.getKey())) continue;
            if (setting instanceof NumberSetting) {
                sb.append(' ').append(capitalize(setting.getKey()))
                        .append(':').append(((NumberSetting) setting).getDisplayValue());
            } else if (setting instanceof ModeSetting) {
                sb.append(' ').append(capitalize(setting.getKey()))
                        .append(':').append(((ModeSetting) setting).getValue());
            }
        }
        return sb.toString();
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private int dp(float value) {
        return UiUtils.dp(getContext(), value * scale);
    }

    private static class HudEntry {
        final String key;
        final String label;
        final float width;

        HudEntry(String key, String label, float width) {
            this.key = key;
            this.label = label;
            this.width = width;
        }
    }
}
