package com.runegotchi;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

public class SkillInfluence
{
    private final EnumMap<Skill, Integer> influence = new EnumMap<>(Skill.class);

    public void add(Skill skill, int amount)
    {
        if (skill == null || amount <= 0)
        {
            return;
        }

        influence.merge(skill, amount, Integer::sum);
    }

    public int get(Skill skill)
    {
        return influence.getOrDefault(skill, 0);
    }

    public Skill strongest()
    {
        return influence.entrySet()
            .stream()
            .filter(entry -> entry.getValue() > 0)
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    public Map<Skill, Integer> asMap()
    {
        return Collections.unmodifiableMap(influence);
    }
}
