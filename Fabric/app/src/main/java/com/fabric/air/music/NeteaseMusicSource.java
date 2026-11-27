package com.fabric.air;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Adapter for the GD Music endpoint packaged in MusicBox. Search returns lightweight tracks;
 * the expiring stream URL and artwork are resolved only when Fabric needs them.
 */
public final class NeteaseMusicSource implements MusicCatalogSource {

    private static final String SOURCE_LABEL = "网易云音乐";
    private static final String DISCOVERY_QUERY = "热歌";
    private static final String USER_AGENT = "FabricMusic/1.0 (Android)";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "fabric-netease-api");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<String, Track> trackCache = new ConcurrentHashMap<>();
    private final Map<String, RemoteTrackIds> remoteIds = new ConcurrentHashMap<>();
    private volatile boolean released;

    @Override
    public void loadTrending(int limit, Callback<List<Track>> callback) {
        loadSearch(DISCOVERY_QUERY, limit, callback);
    }

    @Override
    public void search(String query, int limit, Callback<List<Track>> callback) {
        String normalizedQuery = query == null ? "" : query.trim();
        if (normalizedQuery.isEmpty()) {
            loadTrending(limit, callback);
            return;
        }
        loadSearch(normalizedQuery, limit, callback);
    }

    @Override
    public void fetchTrack(String trackId, Callback<Track> callback) {
        if (isBlank(trackId)) {
            dispatchFailure(callback, "This track is unavailable.");
            return;
        }
        submit(() -> {
            Track summary = trackCache.get(trackId);
            RemoteTrackIds ids = remoteIds.get(trackId);
            if (summary == null || ids == null) {
                throw new IOException("Song provider metadata is missing");
            }
            String streamUrl = extractUrl(readText(buildPlaybackUrl(ids)));
            if (!isHttpUrl(streamUrl)) {
                throw new IOException("No playable URL returned for this song");
            }
            Track resolved = new Track(summary.getId(), summary.getTitle(), summary.getArtist(),
                    summary.getSourceLabel(), summary.getArtworkUrl(), streamUrl,
                    summary.getDurationMs());
            trackCache.put(trackId, resolved);
            return resolved;
        }, callback);
    }

    @Override
    public void loadArtwork(String artworkUrl, Callback<Bitmap> callback) {
        if (isBlank(artworkUrl)) {
            dispatchSuccess(callback, null);
            return;
        }
        submit(() -> readArtwork(artworkUrl), callback);
    }

    @Override
    public void release() {
        released = true;
        networkExecutor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        trackCache.clear();
        remoteIds.clear();
    }

    private void loadSearch(String query, int limit, Callback<List<Track>> callback) {
        int safeLimit = clampLimit(limit);
        submit(() -> parseSearchTracks(readText(buildSearchUrl(query, safeLimit))), callback);
    }

    private <T> void submit(Callable<T> task, Callback<T> callback) {
        if (released) {
            return;
        }
        networkExecutor.execute(() -> {
            try {
                dispatchSuccess(callback, task.call());
            } catch (Exception exception) {
                dispatchFailure(callback,
                        "Unable to load music. Check your connection and try again.");
            }
        });
    }

    private <T> void dispatchSuccess(Callback<T> callback, T value) {
        mainHandler.post(() -> {
            if (!released) {
                callback.onSuccess(value);
            }
        });
    }

    private void dispatchFailure(Callback<?> callback, String message) {
        mainHandler.post(() -> {
            if (!released) {
                callback.onFailure(message);
            }
        });
    }

    private List<Track> parseSearchTracks(String response) throws IOException, JSONException {
        String trimmedResponse = response == null ? "" : response.trim();
        if (trimmedResponse.startsWith("{")) {
            JSONObject error = new JSONObject(trimmedResponse);
            throw new JSONException(error.optString("error",
                    error.optString("message", "Unexpected music API response")));
        }
        JSONArray songs = new JSONArray(trimmedResponse);
        ArrayList<Track> result = new ArrayList<>(songs.length());
        for (int index = 0; index < songs.length(); index++) {
            JSONObject song = songs.optJSONObject(index);
            if (song == null) {
                continue;
            }
            String id = song.optString("id", "").trim();
            if (id.isEmpty()) {
                continue;
            }
            String source = nonEmpty(song.optString("source", ""), NeteaseMusicApiConfig.SOURCE);
            String urlId = nonEmpty(song.optString("url_id", ""), id);
            String picId = song.optString("pic_id", "").trim();
            String artworkEndpoint = picId.isEmpty() ? "" : buildArtworkUrl(source, picId);
            Track track = new Track(id, song.optString("name", ""), artistsFor(song),
                    SOURCE_LABEL, artworkEndpoint, "", durationMsFor(song));
            trackCache.put(id, track);
            remoteIds.put(id, new RemoteTrackIds(source, urlId));
            result.add(track);
        }
        return result;
    }

    private Bitmap readArtwork(String artworkEndpoint) throws IOException, JSONException {
        String resolvedArtworkUrl = extractUrl(readText(artworkEndpoint));
        if (!isHttpUrl(resolvedArtworkUrl)) {
            throw new IOException("No artwork URL returned for this song");
        }
        HttpURLConnection connection = openConnection(resolvedArtworkUrl);
        try (InputStream input = responseStream(connection)) {
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (bitmap == null) {
                throw new IOException("Artwork response was empty");
            }
            return bitmap;
        } finally {
            connection.disconnect();
        }
    }

    private String buildSearchUrl(String query, int limit) throws IOException {
        return NeteaseMusicApiConfig.BASE_URL + "?types=search&source="
                + encode(NeteaseMusicApiConfig.SOURCE)
                + "&name=" + encode(query) + "&count=" + limit + "&pages=1";
    }

    private String buildPlaybackUrl(RemoteTrackIds ids) throws IOException {
        return NeteaseMusicApiConfig.BASE_URL + "?types=url&id=" + encode(ids.urlId)
                + "&source=" + encode(ids.source) + "&br="
                + encode(NeteaseMusicApiConfig.PLAYBACK_BITRATE);
    }

    private String buildArtworkUrl(String source, String pictureId) throws IOException {
        return NeteaseMusicApiConfig.BASE_URL + "?types=pic&id=" + encode(pictureId)
                + "&source=" + encode(source) + "&size=300";
    }

    private String readText(String address) throws IOException {
        HttpURLConnection connection = openConnection(address);
        try (InputStream input = responseStream(connection);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[4_096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, read);
            }
            return builder.toString();
        } finally {
            connection.disconnect();
        }
    }

    private HttpURLConnection openConnection(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(NeteaseMusicApiConfig.CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(NeteaseMusicApiConfig.READ_TIMEOUT_MS);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("Accept", "application/json, image/*;q=0.9, */*;q=0.5");
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private InputStream responseStream(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        if (status < HttpURLConnection.HTTP_OK || status >= HttpURLConnection.HTTP_MULT_CHOICE) {
            throw new IOException("HTTP " + status);
        }
        return connection.getInputStream();
    }

    private static String extractUrl(String response) throws JSONException {
        JSONObject result = new JSONObject(response);
        String error = result.optString("error", "");
        if (!error.isEmpty()) {
            throw new JSONException(error);
        }
        return result.optString("url", "").trim();
    }

    private static String artistsFor(JSONObject song) {
        JSONArray artists = song.optJSONArray("artist");
        if (artists == null || artists.length() == 0) {
            return nonEmpty(song.optString("artist", ""), "Unknown artist");
        }
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < artists.length(); index++) {
            Object artist = artists.opt(index);
            String name;
            if (artist instanceof JSONObject) {
                name = ((JSONObject) artist).optString("name", "");
            } else {
                name = String.valueOf(artist);
            }
            if (isBlank(name)) {
                continue;
            }
            if (result.length() > 0) {
                result.append(" / ");
            }
            result.append(name.trim());
        }
        return result.length() == 0 ? "Unknown artist" : result.toString();
    }

    private static long durationMsFor(JSONObject song) {
        long value = Math.max(0L, song.optLong("duration_ms", song.optLong("duration", 0L)));
        return value > 0L && value < 10_000L ? value * 1_000L : value;
    }

    private static int clampLimit(int limit) {
        return Math.max(1, Math.min(30, limit));
    }

    private static String encode(String value) throws IOException {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name());
        } catch (java.io.UnsupportedEncodingException exception) {
            throw new IOException("UTF-8 is unavailable", exception);
        }
    }

    private static boolean isHttpUrl(String value) {
        return value != null && (value.startsWith("https://") || value.startsWith("http://"));
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String nonEmpty(String value, String fallback) {
        return isBlank(value) ? fallback : value.trim();
    }

    private static final class RemoteTrackIds {
        private final String source;
        private final String urlId;

        private RemoteTrackIds(String source, String urlId) {
            this.source = source;
            this.urlId = urlId;
        }
    }
}
