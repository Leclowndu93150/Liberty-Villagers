package com.leclowndu93150.libertyvillagers.gametest.fabric;

import com.leclowndu93150.libertyvillagers.gametest.LibertyVillagersGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class LibertyVillagersFabricGameTests {
    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void villagerSetup(GameTestHelper helper) {
        LibertyVillagersGameTests.villagerSetup(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void golemAndBeeSetup(GameTestHelper helper) {
        LibertyVillagersGameTests.golemAndBeeSetup(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void catLoads(GameTestHelper helper) {
        LibertyVillagersGameTests.catLoads(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void brainPackages(GameTestHelper helper) {
        LibertyVillagersGameTests.brainPackages(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void foodAndWantedItems(GameTestHelper helper) {
        LibertyVillagersGameTests.foodAndWantedItems(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void configuredFoodsAndSeeds(GameTestHelper helper) {
        LibertyVillagersGameTests.configuredFoodsAndSeeds(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void villagerDoesNotTrample(GameTestHelper helper) {
        LibertyVillagersGameTests.villagerDoesNotTrample(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void golemDoesNotTrample(GameTestHelper helper) {
        LibertyVillagersGameTests.golemDoesNotTrample(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void farmerHarvestsAndReplants(GameTestHelper helper) {
        LibertyVillagersGameTests.farmerHarvestsAndReplants(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void armorerRepairsGolem(GameTestHelper helper) {
        LibertyVillagersGameTests.armorerRepairsGolem(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void clericHealsVillager(GameTestHelper helper) {
        LibertyVillagersGameTests.clericHealsVillager(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void fishermanCastsLine(GameTestHelper helper) {
        LibertyVillagersGameTests.fishermanCastsLine(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void fishermanStoresCatchInBarrel(GameTestHelper helper) {
        LibertyVillagersGameTests.fishermanStoresCatchInBarrel(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.CHECK_TICKS)
    public void professionWantedItems(GameTestHelper helper) {
        LibertyVillagersGameTests.professionWantedItems(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS)
    public void butcherPicksUpThrownSeeds(GameTestHelper helper) {
        LibertyVillagersGameTests.butcherPicksUpThrownSeeds(helper);
    }

    @GameTest(structure = LibertyVillagersGameTests.STRUCTURE, maxTicks = LibertyVillagersGameTests.BEHAVIOUR_TICKS, environment = LibertyVillagersGameTests.NIGHT_ENVIRONMENT)
    public void villagerSleepsInBed(GameTestHelper helper) {
        LibertyVillagersGameTests.villagerSleepsInBed(helper);
    }
}
