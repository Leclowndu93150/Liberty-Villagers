# 3.1.0

- **Now available for Minecraft 26.4 and 26.4.1** on Fabric and NeoForge.
- **Choose what villagers eat.** Add any food to the new "Extra Villager Foods" option, like `farmersdelight:pumpkin_slice`, and villagers pick it up, eat it and share it with each other to breed. Add `=points` to set how filling it is, like `farmersdelight:cabbage_rolls=4` (bread is worth 4).
- **Choose what farmers plant.** Add seeds from other mods to the new "Extra Farmer Seeds" option, like `farmersdelight:cabbage_seeds`, and farmers pick them up, plant them and harvest the crop.
- **Both lists are explained in the config file** (`config/LibertyVillagers.json`) and in the config screen tooltips.
- **Food options in the config screen apply right away** instead of after a restart. On 26.3 and newer, changing which foods villagers eat still needs a restart.

# 3.0.1

- **Butchers and other villagers pick up the items thrown to them again.** In 3.0.0, villagers could lose track of which items their job needs, so a farmer kept throwing seeds to a butcher who never picked them up. Fletchers, fishermen and others were affected too.
- **Butchers and fletchers also pick up melon seeds** to feed chickens, instead of leaving them on the ground.

# 3.0.0 - The Rewrite

Liberty's Villagers has been rewritten from scratch. The features are the same, but the code underneath is new. It is smaller, more stable and much friendlier to other mods. All versions now share one codebase:

- 1.20.1 for Fabric and Forge
- 1.21.1 for Fabric and NeoForge
- 26.1.2, 26.2 and 26.3 for Fabric and NeoForge

## New

- **Fishermen store their catch in their barrel.** Fish go straight into the fisherman's work barrel instead of landing on the shore. If the barrel is full or missing, the fish drops like before. Can be turned off with the new "Fishermen Store Catch In Barrel" option.

## Better mod compatibility

- **Plays nicer with other mods**, especially ones that also change villagers or mob behaviour.
- **Works with MCA Reborn.** With recent MCA Reborn versions, MCA villagers do Liberty's profession work: armorers repair golems, clerics heal, fishermen fish, farmers harvest and replant, and villagers feed animals. Liberty's pathfinding, climbing and fall distance options also apply to them, while MCA keeps its own navigation.
- **Only villagers are changed.** Piglins, wardens, frogs and other mobs no longer pick up Liberty's villager behaviour by accident.
- **Lighter on performance.** Villager and golem pathfinding does less work, and the mod no longer runs checks on every mob in the world.
- **On NeoForge, the config screen opens from the mod list.**

## Fixes

- **Fixed a crash when a villager tried to go to bed after losing its home**, seen in modpacks with Canary.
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
