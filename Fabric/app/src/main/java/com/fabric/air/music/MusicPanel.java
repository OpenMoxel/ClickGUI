package com.fabric.air;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * Canvas music home. Catalog browsing stays in the upper content area while playback remains in
 * a persistent bottom dock supplied by the playback controller.
 */
public final class MusicPanel {

    public enum RepeatMode {
        OFF,
        ALL,
        ONE
    }

    /** Playback and catalog intents leave the view through this boundary. */
    public interface Listener {
        void onDismissRequested();

        void onPreviousRequested();

        void onPlayPauseRequested(boolean shouldPlay);

        void onNextRequested();

        void onSeekRequested(long positionMs);

        void onFavoriteChanged(boolean favorite);

        void onShuffleChanged(boolean shuffleEnabled);

        void onRepeatModeChanged(RepeatMode repeatMode);

        void onQueueRequested();

        void onQueueItemRequested(Track track);

        void onMoreRequested(Track track);

        void onBrowseRequested();

        void onRefreshRequested();

        void onBrowseQueryChanged(String query);

        void onBrowseTrackRequested(Track track);

        void onPanelVisibilityChanged(boolean visible);
    }

    /** Immutable display state. Artwork URL is retained for controller-owned thumbnail hydration. */
    public static final class Track {

        private final String id;
        private final String title;
        private final String artist;
        private final String sourceLabel;
        private final String artworkUrl;
        private final Bitmap artwork;
        private final long durationMs;

        public Track(String id, String title, String artist, Bitmap artwork, long durationMs) {
            this(id, title, artist, "", "", artwork, durationMs);
        }

        public Track(String id, String title, String artist, String sourceLabel, Bitmap artwork,
                     long durationMs) {
            this(id, title, artist, sourceLabel, "", artwork, durationMs);
        }

        public Track(String id, String title, String artist, String sourceLabel, String artworkUrl,
                     Bitmap artwork, long durationMs) {
            this.id = id == null ? "" : id;
            this.title = isBlank(title) ? "Untitled" : title;
            this.artist = isBlank(artist) ? "Unknown artist" : artist;
            this.sourceLabel = sourceLabel == null ? "" : sourceLabel;
            this.artworkUrl = artworkUrl == null ? "" : artworkUrl;
            this.artwork = artwork;
            this.durationMs = Math.max(0L, durationMs);
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getArtist() {
            return artist;
        }

        public String getSourceLabel() {
            return sourceLabel;
        }

        public String getArtworkUrl() {
            return artworkUrl;
        }

        public Bitmap getArtwork() {
            return artwork;
        }

        public long getDurationMs() {
            return durationMs;
        }

        Track withArtwork(Bitmap bitmap) {
            return new Track(id, title, artist, sourceLabel, artworkUrl, bitmap, durationMs);
        }
    }

    private enum Icon {
        NOTE,
        SEARCH,
        REFRESH,
        PREVIOUS,
        NEXT,
        PLAY,
        PAUSE
    }

    private enum TouchTarget {
        NONE,
        SEARCH,
        REFRESH,
        CARD,
        SEARCH_RESULT,
        RETRY,
        SEEK,
        PREVIOUS,
        PLAY_PAUSE,
        NEXT
    }

    private static final long ENTRY_DURATION_MS = 220L;
    private static final long CONTROL_TRANSITION_MS = 190L;
    private static final long SEEK_RELEASE_DURATION_MS = 160L;
    private static final long ARTWORK_FLOAT_PERIOD_MS = 2200L;
    private static final long REFRESH_SPIN_PERIOD_MS = 850L;

    private static final int CARD_COLUMNS = 3;
    private static final int MAX_VISIBLE_CARDS = 6;
    private static final int HOME_SECTION_COUNT = 4;
    private static final String[] HOME_SECTION_LABELS = {
            "每日推荐", "收藏", "新歌", "本地"
    };
    private static final float HEADER_TOP = ReferenceMetrics.SEARCH_TOP;
    private static final float HEADER_BOTTOM = ReferenceMetrics.SEARCH_BOTTOM;
    private static final float HOME_SECTION_TOP = 180f;
    private static final float HOME_SECTION_HEIGHT = 46f;
    private static final float HOME_SECTION_GAP = 14f;
    private static final float HOME_SECTION_RADIUS = 18f;
    private static final float HOME_SECTION_INDICATOR_HEIGHT = 3f;
    private static final float HOME_SECTION_TEXT_BASELINE_OFFSET = 29f;
    private static final float HOME_TITLE_BASELINE = 261f;
    private static final float HOME_CARDS_TOP = 280f;
    private static final float SEARCH_TITLE_BASELINE = 211f;
    private static final float SEARCH_RESULTS_TOP = 226f;
    private static final float CARD_HEIGHT = 156f;
    private static final float CARD_GAP_X = 22f;
    private static final float CARD_GAP_Y = 20f;
    private static final float CARD_CORNER_RADIUS = 20f;
    private static final float CARD_ARTWORK_SIZE = 114f;
    private static final float CARD_ARTWORK_RADIUS = 17f;
    private static final float SEARCH_ROW_HEIGHT = 66f;
    private static final float SEARCH_ROW_GAP = 8f;
    private static final float DOCK_TOP = 670f;
    private static final float DOCK_CORNER_RADIUS = 20f;
    private static final float DOCK_ARTWORK_SIZE = 108f;
    private static final float DOCK_ARTWORK_RADIUS = 17f;
    private static final float ARTWORK_SHADOW_OFFSET = 5f;
    private static final float ARTWORK_SHADOW_EXPANSION = 4f;
    private static final float PROGRESS_TRACK_HEIGHT = 10f;
    private static final float PROGRESS_THUMB_HALF_WIDTH = 4.5f;
    private static final float PROGRESS_ACTIVE_THUMB_HALF_WIDTH = 5.5f;
    private static final float PROGRESS_THUMB_HALF_HEIGHT = 12f;
    private static final float PROGRESS_ACTIVE_THUMB_HALF_HEIGHT = 14f;
    private static final int PROGRESS_TICK_COUNT = 5;
    private static final float PROGRESS_TICK_RADIUS = 1.8f;
    private static final int PROGRESS_TICK_ALPHA = 115;
    private static final int PROGRESS_INACTIVE_TRACK_ALPHA = 84;
    private static final float PRIMARY_CONTROL_RADIUS = 24f;
    private static final float PRIMARY_PLAY_RADIUS = 33f;
    private static final float PRIMARY_CONTROL_GAP = 88f;
    private static final float PRIMARY_ICON_SIZE = 23f;
    private static final float PRIMARY_PLAY_ICON_SIZE = 25f;
    private static final float TOUCH_SLOP_REFERENCE = 9f;
    private static final float ENTRY_TRANSLATION_Y = 14f;
    private static final float ICON_STROKE_RATIO = 0.125f;

    private final Paint artworkPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path iconPath = new Path();
    private final Rect artworkSource = new Rect();
    private final RectF artworkDestination = new RectF();
    private final Layout layout = new Layout();
    private final ArrayList<Track> queue = new ArrayList<>();
    private final ArrayList<Track> browseTracks = new ArrayList<>();

    private WeakReference<ClickGuiView> hostReference = new WeakReference<>(null);
    private Listener listener;
    private Track track;
    private long positionMs;
    private boolean playing;
    private boolean favorite;
    private boolean shuffleEnabled;
    private RepeatMode repeatMode = RepeatMode.OFF;
    private boolean loading;
    private boolean visible;
    private boolean browseVisible;
    private boolean browseLoading;
    private boolean seeking;
    private long seekPositionMs;
    private long entryStartMs;
    private long playIconTransitionStartMs;
    private boolean playIconFromPlaying;
    private boolean playIconTransitionActive;
    private long seekReleaseStartMs;
    private String browseQuery = "";
    private String browseError = "";
    private String playbackError = "";
    private TouchTarget touchTarget = TouchTarget.NONE;
    private int pressedCardIndex = -1;
    private int pressedSearchResultIndex = -1;
    private float touchDownX;
    private float touchDownY;
    private float lastSearchTouchY;
    private float searchScrollY;
    private boolean tapEligible;
    private boolean searchListDragging;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setTrack(Track track) {
        if (!isSameTrack(this.track, track)) {
            positionMs = 0L;
            seekPositionMs = 0L;
        }
        this.track = track;
        positionMs = clampPosition(positionMs);
        if (track == null) {
            seeking = false;
            seekPositionMs = 0L;
        }
        requestInvalidate();
    }

