package com.leclowndu93150.libertyvillagers.fabric;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.command.LibertyVillagersCommands;
import com.leclowndu93150.libertyvillagers.entity.EntitySetup;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.gamerules.GameRules;

public class LibertyVillagersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        LibertyVillagers.init(loader.getConfigDir(), loader::isModLoaded,
                (level, entity) -> level.getGameRules().get(GameRules.MOB_GRIEFING));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> LibertyVillagersCommands.register(dispatcher));
        ServerEntityEvents.ENTITY_LOAD.register(EntitySetup::onLoad);
    }
}
