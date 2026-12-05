package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class LibertySleepInBed extends SleepInBed {
    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity entity) {
        Brain<?> brain = entity.getBrain();
        Optional<GlobalPos> homeMemory = brain.getMemory(MemoryModuleType.HOME);
        if (entity.isPassenger() || homeMemory.isEmpty()) {
            return false;
        }
        GlobalPos home = homeMemory.get();
        if (level.dimension() != home.dimension()) {
            return false;
        }
        Optional<Long> lastWoken = brain.getMemory(MemoryModuleType.LAST_WOKEN);
        if (lastWoken.isPresent()) {
            long sinceWoken = level.getGameTime() - lastWoken.get();
            if (sinceWoken > 0L && sinceWoken < COOLDOWN_AFTER_BEING_WOKEN) {
                return false;
            }
        }
        BlockState state = level.getBlockState(home.pos());
        return home.pos().closerToCenterThan(entity.position(), VillagerConditions.minimumPoiDistance() + 1)
                && state.is(BlockTags.VILLAGERS_CAN_SLEEP_ON_BED)
                && !state.getValue(AbstractBedBlock.OCCUPIED);
    }
}
