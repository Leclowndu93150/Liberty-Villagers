package com.leclowndu93150.libertyvillagers.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class BellTracker {
    private static final int REFRESH_TICKS = 20;

    private Optional<BlockPos> nearestBell = Optional.empty();
    private long nextRefresh = Long.MIN_VALUE;

    public Optional<BlockPos> nearestBell(Mob mob, int maxBellRange) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return Optional.empty();
        }
        long time = level.getGameTime();
        if (time >= nextRefresh) {
            nearestBell = level.getPoiManager().findClosest(type -> type.is(PoiTypes.MEETING), mob.blockPosition(),
                    2 * maxBellRange, PoiManager.Occupancy.ANY);
            nextRefresh = time + REFRESH_TICKS;
        }
        return nearestBell;
    }

    public boolean isOutOfRange(Mob mob, Vec3 pos, int maxBellRange) {
        return nearestBell(mob, maxBellRange).filter(bell -> !bell.closerToCenterThan(pos, maxBellRange)).isPresent();
    }
}
