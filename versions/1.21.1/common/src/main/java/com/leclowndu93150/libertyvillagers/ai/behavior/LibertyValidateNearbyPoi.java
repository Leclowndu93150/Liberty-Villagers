package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;

import java.util.function.Predicate;

public final class LibertyValidateNearbyPoi {
    private static final int MAX_MANHATTAN_DISTANCE = 4;

    private LibertyValidateNearbyPoi() {
    }

    public static BehaviorControl<LivingEntity> create(Predicate<Holder<PoiType>> poiType, MemoryModuleType<GlobalPos> memoryType) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(memoryType)).apply(instance, memory -> (level, entity, time) -> {
            GlobalPos globalPos = instance.get(memory);
            BlockPos pos = globalPos.pos();
            if (level.dimension() != globalPos.dimension() || pos.distManhattan(entity.blockPosition()) >= MAX_MANHATTAN_DISTANCE) {
                return false;
            }
            ServerLevel poiLevel = level.getServer().getLevel(globalPos.dimension());
            if (poiLevel == null || !poiLevel.getPoiManager().exists(pos, poiType)) {
                memory.erase();
            } else if (VillagerConditions.isBedOccupied(poiLevel, pos) && !entity.isSleeping()) {
                memory.erase();
                if (!isVillagerSleepingIn(poiLevel, pos)) {
                    level.getPoiManager().release(pos);
                    DebugPackets.sendPoiTicketCountPacket(level, pos);
                }
            }
            return true;
        }));
    }

    private static boolean isVillagerSleepingIn(ServerLevel level, BlockPos pos) {
        return !level.getEntitiesOfClass(Villager.class, new AABB(pos), LivingEntity::isSleeping).isEmpty();
    }
}
