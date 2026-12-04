package com.arismggr.simpledice;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DiceRollerTest {

    @Test
    public void rollsStayInRangeAndHitEveryFace() {
        DiceRoller roller = new DiceRoller();
        boolean[] seen = new boolean[DiceRoller.SIDES + 1];
        for (int i = 0; i < 6000; i++) {
            int v = roller.roll();
            assertTrue("out of range: " + v, v >= 1 && v <= DiceRoller.SIDES);
            seen[v] = true;
        }
        for (int face = 1; face <= DiceRoller.SIDES; face++) {
            assertTrue("face never rolled: " + face, seen[face]);
        }
    }
}
