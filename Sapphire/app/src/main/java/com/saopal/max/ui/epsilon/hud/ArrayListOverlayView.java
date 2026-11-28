/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;

import com.saopal.max.ui.epsilon.gui.render.CanvasUiRenderer;
import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;
import com.saopal.max.ui.epsilon.model.ReferenceSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** reference ModuleList 的 Android 系统悬浮 HUD 端口。 */
public final class ArrayListOverlayView extends View implements ReferenceCatalog.Listener {
    public interface WindowListener {
        void onWindowMetricsChanged(int width, int height, int blurRadius);
    }

    private static final float MIN_BOUNDS = 20.0f;
    private static final float OPEN_ROW_HEIGHT = 18.0f;
    private static final float OPEN_ROW_SPACING = 2.0f;
    private static final float OPEN_NAME_PADDING_START = 3.5f;
    private static final float OPEN_NAME_PADDING_END = 5.0f;
    private static final float OPEN_ICON_GAP = 2.0f;
    private static final float OPEN_INFO_PADDING_START = 2.5f;
    private static final float OPEN_INFO_PADDING_END = 3.5f;

    private final CanvasUiRenderer renderer;
    private final ReferenceCatalog catalog;
    private final Map<ReferenceModule, ToggleFlag> toggleFlags = new IdentityHashMap<>();
    private final float density;
    private WindowListener windowListener;
    private int lastWidth = -1;
    private int lastHeight = -1;
    private int lastBlurRadius = -1;

