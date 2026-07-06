package com.runegotchi;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.runelite.client.ui.PluginPanel;

public class RuneGotchiPanel extends PluginPanel
{
    private final JLabel name = new JLabel();
    private final JLabel trait = new JLabel();
    private final JProgressBar hunger = bar();
    private final JProgressBar happiness = bar();
    private final JProgressBar energy = bar();
    private final JProgressBar bond = bar();
    private final JTextArea satchel = new JTextArea();
    private final JTextArea messages = new JTextArea();

    public RuneGotchiPanel(Consumer<CareAction> onAction)
    {
        setLayout(new BorderLayout(0, 8));

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 4));
        top.add(name);
        top.add(trait);
        top.add(labelled("Hunger", hunger));
        top.add(labelled("Happiness", happiness));
        top.add(labelled("Energy", energy));
        top.add(labelled("Bond", bond));

        JPanel buttons = new JPanel(new GridLayout(0, 2, 4, 4));
        buttons.add(button("Feed", CareAction.FEED, onAction));
        buttons.add(button("Play", CareAction.PLAY, onAction));
        buttons.add(button("Rest", CareAction.REST, onAction));
        buttons.add(button("Decorate", CareAction.DECORATE, onAction));
        top.add(buttons);

        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 1, 0, 6));
        satchel.setEditable(false);
        satchel.setLineWrap(true);
        satchel.setWrapStyleWord(true);
        messages.setEditable(false);
        messages.setLineWrap(true);
        messages.setWrapStyleWord(true);
        center.add(new JScrollPane(satchel));
        center.add(new JScrollPane(messages));
        add(center, BorderLayout.CENTER);
    }

    public void render(PetState state)
    {
        name.setText("Rune Gotchi: " + state.getStage());
        trait.setText(state.getTrait().getDisplayName());
        CareStats stats = state.getCareStats();
        hunger.setValue(stats.getHunger());
        happiness.setValue(stats.getHappiness());
        energy.setValue(stats.getEnergy());
        bond.setValue(stats.getBond());
        satchel.setText(renderSatchel(state));
        messages.setText(String.join("\n\n", state.getRecentMessages()));
        messages.setCaretPosition(0);
    }

    private static String renderSatchel(PetState state)
    {
        StringBuilder builder = new StringBuilder("Satchel\n");
        for (Map.Entry<SkillingFind, Integer> entry : state.getSatchel().asMap().entrySet())
        {
            builder.append(entry.getKey().getDisplayName()).append(": ").append(entry.getValue()).append('\n');
        }
        if (state.getSatchel().asMap().isEmpty())
        {
            builder.append("No skilling finds yet.");
        }
        return builder.toString();
    }

    private static JProgressBar bar()
    {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        return bar;
    }

    private static JPanel labelled(String label, JProgressBar bar)
    {
        JPanel panel = new JPanel(new BorderLayout(4, 0));
        panel.add(new JLabel(label), BorderLayout.WEST);
        panel.add(bar, BorderLayout.CENTER);
        return panel;
    }

    private static JButton button(String label, CareAction action, Consumer<CareAction> onAction)
    {
        JButton button = new JButton(label);
        button.addActionListener(event -> onAction.accept(action));
        return button;
    }
}
