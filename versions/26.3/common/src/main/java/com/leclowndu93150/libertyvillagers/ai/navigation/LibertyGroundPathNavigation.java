package com.leclowndu93150.libertyvillagers.ai.navigation;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;

public class LibertyGroundPathNavigation extends GroundPathNavigation {
    public LibertyGroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new LibertyNodeEvaluator();
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, Mth.floor(LibertyVillagersConfig.pathfinding().findPOIRange * 16.0));
    }

    @Override
    protected void followThePath() {
        float proximity = mob.getBbWidth() > 0.75F ? mob.getBbWidth() / 2.0F : 0.75F - mob.getBbWidth() / 2.0F;
        BlockPos next = path.getNextNodePos();
        double dx = Math.abs(mob.getX() - (next.getX() + 0.5));
        double dz = Math.abs(mob.getZ() - (next.getZ() + 0.5));
        if (dx * dx + dz * dz >= proximity * proximity) {
            doStuckDetection(getTempMobPos());
            return;
        }
        super.followThePath();
    }
}