    public ArrayListOverlayView(Context context) {
        super(context);
        renderer = new CanvasUiRenderer(context);
        catalog = ReferenceCatalog.getShared(context);
        density = context.getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.TRANSPARENT);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setWindowListener(WindowListener listener) {
        windowListener = listener;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        catalog.addListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        catalog.removeListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    public void onCatalogChanged() {
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        ReferenceModule arrayList = catalog.module(ReferenceCatalog.Category.MISC, "ArrayList");
        if (arrayList == null || !arrayList.enabled) {
            publishWindowMetrics(1, 1, 0);
            return;
        }

        float scale = number("Scale", 1.0f);
        boolean open = "Open".equals(text("Style", "Open"));
        float textScale = open
                ? Math.max(0.1f, scale + number("Text Scale Offset", -0.2f))
                : 0.72f * scale;
        List<Row> rows = collectRows(textScale, open);
        Layout layout = open ? layoutOpen(rows, scale) : layoutCompact(rows, scale);

        int blurRadius = open && bool("Background Blur", false)
                ? Math.round(number("Blur Strength", 5.0f) * density) : 0;
        publishWindowMetrics(
                Math.max(1, Math.round(layout.width * density)),
                Math.max(1, Math.round(layout.height * density)), blurRadius);

        canvas.save();
        canvas.scale(density, density);
        if (open) drawOpen(canvas, layout, scale, textScale);
        else drawCompact(canvas, layout, scale, textScale);
        canvas.restore();

        if (!rows.isEmpty() && (bool("Rainbow", true) || hasAnimatingRow(rows))) {
            postInvalidateOnAnimation();
        }
    }

    private List<Row> collectRows(float textScale, boolean open) {
        List<ReferenceModule> modules = catalog.allModules();
        toggleFlags.keySet().retainAll(modules);
        List<Row> rows = new ArrayList<>();
        long now = System.currentTimeMillis();
        boolean showCategory = open && bool("Show Category", false);
        for (ReferenceModule module : modules) {
            if ("ArrayList".equals(module.name) || "Notification".equals(module.name)) {
                continue;
            }
            boolean target = resolveState(module);
            ToggleFlag flag = toggleFlags.computeIfAbsent(module, ignored -> new ToggleFlag(target));
            float progress = flag.update(target, now);
            if (progress <= 0.001f) continue;

            String name = catalog.moduleName(module);
            if (showCategory) name += " [" + catalog.categoryName(module.category) + "]";
            String info = moduleInfo(module);
            float nameWidth = renderer.textWidth(name, textScale);
            float openBracketWidth = info.isEmpty() ? 0.0f : renderer.textWidth(" [", textScale);
            float infoWidth = info.isEmpty() ? 0.0f : renderer.textWidth(info, textScale);
            float closeBracketWidth = info.isEmpty() ? 0.0f : renderer.textWidth("]", textScale);
            float lineWidth = nameWidth + (info.isEmpty()
                    ? 0.0f : openBracketWidth + infoWidth + closeBracketWidth);
            rows.add(new Row(module, name, info, nameWidth, openBracketWidth,
                    infoWidth, lineWidth, progress));
        }

        String sorting = text("Sorting Mode", "LENGTH");
        if ("ALPHABET".equals(sorting)) {
            rows.sort(Comparator.comparing(row ->
                    row.name.toLowerCase(Locale.ROOT)));
        } else if ("CATEGORY".equals(sorting)) {
            rows.sort(Comparator.comparingInt((Row row) -> row.module.category.ordinal())
                    .thenComparing(row -> row.name.toLowerCase(Locale.ROOT)));
        } else {
            rows.sort(Comparator.comparingDouble((Row row) -> -row.lineWidth));
        }
        return rows;
    }

    private Layout layoutCompact(List<Row> rows, float scale) {
        float lineHeight = renderer.textHeight(0.72f * scale) + 2.0f * scale;
        float paddingX = 2.0f * scale;
        float tagWidth = "FRAME".equals(text("Mode", "LEFT_TAG")) ? 0.0f : 2.0f * scale;
        float maxWidth = MIN_BOUNDS;
        float totalHeight = rows.isEmpty() ? MIN_BOUNDS : 0.0f;
        for (Row row : rows) {
            row.rowWidth = row.lineWidth + paddingX * 2.0f + tagWidth;
            maxWidth = Math.max(maxWidth, row.rowWidth);
            totalHeight += lineHeight * row.progress;
        }
        return new Layout(rows, maxWidth, Math.max(totalHeight, MIN_BOUNDS));
    }

    private Layout layoutOpen(List<Row> rows, float scale) {
        float rowHeight = OPEN_ROW_HEIGHT * scale;
        float spacing = OPEN_ROW_SPACING * scale;
        float iconGap = OPEN_ICON_GAP * scale;
        float namePadStart = OPEN_NAME_PADDING_START * scale;
        float namePadEnd = OPEN_NAME_PADDING_END * scale;
        float infoPadStart = OPEN_INFO_PADDING_START * scale;
        float infoPadEnd = OPEN_INFO_PADDING_END * scale;
        boolean showIcon = bool("Show Icon", true);
        float maxWidth = MIN_BOUNDS;
        float totalHeight = rows.isEmpty() ? MIN_BOUNDS : 0.0f;
        boolean first = true;
        for (Row row : rows) {
            row.openInfoBoxWidth = row.info.isEmpty() || !showIcon
                    ? 0.0f : infoPadStart + row.infoWidth + infoPadEnd;
            row.openNameBoxWidth = namePadStart + row.nameWidth + namePadEnd;
            row.rowWidth = row.openNameBoxWidth;
            if (showIcon) {
                row.rowWidth += rowHeight + iconGap;
                if (row.openInfoBoxWidth > 0.0f) row.rowWidth += iconGap + row.openInfoBoxWidth;
            }
            maxWidth = Math.max(maxWidth, row.rowWidth);
            totalHeight += (rowHeight + (first ? 0.0f : spacing)) * row.progress;
            first = false;
        }
        float shadowPad = bool("Drop Shadow", true) ? number("Shadow Blur", 10.0f) : 0.0f;
        return new Layout(rows, maxWidth + shadowPad * 2.0f,
                Math.max(totalHeight, MIN_BOUNDS) + shadowPad * 2.0f);
    }

    private void drawCompact(Canvas canvas, Layout layout, float scale, float textScale) {
        float lineHeight = renderer.textHeight(textScale) + 2.0f * scale;
        float paddingX = 2.0f * scale;
        String mode = text("Mode", "LEFT_TAG");
        float tagWidth = "FRAME".equals(mode) ? 0.0f : 2.0f * scale;
        float y = 0.0f;
        float timedHue = timedHue();
        for (int index = 0; index < layout.rows.size(); index++) {
            Row row = layout.rows.get(index);
            float visibleHeight = lineHeight * row.progress;
            float slideOffset = row.rowWidth * (1.0f - row.progress);
            float x = layout.width - row.rowWidth + slideOffset;
            int accent = bool("Rainbow", true) ? rainbowColor(timedHue, index) : color("Text Color", 0xffd0bcff);
            String mirroredMode = "LEFT_TAG".equals(mode) ? "RIGHT_TAG"
                    : ("RIGHT_TAG".equals(mode) ? "LEFT_TAG" : mode);
            drawCompactRow(canvas, row, x, y, visibleHeight, paddingX, tagWidth,
                    textScale, accent, mirroredMode);
            y += visibleHeight;
        }
    }

    private void drawCompactRow(Canvas canvas, Row row, float x, float y, float height,
                                float paddingX, float tagWidth, float textScale,
                                int accent, String mode) {
        float backgroundX = "LEFT_TAG".equals(mode) ? x + tagWidth : x;
        float backgroundWidth = row.lineWidth + paddingX * 2.0f;
        renderer.rect(canvas, backgroundX, y, backgroundWidth, height,
                withProgress(color("Background Color", 0x910f0f0f), row.progress));
        if ("LEFT_TAG".equals(mode)) {
            renderer.rect(canvas, x, y, tagWidth, height, withProgress(accent, row.progress));
        } else if ("RIGHT_TAG".equals(mode)) {
            renderer.rect(canvas, backgroundX + backgroundWidth, y, tagWidth, height,
                    withProgress(accent, row.progress));
        }
        float textX = backgroundX + paddingX;
        float textY = y + Math.max(0.0f, (height - renderer.textHeight(textScale)) / 2.0f);
        drawCompactLine(canvas, row, textX, textY, textScale,
                withProgress(accent, row.progress));
    }

    private void drawCompactLine(Canvas canvas, Row row, float x, float y,
                                 float textScale, int nameColor) {
        renderer.text(canvas, row.name, x, y, textScale, nameColor);
        if (row.info.isEmpty()) return;
        float cursor = x + row.nameWidth;
        renderer.text(canvas, " [", cursor, y, textScale,
                withProgress(color("Bracket Color", 0xe1a5a5a5), row.progress));
        cursor += row.openBracketWidth;
        renderer.text(canvas, row.info, cursor, y, textScale,
                withProgress(color("Info Color", 0xebffffff), row.progress));
        cursor += row.infoWidth;
        renderer.text(canvas, "]", cursor, y, textScale,
                withProgress(color("Bracket Color", 0xe1a5a5a5), row.progress));
    }

    private void drawOpen(Canvas canvas, Layout layout, float scale, float textScale) {
        float rowHeight = OPEN_ROW_HEIGHT * scale;
        float spacing = OPEN_ROW_SPACING * scale;
        float iconGap = OPEN_ICON_GAP * scale;
        float radius = number("Corner Radius", 4.0f) * scale;
        float y = 0.0f;
        float timedHue = timedHue();
        boolean first = true;
        for (int index = 0; index < layout.rows.size(); index++) {
            Row row = layout.rows.get(index);
            y += (first ? 0.0f : spacing) * row.progress;
            first = false;
            int accent = bool("Rainbow", true) ? rainbowColor(timedHue, index) : color("Text Color", 0xffd0bcff);
            drawOpenRow(canvas, row, layout.width, y, rowHeight, radius,
                    iconGap, textScale, accent);
            y += rowHeight * row.progress;
        }
    }

    private void drawOpenRow(Canvas canvas, Row row, float right, float y, float rowHeight,
                             float radius, float iconGap, float textScale, int accent) {
        float alpha = clamp(row.progress, 0.0f, 1.0f);
        float visibleHeight = rowHeight * alpha;
        float textBoxX;
        if (bool("Show Icon", true)) {
            float iconBoxX = right - rowHeight;
            textBoxX = iconBoxX - iconGap - row.openNameBoxWidth;
            drawOpenBox(canvas, iconBoxX, y, rowHeight, visibleHeight, radius, alpha);
            String icon = row.module.category.icon;
            float iconScale = number("Scale", 1.0f);
            float iconX = iconBoxX + (rowHeight - renderer.iconWidth(icon, iconScale)) / 2.0f;
            float iconY = y + (visibleHeight - renderer.textHeight(iconScale)) / 2.0f;
            renderer.icon(canvas, icon, iconX, iconY, iconScale,
                    withProgress(accent, alpha * 0.82f));
            if (row.openInfoBoxWidth > 0.0f) {
                float infoX = textBoxX - iconGap - row.openInfoBoxWidth;
                drawOpenBox(canvas, infoX, y, row.openInfoBoxWidth, visibleHeight,
                        radius, alpha);
                renderer.text(canvas, row.info,
                        infoX + (row.openInfoBoxWidth - row.infoWidth) / 2.0f,
                        y + (visibleHeight - renderer.textHeight(textScale)) / 2.0f,
                        textScale, withProgress(color("Info Color", 0xebffffff), alpha));
            }
        } else {
            textBoxX = right - row.openNameBoxWidth;
        }
        drawOpenBox(canvas, textBoxX, y, row.openNameBoxWidth, visibleHeight, radius, alpha);
        renderer.text(canvas, row.name,
                textBoxX + (row.openNameBoxWidth - row.nameWidth) / 2.0f,
                y + (visibleHeight - renderer.textHeight(textScale)) / 2.0f,
                textScale, withProgress(accent, alpha));
    }

    private void drawOpenBox(Canvas canvas, float x, float y, float width, float height,
                             float radius, float alpha) {
        if (bool("Drop Shadow", true)) {
            renderer.shadow(canvas, x, y, width, height, radius,
                    number("Shadow Blur", 10.0f),
                    withProgress(color("Shadow Color", 0x6e000000), alpha));
        }
        renderer.roundRect(canvas, x, y, width, height, radius,
                withProgress(color("Background Color", 0x910f0f0f), alpha));
    }

    private boolean resolveState(ReferenceModule module) {
        boolean showHidden = bool("Show Hidden", false);
        boolean bindOnly = bool("Bind Only", false);
        return module.enabled && (showHidden
                || (!module.hidden && (!bindOnly || !"NONE".equals(module.keybind))));
    }

    private String moduleInfo(ReferenceModule module) {
        for (ReferenceSetting setting : module.settings) {
            if (setting.type == ReferenceSetting.Type.ENUM && setting.visible) {
                return catalog.optionName(String.valueOf(setting.value));
            }
        }
        return "";
    }

    private ReferenceSetting setting(String name) {
        return catalog.setting("ArrayList", name);
    }

    private String text(String name, String fallback) {
        ReferenceSetting setting = setting(name);
        return setting == null ? fallback : String.valueOf(setting.value);
    }

    private boolean bool(String name, boolean fallback) {
        ReferenceSetting setting = setting(name);
        return setting == null ? fallback : Boolean.TRUE.equals(setting.value);
    }

    private float number(String name, float fallback) {
        ReferenceSetting setting = setting(name);
        return setting == null ? fallback : ((Number) setting.value).floatValue();
    }

    private int color(String name, int fallback) {
        ReferenceSetting setting = setting(name);
        return setting == null ? fallback : (Integer) setting.value;
    }

    private float timedHue() {
        float lengthMs = Math.max(1.0f, number("Rainbow Length", 10.0f) * 1000.0f);
        return (System.currentTimeMillis() % (long) lengthMs) / lengthMs;
    }

    private int rainbowColor(float timedHue, int index) {
        float hue = timedHue + number("Indexed Hue", .5f) * .05f * index;
        return Color.HSVToColor(new float[] {
                (hue - (float) Math.floor(hue)) * 360.0f,
                number("Saturation", .5f), number("Brightness", 1.0f)
        });
    }

    private static int withProgress(int color, float progress) {
        return Color.argb(Math.round(Color.alpha(color) * clamp(progress, 0.0f, 1.0f)),
                Color.red(color), Color.green(color), Color.blue(color));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private boolean hasAnimatingRow(List<Row> rows) {
        for (Row row : rows) if (row.progress > 0.001f && row.progress < 0.999f) return true;
        return false;
    }

    private void publishWindowMetrics(int width, int height, int blurRadius) {
        if (width == lastWidth && height == lastHeight && blurRadius == lastBlurRadius) return;
        lastWidth = width;
        lastHeight = height;
        lastBlurRadius = blurRadius;
        if (windowListener != null) windowListener.onWindowMetricsChanged(width, height, blurRadius);
    }

    private static final class ToggleFlag {
        boolean target;
        float startProgress;
        float progress;
        long lastChangeMs;

        ToggleFlag(boolean target) {
            this.target = target;
            progress = target ? 1.0f : 0.0f;
            startProgress = progress;
            lastChangeMs = System.currentTimeMillis();
        }

        float update(boolean newTarget, long now) {
            if (target != newTarget) {
                target = newTarget;
                startProgress = progress;
                lastChangeMs = now;
            }
            float delta = clamp((now - lastChangeMs) / 300.0f, 0.0f, 1.0f);
            if (target) {
                float inverse = 1.0f - delta;
                float eased = 1.0f - inverse * inverse * inverse;
                progress = startProgress + (1.0f - startProgress) * eased;
            } else {
                float eased = delta * delta * delta;
                progress = startProgress * (1.0f - eased);
            }
            if (delta >= 1.0f) {
                progress = target ? 1.0f : 0.0f;
                startProgress = progress;
            }
            return progress;
        }
    }

    private static final class Row {
        final ReferenceModule module;
        final String name;
        final String info;
        final float nameWidth;
        final float openBracketWidth;
        final float infoWidth;
        final float lineWidth;
        final float progress;
        float rowWidth;
        float openNameBoxWidth;
        float openInfoBoxWidth;

        Row(ReferenceModule module, String name, String info, float nameWidth,
            float openBracketWidth, float infoWidth, float lineWidth, float progress) {
            this.module = module;
            this.name = name;
            this.info = info;
            this.nameWidth = nameWidth;
            this.openBracketWidth = openBracketWidth;
            this.infoWidth = infoWidth;
            this.lineWidth = lineWidth;
            this.progress = progress;
        }
    }

    private static final class Layout {
        final List<Row> rows;
        final float width;
        final float height;

        Layout(List<Row> rows, float width, float height) {
            this.rows = rows;
            this.width = width;
            this.height = height;
        }
    }
}
