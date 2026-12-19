package com.leclowndu93150.libertyvillagers.config;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class VillagersProfessionConfig {
    public static final String FARMER_EXTRA_SEEDS_HELP = "farmerExtraSeeds: extra seeds farmers pick up and plant, for crops from other mods. One item ID per entry, for example farmersdelight:cabbage_seeds. Farmers already harvest any fully grown crop.";

    public boolean armorerHealsGolems = true;
    public int armorerHealsGolemsRange = 32;
    public boolean clericThrowsPotionsAtPlayers = true;
    public boolean clericThrowsPotionsAtVillagers = true;
    public int clericThrowsPotionsAtRange = 32;
    public int findCropRangeHorizontal = 10;
    public int findCropRangeVertical = 3;
    public boolean preferPlantSameCrop = true;
    public boolean farmersHarvestMelons = true;
    public boolean farmersHarvestPumpkins = true;
    @SerializedName("_comment")
    public String farmerExtraSeedsHelp = FARMER_EXTRA_SEEDS_HELP;
    public List<String> farmerExtraSeeds = new ArrayList<>();
    public boolean butchersFeedChickens = true;
    public boolean butchersFeedCows = true;
    public boolean butchersFeedPigs = true;
    public boolean butchersFeedRabbits = true;
    public boolean butchersFeedSheep = false;
    public boolean fletchersFeedChickens = true;
    public boolean leatherworkersFeedCows = true;
    public boolean shepherdsFeedSheep = false;
    public int feedAnimalsRange = 20;
    public int feedMaxAnimals = 30;
    public boolean fishermanFish = true;
    public int fishermanFindWaterRange = 10;
    public int fishermanFishingWaterRange = 5;
    public boolean fishermanStoresCatchInBarrel = true;
    public boolean librariansLookAtBooks = true;
}
