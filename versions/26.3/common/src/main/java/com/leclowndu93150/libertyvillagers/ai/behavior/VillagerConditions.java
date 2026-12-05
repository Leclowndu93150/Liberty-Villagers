package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class VillagerConditions {
    private VillagerConditions() {
    }

    public static boolean isFishing(LivingEntity entity) {
        return entity instanceof Villager villager
                && villager.getVillagerData().profession().is(VillagerProfession.FISHERMAN)
                && villager.getMainHandItem().is(Items.FISHING_ROD);
    }

    public static boolean isBedOccupied(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(BlockTags.VILLAGERS_CAN_SLEEP_ON_BED) && state.getValue(AbstractBedBlock.OCCUPIED);
    }

    public static boolean canWalkToWantedItem(LivingEntity entity) {
        if (entity.getType() != EntityTypes.VILLAGER || !(entity instanceof Villager villager)) return true;
        return villager.canPickUpLoot() && villager.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM)
                .map(item -> villager.getInventory().canAddItem(item.getItem()))
                .orElse(true);
    }

    public static int minimumPoiDistance() {
        return LibertyVillagersConfig.pathfinding().minimumPOISearchDistance;
    }
}
