package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableLong;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class LibertyAcquirePoi {
    private static final long TICKS_PER_DAY = 24000;
    private static final long NIGHT_START = 13000;
    private static final int MAX_CANDIDATES = 5;

    private LibertyAcquirePoi() {
    }

    public static BehaviorControl<PathfinderMob> create(Predicate<Holder<PoiType>> acquirablePois, MemoryModuleType<GlobalPos> memory,
                                                        boolean onlyIfAdult, Optional<Byte> entityEvent) {
        return create(acquirablePois, memory, memory, onlyIfAdult, entityEvent, (level, pos) -> true);
    }

    public static BehaviorControl<PathfinderMob> create(Predicate<Holder<PoiType>> acquirablePois, MemoryModuleType<GlobalPos> memory,
                                                        boolean onlyIfAdult, Optional<Byte> entityEvent, BiPredicate<ServerLevel, BlockPos> validPoi) {
        return create(acquirablePois, memory, memory, onlyIfAdult, entityEvent, validPoi);
    }

    public static BehaviorControl<PathfinderMob> create(Predicate<Holder<PoiType>> acquirablePois, MemoryModuleType<GlobalPos> existingAbsentMemory,
                                                        MemoryModuleType<GlobalPos> acquiringMemory, boolean onlyIfAdult, Optional<Byte> entityEvent,
                                                        BiPredicate<ServerLevel, BlockPos> validPoi) {
        MutableLong nextScanTime = new MutableLong(0L);
        Long2ObjectMap<JitteredLinearRetry> retries = new Long2ObjectOpenHashMap<>();
        OneShot<PathfinderMob> acquire = BehaviorBuilder.create(instance -> instance.group(instance.absent(acquiringMemory))
                .apply(instance, memory -> (level, mob, time) -> {
                    if (isNightForVillager(level, mob, acquiringMemory)) {
                        return false;
                    } else if (onlyIfAdult && mob.isBaby()) {
                        return false;
                    } else if (nextScanTime.getValue() == 0L) {
                        nextScanTime.setValue(level.getGameTime() + level.getRandom().nextInt(20));
                        return false;
                    } else if (level.getGameTime() < nextScanTime.getValue()) {
                        return false;
                    }

                    nextScanTime.setValue(time + 20L + level.getRandom().nextInt(20));
                    PoiManager poiManager = level.getPoiManager();
                    retries.long2ObjectEntrySet().removeIf(entry -> !entry.getValue().isStillValid(time));
                    Predicate<BlockPos> canTry = pos -> {
                        if (VillagerConditions.isBedOccupied(level, pos)) return false;
                        JitteredLinearRetry retry = retries.get(pos.asLong());
                        if (retry == null) return true;
                        if (!retry.shouldRetry(time)) return false;
                        retry.markAttempt(time);
                        return true;
                    };

                    int range = Math.max(AcquirePoi.SCAN_RANGE, LibertyVillagersConfig.pathfinding().findPOIRange);
                    Set<Pair<Holder<PoiType>, BlockPos>> candidates = poiManager
                            .findAllClosestFirstWithType(acquirablePois, canTry, mob.blockPosition(), range, PoiManager.Occupancy.HAS_SPACE)
                            .limit(MAX_CANDIDATES)
                            .filter(candidate -> validPoi.test(level, candidate.getSecond()))
                            .collect(Collectors.toSet());
                    Path path = findPathToPois(mob, candidates);
                    if (path != null && path.canReach()) {
                        BlockPos target = path.getTarget();
                        poiManager.getType(target).ifPresent(type -> {
                            poiManager.take(acquirablePois, (holder, pos) -> pos.equals(target), target, 1);
                            memory.set(GlobalPos.of(level.dimension(), target));
                            entityEvent.ifPresent(event -> level.broadcastEntityEvent(mob, event));
                            retries.clear();
                            level.debugSynchronizers().updatePoi(target);
                        });
                    } else {
                        for (Pair<Holder<PoiType>, BlockPos> candidate : candidates) {
                            retries.computeIfAbsent(candidate.getSecond().asLong(), key -> new JitteredLinearRetry(level.getRandom(), time));
                        }
                    }
                    return true;
                }));
        return acquiringMemory == existingAbsentMemory
                ? acquire
                : BehaviorBuilder.create(instance -> instance.group(instance.absent(existingAbsentMemory)).apply(instance, memory -> acquire));
    }

    @Nullable
    public static Path findPathToPois(Mob mob, Set<Pair<Holder<PoiType>, BlockPos>> pois) {
        if (pois.isEmpty()) return null;
        Set<BlockPos> positions = new HashSet<>();
        int range = 1;
        for (Pair<Holder<PoiType>, BlockPos> poi : pois) {
            range = Math.max(range, poi.getFirst().value().validRange());
            positions.add(poi.getSecond());
        }
        return mob.getNavigation().createPath(positions, Math.max(range, VillagerConditions.minimumPoiDistance()));
    }

    private static boolean isNightForVillager(ServerLevel level, PathfinderMob mob, MemoryModuleType<GlobalPos> acquiringMemory) {
        return LibertyVillagersConfig.general().villagersDontLookForWorkstationsAtNight
                && mob.getType() == EntityTypes.VILLAGER
                && acquiringMemory != MemoryModuleType.HOME
                && level.getDefaultClockTime() % TICKS_PER_DAY > NIGHT_START;
    }

    private static class JitteredLinearRetry {
        private static final int MIN_INTERVAL_INCREASE = 40;
        private static final int MAX_INTERVAL_INCREASE = 80;
        private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
        private final RandomSource random;
        private long previousAttemptTimestamp;
        private long nextScheduledAttemptTimestamp;
        private int currentDelay;

        JitteredLinearRetry(RandomSource random, long time) {
            this.random = random;
            markAttempt(time);
        }

        void markAttempt(long time) {
            previousAttemptTimestamp = time;
            int delay = currentDelay + random.nextInt(MAX_INTERVAL_INCREASE - MIN_INTERVAL_INCREASE) + MIN_INTERVAL_INCREASE;
            currentDelay = Math.min(delay, MAX_RETRY_PATHFINDING_INTERVAL);
            nextScheduledAttemptTimestamp = time + currentDelay;
        }

        boolean isStillValid(long time) {
            return time - previousAttemptTimestamp < MAX_RETRY_PATHFINDING_INTERVAL;
        }

        boolean shouldRetry(long time) {
            return time >= nextScheduledAttemptTimestamp;
        }
    }
}
