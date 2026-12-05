package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.pathfinder.Path;

import java.util.List;
import java.util.Optional;

public final class LibertyYieldJobSite {
    private LibertyYieldJobSite() {
    }

    public static BehaviorControl<Villager> create(float speedModifier) {
        return BehaviorBuilder.create(instance -> instance.group(
                        instance.present(MemoryModuleType.POTENTIAL_JOB_SITE),
                        instance.absent(MemoryModuleType.JOB_SITE),
                        instance.present(MemoryModuleType.NEAREST_LIVING_ENTITIES),
                        instance.registered(MemoryModuleType.WALK_TARGET),
                        instance.registered(MemoryModuleType.LOOK_TARGET))
                .apply(instance, (potentialJobSite, jobSite, nearestEntities, walkTarget, lookTarget) -> (level, villager, time) -> {
                    if (villager.isBaby() || villager.getVillagerData().getProfession() != VillagerProfession.NONE) {
                        return false;
                    }
                    BlockPos pos = instance.get(potentialJobSite).pos();
                    Optional<Holder<PoiType>> poiType = level.getPoiManager().getType(pos);
                    if (poiType.isEmpty()) {
                        return true;
                    }
                    instance.<List<LivingEntity>>get(nearestEntities).stream()
                            .filter(entity -> entity instanceof Villager && entity != villager)
                            .map(entity -> (Villager) entity)
                            .filter(LivingEntity::isAlive)
                            .filter(other -> nearbyWantsJobSite(poiType.get(), other, pos))
                            .findFirst()
                            .ifPresent(other -> {
                                walkTarget.erase();
                                lookTarget.erase();
                                potentialJobSite.erase();
                                if (other.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty()) {
                                    int completionRange = Math.max(1, VillagerConditions.minimumPoiDistance() + 1);
                                    BehaviorUtils.setWalkAndLookTargetMemories(other, pos, speedModifier, completionRange);
                                    other.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(level.dimension(), pos));
                                    DebugPackets.sendPoiTicketCountPacket(level, pos);
                                }
                            });
                    return true;
                }));
    }

    private static boolean nearbyWantsJobSite(Holder<PoiType> poiType, Villager villager, BlockPos pos) {
        if (villager.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent()) {
            return false;
        }
        Optional<GlobalPos> jobSite = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (!villager.getVillagerData().getProfession().heldJobSite().test(poiType)) {
            return false;
        }
        return jobSite.isEmpty() ? canReach(villager, pos, poiType.value()) : jobSite.get().pos().equals(pos);
    }

    private static boolean canReach(PathfinderMob mob, BlockPos pos, PoiType poiType) {
        Path path = mob.getNavigation().createPath(pos, Math.max(poiType.validRange(), VillagerConditions.minimumPoiDistance()));
        return path != null && path.canReach();
    }
}
