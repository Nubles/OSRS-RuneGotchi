package com.runegotchi;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.StatChanged;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@PluginDescriptor(
    name = "Rune Gotchi",
    description = "Raise a cozy OSRS-flavored companion through skilling discoveries.",
    tags = {"skilling", "pet", "companion", "tamagotchi", "cosmetic"}
)
public class RuneGotchiPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private ConfigManager configManager;

    @Inject
    private Notifier notifier;

    @Inject
    private RuneGotchiConfig config;

    private final PetEngine engine = new PetEngine();
    private final PetStorage storage = new PetStorage();
    private final Map<Skill, Integer> lastXpBySkill = new EnumMap<>(Skill.class);
    private PetState state;
    private RuneGotchiPanel panel;
    private NavigationButton navigationButton;
    private int tick;

    @Provides
    RuneGotchiConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(RuneGotchiConfig.class);
    }

    @Override
    protected void startUp()
    {
        state = storage.load(configManager);
        panel = new RuneGotchiPanel(this::applyCareAction);
        panel.render(state);
        navigationButton = NavigationButton.builder()
            .tooltip("Rune Gotchi")
            .icon(createIcon())
            .priority(7)
            .panel(panel)
            .build();
        clientToolbar.addNavigation(navigationButton);
    }

    @Override
    protected void shutDown()
    {
        if (state != null)
        {
            storage.save(configManager, state);
        }
        if (navigationButton != null)
        {
            clientToolbar.removeNavigation(navigationButton);
        }
        navigationButton = null;
        panel = null;
        state = null;
        lastXpBySkill.clear();
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        tick++;
        if (state == null)
        {
            return;
        }
        engine.applyActiveTick(state, client.getGameState() == GameState.LOGGED_IN);
        saveAndRender();
    }

    @Subscribe
    public void onStatChanged(StatChanged event)
    {
        if (state == null || client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }
        Integer lastXp = lastXpBySkill.put(event.getSkill(), event.getXp());
        if (lastXp == null)
        {
            return;
        }

        boolean found = engine.applySkillingXp(state, event.getSkill(), event.getXp() - lastXp, tick);
        if (found && config.enableNotifications())
        {
            notifier.notify("Rune Gotchi found something while you were skilling.");
        }
        saveAndRender();
    }

    private void applyCareAction(CareAction action)
    {
        if (state == null)
        {
            return;
        }
        engine.applyCareAction(state, action);
        saveAndRender();
    }

    private void saveAndRender()
    {
        storage.save(configManager, state);
        if (panel != null)
        {
            panel.render(state);
        }
    }

    private static BufferedImage createIcon()
    {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(new Color(35, 30, 24));
        graphics.fillRoundRect(1, 1, 14, 14, 4, 4);
        graphics.setColor(new Color(119, 186, 120));
        graphics.fillOval(4, 4, 8, 8);
        graphics.setColor(new Color(238, 220, 151));
        graphics.fillOval(6, 6, 2, 2);
        graphics.fillOval(10, 6, 2, 2);
        graphics.dispose();
        return image;
    }
}


