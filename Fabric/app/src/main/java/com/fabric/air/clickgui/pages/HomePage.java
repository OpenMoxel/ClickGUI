package com.fabric.air;

import android.graphics.Canvas;

/** Owns Home-only content and the local-profile summary layout. */
final class HomePage {

    private static final float CLIENT_IRC_ROW_TOP = 431f;
    private static final float CLIENT_IRC_ROW_BOTTOM = CLIENT_IRC_ROW_TOP + 89f;
    private static final float NOW_PLAYING_ROW_TOP = CLIENT_IRC_ROW_BOTTOM + 12f;
    private static final float NOW_PLAYING_ROW_BOTTOM = NOW_PLAYING_ROW_TOP + 89f;

    void open(ClickGuiState state) {
        state.setPage(ClickGuiState.Page.HOME);
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        UserProfile profile = state.getUserProfile();
        view.drawText(canvas, state.text("Home"), ReferenceMetrics.CONTENT_LEFT, 142f, 40f,
                palette.text, true);

        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, 181f,
                ReferenceMetrics.CONTENT_RIGHT, 393f, 21f, palette.cardBody);
        view.fillRoundRect(canvas, 530f, 213f, 655f, 338f, 30f, palette.selectedBackground);
        view.drawAvatar(canvas, 538f, 221f, 647f, 330f, 26f, palette);
        view.drawText(canvas, state.text(profile.getDisplayName()), 687f, 253f, 33f, palette.text, true);
        view.drawText(canvas, state.text("This device / no account connected"), 687f, 282f, 20f,
                palette.mutedText, false);
        drawProfileValue(view, canvas, state.text("Membership level"),
                state.text(profile.getMembershipLevel()), 319f, palette);
        drawProfileValue(view, canvas, state.text("Expiry date"),
                state.text(profile.getMembershipExpiry()), 353f, palette);
        view.fillRoundRect(canvas, 1375f, 222f, 1495f, 263f, 20.5f,
                palette.selectedBackground);
        view.drawText(canvas, state.text("MEMBER"), 1394f, 248.5f, 17f, palette.text, true);

        drawDetailRow(view, canvas, CLIENT_IRC_ROW_TOP, GuiIcons.Icon.CHAT,
                state.text("Client IRC"), state.text("Local-only chat UI · no clients connected"),
                palette);

        MusicPanel panel = state.getMusicPanel();
        MusicPanel.Track track = panel == null ? null : panel.getTrack();
        String subtitle;
        if (track == null) {
            subtitle = state.text("Nothing playing");
        } else {
            String artist = track.getArtist();
            subtitle = artist == null || artist.isEmpty()
                    ? track.getTitle() : track.getTitle() + " · " + artist;
        }
        drawDetailRow(view, canvas, NOW_PLAYING_ROW_TOP, GuiIcons.Icon.MUSIC,
                state.text("Now Playing"), view.ellipsize(subtitle, 880f, 18f, false), palette);
    }

    boolean isClientIrcHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, ReferenceMetrics.CONTENT_LEFT, CLIENT_IRC_ROW_TOP,
                ReferenceMetrics.CONTENT_RIGHT, CLIENT_IRC_ROW_BOTTOM);
    }

    void showClientIrcPress(ClickGuiView view) {
        view.setPress(ReferenceMetrics.CONTENT_LEFT, CLIENT_IRC_ROW_TOP,
                ReferenceMetrics.CONTENT_RIGHT, CLIENT_IRC_ROW_BOTTOM);
    }

    boolean isNowPlayingHit(ClickGuiView view, float x, float y) {
        return view.isHit(x, y, ReferenceMetrics.CONTENT_LEFT, NOW_PLAYING_ROW_TOP,
                ReferenceMetrics.CONTENT_RIGHT, NOW_PLAYING_ROW_BOTTOM);
    }

    void showNowPlayingPress(ClickGuiView view) {
        view.setPress(ReferenceMetrics.CONTENT_LEFT, NOW_PLAYING_ROW_TOP,
                ReferenceMetrics.CONTENT_RIGHT, NOW_PLAYING_ROW_BOTTOM);
    }

    private void drawProfileValue(ClickGuiView view, Canvas canvas, String label, String value,
                                  float baseline, ThemePalette palette) {
        view.drawText(canvas, label, 687f, baseline, 19f, palette.mutedText, false);
        view.drawText(canvas, view.ellipsize(value, 420f, 20f, false), 892f, baseline, 20f,
                palette.text, true);
    }

    private void drawDetailRow(ClickGuiView view, Canvas canvas, float top, GuiIcons.Icon icon,
                               String title, String subtitle, ThemePalette palette) {
        view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT, top,
                ReferenceMetrics.CONTENT_RIGHT, top + 89f, 20f, palette.cardBody);
        view.drawIcon(canvas, icon, 541f, top + 44.5f, 29f, palette.mutedText);
        view.drawText(canvas, title, 570f, top + 43f, 27f, palette.text, true);
        view.drawText(canvas, subtitle, 570f, top + 67f, 18f, palette.mutedText, false);
    }
}
