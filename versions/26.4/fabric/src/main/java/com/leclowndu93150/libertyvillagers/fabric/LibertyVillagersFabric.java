package com.leclowndu93150.libertyvillagers.fabric;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.command.LibertyVillagersCommands;
import com.leclowndu93150.libertyvillagers.entity.EntitySetup;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.level.gamerules.GameRules;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class LibertyVillagersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        LibertyVillagers.init(loader.getConfigDir(), loader::isModLoaded,
                (level, entity) -> level.getGameRules().get(GameRules.MOB_GRIEFING));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> LibertyVillagersCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> VillagerStaticData.apply());
        ServerEntityEvents.ENTITY_LOAD.register(EntitySetup::onLoad);
        DefaultItemComponentEvents.MODIFY.register(context -> {
            VillagerStaticData.apply();
            VillagerStaticData.extraFood().forEach((item, points) ->
                    context.modify(item, builder -> builder.set(DataComponents.VILLAGER_FOOD, new VillagerFood(points))));
        });
    }
}
