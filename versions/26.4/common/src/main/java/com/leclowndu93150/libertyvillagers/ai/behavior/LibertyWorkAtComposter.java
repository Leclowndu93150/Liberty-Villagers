package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class LibertyWorkAtComposter extends WorkAtComposter {
    private static final int MAX_PIES = 36;

    @Override
    protected void useWorkstation(ServerLevel level, Villager villager) {
        villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                .filter(jobSite -> level.getBlockState(jobSite.pos()).is(Blocks.COMPOSTER))
                .ifPresent(jobSite -> makePumpkinPie(level, villager));
        super.useWorkstation(level, villager);
    }

    private static void makePumpkinPie(ServerLevel level, Villager villager) {
        if (!LibertyVillagersConfig.professions().farmersHarvestPumpkins) return;
        SimpleContainer inventory = villager.getInventory();
        if (inventory.countItem(Items.PUMPKIN_PIE) > MAX_PIES) return;
        int pumpkins = inventory.countItem(Items.PUMPKIN);
        if (pumpkins == 0) return;
        inventory.removeItemType(Items.PUMPKIN, pumpkins);
        ItemStack remainder = inventory.addItem(new ItemStack(Items.PUMPKIN_PIE, pumpkins));
        if (!remainder.isEmpty()) {
            villager.spawnAtLocation(level, remainder, 0.5F);
        }
    }
}