    public Track getTrack() {
        return track;
    }

    public void setPlaying(boolean playing) {
        if (this.playing == playing) {
            return;
        }
        playIconFromPlaying = this.playing;
        this.playing = playing;
        playIconTransitionStartMs = SystemClock.uptimeMillis();
        playIconTransitionActive = true;
        requestInvalidate();
    }

    public boolean isPlaying() {
        return playing;
    }

    public void setProgress(long positionMs) {
        if (!seeking) {
            this.positionMs = clampPosition(positionMs);
            requestInvalidate();
        }
    }

    public long getProgress() {
        return seeking ? seekPositionMs : positionMs;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setShuffleEnabled(boolean shuffleEnabled) {
        this.shuffleEnabled = shuffleEnabled;
    }

    public boolean isShuffleEnabled() {
        return shuffleEnabled;
    }

    public void setRepeatMode(RepeatMode repeatMode) {
        this.repeatMode = repeatMode == null ? RepeatMode.OFF : repeatMode;
    }

    public RepeatMode getRepeatMode() {
        return repeatMode;
    }

    public void setLoading(boolean loading) {
        if (this.loading != loading) {
            this.loading = loading;
            requestInvalidate();
        }
    }

    public boolean isLoading() {
        return loading;
    }

    public void setQueue(List<Track> tracks) {
        queue.clear();
        if (tracks != null) {
            for (Track item : tracks) {
                if (item != null) {
                    queue.add(item);
                }
            }
        }
    }

    public List<Track> getQueue() {
        return Collections.unmodifiableList(new ArrayList<>(queue));
    }

    /** Compatibility state used to end the native search session after a card is selected. */
    public void setBrowseVisible(boolean visible) {
        browseVisible = visible;
        requestInvalidate();
    }

    public boolean isBrowseVisible() {
        return browseVisible;
    }

    public void setBrowseQuery(String query) {
        String next = query == null ? "" : query.trim();
        if (next.equals(browseQuery)) {
            return;
        }
        browseQuery = next;
        browseVisible = true;
        searchScrollY = 0f;
        if (listener != null) {
            listener.onBrowseQueryChanged(next);
        }
        requestInvalidate();
    }

    public String getBrowseQuery() {
        return browseQuery;
    }

    public void setBrowseTracks(List<Track> tracks) {
        browseTracks.clear();
        searchScrollY = 0f;
        if (tracks != null) {
            for (Track item : tracks) {
                if (item != null) {
                    browseTracks.add(item);
                }
            }
        }
        requestInvalidate();
    }

    /** Publishes a controller-cached thumbnail without coupling drawing to a network source. */
    public void setBrowseArtwork(String trackId, Bitmap artwork) {
        if (isBlank(trackId) || artwork == null || artwork.isRecycled()) {
            return;
        }
        boolean changed = false;
        for (int index = 0; index < browseTracks.size(); index++) {
            Track item = browseTracks.get(index);
            if (trackId.equals(item.getId())) {
                browseTracks.set(index, item.withArtwork(artwork));
                changed = true;
            }
        }
        if (changed) {
            requestInvalidate();
        }
    }

    public void setBrowseLoading(boolean loading) {
        if (browseLoading != loading) {
            browseLoading = loading;
            requestInvalidate();
        }
    }

    public boolean isBrowseLoading() {
        return browseLoading;
    }

    public void setBrowseError(String error) {
        String next = error == null ? "" : error.trim();
        if (!next.equals(browseError)) {
            browseError = next;
            requestInvalidate();
        }
    }

    public void setPlaybackError(String error) {
        String next = error == null ? "" : error.trim();
        if (!next.equals(playbackError)) {
            playbackError = next;
            requestInvalidate();
        }
    }

    public boolean isVisible() {
        return visible;
    }

    boolean isBrowseSearchFieldHit(ClickGuiView view, float x, float y) {
        layout.update();
        return isPointInside(x, y, layout.searchLeft, layout.searchTop,
                layout.searchRight, layout.searchBottom);
    }

    void onOpened(long now) {
        boolean becomingVisible = !visible;
        visible = true;
        if (becomingVisible) {
            entryStartMs = now;
            browseVisible = true;
        }
        if (listener != null) {
            listener.onPanelVisibilityChanged(true);
            if (becomingVisible) {
                listener.onBrowseRequested();
            }
        }
        requestInvalidate();
    }

    void onHidden() {
        boolean wasVisible = visible;
        visible = false;
        browseVisible = false;
        cancelTouch();
        if (wasVisible && listener != null) {
            listener.onPanelVisibilityChanged(false);
        }
    }

    void onHostDetached() {
        hostReference.clear();
        cancelTouch();
    }

    /** Clears UI references only; controller owns its media and networking resources. */
    public void release() {
        listener = null;
        queue.clear();
        browseTracks.clear();
        track = null;
        visible = false;
        browseVisible = false;
        browseLoading = false;
        browseError = "";
        playbackError = "";
        searchScrollY = 0f;
        hostReference.clear();
        cancelTouch();
    }

    void draw(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        rememberHost(view);
        layout.update();
        float entryProgress = entryProgress(now);
        int entryLayer = 0;
        if (entryProgress < 0.999f) {
            entryLayer = canvas.saveLayerAlpha(ReferenceMetrics.CONTENT_LEFT, HEADER_TOP,
                    ReferenceMetrics.CONTENT_RIGHT, ReferenceMetrics.CONTENT_BOTTOM,
                    Math.round(255f * entryProgress));
            canvas.translate(0f, (1f - entryProgress) * ENTRY_TRANSLATION_Y);
        }

        drawHomeHeader(view, canvas, palette, now);
        drawHomeContent(view, canvas, palette);
        drawPlayerDock(view, canvas, palette, now);

        if (entryLayer != 0) {
            canvas.restoreToCount(entryLayer);
        }
    }

    boolean onTouchDown(ClickGuiView view, float x, float y, long now) {
        layout.update();
        touchDownX = x;
        touchDownY = y;
        tapEligible = true;
        pressedCardIndex = -1;
        pressedSearchResultIndex = -1;
        lastSearchTouchY = y;
        searchListDragging = false;
        touchTarget = findTouchTarget(view, x, y);
        if (touchTarget == TouchTarget.SEEK) {
            seeking = true;
            updateSeekPosition(x);
        } else if (touchTarget == TouchTarget.CARD) {
            pressedCardIndex = cardIndexAt(view, x, y);
        } else if (touchTarget == TouchTarget.SEARCH_RESULT) {
            pressedSearchResultIndex = searchResultIndexAt(x, y);
        }
        requestInvalidate();
        return touchTarget != TouchTarget.NONE;
    }

    void onTouchMove(float x, float y) {
        float movement = Math.max(Math.abs(x - touchDownX), Math.abs(y - touchDownY));
        if (movement > TOUCH_SLOP_REFERENCE) {
            tapEligible = false;
        }
        if (seeking) {
            updateSeekPosition(x);
        } else if (touchTarget == TouchTarget.SEARCH_RESULT) {
            if (movement > TOUCH_SLOP_REFERENCE) {
                searchListDragging = true;
            }
            if (searchListDragging) {
                searchScrollY = clampSearchScroll(searchScrollY + lastSearchTouchY - y);
            }
            lastSearchTouchY = y;
        }
        requestInvalidate();
    }

    boolean onTouchUp(ClickGuiView view, float x, float y, long now) {
        TouchTarget target = touchTarget;
        if (target == TouchTarget.SEEK && seeking) {
            positionMs = seekPositionMs;
            seeking = false;
            seekReleaseStartMs = now;
            if (listener != null) {
                listener.onSeekRequested(positionMs);
            }
        } else if (tapEligible && isTargetStillHit(view, target, x, y)) {
            dispatchTap(target);
        }
        touchTarget = TouchTarget.NONE;
        pressedCardIndex = -1;
        pressedSearchResultIndex = -1;
        searchListDragging = false;
        tapEligible = false;
        requestInvalidate();
        return false;
    }

    void cancelTouch() {
        touchTarget = TouchTarget.NONE;
        pressedCardIndex = -1;
        pressedSearchResultIndex = -1;
        searchListDragging = false;
        tapEligible = false;
        seeking = false;
    }

    boolean isAnimating(long now) {
        if (!visible) {
            return false;
        }
        return entryProgress(now) < 0.999f
                || playIconTransitionProgress(now) < 0.999f
                || seekThumbProgress(now) > 0.001f
                || browseLoading
                || (playing && track != null);
    }

    private void drawHomeHeader(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        ClickGuiState state = view.getState();
        view.drawText(canvas, greetingForCurrentTime(state.getLanguage()), layout.greetingLeft,
                layout.greetingBaseline,
                31f, palette.text, true);
        view.drawText(canvas, state.text("嗨，今日为你推荐"), layout.greetingLeft,
                layout.recommendationBaseline, 17f, palette.mutedText, false);

        drawRefreshControl(view, canvas, palette, now);
        int searchSurface = touchTarget == TouchTarget.SEARCH
                ? palette.selectedBackground : palette.input;
        view.fillRoundRect(canvas, layout.searchLeft, layout.searchTop, layout.searchRight,
                layout.searchBottom, (layout.searchBottom - layout.searchTop) * 0.5f, searchSurface);
        drawIcon(canvas, Icon.SEARCH, layout.searchLeft + 27f, layout.searchCenterY, 21f,
                palette.mutedText);
        String query = browseQuery.isEmpty() ? state.text("搜索音乐") : browseQuery;
        view.drawText(canvas, view.ellipsize(query, layout.searchTextWidth, 18f, false),
                layout.searchLeft + 51f, layout.searchTextBaseline, 18f,
                browseQuery.isEmpty() ? palette.mutedText : palette.text, false);
    }

    private void drawRefreshControl(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                    long now) {
        int surface = touchTarget == TouchTarget.REFRESH
                ? palette.selectedBackground : palette.input;
        float radius = (layout.refreshBottom - layout.refreshTop) * 0.5f;
        view.fillRoundRect(canvas, layout.refreshLeft, layout.refreshTop, layout.refreshRight,
                layout.refreshBottom, radius, surface);
        int save = canvas.save();
        if (browseLoading) {
            float rotation = (now % REFRESH_SPIN_PERIOD_MS) * 360f / REFRESH_SPIN_PERIOD_MS;
            canvas.rotate(rotation, layout.refreshCenterX, layout.refreshCenterY);
        }
        drawIcon(canvas, Icon.REFRESH, layout.refreshCenterX, layout.refreshCenterY, 21f,
                browseLoading ? palette.accent : palette.mutedText);
        canvas.restoreToCount(save);
    }

    private void drawHomeContent(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        ClickGuiState state = view.getState();
        boolean searching = isSearchResultsMode();
        if (searching) {
            view.drawText(canvas, state.text("搜索结果"), ReferenceMetrics.CONTENT_LEFT,
                    layout.searchTitleBaseline, 22f, palette.text, true);
        } else {
            drawHomeSections(view, canvas, palette);
            view.drawText(canvas, state.text("推荐歌单"), ReferenceMetrics.CONTENT_LEFT,
                    layout.homeTitleBaseline, 16f, palette.text, true);
        }
        if (searching && !browseLoading && !browseTracks.isEmpty()) {
            String count = state.getLanguage() == ClickGuiState.Language.CHINESE
                    ? browseTracks.size() + " 首" : browseTracks.size() + " tracks";
            float countWidth = view.measureText(count, 14f, false);
            view.drawText(canvas, count, ReferenceMetrics.CONTENT_RIGHT - countWidth,
                    layout.searchTitleBaseline - 2f, 14f, palette.mutedText, false);
        }
        if (browseLoading) {
            if (searching) {
                drawLoadingSearchRows(view, canvas, palette);
            } else {
                drawLoadingCards(view, canvas, palette);
            }
        } else if (!isBlank(browseError)) {
            drawHomeMessage(view, canvas, palette, browseError, true);
        } else if (browseTracks.isEmpty()) {
            String message = state.text(searching ? "没有找到匹配的歌曲" : "正在为你准备今日推荐");
            drawHomeMessage(view, canvas, palette, message, false);
        } else if (searching) {
            drawSearchResults(view, canvas, palette);
        } else {
            int count = Math.min(MAX_VISIBLE_CARDS, browseTracks.size());
            for (int index = 0; index < count; index++) {
                drawMusicCard(view, canvas, palette, index, browseTracks.get(index));
            }
        }
    }

    /** Keeps the homepage shortcuts lightweight until their dedicated sources are connected. */
    private void drawHomeSections(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        for (int index = 0; index < HOME_SECTION_COUNT; index++) {
            float left = layout.homeSectionLeft(index);
            float right = layout.homeSectionRight(index);
            boolean selected = index == 0;
            view.fillRoundRect(canvas, left, layout.homeSectionsTop, right,
                    layout.homeSectionsBottom, HOME_SECTION_RADIUS,
                    selected ? palette.categorySelected : palette.categoryBar);
            if (selected) {
                view.fillRoundRect(canvas, left + 18f, layout.homeSectionsBottom
                        - HOME_SECTION_INDICATOR_HEIGHT - 5f, right - 18f,
                        layout.homeSectionsBottom - 5f, HOME_SECTION_INDICATOR_HEIGHT * 0.5f,
                        palette.categoryIndicator);
            }
            String label = view.getState().text(HOME_SECTION_LABELS[index]);
            view.drawCenteredText(canvas, label, (left + right) * 0.5f,
                    layout.homeSectionsTop + HOME_SECTION_TEXT_BASELINE_OFFSET, 16f,
                    selected ? palette.text : palette.mutedText, selected);
        }
    }

    private void drawLoadingCards(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        for (int index = 0; index < MAX_VISIBLE_CARDS; index++) {
            float left = layout.cardLeft(index);
            float top = layout.cardTop(index);
            float right = left + layout.cardWidth;
            view.fillRoundRect(canvas, left, top, right, top + CARD_HEIGHT, CARD_CORNER_RADIUS,
                    palette.cardBody);
            view.fillRoundRect(canvas, left + 14f, top + 21f,
                    left + 14f + CARD_ARTWORK_SIZE, top + 21f + CARD_ARTWORK_SIZE,
                    CARD_ARTWORK_RADIUS, palette.input);
            float textLeft = left + 14f + CARD_ARTWORK_SIZE + 18f;
            drawLoadingLine(view, canvas, textLeft, top + 51f, right - 26f, palette);
            drawLoadingLine(view, canvas, textLeft, top + 80f, right - 82f, palette);
            drawLoadingLine(view, canvas, textLeft, top + 129f, right - 110f, palette);
        }
    }

    private void drawLoadingSearchRows(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        int visibleRows = Math.min(6, Math.max(1, Math.round((layout.searchResultsBottom
                - layout.searchResultsTop) / (SEARCH_ROW_HEIGHT + SEARCH_ROW_GAP))));
        int clipSave = canvas.save();
        canvas.clipRect(ReferenceMetrics.CONTENT_LEFT, layout.searchResultsTop,
                ReferenceMetrics.CONTENT_RIGHT, layout.searchResultsBottom);
        for (int index = 0; index < visibleRows; index++) {
            float top = layout.searchResultTop(index, 0f);
            float centerY = top + SEARCH_ROW_HEIGHT * 0.5f;
            drawLoadingLine(view, canvas, ReferenceMetrics.CONTENT_LEFT + 58f, centerY - 12f,
                    ReferenceMetrics.CONTENT_RIGHT - 160f, palette);
            drawLoadingLine(view, canvas, ReferenceMetrics.CONTENT_LEFT + 58f, centerY + 12f,
                    ReferenceMetrics.CONTENT_RIGHT - 290f, palette);
            view.fillRoundRect(canvas, ReferenceMetrics.CONTENT_LEFT + 8f,
                    top + SEARCH_ROW_HEIGHT - 1f, ReferenceMetrics.CONTENT_RIGHT,
                    top + SEARCH_ROW_HEIGHT, 0.5f, withAlpha(palette.divider, 112));
        }
        canvas.restoreToCount(clipSave);
    }

    private void drawSearchResults(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        int clipSave = canvas.save();
        canvas.clipRect(ReferenceMetrics.CONTENT_LEFT, layout.searchResultsTop,
                ReferenceMetrics.CONTENT_RIGHT, layout.searchResultsBottom);
        for (int index = 0; index < browseTracks.size(); index++) {
            float top = layout.searchResultTop(index, searchScrollY);
            if (top + SEARCH_ROW_HEIGHT < layout.searchResultsTop
                    || top > layout.searchResultsBottom) {
                continue;
            }
            drawSearchResultRow(view, canvas, palette, index, browseTracks.get(index), top);
        }
        canvas.restoreToCount(clipSave);
    }

    private void drawSearchResultRow(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                     int index, Track item, float top) {
        float left = ReferenceMetrics.CONTENT_LEFT;
        float right = ReferenceMetrics.CONTENT_RIGHT;
        boolean current = isCurrentTrack(item);
        boolean pressed = touchTarget == TouchTarget.SEARCH_RESULT
                && pressedSearchResultIndex == index;
        if (current || pressed) {
            view.fillRoundRect(canvas, left, top, right, top + SEARCH_ROW_HEIGHT, 14f,
                    pressed ? palette.input : withAlpha(palette.selectedBackground, 126));
        }

        float iconCenterX = left + 27f;
        float iconCenterY = top + SEARCH_ROW_HEIGHT * 0.5f;
        if (current && playing) {
            drawPlayingBars(canvas, iconCenterX, iconCenterY, 18f, palette.accent);
        } else {
            drawIcon(canvas, Icon.PLAY, iconCenterX, iconCenterY, 17f,
                    current ? palette.accent : palette.mutedText);
        }

        String duration = item.getDurationMs() > 0L ? formatTime(item.getDurationMs()) : "--:--";
        float durationWidth = view.measureText(duration, 13f, false);
        float textLeft = left + 58f;
        float textRight = right - durationWidth - 8f;
        view.drawText(canvas, view.ellipsize(item.getTitle(), textRight - textLeft, 17f, true),
                textLeft, top + 27f, 17f, current ? palette.accent : palette.text, true);
        view.drawText(canvas, view.ellipsize(item.getArtist(), textRight - textLeft, 14f, false),
                textLeft, top + 49f, 14f, palette.mutedText, false);
        view.drawText(canvas, duration, right - durationWidth - 8f, top + 43f, 13f,
                palette.mutedText, false);
        view.fillRoundRect(canvas, left + 8f, top + SEARCH_ROW_HEIGHT - 1f, right,
                top + SEARCH_ROW_HEIGHT, 0.5f, withAlpha(palette.divider, 112));
    }

    private void drawHomeMessage(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                 String message, boolean showRetry) {
        float centerX = (ReferenceMetrics.CONTENT_LEFT + ReferenceMetrics.CONTENT_RIGHT) * 0.5f;
        float centerY = isSearchResultsMode()
                ? (layout.searchResultsTop + layout.searchResultsBottom) * 0.5f
                : layout.cardsTop + 146f;
        drawIcon(canvas, Icon.NOTE, centerX, centerY - 24f, 38f, palette.mutedText);
        view.drawCenteredText(canvas, view.ellipsize(message, 560f, 17f, false), centerX,
                centerY + 20f, 17f, palette.mutedText, false);
        if (showRetry) {
            view.fillRoundRect(canvas, layout.retryLeft, layout.retryTop, layout.retryRight,
                    layout.retryBottom, (layout.retryBottom - layout.retryTop) * 0.5f,
                    palette.accent);
            view.drawCenteredText(canvas, view.getState().text("重试"),
                    (layout.retryLeft + layout.retryRight) * 0.5f,
                    layout.retryTop + 32f, 16f, palette.controlThumb, true);
        }
    }

    private void drawMusicCard(ClickGuiView view, Canvas canvas, ThemePalette palette, int index,
                               Track item) {
        float left = layout.cardLeft(index);
        float top = layout.cardTop(index);
        float right = left + layout.cardWidth;
        boolean current = isCurrentTrack(item);
        boolean pressed = touchTarget == TouchTarget.CARD && pressedCardIndex == index;
        view.fillRoundRect(canvas, left, top, right, top + CARD_HEIGHT, CARD_CORNER_RADIUS,
                pressed ? palette.input : palette.cardBody);

        float artworkLeft = left + 14f;
        float artworkTop = top + 21f;
        drawCardArtwork(view, canvas, palette, item, artworkLeft, artworkTop);

        float textLeft = artworkLeft + CARD_ARTWORK_SIZE + 18f;
        float textWidth = right - textLeft - 22f;
        int titleColor = current ? palette.accent : palette.text;
        view.drawText(canvas, view.ellipsize(item.getTitle(), textWidth, 18f, true), textLeft,
                top + 53f, 18f, titleColor, true);
        view.drawText(canvas, view.ellipsize(item.getArtist(), textWidth, 15f, false), textLeft,
                top + 80f, 15f, palette.mutedText, false);
        String duration = item.getDurationMs() > 0L ? formatTime(item.getDurationMs()) : "--:--";
        view.drawText(canvas, duration, textLeft, top + 130f, 13f, palette.mutedText, false);
        if (current && playing) {
            drawPlayingBars(canvas, right - 29f, top + 125f, 19f, palette.accent);
        } else {
            drawIcon(canvas, Icon.PLAY, right - 29f, top + 125f, 18f,
                    current ? palette.accent : palette.mutedText);
        }
    }

    private void drawCardArtwork(ClickGuiView view, Canvas canvas, ThemePalette palette, Track item,
                                 float left, float top) {
        float right = left + CARD_ARTWORK_SIZE;
        float bottom = top + CARD_ARTWORK_SIZE;
        Bitmap artwork = item.getArtwork();
        if (artwork != null && !artwork.isRecycled()) {
            drawArtworkBitmap(view, canvas, artwork, left, top, right, bottom, CARD_ARTWORK_RADIUS);
            return;
        }
        view.fillRoundRect(canvas, left, top, right, bottom, CARD_ARTWORK_RADIUS,
                isCurrentTrack(item) ? withAlpha(palette.accent, 106) : palette.input);
        view.fillRoundRect(canvas, left + 20f, top + 20f, right - 20f, bottom - 20f, 14f,
                withAlpha(palette.selectedBackground, 96));
        drawIcon(canvas, Icon.NOTE, (left + right) * 0.5f, (top + bottom) * 0.5f, 38f,
                isCurrentTrack(item) ? palette.accent : palette.mutedText);
    }

    private void drawPlayerDock(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        ClickGuiState state = view.getState();
        view.fillRoundRect(canvas, layout.dockLeft, layout.dockTop, layout.dockRight,
                layout.dockBottom, DOCK_CORNER_RADIUS, palette.sidebar);
        view.fillRoundRect(canvas, layout.dockLeft + 20f, layout.dockTop,
                layout.dockRight - 20f, layout.dockTop + 1f, 0f, palette.divider);

        boolean enabled = track != null && !loading;
        drawDockArtwork(view, canvas, palette, now);
        String title = track == null ? state.text("未选择歌曲")
                : loading ? state.text("正在加载歌曲") : track.getTitle();
        String artist = track == null ? state.text("从上方推荐中选择一首开始播放")
                : loading ? state.text("正在准备播放") : track.getArtist();
        view.drawText(canvas, view.ellipsize(title, layout.dockTextWidth, 21f, true),
                layout.dockTextLeft, layout.dockTitleBaseline, 21f, palette.text, true);
        view.drawText(canvas, view.ellipsize(artist, layout.dockTextWidth, 15f, false),
                layout.dockTextLeft, layout.dockArtistBaseline, 15f, palette.mutedText, false);
        if (!isBlank(playbackError)) {
            view.drawText(canvas, view.ellipsize(playbackError, layout.dockTextWidth, 12f, false),
                    layout.dockTextLeft, layout.dockStatusBaseline, 12f, palette.mutedText, false);
        } else if (track != null && !isBlank(track.getSourceLabel())) {
            view.drawText(canvas, view.ellipsize(track.getSourceLabel(), layout.dockTextWidth, 12f,
                    false), layout.dockTextLeft, layout.dockStatusBaseline, 12f,
                    palette.mutedText, false);
        }

        drawDockSectionDivider(view, canvas, palette);
        drawProgress(view, canvas, palette, enabled, now);
        drawPrimaryControls(view, canvas, palette, enabled, now);
    }

    /** Keeps song metadata visually separate from the persistent playback controls. */
    private void drawDockSectionDivider(ClickGuiView view, Canvas canvas, ThemePalette palette) {
        view.fillRoundRect(canvas, layout.dockSectionDividerX - 0.5f,
                layout.dockSectionDividerTop, layout.dockSectionDividerX + 0.5f,
                layout.dockSectionDividerBottom, 0.5f, withAlpha(palette.divider, 154));
    }

    private void drawDockArtwork(ClickGuiView view, Canvas canvas, ThemePalette palette, long now) {
        float centerX = (layout.dockArtworkLeft + layout.dockArtworkRight) * 0.5f;
        float centerY = (layout.dockArtworkTop + layout.dockArtworkBottom) * 0.5f;
        int save = canvas.save();
        float scale = artworkScale(now);
        canvas.scale(scale, scale, centerX, centerY);
        view.fillRoundRect(canvas, layout.dockArtworkLeft - ARTWORK_SHADOW_EXPANSION,
                layout.dockArtworkTop + ARTWORK_SHADOW_OFFSET,
                layout.dockArtworkRight + ARTWORK_SHADOW_EXPANSION,
                layout.dockArtworkBottom + ARTWORK_SHADOW_OFFSET + ARTWORK_SHADOW_EXPANSION,
                DOCK_ARTWORK_RADIUS + ARTWORK_SHADOW_EXPANSION, withAlpha(palette.panelShadow, 42));
        Bitmap artwork = track == null ? null : track.getArtwork();
        if (!loading && artwork != null && !artwork.isRecycled()) {
            drawArtworkBitmap(view, canvas, artwork, layout.dockArtworkLeft, layout.dockArtworkTop,
                    layout.dockArtworkRight, layout.dockArtworkBottom, DOCK_ARTWORK_RADIUS);
        } else {
            view.fillRoundRect(canvas, layout.dockArtworkLeft, layout.dockArtworkTop,
                    layout.dockArtworkRight, layout.dockArtworkBottom, DOCK_ARTWORK_RADIUS,
                    palette.input);
            view.fillRoundRect(canvas, layout.dockArtworkLeft + 22f, layout.dockArtworkTop + 22f,
                    layout.dockArtworkRight - 22f, layout.dockArtworkBottom - 22f, 15f,
                    withAlpha(palette.selectedBackground, 96));
            drawIcon(canvas, Icon.NOTE, centerX, centerY, 35f, palette.accent);
        }
        canvas.restoreToCount(save);
    }

    private void drawProgress(ClickGuiView view, Canvas canvas, ThemePalette palette,
                              boolean enabled, long now) {
        boolean hasDuration = track != null && track.getDurationMs() > 0L;
        float trackTop = layout.progressCenterY - PROGRESS_TRACK_HEIGHT * 0.5f;
        float trackBottom = layout.progressCenterY + PROGRESS_TRACK_HEIGHT * 0.5f;
        float trackRadius = PROGRESS_TRACK_HEIGHT * 0.5f;
        int inactive = enabled ? withAlpha(palette.accent, PROGRESS_INACTIVE_TRACK_ALPHA)
                : withAlpha(palette.mutedText, 96);
        int active = enabled ? palette.accent : withAlpha(palette.mutedText, 116);
        view.fillRoundRect(canvas, layout.progressTrackLeft, trackTop,
                layout.progressTrackRight, trackBottom, trackRadius, inactive);
        float fraction = progressFraction();
        float activeRight = layout.progressTrackLeft
                + (layout.progressTrackRight - layout.progressTrackLeft) * fraction;
        if (activeRight > layout.progressTrackLeft) {
            view.fillRoundRect(canvas, layout.progressTrackLeft, trackTop,
                    activeRight, trackBottom, trackRadius, active);
        }
        Paint paint = view.getFillPaint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(palette.text, PROGRESS_TICK_ALPHA));
        float trackSpan = layout.progressTrackRight - layout.progressTrackLeft;
        for (int index = 1; index <= PROGRESS_TICK_COUNT; index++) {
            float tickX = layout.progressTrackLeft + trackSpan * index / (PROGRESS_TICK_COUNT + 1);
            canvas.drawCircle(tickX, layout.progressCenterY, PROGRESS_TICK_RADIUS, paint);
        }
        if (enabled) {
            float thumbProgress = seekThumbProgress(now);
            float halfWidth = PROGRESS_THUMB_HALF_WIDTH
                    + (PROGRESS_ACTIVE_THUMB_HALF_WIDTH - PROGRESS_THUMB_HALF_WIDTH) * thumbProgress;
            float halfHeight = PROGRESS_THUMB_HALF_HEIGHT
                    + (PROGRESS_ACTIVE_THUMB_HALF_HEIGHT - PROGRESS_THUMB_HALF_HEIGHT) * thumbProgress;
            paint.setColor(palette.controlThumb);
            canvas.drawRoundRect(activeRight - halfWidth, layout.progressCenterY - halfHeight,
                    activeRight + halfWidth, layout.progressCenterY + halfHeight,
                    halfWidth, halfWidth, paint);
        }
        String current = hasDuration ? formatTime(getProgress()) : "--:--";
        String total = hasDuration ? formatTime(track.getDurationMs()) : "--:--";
        view.drawText(canvas, current, layout.progressTimeLeft, layout.progressTimeBaseline,
                15f, palette.mutedText, false);
        float totalWidth = view.measureText(total, 15f, false);
        view.drawText(canvas, total, layout.progressTimeRight - totalWidth,
                layout.progressTimeBaseline, 15f, palette.mutedText, false);
    }

