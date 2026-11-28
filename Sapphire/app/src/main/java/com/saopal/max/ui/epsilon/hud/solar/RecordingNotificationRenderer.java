/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.saopal.max.R;
import com.saopal.max.ui.epsilon.model.ReferenceCatalog;
import com.saopal.max.ui.epsilon.model.ReferenceModule;
import com.saopal.max.ui.epsilon.model.ReferenceSetting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Pixel-calibrated renderer for the right-bottom module-toggle HUD seen in the recording. */
final class RecordingNotificationRenderer {
    static final float REFERENCE_SCREEN_WIDTH = NotificationSpec.REFERENCE_SCREEN_WIDTH;
    static final float REFERENCE_SCREEN_HEIGHT = NotificationSpec.REFERENCE_SCREEN_HEIGHT;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private final Typeface textTypeface;
    private final Typeface iconTypeface;
    private final ReferenceCatalog catalog;
    private final Map<Long, Float> stackOffsets = new HashMap<>();
    private final List<NotificationItem> visibleItems = new ArrayList<>();
    private final Set<Long> activeIds = new HashSet<>();
    private final RectF cardBounds = new RectF();
    private final RectF pillBounds = new RectF();
    private final RectF progressBounds = new RectF();

    private boolean hasActiveNotifications;
    private int desiredWidth = 1;
    private int desiredHeight = 1;

    RecordingNotificationRenderer(Context context) {
        catalog = ReferenceCatalog.getShared(context);
        textTypeface = context.getResources().getFont(R.font.epsilon_font);
        iconTypeface = context.getResources().getFont(R.font.epsilon_icons);
        stroke.setStyle(Paint.Style.STROKE);
    }

    /**
     * Keeps the recording-sized card readable without allowing raw physical pixels to inflate it
     * across a high-density overlay window. The remaining viewport caps preserve the recording's
     * compact right-bottom composition in either orientation.
     */
    static float visualScaleForViewport(int widthPixels, int heightPixels, float density) {
        if (widthPixels <= 0 || heightPixels <= 0) return 1f;
        float densityScale = Math.max(1f, Math.min(NotificationSpec.MAX_VISUAL_SCALE, density));
        float widthScale = widthPixels * NotificationSpec.MAX_CARD_WIDTH_FRACTION
                / NotificationSpec.CARD_WIDTH;
        float heightScale = heightPixels * NotificationSpec.MAX_CARD_HEIGHT_FRACTION
                / NotificationSpec.CARD_HEIGHT;
        return Math.max(0.20f, Math.min(densityScale, Math.min(widthScale, heightScale)));
    }

    public void render(Canvas canvas, ReferenceModule feature,
                       List<NotificationItem> notifications, float width, float height,
                       float deltaSeconds, long nowMillis, float visualScale) {
        if (feature == null || !feature.enabled) {
            reset();
            return;
        }

        float scale = Math.max(0.20f, visualScale);
        List<NotificationItem> visible = visibleNotifications(feature, notifications);
        if (visible.isEmpty()) {
            reset();
            return;
        }

        float cardWidth = scale(NotificationSpec.CARD_WIDTH, scale);
        float cardHeight = scale(NotificationSpec.CARD_HEIGHT, scale);
        float rightMargin = scale(NotificationSpec.RIGHT_MARGIN, scale);
        float bottomMargin = scale(NotificationSpec.BOTTOM_MARGIN, scale);
        float gap = scale(NotificationSpec.STACK_GAP, scale);
        updateDesiredSize(visible.size(), cardWidth, cardHeight, rightMargin,
                bottomMargin, gap, scale);
        hasActiveNotifications = true;
        NotificationSpec.Palette palette = activePalette();

        activeIds.clear();
        for (int index = 0; index < visible.size(); index++) {
            NotificationItem item = visible.get(index);
            activeIds.add(item.getId());
            float targetOffset = index * (cardHeight + gap);
            float stackOffset = updateStackOffset(item.getId(), targetOffset, deltaSeconds);
            float elapsedSeconds = item.getTimeShown();
            float horizontalOffset = horizontalOffset(elapsedSeconds, item.getDuration(), scale);
            float x = width - rightMargin - cardWidth + horizontalOffset;
            float y = height - bottomMargin - cardHeight - stackOffset;
            drawNotification(canvas, item, x, y, cardWidth, cardHeight, elapsedSeconds, scale,
                    palette);
        }
        stackOffsets.keySet().retainAll(activeIds);
    }

