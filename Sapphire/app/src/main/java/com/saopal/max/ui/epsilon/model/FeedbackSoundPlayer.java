/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.saopal.max.R;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/** Plays the short, non-blocking feedback sounds for catalog state changes. */
final class FeedbackSoundPlayer {
    private final SoundPool soundPool;
    private final Set<Integer> loadedSoundIds = new CopyOnWriteArraySet<>();
    private final int moduleEnableSound;
    private final int moduleDisableSound;
    private final int shortcutEnableSound;
    private final int shortcutDisableSound;

    FeedbackSoundPlayer(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .setAudioAttributes(attributes)
                .build();
        soundPool.setOnLoadCompleteListener((ignored, soundId, status) -> {
            if (status == 0) loadedSoundIds.add(soundId);
        });
        moduleEnableSound = soundPool.load(context, R.raw.module_enable, 1);
        moduleDisableSound = soundPool.load(context, R.raw.module_disable, 1);
        shortcutEnableSound = soundPool.load(context, R.raw.shortcut_enable, 1);
        shortcutDisableSound = soundPool.load(context, R.raw.shortcut_disable, 1);
    }

    void playModuleState(boolean enabled) {
        play(enabled ? moduleEnableSound : moduleDisableSound);
    }

    void playShortcutState(boolean enabled) {
        play(enabled ? shortcutEnableSound : shortcutDisableSound);
    }

    private void play(int soundId) {
        if (soundId > 0 && loadedSoundIds.contains(soundId)) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f);
        }
    }
}
