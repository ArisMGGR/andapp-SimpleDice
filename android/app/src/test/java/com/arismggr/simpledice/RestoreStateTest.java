package com.arismggr.simpledice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RestoreStateTest {

    @Test
    public void acceptsValidCountsAndFaces() {
        assertTrue(MainActivity.isRestorable(new int[]{1}));
        assertTrue(MainActivity.isRestorable(new int[]{6, 5, 4, 3, 2}));
    }

    @Test
    public void rejectsBadCounts() {
        assertFalse(MainActivity.isRestorable(null));
        assertFalse(MainActivity.isRestorable(new int[0]));
        assertFalse(MainActivity.isRestorable(new int[]{1, 1, 1, 1, 1, 1}));
    }

    @Test
    public void rejectsFacesOutsideOneToSix() {
        assertFalse(MainActivity.isRestorable(new int[]{0}));
        assertFalse(MainActivity.isRestorable(new int[]{7}));
        assertFalse(MainActivity.isRestorable(new int[]{3, -1}));
    }
}
