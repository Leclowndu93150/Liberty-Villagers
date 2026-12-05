package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableLong;

import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class LibertySetClosestHomeAsWalkTarget {
    private static final int MAX_ATTEMPTS = 5;

    private LibertySetClosestHomeAsWalkTarget() {
    }

    public static BehaviorControl<PathfinderMob> create(float speedModifier) {
        Long2LongMap attempted = new Long2LongOpenHashMap();
        MutableLong nextScanTime = new MutableLong(0L);
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET), instance.absent(MemoryModuleType.HOME))
                .apply(instance, (walkTarget, home) -> (level, mob, time) -> {
                    if (level.getGameTime() - nextScanTime.getValue() < 20L) {
                        return false;
                    }
                    int range = LibertyVillagersConfig.pathfinding().findPOIRange;
                    PoiManager poiManager = level.getPoiManager();
                    Predicate<Holder<PoiType>> isHome = holder -> holder.is(PoiTypes.HOME);
                    Optional<BlockPos> closest = poiManager.findClosest(isHome, mob.blockPosition(), range, PoiManager.Occupancy.ANY);
                    if (closest.isEmpty() || closest.get().distManhattan(mob.blockPosition()) <= 2) {
                        return false;
                    }

                    MutableInt tries = new MutableInt(0);
                    nextScanTime.setValue(level.getGameTime() + level.getRandom().nextInt(20));
                    Predicate<BlockPos> notRecentlyTried = pos -> {
                        long key = pos.asLong();
                        if (attempted.containsKey(key)) return false;
                        if (tries.incrementAndGet() >= MAX_ATTEMPTS) return false;
                        attempted.put(key, nextScanTime.getValue() + 40L);
                        return true;
                    };
                    Predicate<BlockPos> freeBed = pos -> !VillagerConditions.isBedOccupied(level, pos) && notRecentlyTried.test(pos);

                    Set<Pair<Holder<PoiType>, BlockPos>> beds = poiManager
                            .findAllClosestFirstWithType(isHome, freeBed, mob.blockPosition(), range, PoiManager.Occupancy.HAS_SPACE)
                            .collect(Collectors.toSet());
                    if (beds.isEmpty()) {
                        beds = poiManager.findAllClosestFirstWithType(isHome, notRecentlyTried, mob.blockPosition(), range, PoiManager.Occupancy.ANY)
                                .collect(Collectors.toSet());
                    }

                    Path path = LibertyAcquirePoi.findPathToPois(mob, beds);
                    if (path != null && path.canReach()) {
                        BlockPos target = path.getTarget();
                        if (poiManager.getType(target).isPresent()) {
                            walkTarget.set(new WalkTarget(target, speedModifier, 1));
                            DebugPackets.sendPoiTicketCountPacket(level, target);
                        }
                    } else if (tries.getValue() < MAX_ATTEMPTS) {
                        attempted.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < nextScanTime.getValue());
                    }
                    return true;
                }));
    }
}
