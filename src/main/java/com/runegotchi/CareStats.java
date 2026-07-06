package com.runegotchi;

public class CareStats
{
    private final int hunger;
    private final int happiness;
    private final int energy;
    private final int bond;

    public CareStats(int hunger, int happiness, int energy, int bond)
    {
        this.hunger = clamp(hunger);
        this.happiness = clamp(happiness);
        this.energy = clamp(energy);
        this.bond = clamp(bond);
    }

    public static CareStats fresh()
    {
        return new CareStats(80, 70, 80, 0);
    }

    public CareStats adjusted(int hungerDelta, int happinessDelta, int energyDelta, int bondDelta)
    {
        return new CareStats(
            hunger + hungerDelta,
            happiness + happinessDelta,
            energy + energyDelta,
            bond + bondDelta
        );
    }

    public int getHunger()
    {
        return hunger;
    }

    public int getHappiness()
    {
        return happiness;
    }

    public int getEnergy()
    {
        return energy;
    }

    public int getBond()
    {
        return bond;
    }

    private static int clamp(int value)
    {
        return Math.max(0, Math.min(100, value));
    }
}
