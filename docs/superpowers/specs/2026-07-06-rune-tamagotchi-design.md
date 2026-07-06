# Rune Tamagotchi RuneLite Plugin Design

## Summary

Rune Tamagotchi is a cozy RuneLite external plugin where the player raises one original OSRS-flavored companion while playing. The companion lives primarily in a RuneLite side panel, reacts to skilling, and evolves through accumulated skill influence. It is advisory and cosmetic only: it reads safe client state, stores plugin-only progress, and never performs gameplay actions.

## Goals

- Create a relaxed Tamagotchi-style companion that feels native to OSRS skilling.
- Award plugin-only care resources from skilling activity rather than from real inventory items.
- Let one companion evolve based on the player's strongest skilling influences.
- Keep care decay active only while the player is logged in and actively playing.
- Avoid automation, menu changes, inventory manipulation, external services, or gameplay advantage.

## Non-Goals

- No interaction with real inventory items, bank items, equipment, or ground items.
- No clicking, withdrawing, equipping, menu swapping, pathing, or automated gameplay.
- No competitive rewards, tradeable value, XP changes, or account progression.
- No always-on overlay in the MVP; the side panel is the main experience.
- No offline decay while RuneLite is closed or while the player is logged out.

## Core Loop

The player hatches one companion and checks on it through the RuneLite side panel. While the player is logged in and active, care stats change gradually. Hunger slowly decreases, happiness responds to care, energy shifts with activity and rest, and bond grows through consistent play.

Skilling occasionally creates plugin-only discoveries in a pet satchel. These discoveries are not OSRS items and do not touch the player's inventory. Each skill has themed finds, such as fish snacks from Fishing, ore chips from Mining, bark toys from Woodcutting, warm ash from Firemaking, and cooked treats from Cooking.

The player spends satchel finds from the panel to feed, play with, rest, or decorate the companion. These panel actions affect plugin state only.

The companion evolves from accumulated skill influence. A player who mostly mines and smiths may see rocky or metallic traits; a player who fishes and cooks may see aquatic or food-loving traits. The MVP expresses evolution through names, trait labels, mood text, simple icons, and panel presentation. Richer art can come later.

## User Experience

The primary UI is a RuneLite side panel with four areas:

1. Pet portrait and status summary.
2. Care bars for hunger, happiness, energy, and bond.
3. Satchel list showing skilling finds and counts.
4. Recent discoveries, mood messages, and evolution notes.

The panel exposes simple buttons for plugin-only actions: feed, play, rest, and decorate. If an action cannot be used, the panel explains why in plain language, such as "No food finds yet" or "Your companion is already rested."

Notifications are optional and should be quiet by default. They are used for pleasant moments such as finding a skilling treat, reaching a new bond stage, or unlocking a new visible trait. The MVP does not require an in-game overlay.

## Architecture

This should be a new standalone RuneLite external plugin project following the same general shape as the existing local plugin projects: a main plugin class, config class, side panel, storage helper, focused model classes, and testable engine logic.

Planned classes:

- `RuneTamagotchiPlugin`: RuneLite plugin entry point, event subscriptions, toolbar button setup, state loading/saving, and panel refresh.
- `RuneTamagotchiConfig`: user options for notifications, discovery frequency, and whether mood messages appear in chat or only in the panel.
- `RuneTamagotchiPanel`: Swing side panel for pet state, care actions, satchel contents, and recent messages.
- `PetState`: complete persisted companion state.
- `CareStats`: hunger, happiness, energy, and bond values with clamping rules.
- `SkillInfluence`: totals per skill category that drive trait and evolution decisions.
- `Satchel`: plugin-only resource counts.
- `SkillingFind`: definition of a possible skilling discovery.
- `PetEngine`: pure logic for decay, discoveries, care actions, mood text, and evolution.
- `PetStorage`: compact JSON serialization and recovery for saved plugin state.

The plugin class should stay thin. It observes RuneLite events and delegates decisions to `PetEngine`. The engine should be independent of RuneLite APIs where practical so it can be tested with simple inputs.

## Event And Data Flow

On startup, the plugin loads saved `PetState` through `PetStorage`. If saved state is absent or invalid, it creates a fresh hatchling state.

While the player is logged in, the plugin uses safe read-only signals such as game ticks, XP changes, skill-related events, and login state to infer active play. These signals are converted into simple engine inputs: skill, XP gained, current tick, and activity state.

`PetEngine` applies active-play decay, rolls for skilling discoveries with per-skill cooldowns, updates skill influence, and returns user-facing messages. The plugin saves state after meaningful changes and refreshes the panel. If notifications are enabled, the plugin may send quiet notifications for discovery or evolution moments.

When the player clicks a panel action, the panel calls the plugin, the plugin asks `PetEngine` to apply the action, and the updated state is saved and rendered. No action affects the RuneScape client state.

## Discovery Rules

Discoveries should feel occasional, not spammy. The MVP should use conservative base rates and per-skill cooldowns. Discovery logic should consider skill identity and recent activity, then add one plugin-only satchel item when a roll succeeds.

Initial skill themes:

- Fishing: fish snack, bright scale, river pebble.
- Cooking: warm treat, spice crumb, sweet scrap.
- Woodcutting: bark toy, curled leaf, resin bead.
- Firemaking: warm ash, ember fleck, charred twig.
- Mining: ore chip, shiny pebble, crystal dust.
- Smithing: metal shaving, polished rivet, warm coal.
- Farming: seed nibble, soft herb, garden clover.
- Herblore: fragrant leaf, vial cork, herb dust.
- Crafting: fabric scrap, glass bead, leather offcut.
- Agility: ribbon scrap, lucky feather, trail charm.

The MVP should implement Fishing, Cooking, Woodcutting, Firemaking, and Mining discoveries first. The data model should allow the remaining skill themes to be added without changing the core engine.

## Persistence And Recovery

State is stored locally as compact JSON through RuneLite config/profile storage. Persisted fields include:

- Care stats.
- Satchel counts.
- Skill influence totals.
- Pet stage and trait identifiers.
- Recent messages.
- Last active tick or timestamp metadata.

Invalid or incompatible saved JSON should not crash the plugin. The recovery behavior is to start a fresh hatchling state and show a gentle new companion message.

## Safety

The plugin is read-only with respect to RuneScape gameplay. It does not click, withdraw, equip, modify menus, interact with game items, alter chat commands, use external services, or automate any action. All care resources and pet changes exist only inside plugin state.

The plugin should make that clear in the README and any future Plugin Hub submission notes.

## Testing

Most tests should target `PetEngine` and storage:

- Care stats decay only during active logged-in play.
- No care decay occurs while logged out or while RuneLite is closed.
- Skilling discoveries map to the correct skill categories.
- Discovery cooldowns prevent spam.
- Satchel actions consume the right resource and clamp stats correctly.
- Evolution traits follow the strongest skill influences.
- Invalid saved JSON recovers to a fresh hatchling state.

Plugin event wiring and Swing UI can be verified with lighter smoke tests and manual RuneLite developer-mode checks.

## MVP Acceptance Criteria

- A new RuneLite external plugin can be launched in developer mode.
- The toolbar contains a Rune Tamagotchi panel button.
- The panel shows one companion, care bars, satchel contents, and recent messages.
- Logged-in active play can trigger skill-themed plugin-only discoveries.
- Panel actions can spend satchel finds and update care stats.
- Care decay happens only while logged in and active.
- Companion traits reflect the strongest accumulated skill influences.
- State persists between plugin restarts and recovers cleanly from invalid saves.
- The plugin performs no gameplay automation and does not interact with real inventory items.

