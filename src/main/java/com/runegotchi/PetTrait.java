package com.runegotchi;

public enum PetTrait
{
    CURIOUS("Curious", "Your companion is watching the world with bright eyes."),
    AQUATIC("Aquatic", "Your companion smells faintly of river water and snacks."),
    ROCKY("Rocky", "Tiny mineral flecks have settled into your companion's hide."),
    WOODLAND("Woodland", "Soft leaves and bark curls seem to follow your companion around."),
    EMBER("Ember-touched", "A warm glow gathers around your companion when it is excited."),
    CULINARY("Snack-loving", "Your companion has developed excellent opinions about treats.");

    private final String displayName;
    private final String description;

    PetTrait(String displayName, String description)
    {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public String getDescription()
    {
        return description;
    }
}
