package com.runegotchi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PetState
{
    private static final int MAX_RECENT_MESSAGES = 8;

    private CareStats careStats;
    private PetStage stage;
    private PetTrait trait;
    private final Satchel satchel;
    private final SkillInfluence skillInfluence;
    private final List<String> recentMessages;
    private int activeTicks;

    public PetState(
        CareStats careStats,
        PetStage stage,
        PetTrait trait,
        Satchel satchel,
        SkillInfluence skillInfluence,
        List<String> recentMessages,
        int activeTicks
    )
    {
        this.careStats = careStats == null ? CareStats.fresh() : careStats;
        this.stage = stage == null ? PetStage.HATCHLING : stage;
        this.trait = trait == null ? PetTrait.CURIOUS : trait;
        this.satchel = satchel == null ? new Satchel() : satchel;
        this.skillInfluence = skillInfluence == null ? new SkillInfluence() : skillInfluence;
        this.recentMessages = new ArrayList<>();
        if (recentMessages != null)
        {
            for (int i = recentMessages.size() - 1; i >= 0; i--)
            {
                addMessage(recentMessages.get(i));
            }
        }
        this.activeTicks = Math.max(0, activeTicks);
    }

    public static PetState fresh()
    {
        PetState state = new PetState(CareStats.fresh(), PetStage.HATCHLING, PetTrait.CURIOUS, null, null, null, 0);
        state.addMessage("A small companion has hatched and is watching your journey.");
        return state;
    }

    public CareStats getCareStats()
    {
        return careStats;
    }

    public void setCareStats(CareStats careStats)
    {
        this.careStats = careStats == null ? CareStats.fresh() : careStats;
    }

    public PetStage getStage()
    {
        return stage;
    }

    public void setStage(PetStage stage)
    {
        this.stage = stage == null ? PetStage.HATCHLING : stage;
    }

    public PetTrait getTrait()
    {
        return trait;
    }

    public void setTrait(PetTrait trait)
    {
        this.trait = trait == null ? PetTrait.CURIOUS : trait;
    }

    public Satchel getSatchel()
    {
        return satchel;
    }

    public SkillInfluence getSkillInfluence()
    {
        return skillInfluence;
    }

    public List<String> getRecentMessages()
    {
        return Collections.unmodifiableList(recentMessages);
    }

    public void addMessage(String message)
    {
        if (message == null || message.trim().isEmpty())
        {
            return;
        }

        recentMessages.add(0, message);
        while (recentMessages.size() > MAX_RECENT_MESSAGES)
        {
            recentMessages.remove(recentMessages.size() - 1);
        }
    }

    public int getActiveTicks()
    {
        return activeTicks;
    }

    public void incrementActiveTicks()
    {
        activeTicks++;
    }
}
