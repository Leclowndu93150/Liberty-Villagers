package com.leclowndu93150.libertyvillagers.config;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class VillagersGeneralConfig {
    public static final String EXTRA_FOODS_HELP = "extraFoods: extra foods villagers pick up, eat and share. One item ID per entry, optionally followed by =points for how filling it is (default 1, bread is 4). Example: farmersdelight:pumpkin_slice or farmersdelight:cabbage_rolls=4. Restart the game after changing it.";

    public boolean healOnWake = true;
    public boolean villagersDontBreed = false;
    public boolean villagerBabiesRequireWorkstationAndBed = false;
    public boolean villagersDontLookForWorkstationsAtNight = true;
    public boolean villagersEatMelons = true;
    public boolean villagersEatPumpkinPie = true;
    public boolean villagersEatCookedFish = true;
    @SerializedName("_comment")
    public String extraFoodsHelp = EXTRA_FOODS_HELP;
    public List<String> extraFoods = new ArrayList<>();
    public boolean villagersDontTrampleCrops = true;
    public boolean noNitwitVillagers = false;
    public boolean allNitwitVillagers = false;
    public int growUpTime = 24000;
    public boolean allBabyVillagers = false;
    public boolean foreverYoung = false;
}
