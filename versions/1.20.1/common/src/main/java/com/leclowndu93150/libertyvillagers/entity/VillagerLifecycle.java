package com.leclowndu93150.libertyvillagers.entity;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public final class VillagerLifecycle {
    private VillagerLifecycle() {
    }

    public static void adjustProfession(Villager villager, Brain<Villager> brain, ServerLevel level) {
        VillagersGeneralConfig config = LibertyVillagersConfig.general();
        VillagerProfession profession = villager.getVillagerData().getProfession();
        if (config.noNitwitVillagers && profession == VillagerProfession.NITWIT) {
            villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NONE));
            brain.stopAll(level, villager);
        }
        if (config.allNitwitVillagers && profession != VillagerProfession.NITWIT) {
            villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NITWIT));
            releaseTicket(villager, brain, level, MemoryModuleType.JOB_SITE);
            releaseTicket(villager, brain, level, MemoryModuleType.POTENTIAL_JOB_SITE);
            brain.stopAll(level, villager);
        }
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
                        DebugPackets.sendPoiTicketCountPacket(poiLevel, pos.pos());
                    });
        });
    }
}
