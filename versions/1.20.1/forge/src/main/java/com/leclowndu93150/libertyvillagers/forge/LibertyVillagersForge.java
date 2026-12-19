package com.leclowndu93150.libertyvillagers.forge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.command.LibertyVillagersCommands;
import com.leclowndu93150.libertyvillagers.entity.EntitySetup;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.server.ServerStartingEvent;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;

@Mod(LibertyVillagers.MOD_ID)
public class LibertyVillagersForge {
    public LibertyVillagersForge() {
        LibertyVillagers.init(FMLPaths.CONFIGDIR.get(), id -> ModList.get().isLoaded(id), ForgeEventFactory::getMobGriefingEvent);
        MinecraftForge.EVENT_BUS.<RegisterCommandsEvent>addListener(event -> LibertyVillagersCommands.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.<ServerStartingEvent>addListener(event -> VillagerStaticData.apply());
        MinecraftForge.EVENT_BUS.<EntityJoinLevelEvent>addListener(event -> {
            if (event.getLevel() instanceof ServerLevel level) EntitySetup.onLoad(event.getEntity(), level);
        });
        if (FMLEnvironment.dist == Dist.CLIENT) LibertyVillagersForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
