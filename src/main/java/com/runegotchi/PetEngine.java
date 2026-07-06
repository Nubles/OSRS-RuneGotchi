package com.runegotchi;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

public class PetEngine
{
    private static final int DECAY_INTERVAL_TICKS = 10;
    private static final int DISCOVERY_COOLDOWN_TICKS = 50;

    private final Map<Skill, Integer> lastDiscoveryTick = new EnumMap<>(Skill.class);

    public void applyActiveTick(PetState state, boolean active)
    {
        if (state == null || !active)
        {
            return;
        }

        state.incrementActiveTicks();
        if (state.getActiveTicks() % DECAY_INTERVAL_TICKS == 0)
        {
            state.setCareStats(state.getCareStats().adjusted(-1, -1, -1, 1));
        }
    }

    public boolean applySkillingXp(PetState state, Skill skill, int xpGained, int currentTick)
    {
        if (state == null || skill == null || xpGained <= 0)
        {
            return false;
        }

        SkillingFind find = SkillingFind.forSkill(skill);
        if (find == null)
        {
            return false;
        }

        state.getSkillInfluence().add(skill, xpGained);
        Integer lastTick = lastDiscoveryTick.get(skill);
        if (lastTick != null && currentTick - lastTick < DISCOVERY_COOLDOWN_TICKS)
        {
            return false;
        }

        if (xpGained < 250)
        {
            return false;
        }

        lastDiscoveryTick.put(skill, currentTick);
        state.getSatchel().add(find, 1);
        state.addMessage("You found a " + find.getDisplayName() + " for your companion.");
        applyEvolution(state);
        return true;
    }

    public boolean applyCareAction(PetState state, CareAction action)
    {
        if (state == null || action == null)
        {
            return false;
        }

        SkillingFind find = SkillingFind.firstForAction(state.getSatchel(), action);
        if (find == null || !state.getSatchel().consume(find))
        {
            state.addMessage("No matching satchel find is ready for that.");
            return false;
        }

        state.setCareStats(find.applyTo(state.getCareStats()));
        state.addMessage("Your companion enjoyed the " + find.getDisplayName() + ".");
        applyEvolution(state);
        return true;
    }

    public void applyEvolution(PetState state)
    {
        if (state == null)
        {
            return;
        }

        Skill strongest = state.getSkillInfluence().strongest();
        PetTrait nextTrait = traitFor(strongest);
        if (nextTrait != state.getTrait())
        {
            state.setTrait(nextTrait);
            state.addMessage(nextTrait.getDescription());
        }

        int bond = state.getCareStats().getBond();
        if (bond >= 70)
        {
            state.setStage(PetStage.EVOLVED);
        }
        else if (strongest != null || bond >= 20)
        {
            state.setStage(PetStage.COMPANION);
        }
    }

    private static PetTrait traitFor(Skill skill)
    {
        if (skill == Skill.FISHING)
        {
            return PetTrait.AQUATIC;
        }
        if (skill == Skill.MINING)
        {
            return PetTrait.ROCKY;
        }
        if (skill == Skill.WOODCUTTING)
        {
            return PetTrait.WOODLAND;
        }
        if (skill == Skill.FIREMAKING)
        {
            return PetTrait.EMBER;
        }
        if (skill == Skill.COOKING)
        {
            return PetTrait.CULINARY;
        }
        return PetTrait.CURIOUS;
    }
}
