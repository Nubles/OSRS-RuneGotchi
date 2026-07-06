package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.api.Skill;
import org.junit.Test;

public class PetEngineTest
{
    @Test
    public void activeTickDecaysOnlyWhenActive()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        engine.applyActiveTick(state, false);
        assertEquals(80, state.getCareStats().getHunger());

        for (int i = 0; i < 10; i++)
        {
            engine.applyActiveTick(state, true);
        }

        assertEquals(79, state.getCareStats().getHunger());
        assertEquals(10, state.getActiveTicks());
    }

    @Test
    public void skillingDiscoveryAddsSkillThemedFindAndInfluence()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        boolean found = engine.applySkillingXp(state, Skill.FISHING, 500, 100);

        assertTrue(found);
        assertEquals(1, state.getSatchel().count(SkillingFind.FISH_SNACK));
        assertEquals(500, state.getSkillInfluence().get(Skill.FISHING));
    }

    @Test
    public void perSkillCooldownPreventsSpam()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        assertTrue(engine.applySkillingXp(state, Skill.MINING, 500, 100));
        assertFalse(engine.applySkillingXp(state, Skill.MINING, 500, 101));
    }

    @Test
    public void feedConsumesFoodFindAndImprovesCare()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();
        state.setCareStats(new CareStats(40, 40, 40, 0));
        state.getSatchel().add(SkillingFind.FISH_SNACK, 1);

        assertTrue(engine.applyCareAction(state, CareAction.FEED));

        assertEquals(65, state.getCareStats().getHunger());
        assertEquals(0, state.getSatchel().count(SkillingFind.FISH_SNACK));
    }

    @Test
    public void strongestInfluenceUpdatesTraitAndStage()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        engine.applySkillingXp(state, Skill.MINING, 1500, 100);
        engine.applyEvolution(state);

        assertEquals(PetTrait.ROCKY, state.getTrait());
        assertEquals(PetStage.COMPANION, state.getStage());
    }
}
