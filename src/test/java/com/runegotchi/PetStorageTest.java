package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import net.runelite.api.Skill;
import org.junit.Test;

public class PetStorageTest
{
    @Test
    public void serializesAndDeserializesState()
    {
        PetState state = PetState.fresh();
        state.setCareStats(new CareStats(11, 22, 33, 44));
        state.setStage(PetStage.COMPANION);
        state.setTrait(PetTrait.AQUATIC);
        state.getSatchel().add(SkillingFind.FISH_SNACK, 2);
        state.getSkillInfluence().add(Skill.FISHING, 1234);

        String json = PetStorage.toJson(state);
        PetState loaded = PetStorage.fromJson(json);

        assertEquals(11, loaded.getCareStats().getHunger());
        assertEquals(PetStage.COMPANION, loaded.getStage());
        assertEquals(PetTrait.AQUATIC, loaded.getTrait());
        assertEquals(2, loaded.getSatchel().count(SkillingFind.FISH_SNACK));
        assertEquals(1234, loaded.getSkillInfluence().get(Skill.FISHING));
    }

    @Test
    public void invalidJsonRecoversFreshState()
    {
        PetState loaded = PetStorage.fromJson("{broken");

        assertEquals(PetStage.HATCHLING, loaded.getStage());
        assertTrue(loaded.getRecentMessages().get(0).contains("hatched"));
    }
}
