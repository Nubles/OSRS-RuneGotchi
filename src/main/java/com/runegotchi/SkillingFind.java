package com.runegotchi;

import net.runelite.api.Skill;

public enum SkillingFind
{
    FISH_SNACK("Fish snack", Skill.FISHING, CareAction.FEED, 25, 4, 0, 2),
    WARM_TREAT("Warm treat", Skill.COOKING, CareAction.FEED, 18, 10, 0, 2),
    BARK_TOY("Bark toy", Skill.WOODCUTTING, CareAction.PLAY, 0, 18, -3, 3),
    WARM_ASH("Warm ash", Skill.FIREMAKING, CareAction.REST, 0, 4, 18, 2),
    ORE_CHIP("Ore chip", Skill.MINING, CareAction.DECORATE, 0, 8, 0, 5);

    private final String displayName;
    private final Skill skill;
    private final CareAction action;
    private final int hungerDelta;
    private final int happinessDelta;
    private final int energyDelta;
    private final int bondDelta;

    SkillingFind(String displayName, Skill skill, CareAction action, int hungerDelta, int happinessDelta, int energyDelta, int bondDelta)
    {
        this.displayName = displayName;
        this.skill = skill;
        this.action = action;
        this.hungerDelta = hungerDelta;
        this.happinessDelta = happinessDelta;
        this.energyDelta = energyDelta;
        this.bondDelta = bondDelta;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public Skill getSkill()
    {
        return skill;
    }

    public CareAction getAction()
    {
        return action;
    }

    public CareStats applyTo(CareStats stats)
    {
        return stats.adjusted(hungerDelta, happinessDelta, energyDelta, bondDelta);
    }

    public static SkillingFind forSkill(Skill skill)
    {
        for (SkillingFind find : values())
        {
            if (find.skill == skill)
            {
                return find;
            }
        }
        return null;
    }

    public static SkillingFind firstForAction(Satchel satchel, CareAction action)
    {
        if (satchel == null || action == null)
        {
            return null;
        }

        for (SkillingFind find : values())
        {
            if (find.action == action && satchel.count(find) > 0)
            {
                return find;
            }
        }
        return null;
    }
}
