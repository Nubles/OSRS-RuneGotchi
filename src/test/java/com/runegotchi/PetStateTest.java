package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class PetStateTest
{
    @Test
    public void constructorPreservesProvidedState()
    {
        CareStats careStats = new CareStats(10, 20, 30, 40);
        Satchel satchel = new Satchel();
        SkillInfluence skillInfluence = new SkillInfluence();
        List<String> recentMessages = Arrays.asList("first", "second");

        PetState state = new PetState(
            careStats,
            PetStage.EVOLVED,
            PetTrait.EMBER,
            satchel,
            skillInfluence,
            recentMessages,
            12
        );

        assertSame(careStats, state.getCareStats());
        assertEquals(PetStage.EVOLVED, state.getStage());
        assertEquals(PetTrait.EMBER, state.getTrait());
        assertSame(satchel, state.getSatchel());
        assertSame(skillInfluence, state.getSkillInfluence());
        assertEquals(recentMessages, state.getRecentMessages());
        assertEquals(12, state.getActiveTicks());
    }

    @Test
    public void constructorDefaultsNullValuesAndClampsNegativeTicks()
    {
        PetState state = new PetState(null, null, null, null, null, null, -5);

        assertEquals(80, state.getCareStats().getHunger());
        assertEquals(PetStage.HATCHLING, state.getStage());
        assertEquals(PetTrait.CURIOUS, state.getTrait());
        assertEquals(0, state.getSatchel().asMap().size());
        assertEquals(0, state.getSkillInfluence().asMap().size());
        assertEquals(0, state.getRecentMessages().size());
        assertEquals(0, state.getActiveTicks());
    }

    @Test
    public void constructorNormalizesProvidedMessages()
    {
        List<String> recentMessages = Arrays.asList(
            "one",
            null,
            " ",
            "two",
            "three",
            "four",
            "five",
            "six",
            "seven",
            "eight",
            "nine",
            "ten"
        );

        PetState state = new PetState(null, null, null, null, null, recentMessages, 0);

        assertEquals(8, state.getRecentMessages().size());
        for (String message : state.getRecentMessages())
        {
            assertTrue(message != null);
            assertFalse(message.trim().isEmpty());
        }
        assertEquals(Arrays.asList("one", "two", "three", "four", "five", "six", "seven", "eight"), state.getRecentMessages());
    }
}
