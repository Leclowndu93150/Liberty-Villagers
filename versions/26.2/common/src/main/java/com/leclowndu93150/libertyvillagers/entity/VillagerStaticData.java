package com.leclowndu93150.libertyvillagers.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class VillagerStaticData {
    private static final Set<Item> PROFESSION_ONLY = Set.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.WHEAT);
    private static Set<Item> extraWanted = Set.of();
    private static Map<Item, Integer> vanillaFood;
    private static List<Item> vanillaCompostable;
    private static Set<Item> farmerSeeds = Set.of();

    private VillagerStaticData() {
    }

    public static void apply() {
        VillagersGeneralConfig general = LibertyVillagersConfig.general();
        VillagersProfessionConfig professions = LibertyVillagersConfig.professions();
        if (vanillaCompostable == null) {
            vanillaCompostable = List.copyOf(WorkAtComposter.COMPOSTABLE_ITEMS);
            vanillaFood = Map.copyOf(Villager.FOOD_POINTS);
        }

        Set<Item> wanted = new LinkedHashSet<>();
        Map<Item, Integer> food = new LinkedHashMap<>();
        if (general.villagersEatMelons) {
            wanted.add(Items.MELON_SLICE);
            food.put(Items.MELON_SLICE, 1);
        }
        if (professions.farmersHarvestMelons) {
            wanted.add(Items.MELON_SLICE);
        }
        if (general.villagersEatPumpkinPie) {
            wanted.add(Items.PUMPKIN_PIE);
            food.put(Items.PUMPKIN_PIE, 1);
        }
        if (general.villagersEatCookedFish) {
            wanted.add(Items.COOKED_COD);
            wanted.add(Items.COOKED_SALMON);
            food.put(Items.COOKED_COD, 1);
            food.put(Items.COOKED_SALMON, 1);
        }
        foods(general.extraFoods).forEach((item, points) -> {
            wanted.add(item);
            food.put(item, points);
        });
        farmerSeeds = Set.copyOf(items(professions.farmerExtraSeeds));

        extraWanted = Set.copyOf(wanted);
        Map<Item, Integer> allFood = new LinkedHashMap<>(vanillaFood);
        allFood.putAll(food);
        Villager.FOOD_POINTS = ImmutableMap.copyOf(allFood);

        List<Item> compostable = new ArrayList<>(vanillaCompostable);
        if (professions.farmersHarvestMelons) {
            compostable.add(Items.MELON_SEEDS);
        }
        if (professions.farmersHarvestPumpkins) {
            compostable.add(Items.PUMPKIN_SEEDS);
        }
        for (Item seed : farmerSeeds) {
            if (!compostable.contains(seed)) {
                compostable.add(seed);
            }
        }
        WorkAtComposter.COMPOSTABLE_ITEMS = ImmutableList.copyOf(compostable);
        LibertyVillagersConfig.invalidate();
    }

    public static Set<Item> farmerSeeds() {
        return farmerSeeds;
    }

    public static boolean isFarmerSeed(ItemStack stack) {
        return stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS) || farmerSeeds.contains(stack.getItem());
    }

    public static boolean wantsToPickUp(Villager villager, ItemStack stack, boolean original) {
        Item item = stack.getItem();
        if (extraWanted.contains(item)) {
            return villager.getInventory().canAddItem(stack);
        }
        if (original && PROFESSION_ONLY.contains(item)) {
            return villager.getVillagerData().profession().value().requestedItems().contains(item);
        }
        return original;
    }

    private static Map<Item, Integer> foods(List<String> entries) {
        Map<Item, Integer> foods = new LinkedHashMap<>();
        if (entries == null) {
            return foods;
        }
        for (String entry : entries) {
            String[] parts = entry.split("=", 2);
            Item item = item(parts[0]);
            if (item == null) {
                continue;
            }
            int points = 1;
            if (parts.length > 1) {
                try {
                    points = Math.max(1, Integer.parseInt(parts[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
            foods.put(item, points);
        }
        return foods;
    }

    private static Set<Item> items(List<String> entries) {
        Set<Item> items = new LinkedHashSet<>();
        if (entries == null) {
            return items;
        }
        for (String entry : entries) {
            Item item = item(entry);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    private static Item item(String id) {
        Identifier key = Identifier.tryParse(id.trim());
        if (key == null) {
            return null;
        }
        return BuiltInRegistries.ITEM.getOptional(key).filter(item -> item != Items.AIR).orElse(null);
    }
}
