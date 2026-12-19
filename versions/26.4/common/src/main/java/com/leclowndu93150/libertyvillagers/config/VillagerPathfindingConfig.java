package com.leclowndu93150.libertyvillagers.config;

public class VillagerPathfindingConfig {
    public int findPOIRange = 128;
    public int pathfindingMaxRange = 256;
    public int minimumPOISearchDistance = 3;
    public boolean villagersAvoidCactus = true;
    public boolean villagersAvoidWater = true;
    public boolean villagersAvoidRail = true;
    public boolean villagersAvoidTrapdoor = true;
    public boolean villagersAvoidPowderedSnow = true;
    public boolean villagersAvoidGlassPanes = true;
    public boolean villagerWanderingFix = true;
    public boolean allowVillagerTeleporting = false;
    public double maxTeleportDistance = 3.0;
    public int walkTowardsTaskMaxRunTime = 2400;
    public boolean villagersDontClimb = true;
    public int villagerSafeFallDistance = 2;
}
