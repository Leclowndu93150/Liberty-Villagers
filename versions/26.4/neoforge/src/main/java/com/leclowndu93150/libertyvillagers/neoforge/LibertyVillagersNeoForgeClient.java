package com.leclowndu93150.libertyvillagers.neoforge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.client.LibertyVillagersClient;
import com.leclowndu93150.libertyvillagers.client.VillagerInfoOverlay;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;

public final class LibertyVillagersNeoForgeClient {
    private LibertyVillagersNeoForgeClient() {
    }

    public static void init(IEventBus modBus) {
        LibertyVillagersClient.init();
        modBus.addListener(RegisterHudLayersEvent.class, event -> event.registerAbove(VanillaHudLayers.HOTBAR,
                LibertyVillagers.id("villager_info"), VillagerInfoOverlay::render));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> VillagerInfoOverlay.tick());
    }
}
