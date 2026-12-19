package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer;
import net.minecraft.world.entity.npc.villager.Villager;

public class FishermanShowTradesToPlayer extends ShowTradesToPlayer {
    public FishermanShowTradesToPlayer(int minDuration, int maxDuration) {
        super(minDuration, maxDuration);
    }

    @Override
    public boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return !VillagerConditions.isFishing(villager) && super.checkExtraStartConditions(level, villager);
    }
}
