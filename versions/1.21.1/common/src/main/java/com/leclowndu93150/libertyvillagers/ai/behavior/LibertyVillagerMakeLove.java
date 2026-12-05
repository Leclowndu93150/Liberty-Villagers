package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.pathfinder.Path;

import java.util.Optional;

public class LibertyVillagerMakeLove extends VillagerMakeLove {
    private long birthTimestamp;

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return isBreedingPossible(villager);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long time) {
        return time <= birthTimestamp && isBreedingPossible(villager);
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long time) {
        AgeableMob partner = villager.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(villager, partner, 0.5F, 2);
        level.broadcastEntityEvent(partner, EntityEvent.IN_LOVE_HEARTS);
        level.broadcastEntityEvent(villager, EntityEvent.IN_LOVE_HEARTS);
        birthTimestamp = time + 275 + villager.getRandom().nextInt(50);
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        Villager partner = (Villager) villager.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
        if (villager.distanceToSqr(partner) > 5.0) {
            return;
        }
        BehaviorUtils.lockGazeAndWalkToEachOther(villager, partner, 0.5F, 2);
        if (time >= birthTimestamp) {
            villager.eatAndDigestFood();
            partner.eatAndDigestFood();
            tryToGiveBirth(level, villager, partner);
        } else if (villager.getRandom().nextInt(35) == 0) {
            level.broadcastEntityEvent(partner, EntityEvent.LOVE_HEARTS);
            level.broadcastEntityEvent(villager, EntityEvent.LOVE_HEARTS);
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long time) {
        villager.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
    }

    private void tryToGiveBirth(ServerLevel level, Villager villager, Villager partner) {
        if (LibertyVillagersConfig.general().villagerBabiesRequireWorkstationAndBed && !hasFreeWorkstation(level, villager)) {
            angry(level, villager, partner);
            return;
        }
        Optional<BlockPos> bed = takeVacantBed(level, villager);
        if (bed.isEmpty()) {
            angry(level, villager, partner);
            return;
        }
        Optional<Villager> child = breed(level, villager, partner);
        if (child.isPresent()) {
            child.get().getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(level.dimension(), bed.get()));
        } else {
            level.getPoiManager().release(bed.get());
            DebugPackets.sendPoiTicketCountPacket(level, bed.get());
        }
    }

    private static void angry(ServerLevel level, Villager villager, Villager partner) {
        level.broadcastEntityEvent(partner, EntityEvent.VILLAGER_ANGRY);
        level.broadcastEntityEvent(villager, EntityEvent.VILLAGER_ANGRY);
    }

    private boolean isBreedingPossible(Villager villager) {
        Brain<Villager> brain = villager.getBrain();
        Optional<AgeableMob> partner = brain.getMemory(MemoryModuleType.BREED_TARGET).filter(mob -> mob.getType() == EntityType.VILLAGER);
        return partner.isPresent()
                && BehaviorUtils.targetIsValid(brain, MemoryModuleType.BREED_TARGET, EntityType.VILLAGER)
                && villager.canBreed()
                && partner.get().canBreed();
    }

    private boolean hasFreeWorkstation(ServerLevel level, Villager villager) {
        return level.getPoiManager().findClosest(VillagerProfession.NONE.acquirableJobSite(),
                pos -> level.getPoiManager().getType(pos).map(type -> canReach(villager, pos, type)).orElse(false),
                villager.blockPosition(), LibertyVillagersConfig.pathfinding().findPOIRange, PoiManager.Occupancy.HAS_SPACE).isPresent();
    }

    private Optional<BlockPos> takeVacantBed(ServerLevel level, Villager villager) {
        return level.getPoiManager().take(holder -> holder.is(PoiTypes.HOME), (holder, pos) -> canReach(villager, pos, holder),
                villager.blockPosition(), LibertyVillagersConfig.pathfinding().findPOIRange);
    }

    private boolean canReach(Villager villager, BlockPos pos, Holder<PoiType> poiType) {
        Path path = villager.getNavigation().createPath(pos, Math.max(poiType.value().validRange(), VillagerConditions.minimumPoiDistance()));
        return path != null && path.canReach();
    }

    private Optional<Villager> breed(ServerLevel level, Villager villager, Villager partner) {
        Villager child = villager.getBreedOffspring(level, partner);
        if (child == null) {
            return Optional.empty();
        }
        villager.setAge(6000);
        partner.setAge(6000);
        child.setAge(-LibertyVillagersConfig.general().growUpTime);
        child.moveTo(villager.getX(), villager.getY(), villager.getZ(), 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(child);
        level.broadcastEntityEvent(child, EntityEvent.LOVE_HEARTS);
        return Optional.of(child);
    }
}
