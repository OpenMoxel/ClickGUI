package com.fabric.air;

import android.graphics.Canvas;
import android.os.SystemClock;

/** Owns the Music route while keeping playback state and commands inside {@link MusicPanel}. */
final class MusicPage {

    private final MusicPanel panel = new MusicPanel();

    boolean open(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.MUSIC);
        panel.onOpened(SystemClock.uptimeMillis());
        return true;
    }

    void close(ClickGuiState state) {
        panel.onHidden();
        state.showMods();
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        panel.draw(view, canvas, palette, now);
    }

    void onOpened(long now) {
        panel.onOpened(now);
    }

    void onHidden() {
        panel.onHidden();
    }

    void onHostDetached() {
        panel.onHostDetached();
    }

    void release() {
        panel.release();
    }

    void onTouchDown(ClickGuiView view, float x, float y, long now) {
        panel.onTouchDown(view, x, y, now);
    }

    void onTouchMove(float x, float y) {
        panel.onTouchMove(x, y);
    }

    boolean onTouchUp(ClickGuiView view, float x, float y, long now) {
        return panel.onTouchUp(view, x, y, now);
    }

    void cancelTouch() {
        panel.cancelTouch();
    }

    boolean isAnimating(long now) {
        return panel.isAnimating(now);
    }

    void onSearchTextChanged(String text) {
        panel.setBrowseQuery(text);
    }

    boolean isBrowseSearchFieldHit(ClickGuiView view, float x, float y) {
        return panel.isBrowseSearchFieldHit(view, x, y);
    }

    boolean closeBrowseIfOpen() {
        // Music is now a persistent home, not a dismissible Browse sheet.
        return false;
    }

    MusicPanel getPanel() {
        return panel;
    }
}