    public boolean hasActiveNotifications() {
        return hasActiveNotifications;
    }

    public int getDesiredWidth() {
        return desiredWidth;
    }

    public int getDesiredHeight() {
        return desiredHeight;
    }

    private List<NotificationItem> visibleNotifications(ReferenceModule feature,
                                                         List<NotificationItem> notifications) {
        visibleItems.clear();
        for (NotificationItem notification : notifications) {
            if (!notification.isExpired()) {
                visibleItems.add(notification);
            }
        }
        if (!readBool(feature, "limit_notifications", false)) return visibleItems;
        int maximum = Math.max(1, Math.round(readNumber(feature, "max_notifications", 6f)));
        if (visibleItems.size() <= maximum) return visibleItems;
        visibleItems.subList(0, visibleItems.size() - maximum).clear();
        return visibleItems;
    }

    private void updateDesiredSize(int count, float cardWidth, float cardHeight,
                                   float rightMargin, float bottomMargin, float gap,
                                   float scale) {
        desiredWidth = Math.max(1, (int) Math.ceil(cardWidth + rightMargin
                + scale(NotificationSpec.LEFT_SHADOW_SPACE, scale)));
        desiredHeight = Math.max(1, (int) Math.ceil(cardHeight * count
                + gap * Math.max(0, count - 1) + bottomMargin
                + scale(NotificationSpec.TOP_SHADOW_SPACE, scale)));
    }

    private void drawNotification(Canvas canvas, NotificationItem item, float x, float y,
                                  float width, float height, float elapsedSeconds,
                                  float scale, NotificationSpec.Palette palette) {
        boolean enabled = item.isEnabledState();
        int accent = enabled ? NotificationSpec.ENABLED_ACCENT
                : NotificationSpec.DISABLED_ACCENT;
        int chip = enabled ? NotificationSpec.ENABLED_CHIP
                : NotificationSpec.DISABLED_CHIP;
        int chipText = enabled ? NotificationSpec.ENABLED_CHIP_TEXT
                : NotificationSpec.DISABLED_CHIP_TEXT;
        float layerAlpha = NotificationMotion.layerAlpha(elapsedSeconds, item.getDuration());
        float radius = scale(NotificationSpec.CARD_RADIUS, scale);
        cardBounds.set(x, y, x + width, y + height);

        OverlayDrawUtils.drawNotificationOriginalShadowRect(canvas, cardBounds, radius,
                palette.shadow, palette.shadowAlpha * layerAlpha, scale(9f, scale), fill);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(withOpacity(palette.cardSurface, palette.cardSurfaceAlpha * layerAlpha));
        fill.clearShadowLayer();
        canvas.drawRoundRect(cardBounds, radius, radius, fill);
        stroke.setShader(null);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(0.65f, scale(0.75f, scale)));
        stroke.setColor(withOpacity(palette.cardOutline, palette.cardOutlineAlpha * layerAlpha));
        canvas.drawRoundRect(cardBounds, radius, radius, stroke);

        float iconCenterX = x + scale(41f, scale);
        float iconCenterY = y + height * 0.50f + scale(1f, scale);
        drawCategoryIcon(canvas, item.getCategory(), iconCenterX, iconCenterY, palette,
                layerAlpha, scale);
        drawStatusDot(canvas, x + scale(59f, scale), y + scale(22f, scale), accent,
                layerAlpha, scale);