    private void drawPrimaryControls(ClickGuiView view, Canvas canvas, ThemePalette palette,
                                     boolean enabled, long now) {
        drawPrimaryControl(view, canvas, Icon.PREVIOUS, layout.previousCenterX,
                layout.primaryCenterY, PRIMARY_CONTROL_RADIUS, PRIMARY_ICON_SIZE, palette, enabled,
                touchTarget == TouchTarget.PREVIOUS, 1f);
        float playScale = 1f + 0.05f * controlPulse(now);
        drawPrimaryControl(view, canvas, Icon.PLAY, layout.playCenterX, layout.primaryCenterY,
                PRIMARY_PLAY_RADIUS, PRIMARY_PLAY_ICON_SIZE, palette, enabled,
                touchTarget == TouchTarget.PLAY_PAUSE, playScale);
        drawPlayPauseIcon(canvas, layout.playCenterX, layout.primaryCenterY, PRIMARY_PLAY_ICON_SIZE,
                enabled ? palette.controlThumb : withAlpha(palette.mutedText, 110), now);
        drawPrimaryControl(view, canvas, Icon.NEXT, layout.nextCenterX, layout.primaryCenterY,
                PRIMARY_CONTROL_RADIUS, PRIMARY_ICON_SIZE, palette, enabled,
                touchTarget == TouchTarget.NEXT, 1f);
    }

