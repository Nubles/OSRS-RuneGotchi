package com.runegotchi;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("runegotchi")
public interface RuneGotchiConfig extends Config
{
    @ConfigItem(
        keyName = "enableNotifications",
        name = "Enable notifications",
        description = "Show quiet RuneLite notifications when your companion finds something or changes."
    )
    default boolean enableNotifications()
    {
        return true;
    }
}
