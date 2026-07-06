# Rune Gotchi Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a fresh RuneLite external plugin where one cozy OSRS-flavored companion gains plugin-only skilling finds, care stats, and evolving traits while the player is logged in and active.

**Architecture:** Create a standalone Java 11 RuneLite plugin project in the empty `OSRS-RuneGotchi` repository. Keep the RuneLite entry point thin and put deterministic game-like behavior in testable model and engine classes.

**Tech Stack:** Java 11, Gradle, RuneLite client APIs, Swing `PluginPanel`, JUnit 4, RuneLite `ConfigManager` storage.

---

## File Structure

- Create `settings.gradle`: Gradle project name.
- Create `build.gradle`: Java/RuneLite dependencies and developer run task.
- Create `runelite-plugin.properties`: external plugin metadata.
- Create `README.md`: user-facing description and safety notes.
- Create `LICENSE`: MIT license text.
- Create `src/dev/java/com/runegotchi/RuneGotchiPluginRunner.java`: developer-mode launcher.
- Create `src/main/java/com/runegotchi/RuneGotchiPlugin.java`: RuneLite plugin entry point, toolbar button, event wiring, save/load, panel refresh.
- Create `src/main/java/com/runegotchi/RuneGotchiConfig.java`: notification and discovery options.
- Create `src/main/java/com/runegotchi/RuneGotchiPanel.java`: side-panel UI for pet status, care actions, satchel, and messages.
- Create `src/main/java/com/runegotchi/CareStats.java`: bounded hunger, happiness, energy, and bond values.
- Create `src/main/java/com/runegotchi/PetState.java`: persisted companion state.
- Create `src/main/java/com/runegotchi/PetStage.java`: hatchling/companion/evolved stages.
- Create `src/main/java/com/runegotchi/PetTrait.java`: current dominant trait labels.
- Create `src/main/java/com/runegotchi/SkillInfluence.java`: per-skill influence counters.
- Create `src/main/java/com/runegotchi/Satchel.java`: plugin-only resource counts.
- Create `src/main/java/com/runegotchi/SkillingFind.java`: find definitions and effects.
- Create `src/main/java/com/runegotchi/CareAction.java`: panel actions.
- Create `src/main/java/com/runegotchi/PetEngine.java`: pure logic for ticks, skilling finds, actions, evolution, and messages.
- Create `src/main/java/com/runegotchi/PetStorage.java`: compact JSON save/load through `ConfigManager`.
- Create `src/test/java/com/runegotchi/CareStatsTest.java`: stat bounds tests.
- Create `src/test/java/com/runegotchi/PetEngineTest.java`: decay, discoveries, action, and evolution tests.
- Create `src/test/java/com/runegotchi/PetStorageTest.java`: JSON round-trip and recovery tests.

---

### Task 1: Scaffold Gradle RuneLite Plugin Project

**Files:**
- Create: `settings.gradle`
- Create: `build.gradle`
- Create: `runelite-plugin.properties`
- Create: `README.md`
- Create: `LICENSE`
- Create: `src/dev/java/com/runegotchi/RuneGotchiPluginRunner.java`

- [ ] **Step 1: Create project metadata**

Add `settings.gradle`:

```gradle
rootProject.name = 'osrs-runegotchi'
```

Add `build.gradle`:

```gradle
plugins {
    id 'java'
}

repositories {
    mavenLocal()
    maven {
        url = 'https://repo.runelite.net'
        content {
            includeGroupByRegex("net\\.runelite.*")
        }
    }
    mavenCentral()
}

def runeLiteVersion = 'latest.release'
def pluginMainClass = 'com.runegotchi.RuneGotchiPluginRunner'

sourceSets {
    dev {
        java.srcDir 'src/dev/java'
        compileClasspath += sourceSets.main.output
        runtimeClasspath += output + compileClasspath
    }
}

dependencies {
    compileOnly group: 'net.runelite', name: 'client', version: runeLiteVersion
    devImplementation group: 'net.runelite', name: 'client', version: runeLiteVersion
    devImplementation group: 'net.runelite', name: 'jshell', version: runeLiteVersion
    testImplementation 'junit:junit:4.13.2'
}

group = 'com.runegotchi'
version = '1.0.0'

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
    options.release.set(11)
}

tasks.register('run', JavaExec) {
    classpath = sourceSets.dev.runtimeClasspath
    mainClass = pluginMainClass
    jvmArgs '-ea'
    args '--developer-mode', '--debug'
}
```

