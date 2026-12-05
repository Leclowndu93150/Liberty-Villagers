package com.leclowndu93150.libertyvillagers.fabric;

import com.leclowndu93150.libertyvillagers.client.LibertyVillagersClient;
import com.leclowndu93150.libertyvillagers.client.VillagerFishingHookRenderer;
import com.leclowndu93150.libertyvillagers.client.VillagerInfoOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.world.entity.EntityType;

public class LibertyVillagersFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LibertyVillagersClient.init();
        LibertyVillagersClient.registerItemProperties();
        EntityRendererRegistry.register(EntityType.FISHING_BOBBER, VillagerFishingHookRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> VillagerInfoOverlay.tick());
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> VillagerInfoOverlay.render(graphics));
    }
}
