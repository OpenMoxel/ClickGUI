package com.mcpixel.pro.ui.clickgui.widget;

import android.graphics.Canvas;

import com.mcpixel.pro.model.Setting;
import com.mcpixel.pro.util.RenderHelper;

/**
 * Abstract base class for all setting widgets in the ClickGUI.
 * Each concrete widget handles rendering and touch interaction for a specific {@link Setting} type.
 */
public abstract class SettingWidget<S extends Setting<?>> {

    protected final S setting;

    private float lastDrawX;
    private float lastDrawY;
    private float lastDrawWidth;

    protected SettingWidget(S setting) {
        this.setting = setting;
    }

    public abstract float getHeight(RenderHelper renderer);

    public abstract void draw(Canvas canvas, RenderHelper renderer, float x, float y,
                              float width, float touchX, float touchY);

    public abstract boolean handleTap(float touchX, float touchY, RenderHelper renderer);

    public boolean handleDrag(float touchX, float touchY, RenderHelper renderer) {
        return false;
    }

    public boolean handleRelease(RenderHelper renderer) {
        return false;
    }

    protected void updateDrawBounds(float x, float y, float width) {
        lastDrawX = x;
        lastDrawY = y;
        lastDrawWidth = width;
    }

    protected float getLastDrawX() {
        return lastDrawX;
    }

    protected float getLastDrawY() {
        return lastDrawY;
    }

    protected float getLastDrawWidth() {
        return lastDrawWidth;
    }

    protected static boolean isInBounds(float px, float py, float x, float y,
                                        float width, float height) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
}