    private void drawPrimaryControl(ClickGuiView view, Canvas canvas, Icon icon, float centerX,
                                    float centerY, float radius, float iconSize,
                                    ThemePalette palette, boolean enabled, boolean pressed,
                                    float scale) {
        int save = canvas.save();
        canvas.scale(scale, scale, centerX, centerY);
        boolean emphasized = icon == Icon.PLAY;
        int surface = emphasized ? palette.accent : palette.input;
        if (pressed) {
            surface = emphasized ? palette.controlTrack : palette.selectedBackground;
        }
        if (emphasized) {
            view.fillRoundRect(canvas, centerX - radius - 3f, centerY - radius + 4f,
                    centerX + radius + 3f, centerY + radius + 7f, radius + 3f,
                    withAlpha(palette.panelShadow, 38));
        }
        view.fillRoundRect(canvas, centerX - radius, centerY - radius, centerX + radius,
                centerY + radius, radius, surface);
        if (icon != Icon.PLAY) {
            drawIcon(canvas, icon, centerX, centerY, iconSize,
                    enabled ? palette.text : withAlpha(palette.mutedText, 110));
        }
        canvas.restoreToCount(save);
    }

    private void drawPlayPauseIcon(Canvas canvas, float centerX, float centerY, float size,
                                   int color, long now) {
        float transition = playIconTransitionProgress(now);
        if (transition < 0.999f) {
            drawScaledIcon(canvas, playIconFromPlaying ? Icon.PAUSE : Icon.PLAY, centerX, centerY,
                    size, withAlpha(color, Math.round(255f * (1f - transition))),
                    1f - 0.13f * transition);
            drawScaledIcon(canvas, playing ? Icon.PAUSE : Icon.PLAY, centerX, centerY, size,
                    withAlpha(color, Math.round(255f * transition)), 0.87f + 0.13f * transition);
        } else {
            drawIcon(canvas, playing ? Icon.PAUSE : Icon.PLAY, centerX, centerY, size, color);
        }
    }

