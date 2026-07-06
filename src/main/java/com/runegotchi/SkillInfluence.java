package com.runegotchi;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.runelite.api.Skill;

public class SkillInfluence
{
    private final EnumMap<Skill, Integer> influence = new EnumMap<>(Skill.class);

    public void add(Skill skill, int amount)
    {
        influence.merge(skill, amount, Integer::sum);
    }

    public int get(Skill skill)
    {
        return influence.getOrDefault(skill, 0);
    }

    public Optional<Skill> strongest()
    {
        return influence.entrySet()
            .stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey);
    }

    public Map<Skill, Integer> asMap()
    {
        return Collections.unmodifiableMap(influence);
    }
}
