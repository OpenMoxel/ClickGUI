/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.hud.solar;

/**
 * Measurements from the 564 x 234 recording. Values are reference pixels unless stated otherwise.
 * This is intentionally data-only: motion lives in {@link NotificationMotion} and the Canvas
 * renderer owns drawing.
 */
final class NotificationSpec {
    static final float REFERENCE_SCREEN_WIDTH = 564f;
    static final float REFERENCE_SCREEN_HEIGHT = 234f;

    static final float CARD_WIDTH = 386f;
    static final float CARD_HEIGHT = 84f;
    static final float CARD_RADIUS = 12f;
    static final float RIGHT_MARGIN = 7f;
    static final float BOTTOM_MARGIN = 11f;
    static final float LEFT_SHADOW_SPACE = 20f;
    static final float TOP_SHADOW_SPACE = 16f;
    static final float STACK_GAP = 10f;
    static final float SLIDE_DISTANCE = CARD_WIDTH + RIGHT_MARGIN;

    // Frame measurements: 0.753 s -> 1.337 s entry; 13.522 s -> 13.722 s exit.
    static final float ENTER_DURATION_SECONDS = 0.58f;
    static final float EXIT_DURATION_SECONDS = NotificationItem.EXIT_DURATION_SECONDS;
    static final float PROGRESS_DELAY_SECONDS = ENTER_DURATION_SECONDS;
    static final float PROGRESS_DURATION_SECONDS = 2.00f;
    static final float STACK_RESPONSE_PER_SECOND = 13.5f;

    /**
     * TRANS's card follows the panel presentation, while its layout, motion and status colors
     * remain shared. Stable card backgrounds are deliberately opaque; only lifecycle animation
     * changes their alpha.
     */
    static final Palette DARK_PALETTE = new Palette(
            0xff27232e, 1.00f,
            0xffffffff, 0.15f,
            0xff000000, 0.30f,
            0xfff1ecf4, 0xffd8d1dc, 0xffc8c0cd,
            0xff0f0c14, 0.44f);
    static final Palette LIGHT_PALETTE = new Palette(
            0xffffffff, 1.00f,
            0xffc9d7e9, 0.72f,
            0xff18314f, 0.16f,
            0xff19283c, 0xff53657a, 0xff75879d,
            0xffd9e3f0, 1.00f);
    static final int ENABLED_ACCENT = 0xff42bd85;
    static final int ENABLED_CHIP = 0xffd9ffeb;
    static final int ENABLED_CHIP_TEXT = 0xff408f6b;
    static final int DISABLED_ACCENT = 0xffef5b79;
    static final int DISABLED_CHIP = 0xffffe0e8;
    static final int DISABLED_CHIP_TEXT = 0xffc84f68;

    static final float MAX_VISUAL_SCALE = 1.50f;
    static final float MAX_CARD_WIDTH_FRACTION = 0.70f;
    static final float MAX_CARD_HEIGHT_FRACTION = 0.42f;

    static final class Palette {
        final int cardSurface;
        final float cardSurfaceAlpha;
        final int cardOutline;
        final float cardOutlineAlpha;
        final int shadow;
        final float shadowAlpha;
        final int title;
        final int body;
        final int dots;
        final int track;
        final float trackAlpha;

        Palette(int cardSurface, float cardSurfaceAlpha, int cardOutline, float cardOutlineAlpha,
                int shadow, float shadowAlpha, int title, int body, int dots, int track,
                float trackAlpha) {
            this.cardSurface = cardSurface;
            this.cardSurfaceAlpha = cardSurfaceAlpha;
            this.cardOutline = cardOutline;
            this.cardOutlineAlpha = cardOutlineAlpha;
            this.shadow = shadow;
            this.shadowAlpha = shadowAlpha;
            this.title = title;
            this.body = body;
            this.dots = dots;
            this.track = track;
            this.trackAlpha = trackAlpha;
        }
    }

    private NotificationSpec() {
    }
}
