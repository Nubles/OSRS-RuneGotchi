package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import net.runelite.api.Skill;
import org.junit.Test;

public class SkillInfluenceTest
{
    @Test
    public void addIgnoresNullSkillsAndNonPositiveAmounts()
    {
        SkillInfluence influence = new SkillInfluence();

        influence.add(null, 5);
        influence.add(Skill.FISHING, 0);
        influence.add(Skill.COOKING, -1);

        assertEquals(0, influence.get(null));
        assertEquals(0, influence.get(Skill.FISHING));
        assertEquals(0, influence.get(Skill.COOKING));
        assertNull(influence.strongest());
    }

    @Test
    public void strongestReturnsSkillWithHighestPositiveTotal()
    {
        SkillInfluence influence = new SkillInfluence();

        influence.add(Skill.FISHING, 2);
        influence.add(Skill.COOKING, 5);
        influence.add(Skill.FISHING, 4);

        assertEquals(6, influence.get(Skill.FISHING));
        assertSame(Skill.FISHING, influence.strongest());
    }
}
