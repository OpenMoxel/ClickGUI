package com.fabric.air;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Binds a read-only catalog to {@link MusicPanel} and uses Android's native MediaPlayer. */
final class MusicPlaybackController implements MusicPanel.Listener {

    private static final int HOME_CATALOG_LIMIT = 18;
    private static final int SEARCH_CATALOG_LIMIT = 30;
    private static final int HOME_ARTWORK_LIMIT = 6;
    private static final long SEARCH_DEBOUNCE_MS = 320L;
    private static final long PROGRESS_UPDATE_MS = 1_000L;
    private static final String FAVORITES_KEY = "music_favorite_ids";

    private final MusicPanel panel;
    private final MusicCatalogSource catalogSource;
    private final SharedPreferences preferences;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AudioManager audioManager;
    private final AudioAttributes audioAttributes;
    private final AudioFocusRequest audioFocusRequest;
    private final ArrayList<MusicCatalogSource.Track> catalog = new ArrayList<>();
    private final ArrayList<MusicCatalogSource.Track> playbackQueue = new ArrayList<>();
    private final Map<String, MusicCatalogSource.Track> catalogById = new HashMap<>();
    private final Map<String, Bitmap> artworkCache = new HashMap<>();
    private final Set<String> requestedArtworkIds = new HashSet<>();
    private final Set<String> favoriteIds = new HashSet<>();
    private final Random random = new Random();
    private final Runnable searchRunnable = this::requestPendingSearch;
    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (released || mediaPlayer == null || !mediaPlayer.isPlaying() || !panel.isVisible()) {
                    return;
                }
                panel.setProgress(mediaPlayer.getCurrentPosition());
                mainHandler.postDelayed(this, PROGRESS_UPDATE_MS);
            } catch (IllegalStateException ignored) {
                panel.setPlaying(false);
                releasePlayer();
            }
        }
    };

    private MediaPlayer mediaPlayer;
    private MusicCatalogSource.Track currentTrack;
    private String pendingSearch = "";
    private int catalogRequestGeneration;
    private int playbackRequestGeneration;
    private boolean preparing;
    private boolean resumeOnFocusGain;
    private boolean released;

    MusicPlaybackController(Context context, MusicPanel panel) {
        this(context, panel, new NeteaseMusicSource());
    }

    MusicPlaybackController(Context context, MusicPanel panel, MusicCatalogSource catalogSource) {
        this.panel = panel;
        this.catalogSource = catalogSource;
        Context applicationContext = context.getApplicationContext();
        preferences = applicationContext.getSharedPreferences(ClickGuiState.PREFS_NAME,
                Context.MODE_PRIVATE);
        audioManager = applicationContext.getSystemService(AudioManager.class);
        audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(this::onAudioFocusChanged)
                .build();
        Set<String> savedFavorites = preferences.getStringSet(FAVORITES_KEY, null);
        if (savedFavorites != null) {
            favoriteIds.addAll(savedFavorites);
        }
        panel.setListener(this);
    }

    void release() {
        if (released) {
            return;
        }
        released = true;
        mainHandler.removeCallbacksAndMessages(null);
        releasePlayer();
        abandonAudioFocus();
        catalogSource.release();
        panel.setListener(null);
        catalog.clear();
        playbackQueue.clear();
        catalogById.clear();
        artworkCache.clear();
        requestedArtworkIds.clear();
    }

    @Override
    public void onDismissRequested() {
        // Navigation owns dismissal; playback remains independent from panel visibility.
    }

    @Override
    public void onPreviousRequested() {
        playRelative(-1, false);
    }

    @Override
    public void onPlayPauseRequested(boolean shouldPlay) {
        if (!shouldPlay) {
            pausePlayback(false);
            abandonAudioFocus();
            return;
        }
        if (preparing) {
            return;
        }
        if (mediaPlayer != null) {
            if (requestAudioFocus()) {
                try {
                    mediaPlayer.start();
                    panel.setPlaying(true);
                    startProgressUpdates();
                } catch (IllegalStateException exception) {
                    showPlaybackError("This track could not resume. Try another track.");
                    releasePlayer();
                    abandonAudioFocus();
                }
            }
            return;
        }
        if (currentTrack != null) {
            startTrack(currentTrack);
        } else {
            panel.setPlaying(false);
            panel.setBrowseVisible(true);
            loadTrendingIfNeeded();
        }
    }

    @Override
    public void onNextRequested() {
        playRelative(1, false);
    }

    @Override
    public void onSeekRequested(long positionMs) {
        if (mediaPlayer == null || preparing) {
            return;
        }
        try {
            mediaPlayer.seekTo((int) Math.min(Integer.MAX_VALUE, Math.max(0L, positionMs)));
            panel.setProgress(positionMs);
        } catch (IllegalStateException exception) {
            showPlaybackError("Unable to seek in this track.");
        }
    }

    @Override
    public void onFavoriteChanged(boolean favorite) {
        if (currentTrack == null || currentTrack.getId().isEmpty()) {
            return;
        }
        if (favorite) {
            favoriteIds.add(currentTrack.getId());
        } else {
            favoriteIds.remove(currentTrack.getId());
        }
        preferences.edit().putStringSet(FAVORITES_KEY, new HashSet<>(favoriteIds)).apply();
    }

    @Override
    public void onShuffleChanged(boolean shuffleEnabled) {
        // Shuffle is consumed when Previous, Next, or completion advances the queue.
    }

    @Override
    public void onRepeatModeChanged(MusicPanel.RepeatMode repeatMode) {
        // Repeat is consumed by completion and queue navigation.
    }

    @Override
    public void onQueueRequested() {
        // MusicPanel already owns the queue surface; the controller keeps its contents current.
    }

    @Override
    public void onQueueItemRequested(MusicPanel.Track track) {
        MusicCatalogSource.Track sourceTrack = findTrack(track);
        if (sourceTrack != null) {
            startTrack(sourceTrack);
        }
    }

    @Override
    public void onMoreRequested(MusicPanel.Track track) {
        panel.setBrowseVisible(true);
        loadTrendingIfNeeded();
    }

    @Override
    public void onBrowseRequested() {
        loadTrendingIfNeeded();
    }

    @Override
    public void onRefreshRequested() {
        mainHandler.removeCallbacks(searchRunnable);
        pendingSearch = panel.getBrowseQuery().trim();
        requestCatalog(pendingSearch);
    }

    @Override
    public void onBrowseQueryChanged(String query) {
        pendingSearch = query == null ? "" : query.trim();
        mainHandler.removeCallbacks(searchRunnable);
        if (pendingSearch.isEmpty()) {
            requestCatalog("");
        } else {
            mainHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
        }
    }

    @Override
    public void onBrowseTrackRequested(MusicPanel.Track track) {
        MusicCatalogSource.Track sourceTrack = findTrack(track);
        if (sourceTrack != null) {
            prepareQueueFor(sourceTrack);
            panel.setBrowseVisible(false);
            startTrack(sourceTrack);
        }
    }

    @Override
    public void onPanelVisibilityChanged(boolean visible) {
        if (!visible) {
            stopProgressUpdates();
            return;
        }
        if (mediaPlayer != null && !preparing) {
            try {
                panel.setProgress(mediaPlayer.getCurrentPosition());
                if (mediaPlayer.isPlaying()) {
                    panel.setPlaying(true);
                    startProgressUpdates();
                }
            } catch (IllegalStateException ignored) {
                // The player is being replaced or released.
            }
        }
    }

    private void loadTrendingIfNeeded() {
        if (panel.isBrowseLoading()) {
            return;
        }
        if (catalog.isEmpty() || !pendingSearch.isEmpty()) {
            requestCatalog("");
        }
    }

    private void requestPendingSearch() {
        requestCatalog(pendingSearch);
    }

    private void requestCatalog(String query) {
        if (released) {
            return;
        }
        final boolean homeCatalog = query == null || query.isEmpty();
        final int generation = ++catalogRequestGeneration;
        panel.setBrowseLoading(true);
        panel.setBrowseError(null);
        MusicCatalogSource.Callback<List<MusicCatalogSource.Track>> callback =
                new MusicCatalogSource.Callback<List<MusicCatalogSource.Track>>() {
                    @Override
                    public void onSuccess(List<MusicCatalogSource.Track> tracks) {
                        if (released || generation != catalogRequestGeneration) {
                            return;
                        }
                        catalog.clear();
                        catalogById.clear();
                        if (tracks != null) {
                            for (MusicCatalogSource.Track item : tracks) {
                                if (item != null && item.isCatalogItem()) {
                                    catalog.add(item);
                                    catalogById.put(item.getId(), item);
                                }
                            }
                        }
                        panel.setBrowseTracks(toPanelTracks(catalog));
                        if (homeCatalog) {
                            preloadHomeArtwork(catalog, generation);
                        }
                        panel.setBrowseLoading(false);
                        if (catalog.isEmpty()) {
                            panel.setBrowseError(homeCatalog
                                    ? "No music is available right now. Try again shortly."
                                    : "No matches found. Try another search.");
                        }
                    }

                    @Override
                    public void onFailure(String message) {
                        if (released || generation != catalogRequestGeneration) {
                            return;
                        }
                        panel.setBrowseLoading(false);
                        panel.setBrowseError(message);
                    }
                };
        if (homeCatalog) {
            catalogSource.loadTrending(HOME_CATALOG_LIMIT, callback);
        } else {
            catalogSource.search(query, SEARCH_CATALOG_LIMIT, callback);
        }
    }

    private void prepareQueueFor(MusicCatalogSource.Track selected) {
        playbackQueue.clear();
        if (catalog.contains(selected)) {
            playbackQueue.addAll(catalog);
        } else {
            playbackQueue.add(selected);
        }
        panel.setQueue(toPanelTracks(playbackQueue));
    }

    private void startTrack(MusicCatalogSource.Track requestedTrack) {
        if (released || requestedTrack == null || requestedTrack.getId().isEmpty()) {
            return;
        }
        final int generation = ++playbackRequestGeneration;
        releasePlayer();
        abandonAudioFocus();
        currentTrack = requestedTrack;
        panel.setPlaybackError(null);
        panel.setLoading(true);
        panel.setPlaying(false);
        panel.setTrack(toPanelTrack(requestedTrack, null));
        panel.setProgress(0L);
        panel.setFavorite(favoriteIds.contains(requestedTrack.getId()));
        catalogSource.fetchTrack(requestedTrack.getId(), new MusicCatalogSource.Callback<MusicCatalogSource.Track>() {
            @Override
            public void onSuccess(MusicCatalogSource.Track freshTrack) {
                if (released || generation != playbackRequestGeneration) {
                    return;
                }
                beginPlayback(freshTrack, generation);
            }

            @Override
            public void onFailure(String message) {
                if (released || generation != playbackRequestGeneration) {
                    return;
                }
                if (requestedTrack.isPlayable()) {
                    beginPlayback(requestedTrack, generation);
                } else {
                    panel.setLoading(false);
                    showPlaybackError(message);
                }
            }
        });
    }

    private void beginPlayback(MusicCatalogSource.Track track, int generation) {
        if (track == null || !track.isPlayable()) {
            panel.setLoading(false);
            panel.setPlaying(false);
            showPlaybackError("This track is unavailable. Try another song.");
            return;
        }
        currentTrack = track;
        catalogById.put(track.getId(), track);
        replacePlaybackQueueTrack(track);
        panel.setTrack(toPanelTrack(track, null));
        panel.setFavorite(favoriteIds.contains(track.getId()));
        loadArtwork(track, generation);
        releasePlayer();
        if (!requestAudioFocus()) {
            panel.setLoading(false);
            return;
        }
        try {
            MediaPlayer player = new MediaPlayer();
            player.setAudioAttributes(audioAttributes);
            player.setOnPreparedListener(preparedPlayer -> {
                if (released || generation != playbackRequestGeneration || preparedPlayer != mediaPlayer) {
                    preparedPlayer.release();
                    return;
                }
                preparing = false;
                try {
                    updateCurrentTrackDuration(Math.max(0L, preparedPlayer.getDuration()));
                    preparedPlayer.start();
                    panel.setLoading(false);
                    panel.setPlaying(true);
                    panel.setProgress(0L);
                    startProgressUpdates();
                } catch (IllegalStateException exception) {
                    showPlaybackError("This track could not start. Try another track.");
                    panel.setLoading(false);
                    panel.setPlaying(false);
                    releasePlayer();
                    abandonAudioFocus();
                }
            });
            player.setOnCompletionListener(completedPlayer -> handleCompletion());
            player.setOnErrorListener((failedPlayer, what, extra) -> {
                if (failedPlayer == mediaPlayer) {
                    preparing = false;
                    panel.setLoading(false);
                    panel.setPlaying(false);
                    showPlaybackError("This track could not play. Try another track.");
                    releasePlayer();
                    abandonAudioFocus();
                }
                return true;
            });
            mediaPlayer = player;
            preparing = true;
            player.setDataSource(track.getStreamUrl());
            player.prepareAsync();
        } catch (Exception exception) {
            preparing = false;
            panel.setLoading(false);
            panel.setPlaying(false);
            showPlaybackError("This track could not be prepared. Try another track.");
            releasePlayer();
            abandonAudioFocus();
        }
    }

    private void loadArtwork(MusicCatalogSource.Track track, int generation) {
        catalogSource.loadArtwork(track.getArtworkUrl(), new MusicCatalogSource.Callback<Bitmap>() {
            @Override
            public void onSuccess(Bitmap artwork) {
                if (released || generation != playbackRequestGeneration || currentTrack == null
                        || !currentTrack.getId().equals(track.getId())) {
                    return;
                }
                if (artwork != null && !artwork.isRecycled()) {
                    artworkCache.put(track.getId(), artwork);
                    panel.setBrowseArtwork(track.getId(), artwork);
                }
                panel.setTrack(toPanelTrack(currentTrack, artwork));
            }

            @Override
            public void onFailure(String message) {
                // Artwork is optional; MusicPanel keeps its project-native placeholder.
            }
        });
    }

    private void playRelative(int direction, boolean fromCompletion) {
        if (playbackQueue.isEmpty()) {
            panel.setPlaybackError("Choose a track from Browse to start a queue.");
            panel.setBrowseVisible(true);
            loadTrendingIfNeeded();
            return;
        }
        int index = currentQueueIndex();
        if (panel.isShuffleEnabled() && playbackQueue.size() > 1) {
            int nextIndex = index;
            while (nextIndex == index) {
                nextIndex = random.nextInt(playbackQueue.size());
            }
            startTrack(playbackQueue.get(nextIndex));
            return;
        }
        int nextIndex = index + direction;
        if (nextIndex >= 0 && nextIndex < playbackQueue.size()) {
            startTrack(playbackQueue.get(nextIndex));
            return;
        }
        if (panel.getRepeatMode() == MusicPanel.RepeatMode.ALL) {
            startTrack(playbackQueue.get(direction > 0 ? 0 : playbackQueue.size() - 1));
            return;
        }
        if (fromCompletion) {
            panel.setPlaying(false);
            panel.setProgress(currentTrack == null ? 0L : currentTrack.getDurationMs());
            stopProgressUpdates();
        }
    }

    private void handleCompletion() {
        if (released || currentTrack == null) {
            return;
        }
        if (panel.getRepeatMode() == MusicPanel.RepeatMode.ONE && mediaPlayer != null) {
            try {
                mediaPlayer.seekTo(0);
                mediaPlayer.start();
                panel.setProgress(0L);
                panel.setPlaying(true);
                startProgressUpdates();
                return;
            } catch (IllegalStateException ignored) {
                // Fall through to normal queue completion handling.
            }
        }
        playRelative(1, true);
    }

    private int currentQueueIndex() {
        if (currentTrack == null) {
            return 0;
        }
        for (int index = 0; index < playbackQueue.size(); index++) {
            if (currentTrack.getId().equals(playbackQueue.get(index).getId())) {
                return index;
            }
        }
        return 0;
    }

    private MusicCatalogSource.Track findTrack(MusicPanel.Track panelTrack) {
        if (panelTrack == null) {
            return null;
        }
        return catalogById.get(panelTrack.getId());
    }

    private List<MusicPanel.Track> toPanelTracks(List<MusicCatalogSource.Track> sourceTracks) {
        ArrayList<MusicPanel.Track> result = new ArrayList<>();
        for (MusicCatalogSource.Track item : sourceTracks) {
            result.add(toPanelTrack(item, null));
        }
        return result;
    }

    private MusicPanel.Track toPanelTrack(MusicCatalogSource.Track track, Bitmap artwork) {
        Bitmap resolvedArtwork = artwork != null ? artwork : artworkCache.get(track.getId());
        return new MusicPanel.Track(track.getId(), track.getTitle(), track.getArtist(),
                track.getSourceLabel(), track.getArtworkUrl(), resolvedArtwork, track.getDurationMs());
    }

    private void updateCurrentTrackDuration(long durationMs) {
        if (currentTrack == null || durationMs <= 0L || currentTrack.getDurationMs() == durationMs) {
            return;
        }
        currentTrack = currentTrack.withDuration(durationMs);
        catalogById.put(currentTrack.getId(), currentTrack);
        replacePlaybackQueueTrack(currentTrack);
        panel.setTrack(toPanelTrack(currentTrack, null));
    }

    private void replacePlaybackQueueTrack(MusicCatalogSource.Track updatedTrack) {
        if (updatedTrack == null) {
            return;
        }
        for (int index = 0; index < playbackQueue.size(); index++) {
            MusicCatalogSource.Track item = playbackQueue.get(index);
            if (updatedTrack.getId().equals(item.getId())) {
                playbackQueue.set(index, updatedTrack);
                panel.setQueue(toPanelTracks(playbackQueue));
                return;
            }
        }
    }

    /** Hydrates only the six visible home cards; artwork never blocks drawing. */
    private void preloadHomeArtwork(List<MusicCatalogSource.Track> tracks, int generation) {
        int scheduled = 0;
        for (MusicCatalogSource.Track item : tracks) {
            if (scheduled >= HOME_ARTWORK_LIMIT) {
                return;
            }
            String trackId = item.getId();
            String artworkUrl = item.getArtworkUrl();
            if (trackId.isEmpty() || artworkUrl.isEmpty() || artworkCache.containsKey(trackId)
                    || !requestedArtworkIds.add(trackId)) {
                continue;
            }
            scheduled++;
            catalogSource.loadArtwork(artworkUrl, new MusicCatalogSource.Callback<Bitmap>() {
                @Override
                public void onSuccess(Bitmap artwork) {
                    requestedArtworkIds.remove(trackId);
                    if (released || artwork == null || artwork.isRecycled()) {
                        return;
                    }
                    artworkCache.put(trackId, artwork);
                    if (generation == catalogRequestGeneration) {
                        panel.setBrowseArtwork(trackId, artwork);
                    }
                }

                @Override
                public void onFailure(String message) {
                    requestedArtworkIds.remove(trackId);
                }
            });
        }
    }

    private boolean requestAudioFocus() {
        if (audioManager == null) {
            showPlaybackError("Audio output is unavailable on this device.");
            panel.setPlaying(false);
            return false;
        }
        if (audioManager.requestAudioFocus(audioFocusRequest)
                != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            showPlaybackError("Audio focus is unavailable. Pause other audio and try again.");
            panel.setPlaying(false);
            return false;
        }
        return true;
    }

    private void abandonAudioFocus() {
        if (audioManager != null) {
            audioManager.abandonAudioFocusRequest(audioFocusRequest);
        }
    }

    private void onAudioFocusChanged(int change) {
        if (released || mediaPlayer == null) {
            return;
        }
        if (change == AudioManager.AUDIOFOCUS_GAIN && resumeOnFocusGain) {
            resumeOnFocusGain = false;
            if (!preparing) {
                try {
                    mediaPlayer.start();
                    panel.setPlaying(true);
                    startProgressUpdates();
                } catch (IllegalStateException exception) {
                    showPlaybackError("This track could not resume. Try another track.");
                    releasePlayer();
                }
            }
        } else if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            pauseForFocusLoss(isMediaPlaying());
        } else if (change <= AudioManager.AUDIOFOCUS_LOSS) {
            pauseForFocusLoss(false);
            abandonAudioFocus();
        }
    }

    private void pauseForFocusLoss(boolean shouldResumeOnFocusGain) {
        resumeOnFocusGain = shouldResumeOnFocusGain;
        if (preparing) {
            playbackRequestGeneration++;
            releasePlayer();
            panel.setLoading(false);
        } else if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (IllegalStateException ignored) {
                releasePlayer();
            }
        }
        panel.setPlaying(false);
        stopProgressUpdates();
    }

    private void pausePlayback(boolean shouldResumeOnFocusGain) {
        pauseForFocusLoss(shouldResumeOnFocusGain);
    }

    private boolean isMediaPlaying() {
        try {
            return mediaPlayer != null && mediaPlayer.isPlaying();
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    private void startProgressUpdates() {
        stopProgressUpdates();
        if (!released && panel.isVisible() && isMediaPlaying()) {
            mainHandler.post(progressRunnable);
        }
    }

    private void stopProgressUpdates() {
        mainHandler.removeCallbacks(progressRunnable);
    }

    private void releasePlayer() {
        stopProgressUpdates();
        preparing = false;
        if (mediaPlayer != null) {
            try {
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (IllegalStateException ignored) {
                // A failed player can still be discarded safely.
            }
            mediaPlayer = null;
        }
    }

    private void showPlaybackError(String message) {
        panel.setPlaybackError(message);
    }
}
