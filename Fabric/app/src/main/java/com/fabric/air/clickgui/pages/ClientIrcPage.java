package com.fabric.air;

import android.graphics.Canvas;

import java.util.ArrayList;
import java.util.List;

/** Local-only Client IRC presentation. Network transport is deliberately outside this page. */
final class ClientIrcPage {

    enum Action {
        NONE,
        INPUT,
        SEND
    }

    private static final float CHAT_TOP = 181f;
    private static final float CHAT_BOTTOM = 698f;
    private static final float CHAT_HEADER_BOTTOM = 242f;
    private static final float INPUT_TOP = 722f;
    private static final float INPUT_BOTTOM = 792f;
    private static final float INPUT_LEFT = ReferenceMetrics.CONTENT_LEFT;
    private static final float INPUT_RIGHT = 1408f;
    private static final float SEND_LEFT = 1424f;
    private static final float SEND_RIGHT = ReferenceMetrics.CONTENT_RIGHT;
    private static final int MAX_MESSAGES = 24;
    private static final float MESSAGE_MAX_WIDTH = 560f;
    private static final float MESSAGE_HEIGHT = 46f;
    private static final float MESSAGE_GAP = 12f;

    private final List<String> localMessages = new ArrayList<>();
    private String draft = "";

    void open(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.CLIENT_IRC);
    }

    void close(ClickGuiState state) {
        draft = "";
        state.setPage(ClickGuiState.Page.HOME);
    }

    void setDraft(String value) {
        draft = value == null ? "" : value;
    }

    boolean submitDraft() {
        String message = draft.trim();
        if (message.isEmpty()) {
            return false;
        }
        if (localMessages.size() == MAX_MESSAGES) {
            localMessages.remove(0);
        }
        localMessages.add(message);
        draft = "";
        return true;
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        view.drawText(canvas, state.text("Client IRC"), ReferenceMetrics.CONTENT_LEFT, 142f,
                40f, palette.text, true);
        view.fillRoundRect(canvas, 1371f, 109f, ReferenceMetrics.CONTENT_RIGHT, 151f,
                21f, palette.selectedBackground);
        view.drawCenteredText(canvas, state.text("Local-only chat"),
                (1371f + ReferenceMetrics.CONTENT_RIGHT) * 0.5f, 135.5f,
                16f, palette.text, true);

        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, CHAT_TOP,
                ReferenceMetrics.CONTENT_RIGHT, CHAT_BOTTOM, 21f, palette.cardBody);
        view.drawText(canvas, state.text("Local-only chat"), ReferenceMetrics.CONTENT_LEFT + 26f,
                CHAT_TOP + 36f, 22f, palette.text, true);
        view.drawText(canvas, state.text("No clients connected"), ReferenceMetrics.CONTENT_LEFT + 26f,
                CHAT_TOP + 57f, 16f, palette.mutedText, false);
        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT + 24f, CHAT_HEADER_BOTTOM,
                ReferenceMetrics.CONTENT_RIGHT - 24f, CHAT_HEADER_BOTTOM + 1f,
                0f, palette.divider);

        if (localMessages.isEmpty()) {
            drawEmptyState(view, canvas, state, palette);
        } else {
            drawMessages(view, canvas, palette);
        }
        drawComposer(view, canvas, state, palette);
    }

    Action findActionAt(ClickGuiView view, float x, float y) {
        if (view.isHit(x, y, INPUT_LEFT, INPUT_TOP, INPUT_RIGHT, INPUT_BOTTOM)) {
            return Action.INPUT;
        }
        if (view.isHit(x, y, SEND_LEFT, INPUT_TOP, SEND_RIGHT, INPUT_BOTTOM)) {
            return Action.SEND;
        }
        return Action.NONE;
    }

    void showPress(ClickGuiView view, Action action) {
        if (action == Action.INPUT) {
            view.setPress(INPUT_LEFT, INPUT_TOP, INPUT_RIGHT, INPUT_BOTTOM);
        } else if (action == Action.SEND) {
            view.setPress(SEND_LEFT, INPUT_TOP, SEND_RIGHT, INPUT_BOTTOM);
        }
    }

    private void drawEmptyState(ClickGuiView view, Canvas canvas, ClickGuiState state,
                                ThemePalette palette) {
        float centerX = (ReferenceMetrics.CONTENT_LEFT + ReferenceMetrics.CONTENT_RIGHT) * 0.5f;
        view.drawIcon(canvas, GuiIcons.Icon.CHAT, centerX, 397f, 36f, palette.mutedText);
        view.drawCenteredText(canvas, state.text("No messages yet"), centerX, 447f,
                23f, palette.text, true);
        view.drawCenteredText(canvas, state.text("Messages sent here stay on this device."), centerX,
                475f, 18f, palette.mutedText, false);
    }

    private void drawMessages(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        float bottom = CHAT_BOTTOM - 28f;
        for (int index = localMessages.size() - 1; index >= 0; index--) {
            String message = view.ellipsize(localMessages.get(index), MESSAGE_MAX_WIDTH - 42f,
                    19f, false);
            float width = Math.max(112f, Math.min(MESSAGE_MAX_WIDTH,
                    view.measureText(message, 19f, false) + 42f));
            float left = ReferenceMetrics.CONTENT_RIGHT - 28f - width;
            float top = bottom - MESSAGE_HEIGHT;
            if (top < CHAT_HEADER_BOTTOM + 24f) {
                break;
            }
            view.fillRoundRect(canvas, left, top, ReferenceMetrics.CONTENT_RIGHT - 28f, bottom,
                    18f, palette.categorySelected);
            view.drawText(canvas, message, left + 21f, top + 29f, 19f, palette.text, false);
            bottom = top - MESSAGE_GAP;
        }
    }

    private void drawComposer(ClickGuiView view, Canvas canvas, ClickGuiState state,
                              ThemePalette palette) {
        view.fillRoundRect(canvas, INPUT_LEFT, INPUT_TOP, INPUT_RIGHT, INPUT_BOTTOM,
                18f, palette.input);
        String visibleDraft = draft.isEmpty() ? state.text("Type a message") : draft;
        view.drawText(canvas, view.ellipsize(visibleDraft, INPUT_RIGHT - INPUT_LEFT - 46f,
                21f, false), INPUT_LEFT + 23f, INPUT_TOP + 43f, 21f,
                draft.isEmpty() ? palette.mutedText : palette.text, false);
        view.fillRoundRect(canvas, SEND_LEFT, INPUT_TOP, SEND_RIGHT, INPUT_BOTTOM,
                18f, palette.categorySelected);
        view.drawCenteredText(canvas, state.text("Send"), (SEND_LEFT + SEND_RIGHT) * 0.5f,
                INPUT_TOP + 43f, 19f, palette.text, true);
    }
}
