package com.arismggr.simpledice;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;

import java.util.Random;

/**
 * Plays the dice-roll sound effect and remembers whether the user muted it.
 *
 * Sounds: Kenney "Casino Audio" pack (CC0, kenney.nl). A single die uses the
 * "die throw" clips; two or more dice use the "dice throw" clips.
 */
public final class DiceSound {

    private static final int[] ONE_DIE = {
            R.raw.die_throw_1, R.raw.die_throw_2, R.raw.die_throw_3, R.raw.die_throw_4};
    private static final int[] MANY_DICE = {
            R.raw.dice_throw_1, R.raw.dice_throw_2, R.raw.dice_throw_3};

    // The recordings peak close to full scale; play them softer.
    private static final float VOLUME = 0.5f;

    private static final String PREFS = "settings";
    private static final String KEY_MUTED = "muted";

    private final SharedPreferences prefs;
    private final SoundPool pool;
    private final int[] oneDieIds;
    private final int[] manyDiceIds;
    // Picking which clip to play doesn't need to be secure.
    private final Random clipPicker = new Random();

    private boolean muted;

    public DiceSound(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        muted = prefs.getBoolean(KEY_MUTED, false);
        pool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        oneDieIds = load(context, ONE_DIE);
        manyDiceIds = load(context, MANY_DICE);
    }

    private int[] load(Context context, int[] resIds) {
        int[] ids = new int[resIds.length];
        for (int i = 0; i < resIds.length; i++) {
            ids[i] = pool.load(context, resIds[i], 1);
        }
        return ids;
    }

    /** Plays a throw sound that fits the number of dice being rolled. */
    public void playRoll(int diceCount) {
        if (muted) return;
        int[] ids = diceCount > 1 ? manyDiceIds : oneDieIds;
        pool.play(ids[clipPicker.nextInt(ids.length)], VOLUME, VOLUME, 1, 0, 1f);
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        prefs.edit().putBoolean(KEY_MUTED, muted).apply();
        if (muted) pool.autoPause();
    }

    public void release() {
        pool.release();
    }
}
