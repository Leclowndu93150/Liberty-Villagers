package com.leclowndu93150.libertyvillagers.client;

import com.leclowndu93150.baguettelib.config.ConfigScreens;
import com.leclowndu93150.libertyvillagers.LibertyVillagers;

public final class LibertyVillagersClient {
    private LibertyVillagersClient() {
    }

    public static void init() {
        ConfigScreens.register(LibertyVillagers.MOD_ID, LibertyVillagersConfigScreen::create);
        LibertyVillagers.setClientBridge(new LocalClientBridge());
    }
}
