package com.leclowndu93150.libertyvillagers.ai;

import com.google.common.collect.ImmutableList;
import com.leclowndu93150.libertyvillagers.ai.behavior.ConditionalBehavior;
import com.leclowndu93150.libertyvillagers.ai.behavior.FeedTargetTask;
import com.leclowndu93150.libertyvillagers.ai.behavior.FisherWorkTask;
import com.leclowndu93150.libertyvillagers.ai.behavior.GoFishingTask;
import com.leclowndu93150.libertyvillagers.ai.behavior.HealGolemTask;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyHarvestFarmland;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyWorkAtComposter;
import com.leclowndu93150.libertyvillagers.ai.behavior.ThrowRegenPotionAtTask;
import com.leclowndu93150.libertyvillagers.ai.behavior.VillagerConditions;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.StrollAroundPoi;
import net.minecraft.world.entity.ai.behavior.StrollToPoi;
import net.minecraft.world.entity.ai.behavior.StrollToPoiList;
import net.minecraft.world.entity.ai.behavior.UseBonemeal;
import net.minecraft.world.entity.ai.behavior.WorkAtPoi;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class VillagerPackages {
    private static final int PRIMARY_WEIGHT = 8;
    private static final int SECONDARY_WEIGHT = 6;
    private static final int THIRD_WEIGHT = 7;
    private static final int STROLL_WEIGHT = 5;
    private static final Set<Item> CHICKEN_FOOD = Set.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS);

    private VillagerPackages() {
    }

    public static RunOne<Villager> workTasks(Holder<VillagerProfession> profession, float speed) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        BehaviorControl<? super Villager> primary = new WorkAtPoi();
        BehaviorControl<? super Villager> secondary = null;
        BehaviorControl<? super Villager> third = ConditionalBehavior.<Villager>unlessFishing(StrollAroundPoi.create(MemoryModuleType.JOB_SITE, 0.4F, 4));

        switch (profession.unwrapKey().map(key -> key.identifier().getPath()).orElse("")) {
            case "armorer" -> {
                if (config.armorerHealsGolems) secondary = new HealGolemTask();
            }
            case "butcher" -> {
                List<Pair<? extends BehaviorControl<? super Villager>, Integer>> feeding = new ArrayList<>();
                if (config.butchersFeedChickens) feeding.add(Pair.of(new FeedTargetTask(Chicken.class, CHICKEN_FOOD), SECONDARY_WEIGHT));
                if (config.butchersFeedCows) feeding.add(Pair.of(new FeedTargetTask(Cow.class, Set.of(Items.WHEAT)), SECONDARY_WEIGHT));
                if (config.butchersFeedPigs) feeding.add(Pair.of(new FeedTargetTask(Pig.class, Set.of(Items.BEETROOT, Items.POTATO, Items.CARROT)), SECONDARY_WEIGHT));
                if (config.butchersFeedRabbits) feeding.add(Pair.of(new FeedTargetTask(Rabbit.class, Set.of(Items.CARROT)), SECONDARY_WEIGHT));
                if (config.butchersFeedSheep) feeding.add(Pair.of(new FeedTargetTask(Sheep.class, Set.of(Items.WHEAT)), SECONDARY_WEIGHT));
                if (!feeding.isEmpty()) secondary = new RunOne<>(ImmutableList.copyOf(feeding));
            }
            case "cleric" -> {
                if (config.clericThrowsPotionsAtPlayers || config.clericThrowsPotionsAtVillagers) secondary = new ThrowRegenPotionAtTask();
            }
            case "farmer" -> {
                primary = new LibertyHarvestFarmland();
                secondary = new LibertyWorkAtComposter();
                third = new UseBonemeal();
            }
            case "fisherman" -> {
                if (config.fishermanFish) {
                    primary = new GoFishingTask();
                    secondary = new FisherWorkTask();
                }
            }
            case "fletcher" -> {
                if (config.fletchersFeedChickens) secondary = feed(Chicken.class, CHICKEN_FOOD);
            }
            case "leatherworker" -> {
                if (config.leatherworkersFeedCows) secondary = feed(Cow.class, Set.of(Items.WHEAT));
            }
            case "shepherd" -> {
                if (config.shepherdsFeedSheep) secondary = feed(Sheep.class, Set.of(Items.WHEAT));
            }
            default -> {
            }
        }

        int minimumDistance = VillagerConditions.minimumPoiDistance();
        List<Pair<? extends BehaviorControl<? super Villager>, Integer>> tasks = new ArrayList<>();
        tasks.add(Pair.of(primary, PRIMARY_WEIGHT));
        tasks.add(Pair.of(ConditionalBehavior.<Villager>unlessFishing(StrollToPoi.create(MemoryModuleType.JOB_SITE, 0.4F, minimumDistance, 10)), STROLL_WEIGHT));
        tasks.add(Pair.of(ConditionalBehavior.<Villager>unlessFishing(StrollToPoiList.create(MemoryModuleType.SECONDARY_JOB_SITE, speed, minimumDistance, 6, MemoryModuleType.JOB_SITE)), STROLL_WEIGHT));
        if (secondary != null) tasks.add(Pair.of(secondary, SECONDARY_WEIGHT));
        tasks.add(Pair.of(third, THIRD_WEIGHT));
        return new RunOne<>(ImmutableList.copyOf(tasks));
    }

    public static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> prepend(
            ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> tasks, int priority, @Nullable BehaviorControl<Villager> behavior) {
        if (behavior == null) {
            return tasks;
        }
        return ImmutableList.<Pair<Integer, ? extends BehaviorControl<? super Villager>>>builder()
                .add(Pair.of(priority, behavior))
                .addAll(tasks)
                .build();
    }

    private static FeedTargetTask feed(Class<? extends Animal> animal, Set<Item> food) {
        return new FeedTargetTask(animal, food);
    }
}