    private void drawArtworkBitmap(ClickGuiView view, Canvas canvas, Bitmap bitmap, float left,
                                   float top, float right, float bottom, float radius) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        float sourceSize = Math.min(width, height);
        artworkSource.set(Math.round((width - sourceSize) * 0.5f),
                Math.round((height - sourceSize) * 0.5f),
                Math.round((width + sourceSize) * 0.5f),
                Math.round((height + sourceSize) * 0.5f));
        artworkDestination.set(left, top, right, bottom);
        int clipSave = canvas.save();
        view.clipRoundRect(canvas, left, top, right, bottom, radius);
        canvas.drawBitmap(bitmap, artworkSource, artworkDestination, artworkPaint);
        canvas.restoreToCount(clipSave);
    }

    private void drawLoadingLine(ClickGuiView view, Canvas canvas, float left, float centerY,
                                 float right, ThemePalette palette) {
        view.fillRoundRect(canvas, left, centerY - 3f, right, centerY + 3f, 3f,
                withAlpha(palette.divider, 180));
    }

    private void drawScaledIcon(Canvas canvas, Icon icon, float centerX, float centerY,
                                float size, int color, float scale) {
        int save = canvas.save();
        canvas.scale(scale, scale, centerX, centerY);
        drawIcon(canvas, icon, centerX, centerY, size, color);
        canvas.restoreToCount(save);
    }

