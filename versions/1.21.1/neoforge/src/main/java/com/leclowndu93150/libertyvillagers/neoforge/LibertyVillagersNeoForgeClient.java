package com.leclowndu93150.libertyvillagers.neoforge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.client.LibertyVillagersClient;
import com.leclowndu93150.libertyvillagers.client.VillagerFishingHookRenderer;
import com.leclowndu93150.libertyvillagers.client.VillagerInfoOverlay;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

public final class LibertyVillagersNeoForgeClient {
    private LibertyVillagersNeoForgeClient() {
    }

    public static void init(IEventBus modBus) {
        LibertyVillagersClient.init();
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(LibertyVillagersClient::registerItemProperties));
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerEntityRenderer(EntityType.FISHING_BOBBER, VillagerFishingHookRenderer::new));
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(VanillaGuiLayers.HOTBAR,
                LibertyVillagers.id("villager_info"), (graphics, deltaTracker) -> VillagerInfoOverlay.render(graphics)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> VillagerInfoOverlay.tick());
    }
}
