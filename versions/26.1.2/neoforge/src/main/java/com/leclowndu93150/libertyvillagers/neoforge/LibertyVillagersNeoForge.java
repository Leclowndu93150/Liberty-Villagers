package com.leclowndu93150.libertyvillagers.neoforge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.command.LibertyVillagersCommands;
import com.leclowndu93150.libertyvillagers.entity.EntitySetup;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;

@Mod(LibertyVillagers.MOD_ID)
public class LibertyVillagersNeoForge {
    public LibertyVillagersNeoForge(IEventBus modBus) {
        LibertyVillagers.init(FMLPaths.CONFIGDIR.get(), id -> ModList.get().isLoaded(id), EventHooks::canEntityGrief);
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> LibertyVillagersCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> VillagerStaticData.apply());
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, event -> {
            if (event.getLevel() instanceof ServerLevel level) EntitySetup.onLoad(event.getEntity(), level);
        });
        if (FMLEnvironment.getDist().isClient()) LibertyVillagersNeoForgeClient.init(modBus);
    }
}
