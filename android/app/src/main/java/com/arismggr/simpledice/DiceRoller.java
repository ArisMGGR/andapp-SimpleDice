package com.arismggr.simpledice;

import java.security.SecureRandom;

/**
 * Rolls fair six-sided dice.
 *
 * Uses {@link SecureRandom}, which on Android is seeded from the kernel's
 * entropy pool (/dev/urandom), so results are unpredictable rather than
 * coming from a time-seeded pseudo-random sequence. {@code nextInt(6)} uses
 * rejection sampling, so every face has exactly the same 1-in-6 chance
 * (no modulo bias).
 */
public final class DiceRoller {

    public static final int SIDES = 6;

    private final SecureRandom random = new SecureRandom();

    /** Returns a value from 1 to 6, each equally likely. */
    public int roll() {
        return random.nextInt(SIDES) + 1;
    }
}