    private void drawIcon(Canvas canvas, Icon icon, float centerX, float centerY,
                          float size, int color) {
        float half = size * 0.5f;
        iconPaint.setColor(color);
        iconPaint.setStrokeWidth(Math.max(2.2f, size * ICON_STROKE_RATIO));
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeJoin(Paint.Join.ROUND);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPath.reset();
        switch (icon) {
            case PLAY:
                iconPaint.setStyle(Paint.Style.FILL);
                iconPath.moveTo(centerX - half * 0.30f, centerY - half * 0.62f);
                iconPath.lineTo(centerX + half * 0.68f, centerY);
                iconPath.lineTo(centerX - half * 0.30f, centerY + half * 0.62f);
                iconPath.close();
                canvas.drawPath(iconPath, iconPaint);
                break;
            case PAUSE:
                iconPaint.setStyle(Paint.Style.FILL);
                float barWidth = size * 0.20f;
                float barHeight = size * 0.66f;
                canvas.drawRoundRect(centerX - size * 0.31f, centerY - barHeight * 0.5f,
                        centerX - size * 0.31f + barWidth, centerY + barHeight * 0.5f,
                        barWidth * 0.5f, barWidth * 0.5f, iconPaint);
                canvas.drawRoundRect(centerX + size * 0.11f, centerY - barHeight * 0.5f,
                        centerX + size * 0.11f + barWidth, centerY + barHeight * 0.5f,
                        barWidth * 0.5f, barWidth * 0.5f, iconPaint);
                break;
            case PREVIOUS:
                drawSkipIcon(canvas, centerX, centerY, size, true);
                break;
            case NEXT:
                drawSkipIcon(canvas, centerX, centerY, size, false);
                break;
            case NOTE:
                drawNoteIcon(canvas, centerX, centerY, size);
                break;
            case SEARCH:
                drawSearchIcon(canvas, centerX, centerY, size);
                break;
            case REFRESH:
                drawRefreshIcon(canvas, centerX, centerY, size);
                break;
            default:
                break;
        }
    }

    private void drawSkipIcon(Canvas canvas, float centerX, float centerY, float size,
                              boolean previous) {
        float half = size * 0.5f;
        iconPaint.setStyle(Paint.Style.FILL);
        float direction = previous ? -1f : 1f;
        iconPath.reset();
        iconPath.moveTo(centerX - direction * half * 0.16f, centerY - half * 0.63f);
        iconPath.lineTo(centerX + direction * half * 0.70f, centerY);
        iconPath.lineTo(centerX - direction * half * 0.16f, centerY + half * 0.63f);
        iconPath.close();
        canvas.drawPath(iconPath, iconPaint);
        iconPath.reset();
        iconPath.moveTo(centerX - direction * half * 0.76f, centerY - half * 0.63f);
        iconPath.lineTo(centerX + direction * half * 0.10f, centerY);
        iconPath.lineTo(centerX - direction * half * 0.76f, centerY + half * 0.63f);
        iconPath.close();
        canvas.drawPath(iconPath, iconPaint);
        float lineX = centerX - direction * half * 0.88f;
        canvas.drawRect(lineX - 1.4f, centerY - half * 0.66f, lineX + 1.4f,
                centerY + half * 0.66f, iconPaint);
    }

    private void drawNoteIcon(Canvas canvas, float centerX, float centerY, float size) {
        float half = size * 0.5f;
        iconPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(centerX - half * 0.32f, centerY + half * 0.39f, size * 0.16f, iconPaint);
        canvas.drawCircle(centerX + half * 0.38f, centerY + half * 0.17f, size * 0.16f, iconPaint);
        iconPaint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(centerX - half * 0.17f, centerY + half * 0.34f,
                centerX - half * 0.17f, centerY - half * 0.66f, iconPaint);
        canvas.drawLine(centerX + half * 0.54f, centerY + half * 0.12f,
                centerX + half * 0.54f, centerY - half * 0.86f, iconPaint);
        canvas.drawLine(centerX - half * 0.17f, centerY - half * 0.66f,
                centerX + half * 0.54f, centerY - half * 0.86f, iconPaint);
    }

    private void drawSearchIcon(Canvas canvas, float centerX, float centerY, float size) {
        float radius = size * 0.30f;
        float circleX = centerX - size * 0.09f;
        float circleY = centerY - size * 0.09f;
        iconPaint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(circleX, circleY, radius, iconPaint);
        canvas.drawLine(circleX + radius * 0.70f, circleY + radius * 0.70f,
                centerX + size * 0.37f, centerY + size * 0.37f, iconPaint);
    }

    private void drawRefreshIcon(Canvas canvas, float centerX, float centerY, float size) {
        float radius = size * 0.31f;
        iconPaint.setStyle(Paint.Style.STROKE);
        canvas.drawArc(centerX - radius, centerY - radius, centerX + radius, centerY + radius,
                -48f, 284f, false, iconPaint);
        iconPaint.setStyle(Paint.Style.FILL);
        iconPath.reset();
        iconPath.moveTo(centerX + radius * 1.10f, centerY - radius * 0.76f);
        iconPath.lineTo(centerX + radius * 1.10f, centerY - radius * 0.06f);
        iconPath.lineTo(centerX + radius * 0.45f, centerY - radius * 0.38f);
        iconPath.close();
        canvas.drawPath(iconPath, iconPaint);
    }

