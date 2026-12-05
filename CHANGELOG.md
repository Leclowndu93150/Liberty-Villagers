# 3.0.0 - The Rewrite

Liberty's Villagers has been rewritten from scratch. The features are the same, but the code underneath is new. It is smaller, more stable and much friendlier to other mods. All versions now share one codebase:

- 1.20.1 for Fabric and Forge
- 1.21.1 for Fabric and NeoForge
- 26.1.2, 26.2 and 26.3 for Fabric and NeoForge

## Existing worlds and configs

- **Old worlds load as before.** The mod id is still `libertyvillagers` and the mod saves no custom data, so your villages work without migration.
- **Your config is kept.** `config/LibertyVillagers.json` is read as it is. Your values stay, new options are added with their defaults and options that no longer exist are dropped.
- **Clients don't need the mod.** No new blocks, items or entities are registered, so vanilla clients can still join a server that runs it.

## Better mod compatibility

- **Far fewer mixins.** The mod went from 46 mixins to 12 (13 on 26.x). None of them overwrite or redirect vanilla code; they wrap it, so other mods that touch the same methods can work alongside it.
- **Only villagers are affected.** The old version replaced vanilla AI tasks for every mob, which also changed piglins, wardens, frogs and others. Liberty's tasks now go only into villager brains.
- **Lighter pathfinding.** Villagers and iron golems have their own navigation for stairs, glass panes, azaleas and long paths. The shared path cache is no longer altered, and the follow-range check that ran for every living entity is gone.
- **Simpler golems, cats and bees.** Golems and cats use one mixin each. Bees and other pathing penalties are set when the mob spawns instead of through mixins.
- **Config screen on NeoForge** now uses the built-in mod list config button.

## Fixes

- **Armorers, clerics, feeding and fishing work again.** Armorers repairing golems, clerics throwing healing potions, villagers feeding animals and fishermen fishing never ran in some previous builds. They all work again.
- **Teleport when stuck** is off by default and capped at 3 blocks.
- **Villagers keep their items on load.** Villagers used to lose every item that was not on their wanted list each time they loaded, including items from other mods. Only the fishing rod is removed now.
- **`/villagerreset` and `/villagersetpoi` need operator permission** (level 2).
- **Stats book:**
  - It shows proper text on dedicated servers instead of translation keys.
  - LAN guests no longer open it on the host's screen.
  - The book can no longer be taken from the lectern.
- **"Babies require workstation and bed"** no longer permanently claims a workstation on every birth.
- **Golem bell range check** runs only when a golem has a target, and is cached, instead of scanning for bells every tick.
- **Farmers:**
  - Pumpkin harvesting follows the `farmersHarvestPumpkins` option.
  - Melon harvesting follows the melon option instead of the pumpkin one.
  - Farmers can plant every vanilla seed, including torchflower and pitcher pods.
  - Farmers recognise the common `villager_farmlands` block tag.
- **Stuck villagers and golems.** They keep vanilla's stuck detection while following a path, so they stop walking into walls forever.
- **Forge 1.20.1** bundles MixinExtras, so it no longer needs it installed separately.

## Version notes

- **26.3:** melons, pumpkin pie and cooked fish are given villager food values through the new item component, and villagers use the new villager bed tag.
- **26.x:**
  - "Black cats any time" makes village cats black, because cat variants are now data-driven.
  - Villagers holding a rod show the cast look through a small client hook.

## Requirements

- [BaguetteLib](https://www.curseforge.com/minecraft/mc-mods/baguettelib) 2.0.7 or newer
- [YetAnotherConfigLib](https://www.curseforge.com/minecraft/mc-mods/yacl) on the client, for the config screen
- Fabric API on Fabric
