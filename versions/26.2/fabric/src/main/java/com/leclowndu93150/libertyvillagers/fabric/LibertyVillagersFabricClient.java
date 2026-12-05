package com.leclowndu93150.libertyvillagers.fabric;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.client.LibertyVillagersClient;
import com.leclowndu93150.libertyvillagers.client.VillagerFishingHookRenderer;
import com.leclowndu93150.libertyvillagers.client.VillagerInfoOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.world.entity.EntityTypes;

public class LibertyVillagersFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LibertyVillagersClient.init();
        EntityRendererRegistry.register(EntityTypes.FISHING_BOBBER, VillagerFishingHookRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> VillagerInfoOverlay.tick());
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, LibertyVillagers.id("villager_info"),
                (graphics, deltaTracker) -> VillagerInfoOverlay.render(graphics));
    }
}
