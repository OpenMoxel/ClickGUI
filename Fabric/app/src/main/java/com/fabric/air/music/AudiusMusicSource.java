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
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Official Audius REST implementation for public, read-only catalog and stream metadata. */
public final class AudiusMusicSource implements MusicCatalogSource {

    private static final String API_ROOT = "https://api.audius.co/v1";
    private static final String SOURCE_LABEL = "Audius";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final String USER_AGENT = "FabricMusic/1.0 (Android)";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "fabric-audius-api");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean released;

    @Override
    public void loadTrending(int limit, Callback<List<Track>> callback) {
        int safeLimit = clampLimit(limit);
        submit(() -> parseTracks(readText(API_ROOT + "/tracks/trending?limit=" + safeLimit)), callback);
    }

    @Override
    public void search(String query, int limit, Callback<List<Track>> callback) {
        String normalizedQuery = query == null ? "" : query.trim();
        if (normalizedQuery.isEmpty()) {
            loadTrending(limit, callback);
            return;
        }
        int safeLimit = clampLimit(limit);
        submit(() -> parseTracks(readText(API_ROOT + "/tracks/search?query="
                + URLEncoder.encode(normalizedQuery, StandardCharsets.UTF_8.name())
                + "&limit=" + safeLimit)), callback);
    }

    @Override
    public void fetchTrack(String trackId, Callback<Track> callback) {
        if (trackId == null || trackId.trim().isEmpty()) {
            dispatchFailure(callback, "This track is unavailable.");
            return;
        }
        submit(() -> parseSingleTrack(readText(API_ROOT + "/tracks/"
                + URLEncoder.encode(trackId, StandardCharsets.UTF_8.name()))), callback);
    }

    @Override
    public void loadArtwork(String artworkUrl, Callback<Bitmap> callback) {
        if (artworkUrl == null || artworkUrl.trim().isEmpty()) {
            dispatchSuccess(callback, null);
            return;
        }
        submit(() -> readBitmap(artworkUrl), callback);
    }

    @Override
    public void release() {
        released = true;
        networkExecutor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
    }

    private <T> void submit(Callable<T> task, Callback<T> callback) {
        if (released) {
            return;
        }
        networkExecutor.execute(() -> {
            try {
                T result = task.call();
                dispatchSuccess(callback, result);
            } catch (Exception exception) {
                dispatchFailure(callback, "Unable to load music. Check your connection and try again.");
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

    private List<Track> parseTracks(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        JSONArray items = root.optJSONArray("data");
        ArrayList<Track> result = new ArrayList<>();
        if (items == null) {
            return result;
        }
        for (int index = 0; index < items.length(); index++) {
            Track track = parseTrack(items.optJSONObject(index));
            if (track != null && track.isPlayable()) {
                result.add(track);
            }
        }
        return result;
    }

    private Track parseSingleTrack(String json) throws JSONException, IOException {
        JSONObject root = new JSONObject(json);
        Track track = parseTrack(root.optJSONObject("data"));
        if (track == null || !track.isPlayable()) {
            throw new IOException("Track is not streamable");
        }
        return track;
    }

    private Track parseTrack(JSONObject item) {
        if (item == null || !item.optBoolean("is_streamable", false)) {
            return null;
        }
        JSONObject stream = item.optJSONObject("stream");
        String streamUrl = stream == null ? "" : stream.optString("url", "");
        if (streamUrl.isEmpty()) {
            return null;
        }
        String id = item.optString("id", "");
        if (id.isEmpty() && item.has("track_id")) {
            id = String.valueOf(item.optLong("track_id", 0L));
        }
        JSONObject user = item.optJSONObject("user");
        String artist = user == null ? "" : user.optString("name", "");
        JSONObject artwork = item.optJSONObject("artwork");
        String artworkUrl = "";
        if (artwork != null) {
            artworkUrl = artwork.optString("480x480", "");
            if (artworkUrl.isEmpty()) {
                artworkUrl = artwork.optString("150x150", "");
            }
        }
        return new Track(id, item.optString("title", ""), artist, SOURCE_LABEL, artworkUrl,
                streamUrl, Math.max(0L, item.optLong("duration", 0L)) * 1_000L);
    }

    private String readText(String address) throws IOException {
        HttpURLConnection connection = openConnection(address);
        try (InputStream input = responseStream(connection);
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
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

    private Bitmap readBitmap(String address) throws IOException {
        HttpURLConnection connection = openConnection(address);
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

    private HttpURLConnection openConnection(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("Accept", "application/json, image/*, audio/*;q=0.8, */*;q=0.5");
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

    private static int clampLimit(int limit) {
        return Math.max(1, Math.min(30, limit));
    }
}
