package com.leclowndu93150.libertyvillagers.fabric;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.command.LibertyVillagersCommands;
import com.leclowndu93150.libertyvillagers.entity.EntitySetup;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.GameRules;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;

public class LibertyVillagersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        LibertyVillagers.init(loader.getConfigDir(), loader::isModLoaded,
                (level, entity) -> level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> LibertyVillagersCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> VillagerStaticData.apply());
        ServerEntityEvents.ENTITY_LOAD.register(EntitySetup::onLoad);
    }
}
