package com.runegotchi;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CareStatsTest
{
    @Test
    public void clampKeepsStatsBetweenZeroAndOneHundred()
    {
        CareStats stats = new CareStats(150, -20, 101, -1);

        assertEquals(100, stats.getHunger());
        assertEquals(0, stats.getHappiness());
        assertEquals(100, stats.getEnergy());
        assertEquals(0, stats.getBond());
    }

    @Test
    public void adjustedReturnsNewClampedStats()
    {
        CareStats stats = new CareStats(50, 50, 50, 50);

        CareStats adjusted = stats.adjusted(-70, 80, -5, 60);

        assertEquals(0, adjusted.getHunger());
        assertEquals(100, adjusted.getHappiness());
        assertEquals(45, adjusted.getEnergy());
        assertEquals(100, adjusted.getBond());
        assertEquals(50, stats.getHunger());
    }
}
