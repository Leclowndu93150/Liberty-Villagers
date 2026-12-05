package com.leclowndu93150.libertyvillagers.ai.navigation;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class LibertyNodeEvaluator extends WalkNodeEvaluator {
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        PathType type = pathTypeFromState(context, x, y, z);
        if (type != PathType.OPEN || y < context.level().getMinBuildHeight() + 1) {
            return type;
        }
        return switch (pathTypeFromState(context, x, y - 1, z)) {
            case OPEN, WATER, LAVA, WALKABLE -> PathType.OPEN;
            case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
            case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
            case STICKY_HONEY -> PathType.STICKY_HONEY;
            case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
            case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
            default -> checkNeighbourBlocks(context, x, y, z, PathType.WALKABLE);
        };
    }

    private PathType pathTypeFromState(PathfindingContext context, int x, int y, int z) {
        Block block = context.getBlockState(cursor.set(x, y, z)).getBlock();
        if (block instanceof AzaleaBlock) {
            return PathType.LEAVES;
        }
        if (block instanceof StairBlock) {
            return PathType.BLOCKED;
        }
        if (block instanceof IronBarsBlock && LibertyVillagersConfig.pathfinding().villagersAvoidGlassPanes) {
            return PathType.BLOCKED;
        }
        return context.getPathTypeFromState(x, y, z);
    }
}