    private void drawPlayingBars(Canvas canvas, float centerX, float centerY, float size, int color) {
        iconPaint.setColor(color);
        iconPaint.setStyle(Paint.Style.FILL);
        float barWidth = size * 0.15f;
        float gap = size * 0.12f;
        float left = centerX - (barWidth * 1.5f + gap);
        float phase = (SystemClock.uptimeMillis() % 720L) / 720f;
        for (int index = 0; index < 3; index++) {
            float wave = 0.42f + 0.52f * (float) Math.abs(Math.sin((phase + index * 0.17f) * Math.PI));
            float height = size * wave;
            float barLeft = left + index * (barWidth + gap);
            canvas.drawRoundRect(barLeft, centerY - height * 0.5f, barLeft + barWidth,
                    centerY + height * 0.5f, barWidth * 0.5f, barWidth * 0.5f, iconPaint);
        }
    }

    private TouchTarget findTouchTarget(ClickGuiView view, float x, float y) {
        if (isPointInside(x, y, layout.searchLeft, layout.searchTop, layout.searchRight,
                layout.searchBottom)) {
            return TouchTarget.SEARCH;
        }
        if (isPointInside(x, y, layout.refreshLeft, layout.refreshTop, layout.refreshRight,
                layout.refreshBottom)) {
            return TouchTarget.REFRESH;
        }
        if (!isBlank(browseError) && view.isHit(x, y, layout.retryLeft, layout.retryTop,
                layout.retryRight, layout.retryBottom)) {
            return TouchTarget.RETRY;
        }
        if (!browseLoading && isBlank(browseError) && isSearchResultsMode()
                && searchResultIndexAt(x, y) >= 0) {
            return TouchTarget.SEARCH_RESULT;
        }
        if (!browseLoading && isBlank(browseError) && !isSearchResultsMode()
                && cardIndexAt(view, x, y) >= 0) {
            return TouchTarget.CARD;
        }
        if (track != null && !loading && track.getDurationMs() > 0L
                && view.isHit(x, y, layout.progressTrackLeft, layout.progressCenterY - 16f,
                layout.progressTrackRight, layout.progressCenterY + 16f)) {
            return TouchTarget.SEEK;
        }
        if (track != null && !loading && isCircleHit(view, x, y, layout.previousCenterX,
                layout.primaryCenterY, PRIMARY_CONTROL_RADIUS)) {
            return TouchTarget.PREVIOUS;
        }
        if (track != null && !loading && isCircleHit(view, x, y, layout.playCenterX,
                layout.primaryCenterY, PRIMARY_PLAY_RADIUS)) {
            return TouchTarget.PLAY_PAUSE;
        }
        if (track != null && !loading && isCircleHit(view, x, y, layout.nextCenterX,
                layout.primaryCenterY, PRIMARY_CONTROL_RADIUS)) {
            return TouchTarget.NEXT;
        }
        return TouchTarget.NONE;
    }

    private boolean isTargetStillHit(ClickGuiView view, TouchTarget target, float x, float y) {
        if (target == TouchTarget.CARD) {
            return pressedCardIndex >= 0 && pressedCardIndex == cardIndexAt(view, x, y);
        }
        if (target == TouchTarget.SEARCH_RESULT) {
            return pressedSearchResultIndex >= 0
                    && pressedSearchResultIndex == searchResultIndexAt(x, y);
        }
        return findTouchTarget(view, x, y) == target;
    }

    private void dispatchTap(TouchTarget target) {
        if (target == TouchTarget.REFRESH) {
            if (listener != null) {
                listener.onRefreshRequested();
            }
        } else if (target == TouchTarget.RETRY) {
            if (listener != null) {
                listener.onRefreshRequested();
            }
        } else if (target == TouchTarget.CARD && pressedCardIndex >= 0
                && pressedCardIndex < browseTracks.size() && listener != null) {
            browseVisible = false;
            listener.onBrowseTrackRequested(browseTracks.get(pressedCardIndex));
        } else if (target == TouchTarget.SEARCH_RESULT && pressedSearchResultIndex >= 0
                && pressedSearchResultIndex < browseTracks.size() && listener != null) {
            browseVisible = false;
            listener.onBrowseTrackRequested(browseTracks.get(pressedSearchResultIndex));
        } else if (target == TouchTarget.PREVIOUS) {
            if (listener != null) {
                listener.onPreviousRequested();
            }
        } else if (target == TouchTarget.PLAY_PAUSE) {
            setPlaying(!playing);
            if (listener != null) {
                listener.onPlayPauseRequested(playing);
            }
        } else if (target == TouchTarget.NEXT && listener != null) {
            listener.onNextRequested();
        }
    }

    private int cardIndexAt(ClickGuiView view, float x, float y) {
        int count = Math.min(MAX_VISIBLE_CARDS, browseTracks.size());
        for (int index = 0; index < count; index++) {
            float left = layout.cardLeft(index);
            float top = layout.cardTop(index);
            if (view.isHit(x, y, left, top, left + layout.cardWidth, top + CARD_HEIGHT)) {
                return index;
            }
        }
        return -1;
    }

    private int searchResultIndexAt(float x, float y) {
        if (!isSearchResultsMode() || x < ReferenceMetrics.CONTENT_LEFT
                || x > ReferenceMetrics.CONTENT_RIGHT || y < layout.searchResultsTop
                || y > layout.searchResultsBottom) {
            return -1;
        }
        float rowExtent = SEARCH_ROW_HEIGHT + SEARCH_ROW_GAP;
        int index = (int) ((y - layout.searchResultsTop + searchScrollY) / rowExtent);
        if (index < 0 || index >= browseTracks.size()) {
            return -1;
        }
        float rowTop = layout.searchResultTop(index, searchScrollY);
        return y >= rowTop && y <= rowTop + SEARCH_ROW_HEIGHT ? index : -1;
    }

    private float clampSearchScroll(float value) {
        float contentHeight = Math.max(0f, browseTracks.size() * (SEARCH_ROW_HEIGHT + SEARCH_ROW_GAP)
                - SEARCH_ROW_GAP);
        float viewportHeight = layout.searchResultsBottom - layout.searchResultsTop;
        return Math.max(0f, Math.min(Math.max(0f, contentHeight - viewportHeight), value));
    }

    private boolean isSearchResultsMode() {
        return !browseQuery.isEmpty();
    }

    private static boolean isPointInside(float x, float y, float left, float top, float right,
                                         float bottom) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    private boolean isCircleHit(ClickGuiView view, float x, float y, float centerX,
                                float centerY, float radius) {
        return view.isHit(x, y, centerX - radius, centerY - radius,
                centerX + radius, centerY + radius);
    }

    private void updateSeekPosition(float x) {
        if (track == null || track.getDurationMs() <= 0L) {
            return;
        }
        float amount = clamp((x - layout.progressTrackLeft)
                / (layout.progressTrackRight - layout.progressTrackLeft));
        seekPositionMs = Math.round(track.getDurationMs() * amount);
    }

    private float progressFraction() {
        if (track == null || track.getDurationMs() <= 0L) {
            return 0f;
        }
        return clamp(getProgress() / (float) track.getDurationMs());
    }

    private long clampPosition(long value) {
        if (track == null || track.getDurationMs() <= 0L) {
            return Math.max(0L, value);
        }
        return Math.max(0L, Math.min(track.getDurationMs(), value));
    }

    private float entryProgress(long now) {
        if (!visible || entryStartMs == 0L) {
            return 1f;
        }
        return easeOut((now - entryStartMs) / (float) ENTRY_DURATION_MS);
    }

    private float playIconTransitionProgress(long now) {
        if (!playIconTransitionActive) {
            return 1f;
        }
        float amount = easeOut((now - playIconTransitionStartMs) / (float) CONTROL_TRANSITION_MS);
        if (amount >= 0.999f) {
            playIconTransitionActive = false;
            return 1f;
        }
        return amount;
    }

    private float controlPulse(long now) {
        float amount = clamp((now - playIconTransitionStartMs) / (float) CONTROL_TRANSITION_MS);
        if (!playIconTransitionActive || amount >= 1f) {
            return 0f;
        }
        return (float) Math.sin(amount * Math.PI);
    }

