package com.leclowndu93150.libertyvillagers.ai.navigation;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class LibertyNodeEvaluator extends WalkNodeEvaluator {
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

    @Override
    public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z) {
        BlockPathTypes type = pathTypeFromState(level, x, y, z);
        if (type != BlockPathTypes.OPEN || y < level.getMinBuildHeight() + 1) {
            return type == BlockPathTypes.WALKABLE ? checkNeighbourBlocks(level, cursor.set(x, y, z), type) : type;
        }
        return switch (pathTypeFromState(level, x, y - 1, z)) {
            case OPEN, WATER, LAVA, WALKABLE -> BlockPathTypes.OPEN;
            case DAMAGE_FIRE -> BlockPathTypes.DAMAGE_FIRE;
            case DAMAGE_OTHER -> BlockPathTypes.DAMAGE_OTHER;
            case STICKY_HONEY -> BlockPathTypes.STICKY_HONEY;
            case POWDER_SNOW -> BlockPathTypes.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> BlockPathTypes.DAMAGE_CAUTIOUS;
            default -> checkNeighbourBlocks(level, cursor.set(x, y, z), BlockPathTypes.WALKABLE);
        };
    }

    private BlockPathTypes pathTypeFromState(BlockGetter level, int x, int y, int z) {
        Block block = level.getBlockState(cursor.set(x, y, z)).getBlock();
        if (block instanceof AzaleaBlock) {
            return BlockPathTypes.LEAVES;
        }
        if (block instanceof StairBlock) {
            return BlockPathTypes.BLOCKED;
        }
        if (block instanceof IronBarsBlock && LibertyVillagersConfig.pathfinding().villagersAvoidGlassPanes) {
            return BlockPathTypes.BLOCKED;
        }
        return getBlockPathTypeRaw(level, cursor);
    }
}
