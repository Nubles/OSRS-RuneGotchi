package com.runegotchi;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import net.runelite.client.config.ConfigManager;

public class PetStorage
{
    private static final String GROUP = "runegotchi";
    private static final String KEY = "petState";
    private static final Gson GSON = new Gson();

    public PetState load(ConfigManager configManager)
    {
        String json = configManager.getConfiguration(GROUP, KEY);
        return fromJson(json);
    }

    public void save(ConfigManager configManager, PetState state)
    {
        configManager.setConfiguration(GROUP, KEY, toJson(state));
    }

    public static String toJson(PetState state)
    {
        StoredState stored = new StoredState();
        stored.hunger = state.getCareStats().getHunger();
        stored.happiness = state.getCareStats().getHappiness();
        stored.energy = state.getCareStats().getEnergy();
        stored.bond = state.getCareStats().getBond();
        stored.stage = state.getStage().name();
        stored.trait = state.getTrait().name();
        stored.activeTicks = state.getActiveTicks();
        stored.satchel = new LinkedHashMap<>();
        for (Map.Entry<SkillingFind, Integer> entry : state.getSatchel().asMap().entrySet())
        {
            stored.satchel.put(entry.getKey().name(), entry.getValue());
        }
        stored.influence = new LinkedHashMap<>();
        for (Map.Entry<Skill, Integer> entry : state.getSkillInfluence().asMap().entrySet())
        {
            stored.influence.put(entry.getKey().name(), entry.getValue());
        }
        stored.messages = new ArrayList<>(state.getRecentMessages());
        return GSON.toJson(stored);
    }

    public static PetState fromJson(String json)
    {
        if (json == null || json.trim().isEmpty())
        {
            return PetState.fresh();
        }

        try
        {
            StoredState stored = GSON.fromJson(json, StoredState.class);
            if (stored == null)
            {
                return PetState.fresh();
            }

            Satchel satchel = new Satchel();
            if (stored.satchel != null)
            {
                for (Map.Entry<String, Integer> entry : stored.satchel.entrySet())
                {
                    satchel.add(SkillingFind.valueOf(entry.getKey()), entry.getValue());
                }
            }

            SkillInfluence influence = new SkillInfluence();
            if (stored.influence != null)
            {
                for (Map.Entry<String, Integer> entry : stored.influence.entrySet())
                {
                    influence.add(Skill.valueOf(entry.getKey()), entry.getValue());
                }
            }

            return new PetState(
                new CareStats(stored.hunger, stored.happiness, stored.energy, stored.bond),
                PetStage.valueOf(stored.stage),
                PetTrait.valueOf(stored.trait),
                satchel,
                influence,
                stored.messages,
                stored.activeTicks
            );
        }
        catch (JsonSyntaxException | IllegalArgumentException | NullPointerException ex)
        {
            return PetState.fresh();
        }
    }

    private static class StoredState
    {
        int hunger;
        int happiness;
        int energy;
        int bond;
        int activeTicks;
        String stage;
        String trait;
        Map<String, Integer> satchel;
        Map<String, Integer> influence;
        List<String> messages;
    }
}
