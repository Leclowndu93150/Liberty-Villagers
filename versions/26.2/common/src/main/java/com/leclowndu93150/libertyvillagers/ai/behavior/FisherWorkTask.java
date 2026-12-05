package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.WorkAtPoi;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class FisherWorkTask extends WorkAtPoi {
    @Override
    protected void useWorkstation(ServerLevel level, Villager villager) {
        villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                .filter(jobSite -> level.getBlockState(jobSite.pos()).is(Blocks.BARREL))
                .ifPresent(jobSite -> {
                    cook(level, villager, Items.SALMON, Items.COOKED_SALMON);
                    cook(level, villager, Items.COD, Items.COOKED_COD);
                });
    }

    private static void cook(ServerLevel level, Villager villager, Item raw, Item cooked) {
        SimpleContainer inventory = villager.getInventory();
        int count = inventory.countItem(raw);
        if (count == 0) return;
        inventory.removeItemType(raw, count);
        ItemStack remainder = inventory.addItem(new ItemStack(cooked, count));
        if (!remainder.isEmpty()) {
            villager.spawnAtLocation(level, remainder, 0.5F);
        }
    }
}
