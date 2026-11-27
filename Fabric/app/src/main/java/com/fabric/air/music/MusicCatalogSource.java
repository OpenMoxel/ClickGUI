package com.fabric.air;

import android.graphics.Bitmap;

import java.util.List;

/**
 * Read-only boundary between the player UI and a music catalog provider.
 * Implementations must return callbacks on the main thread.
 */
public interface MusicCatalogSource {

    interface Callback<T> {
        void onSuccess(T value);

        void onFailure(String message);
    }

    final class Track {

        private final String id;
        private final String title;
        private final String artist;
        private final String sourceLabel;
        private final String artworkUrl;
        private final String streamUrl;
        private final long durationMs;

        public Track(String id, String title, String artist, String sourceLabel, String artworkUrl,
                     String streamUrl, long durationMs) {
            this.id = id == null ? "" : id;
            this.title = title == null || title.trim().isEmpty() ? "Untitled" : title;
            this.artist = artist == null || artist.trim().isEmpty() ? "Unknown artist" : artist;
            this.sourceLabel = sourceLabel == null ? "" : sourceLabel;
            this.artworkUrl = artworkUrl == null ? "" : artworkUrl;
            this.streamUrl = streamUrl == null ? "" : streamUrl;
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

        public String getStreamUrl() {
            return streamUrl;
        }

        public long getDurationMs() {
            return durationMs;
        }

        /** Search results may need a provider-specific request before they become streamable. */
        public boolean isCatalogItem() {
            return !id.isEmpty();
        }

        public boolean isPlayable() {
            return isCatalogItem() && !streamUrl.isEmpty();
        }

        public Track withDuration(long durationMs) {
            return new Track(id, title, artist, sourceLabel, artworkUrl, streamUrl, durationMs);
        }
    }

    void loadTrending(int limit, Callback<List<Track>> callback);

    void search(String query, int limit, Callback<List<Track>> callback);

    void fetchTrack(String trackId, Callback<Track> callback);

    void loadArtwork(String artworkUrl, Callback<Bitmap> callback);

    void release();
}