    private float seekThumbProgress(long now) {
        if (seeking) {
            return 1f;
        }
        if (seekReleaseStartMs == 0L) {
            return 0f;
        }
        return 1f - easeOut((now - seekReleaseStartMs) / (float) SEEK_RELEASE_DURATION_MS);
    }

    private float artworkScale(long now) {
        if (!playing || !visible) {
            return 1f;
        }
        float phase = ((now % ARTWORK_FLOAT_PERIOD_MS) / (float) ARTWORK_FLOAT_PERIOD_MS)
                * (float) (Math.PI * 2d);
        return 1f + 0.0075f * (1f + (float) Math.sin(phase));
    }

    private boolean isCurrentTrack(Track item) {
        if (track == null || item == null) {
            return false;
        }
        return !isBlank(track.getId()) && track.getId().equals(item.getId());
    }

    private static boolean isSameTrack(Track first, Track second) {
        if (first == second) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        return !isBlank(first.getId()) && first.getId().equals(second.getId());
    }

    private void rememberHost(ClickGuiView view) {
        if (hostReference.get() != view) {
            hostReference = new WeakReference<>(view);
        }
    }

    private void requestInvalidate() {
        ClickGuiView host = hostReference.get();
        if (host != null) {
            host.postInvalidateOnAnimation();
        }
    }

    private static String greetingForCurrentTime(ClickGuiState.Language language) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return FabricI18n.greeting(language, hour);
    }

    private static String formatTime(long timeMs) {
        long seconds = Math.max(0L, timeMs) / 1000L;
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long remainderSeconds = seconds % 60L;
        if (hours > 0L) {
            return twoDigits(hours) + ":" + twoDigits(minutes) + ":" + twoDigits(remainderSeconds);
        }
        return twoDigits(minutes) + ":" + twoDigits(remainderSeconds);
    }

    private static String twoDigits(long value) {
        return value < 10L ? "0" + value : String.valueOf(value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color),
                Color.green(color), Color.blue(color));
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float easeOut(float value) {
        float clamped = clamp(value);
        float inverse = 1f - clamped;
        return 1f - inverse * inverse * inverse;
    }

    private static final class Layout {

        float greetingLeft;
        float greetingBaseline;
        float recommendationBaseline;
        float searchLeft;
        float searchTop;
        float searchRight;
        float searchBottom;
        float searchCenterY;
        float searchTextWidth;
        float searchTextBaseline;
        float refreshLeft;
        float refreshTop;
        float refreshRight;
        float refreshBottom;
        float refreshCenterX;
        float refreshCenterY;
        float homeSectionsTop;
        float homeSectionsBottom;
        float homeSectionWidth;
        float homeTitleBaseline;
        float searchTitleBaseline;
        float cardsTop;
        float cardWidth;
        float searchResultsTop;
        float searchResultsBottom;
        float dockLeft;
        float dockTop;
        float dockRight;
        float dockBottom;
        float dockArtworkLeft;
        float dockArtworkTop;
        float dockArtworkRight;
        float dockArtworkBottom;
        float dockTextLeft;
        float dockTextWidth;
        float dockTitleBaseline;
        float dockArtistBaseline;
        float dockStatusBaseline;
        float dockSectionDividerX;
        float dockSectionDividerTop;
        float dockSectionDividerBottom;
        float progressTimeLeft;
        float progressTimeRight;
        float progressTrackLeft;
        float progressTrackRight;
        float progressCenterY;
        float progressTimeBaseline;
        float previousCenterX;
        float playCenterX;
        float nextCenterX;
        float primaryCenterY;
        float retryLeft;
        float retryTop;
        float retryRight;
        float retryBottom;

        void update() {
            float contentLeft = ReferenceMetrics.CONTENT_LEFT;
            float contentRight = ReferenceMetrics.CONTENT_RIGHT;
            float contentWidth = contentRight - contentLeft;

            greetingLeft = contentLeft;
            greetingBaseline = 126f;
            recommendationBaseline = 151f;
            searchLeft = ReferenceMetrics.SEARCH_LEFT;
            searchTop = ReferenceMetrics.SEARCH_TOP;
            searchRight = ReferenceMetrics.SEARCH_RIGHT;
            searchBottom = ReferenceMetrics.SEARCH_BOTTOM;
            searchCenterY = (searchTop + searchBottom) * 0.5f;
            searchTextWidth = searchRight - searchLeft - 70f;
            searchTextBaseline = searchTop + 34f;
            refreshLeft = searchLeft - 78f;
            refreshTop = searchTop;
            refreshRight = searchLeft - 30f;
            refreshBottom = searchBottom;
            refreshCenterX = (refreshLeft + refreshRight) * 0.5f;
            refreshCenterY = (refreshTop + refreshBottom) * 0.5f;

            homeSectionsTop = HOME_SECTION_TOP;
            homeSectionsBottom = HOME_SECTION_TOP + HOME_SECTION_HEIGHT;
            homeSectionWidth = (contentWidth - HOME_SECTION_GAP * (HOME_SECTION_COUNT - 1))
                    / HOME_SECTION_COUNT;
            homeTitleBaseline = HOME_TITLE_BASELINE;
            searchTitleBaseline = SEARCH_TITLE_BASELINE;
            cardsTop = HOME_CARDS_TOP;
            cardWidth = (contentWidth - CARD_GAP_X * (CARD_COLUMNS - 1)) / CARD_COLUMNS;
            searchResultsTop = SEARCH_RESULTS_TOP;
            searchResultsBottom = DOCK_TOP - 20f;

            dockLeft = contentLeft;
            dockTop = DOCK_TOP;
            dockRight = contentRight;
            dockBottom = ReferenceMetrics.CONTENT_BOTTOM;
            dockArtworkLeft = dockLeft + 18f;
            dockArtworkTop = dockTop + 25f;
            dockArtworkRight = dockArtworkLeft + DOCK_ARTWORK_SIZE;
            dockArtworkBottom = dockArtworkTop + DOCK_ARTWORK_SIZE;
            dockTextLeft = dockArtworkRight + 18f;
            progressTimeLeft = dockRight - 470f;
            dockTextWidth = progressTimeLeft - dockTextLeft - 24f;
            dockTitleBaseline = dockTop + 54f;
            dockArtistBaseline = dockTop + 79f;
            dockStatusBaseline = dockTop + 103f;

            progressTimeRight = dockRight - 24f;
            progressTrackLeft = progressTimeLeft + 50f;
            progressTrackRight = progressTimeRight - 50f;
            progressCenterY = dockTop + 35f;
            progressTimeBaseline = dockTop + 61f;
            dockSectionDividerX = progressTimeLeft - 16f;
            dockSectionDividerTop = dockTop + 18f;
            dockSectionDividerBottom = dockBottom - 18f;
            playCenterX = (progressTrackLeft + progressTrackRight) * 0.5f;
            previousCenterX = playCenterX - PRIMARY_CONTROL_GAP;
            nextCenterX = playCenterX + PRIMARY_CONTROL_GAP;
            primaryCenterY = dockTop + 112f;

            retryLeft = (contentLeft + contentRight) * 0.5f - 58f;
            retryRight = (contentLeft + contentRight) * 0.5f + 58f;
            retryTop = searchResultsTop + 254f;
            retryBottom = retryTop + 52f;
        }

        float cardLeft(int index) {
            return ReferenceMetrics.CONTENT_LEFT
                    + (index % CARD_COLUMNS) * (cardWidth + CARD_GAP_X);
        }

        float cardTop(int index) {
            return cardsTop + (index / CARD_COLUMNS) * (CARD_HEIGHT + CARD_GAP_Y);
        }

        float homeSectionLeft(int index) {
            return ReferenceMetrics.CONTENT_LEFT
                    + index * (homeSectionWidth + HOME_SECTION_GAP);
        }

        float homeSectionRight(int index) {
            return homeSectionLeft(index) + homeSectionWidth;
        }

        float searchResultTop(int index, float scrollY) {
            return searchResultsTop + index * (SEARCH_ROW_HEIGHT + SEARCH_ROW_GAP) - scrollY;
        }
    }
}