        float textX = x + scale(83f, scale);
        float pillWidth = scale(73f, scale);
        float pillHeight = scale(27f, scale);
        float pillRight = cardBounds.right - scale(43f, scale);
        pillBounds.set(pillRight - pillWidth, y + scale(25f, scale), pillRight,
                y + scale(25f, scale) + pillHeight);
        drawTextRows(canvas, item, textX, y, pillBounds.left - scale(9f, scale), palette,
                layerAlpha, scale);
        drawStatusPill(canvas, enabled ? "Enabled" : "Disabled", pillBounds,
                chip, chipText, layerAlpha, scale);
        drawOverflow(canvas, cardBounds.right - scale(18f, scale), y + height * 0.50f,
                palette, layerAlpha, scale);

        float progressLeft = textX;
        float progressTop = cardBounds.bottom - scale(6f, scale);
        float progressHeight = Math.max(scale(3f, scale), 1f);
        float progressWidth = Math.max(0f, pillBounds.left - progressLeft - scale(9f, scale));
        fill.setColor(withOpacity(palette.track, palette.trackAlpha * layerAlpha));
        progressBounds.set(progressLeft, progressTop,
                progressLeft + progressWidth, progressTop + progressHeight);
        canvas.drawRoundRect(progressBounds,
                progressHeight * 0.5f, progressHeight * 0.5f, fill);
        float remaining = NotificationMotion.progressRemaining(elapsedSeconds);
        if (remaining > 0f) {
            fill.setColor(withOpacity(accent, layerAlpha));
            progressBounds.set(progressLeft, progressTop,
                    progressLeft + progressWidth * remaining, progressTop + progressHeight);
            canvas.drawRoundRect(progressBounds,
                    progressHeight * 0.5f, progressHeight * 0.5f, fill);
        }
    }

    private void drawCategoryIcon(Canvas canvas, ReferenceCatalog.Category category,
                                  float centerX, float centerY,
                                  NotificationSpec.Palette palette,
                                  float layerAlpha, float scale) {
        if (category == null) return;
        icon.setShader(null);
        icon.setStyle(Paint.Style.FILL);
        icon.setColor(withOpacity(palette.title, layerAlpha));
        icon.setTypeface(iconTypeface);
        icon.setTextSize(scale(23f, scale));
        drawCentered(canvas, category.icon, centerX, centerY, icon);
    }

    private void drawStatusDot(Canvas canvas, float centerX, float centerY,
                               int color, float layerAlpha, float scale) {
        fill.setShader(null);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(withOpacity(color, 0.18f * layerAlpha));
        canvas.drawCircle(centerX, centerY, scale(9f, scale), fill);
        fill.setColor(withOpacity(color, layerAlpha));
        canvas.drawCircle(centerX, centerY, scale(5f, scale), fill);
    }

    private void drawTextRows(Canvas canvas, NotificationItem item, float x, float cardTop,
                              float maxRight, NotificationSpec.Palette palette,
                              float layerAlpha, float scale) {
        text.setShader(null);
        text.setStyle(Paint.Style.FILL);
        text.setTypeface(textTypeface);
        text.setTextSize(scale(19f, scale));
        text.setColor(withOpacity(palette.title, layerAlpha));
        String category = item.getCategory() == null ? "" : item.getCategory().label;
        String title = ellipsize(category, Math.max(0f, maxRight - x), text);
        float titleCenterY = cardTop + scale(30f, scale);
        drawVerticalCenter(canvas, title, x, titleCenterY, text);

        text.setTextSize(scale(16f, scale));
        text.setColor(withOpacity(palette.body, layerAlpha));
        String body = ellipsize(item.getStateDescription(), Math.max(0f, maxRight - x), text);
        float bodyCenterY = cardTop + scale(57f, scale);
        drawVerticalCenter(canvas, body, x, bodyCenterY, text);
    }

    private void drawStatusPill(Canvas canvas, String label, RectF bounds,
                                int background, int foreground, float layerAlpha, float scale) {
        fill.setShader(null);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(withOpacity(background, layerAlpha));
        canvas.drawRoundRect(bounds, bounds.height() * 0.5f, bounds.height() * 0.5f, fill);
        text.setShader(null);
        text.setStyle(Paint.Style.FILL);
        text.setTypeface(textTypeface);
        text.setTextSize(scale(14f, scale));
        text.setColor(withOpacity(foreground, layerAlpha));
        drawCentered(canvas, label, bounds.centerX(), bounds.centerY(), text);
    }

    private void drawOverflow(Canvas canvas, float centerX, float centerY,
                              NotificationSpec.Palette palette,
                              float layerAlpha, float scale) {
        fill.setShader(null);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(withOpacity(palette.dots, layerAlpha));
        float radius = Math.max(1f, scale(1.35f, scale));
        float spacing = scale(6f, scale);
        for (int index = -1; index <= 1; index++) {
            canvas.drawCircle(centerX, centerY + index * spacing, radius, fill);
        }
    }

    private float horizontalOffset(float elapsedSeconds, float visibleSeconds, float scale) {
        float progress = NotificationMotion.horizontalProgress(elapsedSeconds, visibleSeconds);
        return scale(NotificationSpec.SLIDE_DISTANCE, scale) * (1f - progress);
    }

    private float updateStackOffset(long id, float target, float deltaSeconds) {
        Float previous = stackOffsets.get(id);
        if (previous == null) {
            stackOffsets.put(id, target);
            return target;
        }
        float value = NotificationMotion.advanceStackOffset(previous, target, deltaSeconds);
        stackOffsets.put(id, value);
        return value;
    }

    private void reset() {
        hasActiveNotifications = false;
        desiredWidth = 1;
        desiredHeight = 1;
        stackOffsets.clear();
    }

    private NotificationSpec.Palette activePalette() {
        ReferenceSetting panelTheme = catalog.settingByKey("Theme", "panel_theme");
        return panelTheme != null && "Light".equals(panelTheme.value)
                ? NotificationSpec.LIGHT_PALETTE : NotificationSpec.DARK_PALETTE;
    }

    private static boolean readBool(ReferenceModule module, String key, boolean fallback) {
        ReferenceSetting setting = findSetting(module, key);
        return setting != null && setting.type == ReferenceSetting.Type.BOOL
                ? Boolean.TRUE.equals(setting.value) : fallback;
    }

    private static float readNumber(ReferenceModule module, String key, float fallback) {
        ReferenceSetting setting = findSetting(module, key);
        return setting != null && setting.value instanceof Number
                ? ((Number) setting.value).floatValue() : fallback;
    }

    private static ReferenceSetting findSetting(ReferenceModule module, String key) {
        if (module == null) return null;
        for (ReferenceSetting setting : module.settings) {
            if (key.equals(setting.key)) return setting;
        }
        return null;
    }

    private static void drawCentered(Canvas canvas, String value, float centerX, float centerY,
                                     Paint paint) {
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = centerY - (metrics.ascent + metrics.descent) * 0.5f;
        canvas.drawText(value, centerX - paint.measureText(value) * 0.5f, baseline, paint);
    }

    private static void drawVerticalCenter(Canvas canvas, String value, float x, float centerY,
                                           Paint paint) {
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = centerY - (metrics.ascent + metrics.descent) * 0.5f;
        canvas.drawText(value, x, baseline, paint);
    }

    private static String ellipsize(String value, float maximumWidth, Paint paint) {
        if (value == null || value.isEmpty() || paint.measureText(value) <= maximumWidth) {
            return value == null ? "" : value;
        }
        String ellipsis = "…";
        float available = Math.max(0f, maximumWidth - paint.measureText(ellipsis));
        int count = paint.breakText(value, true, available, null);
        return value.substring(0, Math.max(0, count)) + ellipsis;
    }

    private static int withOpacity(int color, float alpha) {
        return Color.argb(Math.round(Color.alpha(color) * clamp01(alpha)), Color.red(color),
                Color.green(color), Color.blue(color));
    }

    private static float scale(float value, float factor) {
        return value * factor;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
