package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.LookAndFollowTradingPlayerSink;
import net.minecraft.world.entity.npc.villager.Villager;

public class FishermanLookAndFollowTradingPlayerSink extends LookAndFollowTradingPlayerSink {
    public FishermanLookAndFollowTradingPlayerSink(float speed) {
        super(speed);
    }

    @Override
    public boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return !VillagerConditions.isFishing(villager) && super.checkExtraStartConditions(level, villager);
    }
}
