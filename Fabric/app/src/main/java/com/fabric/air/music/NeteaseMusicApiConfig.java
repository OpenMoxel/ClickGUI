package com.fabric.air;

/** Connection settings for the GD Music endpoint supplied with MusicBox. */
public final class NeteaseMusicApiConfig {

    public static final String BASE_URL = "https://music-api.gdstudio.xyz/api.php";
    public static final String SOURCE = "netease";
    public static final String PLAYBACK_BITRATE = "320";
    public static final int CONNECT_TIMEOUT_MS = 8_000;
    public static final int READ_TIMEOUT_MS = 12_000;

    private NeteaseMusicApiConfig() {
    }
}
