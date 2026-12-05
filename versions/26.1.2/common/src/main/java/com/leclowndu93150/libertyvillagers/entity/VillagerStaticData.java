package com.leclowndu93150.libertyvillagers.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class VillagerStaticData {
    private static final Set<Item> PROFESSION_ONLY = Set.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.WHEAT);
    private static Set<Item> extraWanted = Set.of();

    private VillagerStaticData() {
    }

    public static void apply() {
        VillagersGeneralConfig general = LibertyVillagersConfig.general();
        VillagersProfessionConfig professions = LibertyVillagersConfig.professions();

        Set<Item> wanted = new HashSet<>();
        Map<Item, Integer> food = new LinkedHashMap<>(Villager.FOOD_POINTS);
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
        extraWanted = Set.copyOf(wanted);
        Villager.FOOD_POINTS = ImmutableMap.copyOf(food);

        List<Item> compostable = new ArrayList<>(WorkAtComposter.COMPOSTABLE_ITEMS);
        if (professions.farmersHarvestMelons) {
            compostable.add(Items.MELON_SEEDS);
        }
        if (professions.farmersHarvestPumpkins) {
            compostable.add(Items.PUMPKIN_SEEDS);
        }
        WorkAtComposter.COMPOSTABLE_ITEMS = ImmutableList.copyOf(compostable);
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
}
