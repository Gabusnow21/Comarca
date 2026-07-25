package com.gabus.dev.comarca.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import java.util.HashMap;
import java.util.Map;

public class CombatSoundManager {

    public enum SoundType {
        CARD_PLAY,
        ATTACK,
        DAMAGE_TAKEN,
        HEAL,
        MANA_USE,
        VICTORY,
        DEFEAT,
        BUTTON_CLICK,
        CARD_SELECT,
        TURN_END
    }

    private SoundPool soundPool;
    private final Map<SoundType, Integer> soundMap = new HashMap<>();
    private boolean isLoaded = false;
    private float masterVolume = 0.7f;
    private float sfxVolume = 0.8f;

    private static CombatSoundManager instance;

    public static CombatSoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new CombatSoundManager(context.getApplicationContext());
        }
        return instance;
    }

    private CombatSoundManager(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0) {
                isLoaded = true;
            }
        });

        loadSounds(context);
    }

    private void loadSounds(Context context) {
        String packageName = context.getPackageName();

        loadSound(context, packageName, SoundType.CARD_PLAY, "raw", "sfx_card_play");
        loadSound(context, packageName, SoundType.ATTACK, "raw", "sfx_attack");
        loadSound(context, packageName, SoundType.DAMAGE_TAKEN, "raw", "sfx_damage");
        loadSound(context, packageName, SoundType.HEAL, "raw", "sfx_heal");
        loadSound(context, packageName, SoundType.MANA_USE, "raw", "sfx_mana");
        loadSound(context, packageName, SoundType.VICTORY, "raw", "sfx_victory");
        loadSound(context, packageName, SoundType.DEFEAT, "raw", "sfx_defeat");
        loadSound(context, packageName, SoundType.BUTTON_CLICK, "raw", "sfx_click");
        loadSound(context, packageName, SoundType.CARD_SELECT, "raw", "sfx_card_select");
        loadSound(context, packageName, SoundType.TURN_END, "raw", "sfx_turn_end");
    }

    private void loadSound(Context context, String packageName, SoundType type,
                           String defType, String name) {
        try {
            int resId = context.getResources().getIdentifier(name, defType, packageName);
            if (resId != 0) {
                soundMap.put(type, soundPool.load(context, resId, 1));
            }
        } catch (Exception e) {
            // Sound file not found, skip silently
        }
    }

    public void play(SoundType type) {
        Integer soundId = soundMap.get(type);
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId,
                    sfxVolume * masterVolume,
                    sfxVolume * masterVolume,
                    1, 0, 1.0f);
        }
    }

    public void playWithPitch(SoundType type, float pitch) {
        Integer soundId = soundMap.get(type);
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId,
                    sfxVolume * masterVolume,
                    sfxVolume * masterVolume,
                    1, 0, pitch);
        }
    }

    public void setMasterVolume(float volume) {
        this.masterVolume = Math.max(0f, Math.min(1f, volume));
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, volume));
    }

    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        instance = null;
    }

    public boolean isLoaded() {
        return isLoaded;
    }
}
