package com.leclowndu93150.libertyvillagers.gametest;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.ai.behavior.FishermanLookAndFollowTradingPlayerSink;
import com.leclowndu93150.libertyvillagers.ai.behavior.FishermanShowTradesToPlayer;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyGoToPotentialJobSite;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertySleepInBed;
import com.leclowndu93150.libertyvillagers.ai.behavior.VillagerMoveToTargetSink;
import com.leclowndu93150.libertyvillagers.ai.navigation.LibertyGroundPathNavigation;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerFishingHook;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;

public final class LibertyVillagersGameTests {
    private static final String STRUCTURE = LibertyVillagers.MOD_ID + ":gametest/arena";
    private static final String DAY = LibertyVillagers.MOD_ID + "_day";
    private static final String NIGHT = LibertyVillagers.MOD_ID + "_night";
    private static final int FLOOR = 1;
    private static final int GROUND = FLOOR + 1;
    private static final int DAY_TIME = 6000;
    private static final int NIGHT_TIME = 13000;
    private static final int CHECK_TICKS = 100;
    private static final int BEHAVIOUR_TICKS = 3000;

    private LibertyVillagersGameTests() {
    }

    public static List<TestFunction> all() {
        List<TestFunction> tests = new ArrayList<>();
        tests.add(test(DAY, "villager_setup", CHECK_TICKS, LibertyVillagersGameTests::villagerSetup));
        tests.add(test(DAY, "golem_and_bee_setup", CHECK_TICKS, LibertyVillagersGameTests::golemAndBeeSetup));
        tests.add(test(DAY, "cat_loads", CHECK_TICKS, LibertyVillagersGameTests::catLoads));
        tests.add(test(DAY, "brain_packages", CHECK_TICKS, LibertyVillagersGameTests::brainPackages));
        tests.add(test(DAY, "food_and_wanted_items", CHECK_TICKS, LibertyVillagersGameTests::foodAndWantedItems));
        tests.add(test(DAY, "configured_foods_and_seeds", CHECK_TICKS, LibertyVillagersGameTests::configuredFoodsAndSeeds));
        tests.add(test(DAY, "villager_does_not_trample", CHECK_TICKS, helper -> doesNotTrample(helper, EntityType.VILLAGER)));
        tests.add(test(DAY, "golem_does_not_trample", CHECK_TICKS, helper -> doesNotTrample(helper, EntityType.IRON_GOLEM)));
        tests.add(test(DAY, "farmer_harvests_and_replants", BEHAVIOUR_TICKS, LibertyVillagersGameTests::farmerHarvestsAndReplants));
        tests.add(test(DAY, "armorer_repairs_golem", BEHAVIOUR_TICKS, LibertyVillagersGameTests::armorerRepairsGolem));
        tests.add(test(DAY, "cleric_heals_villager", BEHAVIOUR_TICKS, LibertyVillagersGameTests::clericHealsVillager));
        tests.add(test(DAY, "fisherman_casts_line", BEHAVIOUR_TICKS, LibertyVillagersGameTests::fishermanCastsLine));
        tests.add(test(DAY, "fisherman_stores_catch_in_barrel", BEHAVIOUR_TICKS, LibertyVillagersGameTests::fishermanStoresCatchInBarrel));
        tests.add(test(DAY, "profession_wanted_items", CHECK_TICKS, LibertyVillagersGameTests::professionWantedItems));
        tests.add(test(DAY, "butcher_picks_up_thrown_seeds", BEHAVIOUR_TICKS, LibertyVillagersGameTests::butcherPicksUpThrownSeeds));
        tests.add(test(NIGHT, "villager_sleeps_in_bed", BEHAVIOUR_TICKS, LibertyVillagersGameTests::villagerSleepsInBed));
        return tests;
    }

    private static TestFunction test(String batch, String name, int maxTicks, Consumer<GameTestHelper> test) {
        return new TestFunction(batch, LibertyVillagers.MOD_ID + "." + name, STRUCTURE, Rotation.NONE, maxTicks, 0, true, test);
    }

