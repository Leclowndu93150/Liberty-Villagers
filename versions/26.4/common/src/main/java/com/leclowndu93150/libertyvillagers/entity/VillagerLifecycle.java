package com.leclowndu93150.libertyvillagers.entity;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

public final class VillagerLifecycle {
    private VillagerLifecycle() {
    }

    public static boolean adjustProfession(Villager villager, Brain<Villager> brain, ServerLevel level) {
        VillagersGeneralConfig config = LibertyVillagersConfig.general();
        Holder<VillagerProfession> profession = villager.getVillagerData().profession();
        if (config.noNitwitVillagers && profession.is(VillagerProfession.NITWIT)) {
            villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NONE));
            brain.stopAll(level, villager);
            return true;
        }
        if (config.allNitwitVillagers && !profession.is(VillagerProfession.NITWIT)) {
            villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NITWIT));
            releaseTicket(villager, brain, level, MemoryModuleType.JOB_SITE);
            releaseTicket(villager, brain, level, MemoryModuleType.POTENTIAL_JOB_SITE);
            brain.stopAll(level, villager);
            return true;
        }
        return false;
    }

    private static void releaseTicket(Villager villager, Brain<Villager> brain, ServerLevel level, MemoryModuleType<GlobalPos> memory) {
        brain.getMemory(memory).ifPresent(pos -> {
            ServerLevel poiLevel = level.getServer().getLevel(pos.dimension());
            if (poiLevel == null) {
                return;
            }
            poiLevel.getPoiManager().getType(pos.pos())
                    .filter(type -> Villager.POI_MEMORIES.get(memory).test(villager, type))
                    .ifPresent(type -> {
                        poiLevel.getPoiManager().release(pos.pos());
                        poiLevel.debugSynchronizers().updatePoi(pos.pos());
                    });
        });
    }
}
