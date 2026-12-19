package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ReturnToShoreGoal extends RandomStrollGoal {
    private static final int MAX_CHANCE = 12000;
    private static final int MIN_CHANCE = 120;

    @Nullable
    private Path path;

    public ReturnToShoreGoal(PathfinderMob mob, double speed) {
        super(mob, speed, MIN_CHANCE, false);
        forceTrigger = false;
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (!config.golemMoveToShore || !mob.isInWater()) {
            return null;
        }
        Level level = mob.level();
        BlockPos origin = mob.blockPosition();
        int range = config.golemPathfindToShoreRange;
        for (BlockPos pos : BlockPos.withinManhattan(origin, range)) {
            if ((pos.getX() == origin.getX() && pos.getZ() == origin.getZ()) || pos.getY() < origin.getY()) continue;
            if (level.getBlockState(pos).canOcclude() || !level.getFluidState(pos).isEmpty()) continue;
            if (level.getBlockState(pos.above()).canOcclude() || !level.getBlockState(pos.below()).canOcclude()) continue;
            Path candidate = mob.getNavigation().createPath(pos, 1);
            if (candidate != null && candidate.getNodeCount() > 1 && candidate.canReach()) {
                path = candidate;
                setInterval(MIN_CHANCE);
                return Vec3.atLowerCornerOf(pos);
            }
        }
        setInterval(MAX_CHANCE);
        return null;
    }

    @Override
    public void start() {
        if (path != null) {
            mob.getNavigation().moveTo(path, speedModifier);
        }
    }

    @Override
    public boolean canContinueToUse() {
        boolean shouldContinue = super.canContinueToUse();
        if (!shouldContinue && path != null && !path.isDone() && path.getNextNodeIndex() + 1 < path.getNodeCount()) {
            BlockPos next = path.getNodePos(path.getNextNodeIndex() + 1);
            mob.randomTeleport(next.getX(), next.getY(), next.getZ(), false, state -> false);
            mob.getNavigation().moveTo(path, speedModifier);
            return true;
        }
        return shouldContinue;
    }
}
