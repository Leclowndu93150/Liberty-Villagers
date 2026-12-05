package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.GoToPotentialJobSite;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;

public class LibertyGoToPotentialJobSite extends GoToPotentialJobSite {
    private final float speed;

    public LibertyGoToPotentialJobSite(float speed) {
        super(speed);
        this.speed = speed;
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        Brain<Villager> brain = villager.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.WALK_TARGET) && !brain.isActive(Activity.PANIC)) {
            return;
        }
        brain.getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).ifPresent(pos -> BehaviorUtils.setWalkAndLookTargetMemories(
                villager, pos.pos(), speed, Math.max(1, VillagerConditions.minimumPoiDistance())));
    }
}