    private static void villagerSetup(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityType.VILLAGER, 6, GROUND, 6);
        helper.succeedWhen(() -> {
            helper.assertTrue(villager.getNavigation() instanceof LibertyGroundPathNavigation, "Villager does not use the Liberty navigation");
            helper.assertTrue(villager.getPathfindingMalus(BlockPathTypes.RAIL) == -1, "Villager rail malus was not applied");
            helper.assertTrue(villager.getPathfindingMalus(BlockPathTypes.TRAPDOOR) == -1, "Villager trapdoor malus was not applied");
            helper.assertTrue(villager.getAttributeValue(Attributes.FOLLOW_RANGE) == LibertyVillagersConfig.pathfinding().findPOIRange, "Villager follow range was not raised");
            helper.assertTrue(villager.getMaxFallDistance() == LibertyVillagersConfig.pathfinding().villagerSafeFallDistance, "Villager safe fall distance was not applied");
        });
    }

    private static void golemAndBeeSetup(GameTestHelper helper) {
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, 3, GROUND, 3);
        Bee bee = helper.spawn(EntityType.BEE, 9, GROUND + 1, 9);
        helper.succeedWhen(() -> {
            helper.assertTrue(golem.getNavigation() instanceof LibertyGroundPathNavigation, "Iron golem does not use the Liberty navigation");
            helper.assertTrue(golem.getPathfindingMalus(BlockPathTypes.DANGER_OTHER) == -1, "Iron golem cactus malus was not applied");
            helper.assertTrue(golem.getAttributeValue(Attributes.FOLLOW_RANGE) == LibertyVillagersConfig.pathfinding().findPOIRange, "Iron golem follow range was not raised");
            helper.assertTrue(!golem.canAttackType(EntityType.PLAYER), "Iron golem can still attack players");
            helper.assertTrue(bee.getPathfindingMalus(BlockPathTypes.TRAPDOOR) == -1, "Bee trapdoor malus was not applied");
        });
    }

    private static void catLoads(GameTestHelper helper) {
        Cat cat = helper.spawn(EntityType.CAT, 6, GROUND, 6);
        helper.succeedWhen(() -> helper.assertTrue(cat.isAlive() && cat.tickCount > 20, "Cat did not tick"));
    }

    private static void brainPackages(GameTestHelper helper) {
        VillagerProfession profession = VillagerProfession.FISHERMAN;
        assertHas(helper, VillagerGoalPackages.getCorePackage(profession, 0.5F), VillagerMoveToTargetSink.class);
        assertHas(helper, VillagerGoalPackages.getCorePackage(profession, 0.5F), LibertyGoToPotentialJobSite.class);
        assertHas(helper, VillagerGoalPackages.getRestPackage(profession, 0.5F), LibertySleepInBed.class);
        assertHas(helper, VillagerGoalPackages.getCorePackage(profession, 0.5F), FishermanLookAndFollowTradingPlayerSink.class);
        assertHas(helper, VillagerGoalPackages.getWorkPackage(profession, 0.5F), FishermanShowTradesToPlayer.class);
        assertHas(helper, VillagerGoalPackages.getMeetPackage(profession, 0.5F), FishermanShowTradesToPlayer.class);
        assertHas(helper, VillagerGoalPackages.getIdlePackage(profession, 0.5F), FishermanShowTradesToPlayer.class);
        helper.succeed();
    }

    private static void foodAndWantedItems(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityType.VILLAGER, 6, GROUND, 6);
        helper.assertTrue(Villager.FOOD_POINTS.containsKey(Items.MELON_SLICE), "Melon slices are not villager food");
        helper.assertTrue(Villager.FOOD_POINTS.containsKey(Items.PUMPKIN_PIE), "Pumpkin pie is not villager food");
        helper.assertTrue(Villager.FOOD_POINTS.containsKey(Items.COOKED_COD), "Cooked cod is not villager food");
        helper.assertTrue(villager.wantsToPickUp(new ItemStack(Items.MELON_SLICE)), "Villagers do not pick up melon slices");
        helper.assertTrue(!villager.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Unemployed villagers still pick up seeds");
        helper.assertTrue(WorkAtComposter.COMPOSTABLE_ITEMS.contains(Items.MELON_SEEDS), "Farmers do not compost melon seeds");
        helper.succeed();
    }

    private static void configuredFoodsAndSeeds(GameTestHelper helper) {
        List<String> foods = LibertyVillagersConfig.general().extraFoods;
        List<String> seeds = LibertyVillagersConfig.professions().farmerExtraSeeds;
        LibertyVillagersConfig.general().extraFoods = List.of("minecraft:apple=2", "not a valid id");
        LibertyVillagersConfig.professions().farmerExtraSeeds = List.of("minecraft:sweet_berries");
        VillagerStaticData.apply();
        try {
            Villager villager = helper.spawn(EntityType.VILLAGER, 6, GROUND, 6);
            Villager farmer = employed(helper, VillagerProfession.FARMER, 2, 8);
            helper.assertTrue(Villager.FOOD_POINTS.getOrDefault(Items.APPLE, 0) == 2, "Configured food points were not applied");
            helper.assertTrue(villager.wantsToPickUp(new ItemStack(Items.APPLE)), "Villagers do not pick up configured foods");
            helper.assertTrue(farmer.wantsToPickUp(new ItemStack(Items.SWEET_BERRIES)), "Farmers do not pick up configured seeds");
            helper.assertTrue(!villager.wantsToPickUp(new ItemStack(Items.SWEET_BERRIES)), "Non-farmers pick up configured seeds");
            helper.assertTrue(VillagerStaticData.isFarmerSeed(new ItemStack(Items.SWEET_BERRIES)), "Farmers do not plant configured seeds");
            villager.discard();
            farmer.discard();
        } finally {
            LibertyVillagersConfig.general().extraFoods = foods;
            LibertyVillagersConfig.professions().farmerExtraSeeds = seeds;
            VillagerStaticData.apply();
        }
        helper.succeed();
    }

    private static void doesNotTrample(GameTestHelper helper, EntityType<? extends Mob> type) {
        BlockState moistFarmland = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE);
        for (int x = 5; x <= 7; x++) {
            for (int z = 5; z <= 7; z++) {
                helper.setBlock(x, FLOOR, z, moistFarmland);
            }
        }
        Mob mob = helper.spawn(type, 6, GROUND + 3, 6);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mob.onGround(), "Mob has not landed"))
                .thenExecute(() -> {
                    helper.assertTrue(landedOnFarmland(helper, mob.getOnPos()), "Mob did not land on the farmland");
                    for (int x = 5; x <= 7; x++) {
                        for (int z = 5; z <= 7; z++) {
                            helper.assertBlockPresent(Blocks.FARMLAND, x, FLOOR, z);
                        }
                    }
                })
                .thenSucceed();
    }

    private static boolean landedOnFarmland(GameTestHelper helper, BlockPos landed) {
        for (int x = 5; x <= 7; x++) {
            for (int z = 5; z <= 7; z++) {
                if (helper.absolutePos(new BlockPos(x, FLOOR, z)).equals(landed)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void farmerHarvestsAndReplants(GameTestHelper helper) {
        helper.setDayTime(DAY_TIME);
        helper.setBlock(9, GROUND, 9, Blocks.COMPOSTER);
        BlockState ripeWheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        for (int x = 5; x <= 7; x++) {
            for (int z = 5; z <= 7; z++) {
                helper.setBlock(x, FLOOR, z, Blocks.FARMLAND);
                helper.setBlock(x, GROUND, z, ripeWheat);
            }
        }
        Villager villager = helper.spawn(EntityType.VILLAGER, 3, GROUND, 3);
        villager.getInventory().addItem(new ItemStack(Items.WHEAT_SEEDS, 16));
        helper.succeedWhen(() -> {
            helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfession.FARMER, "Villager has not taken the composter job");
            helper.assertTrue(anyReplanted(helper), "Farmer has not harvested and replanted the wheat");
        });
    }

    private static boolean anyReplanted(GameTestHelper helper) {
        for (int x = 5; x <= 7; x++) {
            for (int z = 5; z <= 7; z++) {
                BlockState state = helper.getBlockState(new BlockPos(x, GROUND, z));
                if (state.is(Blocks.WHEAT) && state.getValue(CropBlock.AGE) < CropBlock.MAX_AGE) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void armorerRepairsGolem(GameTestHelper helper) {
        helper.setDayTime(DAY_TIME);
        helper.setBlock(6, GROUND, 6, Blocks.BLAST_FURNACE);
        employed(helper, VillagerProfession.ARMORER, 3, 3);
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, 9, GROUND, 9);
        golem.setHealth(golem.getMaxHealth() / 2);
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() >= golem.getMaxHealth(), "Armorer has not repaired the iron golem"));
    }

    private static void clericHealsVillager(GameTestHelper helper) {
        helper.setDayTime(DAY_TIME);
        helper.setBlock(6, GROUND, 6, Blocks.BREWING_STAND);
        employed(helper, VillagerProfession.CLERIC, 3, 3);
        Villager patient = employed(helper, VillagerProfession.NITWIT, 9, 9);
        patient.setHealth(patient.getMaxHealth() / 2);
        helper.succeedWhen(() -> helper.assertTrue(patient.hasEffect(MobEffects.REGENERATION), "Cleric has not thrown a regeneration potion at the villager"));
    }

    private static void fishermanCastsLine(GameTestHelper helper) {
        helper.setDayTime(DAY_TIME);
        helper.setBlock(2, GROUND, 6, Blocks.BARREL);
        for (int x = 6; x <= 9; x++) {
            for (int z = 4; z <= 8; z++) {
                helper.setBlock(x, FLOOR, z, Blocks.WATER);
            }
        }
        employed(helper, VillagerProfession.FISHERMAN, 4, 6);
        helper.succeedWhen(() -> helper.assertTrue(helper.getEntities(EntityType.FISHING_BOBBER, new BlockPos(6, GROUND, 6), 16).stream().anyMatch(VillagerFishingHook.class::isInstance), "Fisherman has not cast a fishing line"));
    }

    private static void fishermanStoresCatchInBarrel(GameTestHelper helper) {
        helper.setDayTime(DAY_TIME);
        helper.setBlock(2, GROUND, 6, Blocks.BARREL);
        for (int x = 6; x <= 9; x++) {
            for (int z = 4; z <= 8; z++) {
                helper.setBlock(x, FLOOR, z, Blocks.WATER);
            }
        }
        employed(helper, VillagerProfession.FISHERMAN, 4, 6);
        BlockPos barrel = helper.absolutePos(new BlockPos(2, GROUND, 6));
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getBlockEntity(barrel) instanceof BarrelBlockEntity container
                && container.hasAnyOf(Set.of(Items.COD, Items.SALMON)), "Fisherman has not stored a fish in his barrel"));
    }

    private static void professionWantedItems(GameTestHelper helper) {
        Villager butcher = employed(helper, VillagerProfession.BUTCHER, 2, 2);
        Villager armorer = employed(helper, VillagerProfession.ARMORER, 4, 2);
        Villager fisherman = employed(helper, VillagerProfession.FISHERMAN, 6, 2);
        Villager fletcher = employed(helper, VillagerProfession.FLETCHER, 8, 2);
        Villager farmer = employed(helper, VillagerProfession.FARMER, 2, 8);
        Villager unemployed = helper.spawn(EntityType.VILLAGER, 8, GROUND, 8);
        helper.assertTrue(butcher.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Butchers do not pick up wheat seeds");
        helper.assertTrue(butcher.wantsToPickUp(new ItemStack(Items.MELON_SEEDS)), "Butchers do not pick up melon seeds");
        helper.assertTrue(fletcher.wantsToPickUp(new ItemStack(Items.BEETROOT_SEEDS)), "Fletchers do not pick up beetroot seeds");
        helper.assertTrue(fisherman.wantsToPickUp(new ItemStack(Items.COD)), "Fishermen do not pick up cod");
        helper.assertTrue(farmer.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Farmers do not pick up wheat seeds");
        helper.assertTrue(!armorer.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Armorers pick up wheat seeds");
        helper.assertTrue(!fisherman.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Fishermen pick up wheat seeds");
        helper.assertTrue(!butcher.wantsToPickUp(new ItemStack(Items.COD)), "Butchers pick up cod");
        helper.assertTrue(!unemployed.wantsToPickUp(new ItemStack(Items.WHEAT_SEEDS)), "Unemployed villagers pick up wheat seeds");
        List.of(butcher, armorer, fisherman, fletcher, farmer, unemployed).forEach(Villager::discard);
        helper.succeed();
    }

    private static void butcherPicksUpThrownSeeds(GameTestHelper helper) {
        Villager thrower = employed(helper, VillagerProfession.NITWIT, 4, 4);
        thrower.getInventory().addItem(new ItemStack(Items.WHEAT_SEEDS, 64));
        Villager butcher = employed(helper, VillagerProfession.BUTCHER, 7, 7);
        helper.succeedWhen(() -> helper.assertTrue(butcher.getInventory().countItem(Items.WHEAT_SEEDS) > 0, "Butcher has not picked up the seeds thrown to it"));
    }

    private static void villagerSleepsInBed(GameTestHelper helper) {
        helper.setDayTime(NIGHT_TIME);
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        helper.setBlock(6, GROUND, 5, bed.setValue(BedBlock.PART, BedPart.HEAD));
        helper.setBlock(6, GROUND, 6, bed.setValue(BedBlock.PART, BedPart.FOOT));
        Villager villager = helper.spawn(EntityType.VILLAGER, 3, GROUND, 9);
        helper.succeedWhen(() -> helper.assertTrue(villager.isSleeping(), "Villager has not gone to sleep in the bed"));
    }

    private static Villager employed(GameTestHelper helper, VillagerProfession profession, int x, int z) {
        Villager villager = helper.spawn(EntityType.VILLAGER, x, GROUND, z);
        villager.setVillagerData(villager.getVillagerData().setProfession(profession));
        villager.setVillagerXp(1);
        villager.refreshBrain(helper.getLevel());
        return villager;
    }

    private static void assertHas(GameTestHelper helper, List<? extends Pair<Integer, ? extends BehaviorControl<? super Villager>>> tasks, Class<?> type) {
        helper.assertTrue(tasks.stream().anyMatch(task -> type.isInstance(task.getSecond())), type.getSimpleName() + " is missing from the villager brain");
    }
}
