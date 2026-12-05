package com.leclowndu93150.libertyvillagers.client;

import com.leclowndu93150.baguettelib.config.ConfigScreens;
import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LibertyVillagersClient {
    private static final ResourceLocation CAST = ResourceLocation.withDefaultNamespace("cast");

    private LibertyVillagersClient() {
    }

    public static void init() {
        ConfigScreens.register(LibertyVillagers.MOD_ID, LibertyVillagersConfigScreen::create);
        LibertyVillagers.setClientBridge(new LocalClientBridge());
    }

    public static void registerItemProperties() {
        ItemPropertyFunction vanillaCast = ItemProperties.getProperty(new ItemStack(Items.FISHING_ROD), CAST);
        ItemProperties.register(Items.FISHING_ROD, CAST, (stack, level, entity, seed) -> {
            if (entity != null && entity.getType() == EntityType.VILLAGER) return 1.0F;
            return vanillaCast == null ? 0.0F : vanillaCast.call(stack, level, entity, seed);
        });
    }
}