Add `runelite-plugin.properties`:

```properties
displayName=Rune Gotchi
author=Nubles
description=Raise a cozy OSRS-flavored companion through plugin-only skilling discoveries.
tags=skilling,pet,companion,tamagotchi,cosmetic
plugins=com.runegotchi.RuneGotchiPlugin
version=
build=standard
```

- [ ] **Step 2: Create README and license**

Add `README.md`:

```markdown
# Rune Gotchi

Rune Gotchi is a cozy RuneLite external plugin where you raise one OSRS-flavored companion while playing.

The companion lives in a side panel, finds plugin-only treats while you skill, and develops traits from your strongest skilling influences. Care progress only changes while you are logged in and actively playing.

## MVP

- One evolving companion
- Hunger, happiness, energy, and bond care stats
- Plugin-only satchel discoveries from Fishing, Cooking, Woodcutting, Firemaking, and Mining
- Side-panel actions for feed, play, rest, and decorate
- Local state persistence

## Safety

Rune Gotchi only reads local client state and updates plugin-owned state. It never clicks, withdraws, equips, changes menus, uses real inventory items, sends commands, or automates gameplay.
```

Add `LICENSE`:

```text
MIT License

Copyright (c) 2026 Nubles

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

- [ ] **Step 3: Create developer runner**

Add `src/dev/java/com/runegotchi/RuneGotchiPluginRunner.java`:

```java
package com.runegotchi;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class RuneGotchiPluginRunner
{
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(RuneGotchiPlugin.class);
        RuneLite.main(args);
    }
}
```

- [ ] **Step 4: Commit scaffold**

Run:

```powershell
git add settings.gradle build.gradle runelite-plugin.properties README.md LICENSE src/dev/java/com/runegotchi/RuneGotchiPluginRunner.java
git commit -m "chore: scaffold Rune Gotchi plugin"
```

Expected: a commit containing only project scaffold files.

---

### Task 2: Add Core Model Types With Tests

**Files:**
- Create: `src/main/java/com/runegotchi/CareStats.java`
- Create: `src/main/java/com/runegotchi/PetStage.java`
- Create: `src/main/java/com/runegotchi/PetTrait.java`
- Create: `src/main/java/com/runegotchi/CareAction.java`
- Create: `src/main/java/com/runegotchi/Satchel.java`
- Create: `src/main/java/com/runegotchi/SkillInfluence.java`
- Create: `src/main/java/com/runegotchi/PetState.java`
- Create: `src/test/java/com/runegotchi/CareStatsTest.java`

- [ ] **Step 1: Write failing care stat tests**

Add `src/test/java/com/runegotchi/CareStatsTest.java`:

```java
package com.runegotchi;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CareStatsTest
{
    @Test
    public void clampKeepsStatsBetweenZeroAndOneHundred()
    {
        CareStats stats = new CareStats(150, -20, 101, -1);

        assertEquals(100, stats.getHunger());
        assertEquals(0, stats.getHappiness());
        assertEquals(100, stats.getEnergy());
        assertEquals(0, stats.getBond());
    }

    @Test
    public void adjustedReturnsNewClampedStats()
    {
        CareStats stats = new CareStats(50, 50, 50, 50);

        CareStats adjusted = stats.adjusted(-70, 80, -5, 60);

        assertEquals(0, adjusted.getHunger());
        assertEquals(100, adjusted.getHappiness());
        assertEquals(45, adjusted.getEnergy());
        assertEquals(100, adjusted.getBond());
        assertEquals(50, stats.getHunger());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run:

```powershell
gradle test --tests com.runegotchi.CareStatsTest
```

Expected: compilation fails because `CareStats` does not exist.

- [ ] **Step 3: Implement core model classes**

Add `src/main/java/com/runegotchi/CareStats.java`:

```java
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
        return new CareStats(hunger + hungerDelta, happiness + happinessDelta, energy + energyDelta, bond + bondDelta);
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
```

Add `src/main/java/com/runegotchi/PetStage.java`:

```java
package com.runegotchi;

public enum PetStage
{
    HATCHLING,
    COMPANION,
    EVOLVED
}
```

Add `src/main/java/com/runegotchi/PetTrait.java`:

```java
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
```

Add `src/main/java/com/runegotchi/CareAction.java`:

```java
package com.runegotchi;

public enum CareAction
{
    FEED,
    PLAY,
    REST,
    DECORATE
}
```

Add `src/main/java/com/runegotchi/Satchel.java`:

```java
package com.runegotchi;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Satchel
{
    private final EnumMap<SkillingFind, Integer> counts = new EnumMap<>(SkillingFind.class);

    public int count(SkillingFind find)
    {
        Integer count = counts.get(find);
        return count == null ? 0 : count;
    }

    public void add(SkillingFind find, int amount)
    {
        if (amount <= 0)
        {
            return;
        }
        counts.put(find, count(find) + amount);
    }

    public boolean consume(SkillingFind find)
    {
        int current = count(find);
        if (current <= 0)
        {
            return false;
        }
        if (current == 1)
        {
            counts.remove(find);
        }
        else
        {
            counts.put(find, current - 1);
        }
        return true;
    }

    public Map<SkillingFind, Integer> asMap()
    {
        return Collections.unmodifiableMap(counts);
    }
}
```

Add `src/main/java/com/runegotchi/SkillInfluence.java`:

```java
package com.runegotchi;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

public class SkillInfluence
{
    private final EnumMap<Skill, Integer> totals = new EnumMap<>(Skill.class);

    public void add(Skill skill, int amount)
    {
        if (skill == null || amount <= 0)
        {
            return;
        }
        totals.put(skill, get(skill) + amount);
    }

    public int get(Skill skill)
    {
        Integer value = totals.get(skill);
        return value == null ? 0 : value;
    }

    public Skill strongest()
    {
        Skill strongest = null;
        int highest = 0;
        for (Map.Entry<Skill, Integer> entry : totals.entrySet())
        {
            if (entry.getValue() > highest)
            {
                strongest = entry.getKey();
                highest = entry.getValue();
            }
        }
        return strongest;
    }

    public Map<Skill, Integer> asMap()
    {
        return Collections.unmodifiableMap(totals);
    }
}
```

Add `src/main/java/com/runegotchi/PetState.java`:

```java
package com.runegotchi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PetState
{
    private CareStats careStats;
    private PetStage stage;
    private PetTrait trait;
    private final Satchel satchel;
    private final SkillInfluence skillInfluence;
    private final List<String> recentMessages;
    private int activeTicks;

    public PetState(CareStats careStats, PetStage stage, PetTrait trait, Satchel satchel, SkillInfluence skillInfluence, List<String> recentMessages, int activeTicks)
    {
        this.careStats = careStats == null ? CareStats.fresh() : careStats;
        this.stage = stage == null ? PetStage.HATCHLING : stage;
        this.trait = trait == null ? PetTrait.CURIOUS : trait;
        this.satchel = satchel == null ? new Satchel() : satchel;
        this.skillInfluence = skillInfluence == null ? new SkillInfluence() : skillInfluence;
        this.recentMessages = new ArrayList<>();
        if (recentMessages != null)
        {
            this.recentMessages.addAll(recentMessages);
        }
        this.activeTicks = Math.max(0, activeTicks);
    }

    public static PetState fresh()
    {
        PetState state = new PetState(CareStats.fresh(), PetStage.HATCHLING, PetTrait.CURIOUS, new Satchel(), new SkillInfluence(), Collections.emptyList(), 0);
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
        while (recentMessages.size() > 8)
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
```

- [ ] **Step 4: Run model tests**

Run:

```powershell
gradle test --tests com.runegotchi.CareStatsTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit model foundation**

Run:

```powershell
git add src/main/java/com/runegotchi src/test/java/com/runegotchi/CareStatsTest.java
git commit -m "feat: add Rune Gotchi model state"
```

Expected: a commit containing model classes and care stat tests.

---

### Task 3: Add Skilling Find Definitions And Pet Engine

**Files:**
- Create: `src/main/java/com/runegotchi/SkillingFind.java`
- Create: `src/main/java/com/runegotchi/PetEngine.java`
- Create: `src/test/java/com/runegotchi/PetEngineTest.java`

- [ ] **Step 1: Write failing engine tests**

Add `src/test/java/com/runegotchi/PetEngineTest.java`:

```java
package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.api.Skill;
import org.junit.Test;

public class PetEngineTest
{
    @Test
    public void activeTickDecaysOnlyWhenActive()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        engine.applyActiveTick(state, false);
        assertEquals(80, state.getCareStats().getHunger());

        for (int i = 0; i < 10; i++)
        {
            engine.applyActiveTick(state, true);
        }

        assertEquals(79, state.getCareStats().getHunger());
        assertEquals(10, state.getActiveTicks());
    }

    @Test
    public void skillingDiscoveryAddsSkillThemedFindAndInfluence()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        boolean found = engine.applySkillingXp(state, Skill.FISHING, 500, 100);

        assertTrue(found);
        assertEquals(1, state.getSatchel().count(SkillingFind.FISH_SNACK));
        assertEquals(500, state.getSkillInfluence().get(Skill.FISHING));
    }

    @Test
    public void perSkillCooldownPreventsSpam()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        assertTrue(engine.applySkillingXp(state, Skill.MINING, 500, 100));
        assertFalse(engine.applySkillingXp(state, Skill.MINING, 500, 101));
    }

    @Test
    public void feedConsumesFoodFindAndImprovesCare()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();
        state.setCareStats(new CareStats(40, 40, 40, 0));
        state.getSatchel().add(SkillingFind.FISH_SNACK, 1);

        assertTrue(engine.applyCareAction(state, CareAction.FEED));

        assertEquals(65, state.getCareStats().getHunger());
        assertEquals(0, state.getSatchel().count(SkillingFind.FISH_SNACK));
    }

    @Test
    public void strongestInfluenceUpdatesTraitAndStage()
    {
        PetEngine engine = new PetEngine();
        PetState state = PetState.fresh();

        engine.applySkillingXp(state, Skill.MINING, 1500, 100);
        engine.applyEvolution(state);

        assertEquals(PetTrait.ROCKY, state.getTrait());
        assertEquals(PetStage.COMPANION, state.getStage());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run:

```powershell
gradle test --tests com.runegotchi.PetEngineTest
```

Expected: compilation fails because `SkillingFind` and `PetEngine` do not exist.

- [ ] **Step 3: Implement skilling finds**

Add `src/main/java/com/runegotchi/SkillingFind.java`:

```java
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
```

- [ ] **Step 4: Implement pet engine**

Add `src/main/java/com/runegotchi/PetEngine.java`:

```java
package com.runegotchi;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;

public class PetEngine
{
    private static final int DECAY_INTERVAL_TICKS = 10;
    private static final int DISCOVERY_COOLDOWN_TICKS = 50;
    private final Map<Skill, Integer> lastDiscoveryTick = new EnumMap<>(Skill.class);

    public void applyActiveTick(PetState state, boolean active)
    {
        if (state == null || !active)
        {
            return;
        }

        state.incrementActiveTicks();
        if (state.getActiveTicks() % DECAY_INTERVAL_TICKS == 0)
        {
            state.setCareStats(state.getCareStats().adjusted(-1, -1, -1, 1));
        }
    }

    public boolean applySkillingXp(PetState state, Skill skill, int xpGained, int currentTick)
    {
        if (state == null || skill == null || xpGained <= 0)
        {
            return false;
        }

        SkillingFind find = SkillingFind.forSkill(skill);
        if (find == null)
        {
            return false;
        }

        state.getSkillInfluence().add(skill, xpGained);
        Integer lastTick = lastDiscoveryTick.get(skill);
        if (lastTick != null && currentTick - lastTick < DISCOVERY_COOLDOWN_TICKS)
        {
            return false;
        }

        if (xpGained < 250)
        {
            return false;
        }

        lastDiscoveryTick.put(skill, currentTick);
        state.getSatchel().add(find, 1);
        state.addMessage("You found a " + find.getDisplayName() + " for your companion.");
        applyEvolution(state);
        return true;
    }

    public boolean applyCareAction(PetState state, CareAction action)
    {
        if (state == null || action == null)
        {
            return false;
        }

        SkillingFind find = SkillingFind.firstForAction(state.getSatchel(), action);
        if (find == null || !state.getSatchel().consume(find))
        {
            state.addMessage("No matching satchel find is ready for that.");
            return false;
        }

        state.setCareStats(find.applyTo(state.getCareStats()));
        state.addMessage("Your companion enjoyed the " + find.getDisplayName() + ".");
        applyEvolution(state);
        return true;
    }

    public void applyEvolution(PetState state)
    {
        Skill strongest = state.getSkillInfluence().strongest();
        PetTrait nextTrait = traitFor(strongest);
        if (nextTrait != state.getTrait())
        {
            state.setTrait(nextTrait);
            state.addMessage(nextTrait.getDescription());
        }

        int bond = state.getCareStats().getBond();
        if (bond >= 70)
        {
            state.setStage(PetStage.EVOLVED);
        }
        else if (strongest != null || bond >= 20)
        {
            state.setStage(PetStage.COMPANION);
        }
    }

    private static PetTrait traitFor(Skill skill)
    {
        if (skill == Skill.FISHING)
        {
            return PetTrait.AQUATIC;
        }
        if (skill == Skill.MINING)
        {
            return PetTrait.ROCKY;
        }
        if (skill == Skill.WOODCUTTING)
        {
            return PetTrait.WOODLAND;
        }
        if (skill == Skill.FIREMAKING)
        {
            return PetTrait.EMBER;
        }
        if (skill == Skill.COOKING)
        {
            return PetTrait.CULINARY;
        }
        return PetTrait.CURIOUS;
    }
}
```

- [ ] **Step 5: Run engine tests**

Run:

```powershell
gradle test --tests com.runegotchi.PetEngineTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 6: Commit engine**

Run:

```powershell
git add src/main/java/com/runegotchi/SkillingFind.java src/main/java/com/runegotchi/PetEngine.java src/test/java/com/runegotchi/PetEngineTest.java
git commit -m "feat: add Rune Gotchi pet engine"
```

Expected: a commit containing skilling find and engine behavior.

---

### Task 4: Add Local Storage

**Files:**
- Create: `src/main/java/com/runegotchi/PetStorage.java`
- Create: `src/test/java/com/runegotchi/PetStorageTest.java`

- [ ] **Step 1: Write failing storage tests**

Add `src/test/java/com/runegotchi/PetStorageTest.java`:

```java
package com.runegotchi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import net.runelite.api.Skill;
import org.junit.Test;

public class PetStorageTest
{
    @Test
    public void serializesAndDeserializesState()
    {
        PetState state = PetState.fresh();
        state.setCareStats(new CareStats(11, 22, 33, 44));
        state.setStage(PetStage.COMPANION);
        state.setTrait(PetTrait.AQUATIC);
        state.getSatchel().add(SkillingFind.FISH_SNACK, 2);
        state.getSkillInfluence().add(Skill.FISHING, 1234);

        String json = PetStorage.toJson(state);
        PetState loaded = PetStorage.fromJson(json);

        assertEquals(11, loaded.getCareStats().getHunger());
        assertEquals(PetStage.COMPANION, loaded.getStage());
        assertEquals(PetTrait.AQUATIC, loaded.getTrait());
        assertEquals(2, loaded.getSatchel().count(SkillingFind.FISH_SNACK));
        assertEquals(1234, loaded.getSkillInfluence().get(Skill.FISHING));
    }

    @Test
    public void invalidJsonRecoversFreshState()
    {
        PetState loaded = PetStorage.fromJson("{broken");

        assertEquals(PetStage.HATCHLING, loaded.getStage());
        assertTrue(loaded.getRecentMessages().get(0).contains("hatched"));
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run:

```powershell
gradle test --tests com.runegotchi.PetStorageTest
```

Expected: compilation fails because `PetStorage` does not exist.

- [ ] **Step 3: Implement compact JSON storage**

Add `src/main/java/com/runegotchi/PetStorage.java`:

```java
package com.runegotchi;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.EnumMap;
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
        stored.satchel = new EnumMap<>(state.getSatchel().asMap());
        stored.influence = new EnumMap<>(state.getSkillInfluence().asMap());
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
                for (Map.Entry<SkillingFind, Integer> entry : stored.satchel.entrySet())
                {
                    satchel.add(entry.getKey(), entry.getValue());
                }
            }

            SkillInfluence influence = new SkillInfluence();
            if (stored.influence != null)
            {
                for (Map.Entry<Skill, Integer> entry : stored.influence.entrySet())
                {
                    influence.add(entry.getKey(), entry.getValue());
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
        EnumMap<SkillingFind, Integer> satchel;
        EnumMap<Skill, Integer> influence;
        List<String> messages;
    }
}
```

- [ ] **Step 4: Run storage tests**

Run:

```powershell
gradle test --tests com.runegotchi.PetStorageTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit storage**

Run:

```powershell
git add src/main/java/com/runegotchi/PetStorage.java src/test/java/com/runegotchi/PetStorageTest.java
git commit -m "feat: persist Rune Gotchi state"
```

Expected: a commit containing JSON storage and recovery tests.

---

### Task 5: Add Plugin Entry Point And Config

**Files:**
- Create: `src/main/java/com/runegotchi/RuneGotchiConfig.java`
- Create: `src/main/java/com/runegotchi/RuneGotchiPlugin.java`

- [ ] **Step 1: Implement config**

Add `src/main/java/com/runegotchi/RuneGotchiConfig.java`:

```java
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
```

- [ ] **Step 2: Implement plugin wiring**

Add `src/main/java/com/runegotchi/RuneGotchiPlugin.java`:

```java
package com.runegotchi;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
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
        boolean found = engine.applySkillingXp(state, event.getSkill(), event.getXp(), tick);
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
```

- [ ] **Step 3: Run compile**

Run:

```powershell
gradle test
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit plugin wiring**

Run:

```powershell
git add src/main/java/com/runegotchi/RuneGotchiConfig.java src/main/java/com/runegotchi/RuneGotchiPlugin.java
git commit -m "feat: wire Rune Gotchi plugin events"
```

Expected: a commit containing RuneLite plugin wiring and config.

---

### Task 6: Add Side Panel UI

**Files:**
- Create: `src/main/java/com/runegotchi/RuneGotchiPanel.java`

- [ ] **Step 1: Implement Swing panel**

Add `src/main/java/com/runegotchi/RuneGotchiPanel.java`:

```java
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
```

- [ ] **Step 2: Run tests and compile**

Run:

```powershell
gradle test
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Commit panel**

Run:

```powershell
git add src/main/java/com/runegotchi/RuneGotchiPanel.java
git commit -m "feat: add Rune Gotchi side panel"
```

Expected: a commit containing the Swing side panel.

---

### Task 7: Final Verification And Documentation Polish

**Files:**
- Modify: `README.md`
- Modify: `docs/superpowers/specs/2026-07-06-rune-tamagotchi-design.md`

- [ ] **Step 1: Run full test suite**

Run:

```powershell
gradle test
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 2: Run developer client compile task**

Run:

```powershell
gradle run
```

Expected: RuneLite launches in developer mode with a Rune Gotchi toolbar button. Stop the client after verifying the panel opens.

- [ ] **Step 3: Confirm safety docs**

Verify `README.md` contains this safety paragraph:

```markdown
Rune Gotchi only reads local client state and updates plugin-owned state. It never clicks, withdraws, equips, changes menus, uses real inventory items, sends commands, or automates gameplay.
```

- [ ] **Step 4: Commit final polish**

Run:

```powershell
git status --short
git add README.md docs/superpowers/specs/2026-07-06-rune-tamagotchi-design.md
git commit -m "docs: document Rune Gotchi MVP safety"
```

Expected: a docs commit is created when documentation changed. If `git status --short` is empty, skip this commit.

---

## Self-Review

- Spec coverage: The plan covers standalone project scaffold, side-panel-first UX, plugin-only satchel finds, active-play-only decay, one evolving companion, local persistence, safety notes, and engine/storage tests.
- Scope check: The MVP is one cohesive plugin. It deliberately starts with Fishing, Cooking, Woodcutting, Firemaking, and Mining discoveries.
- Marker scan: No unresolved marker text or unspecified implementation steps remain.
- Type consistency: Planned class names, enum names, and method calls are consistent across model, engine, storage, plugin, panel, and tests.


