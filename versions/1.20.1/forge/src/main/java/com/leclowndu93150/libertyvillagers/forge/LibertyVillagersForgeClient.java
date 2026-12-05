package com.leclowndu93150.libertyvillagers.forge;

import com.leclowndu93150.libertyvillagers.client.LibertyVillagersClient;
import com.leclowndu93150.libertyvillagers.client.VillagerFishingHookRenderer;
import com.leclowndu93150.libertyvillagers.client.VillagerInfoOverlay;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class LibertyVillagersForgeClient {
    private LibertyVillagersForgeClient() {
    }

    public static void init(IEventBus modBus) {
        LibertyVillagersClient.init();
        modBus.<FMLClientSetupEvent>addListener(event -> event.enqueueWork(LibertyVillagersClient::registerItemProperties));
        modBus.<EntityRenderersEvent.RegisterRenderers>addListener(
                event -> event.registerEntityRenderer(EntityType.FISHING_BOBBER, VillagerFishingHookRenderer::new));
        modBus.<RegisterGuiOverlaysEvent>addListener(event -> event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "villager_info",
                (gui, graphics, partialTick, screenWidth, screenHeight) -> VillagerInfoOverlay.render(graphics)));
        MinecraftForge.EVENT_BUS.<TickEvent.ClientTickEvent>addListener(event -> {
            if (event.phase == TickEvent.Phase.END) VillagerInfoOverlay.tick();
        });
    }
}
