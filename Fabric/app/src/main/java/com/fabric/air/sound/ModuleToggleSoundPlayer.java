package com.fabric.air;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/** Small UI-feedback player shared by every module toggle entry point. */
final class ModuleToggleSoundPlayer {

    private final SoundPool soundPool;
    private int onSoundId;
    private int offSoundId;
    private boolean onLoaded;
    private boolean offLoaded;
    private Boolean pendingEnabled;
    private boolean released;

    ModuleToggleSoundPlayer(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setAudioAttributes(attributes)
                .setMaxStreams(2)
                .build();
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status != 0 || released) {
                return;
            }
            if (sampleId == onSoundId) {
                onLoaded = true;
            } else if (sampleId == offSoundId) {
                offLoaded = true;
            }
            if (pendingEnabled != null && isLoaded(pendingEnabled)) {
                boolean enabled = pendingEnabled;
                pendingEnabled = null;
                play(enabled);
            }
        });
        onSoundId = soundPool.load(context, R.raw.celestial_on, 1);
        offSoundId = soundPool.load(context, R.raw.celestial_off, 1);
    }

    void play(boolean enabled) {
        if (released) {
            return;
        }
        int soundId = enabled ? onSoundId : offSoundId;
        if (soundId == 0 || !isLoaded(enabled)) {
            pendingEnabled = enabled;
            return;
        }
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f);
    }

    private boolean isLoaded(boolean enabled) {
        return enabled ? onLoaded : offLoaded;
    }

    void release() {
        if (released) {
            return;
        }
        released = true;
        soundPool.release();
    }
}
