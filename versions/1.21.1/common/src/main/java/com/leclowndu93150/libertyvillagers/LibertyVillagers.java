package com.leclowndu93150.libertyvillagers;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public final class LibertyVillagers {
    public static final String MOD_ID = "libertyvillagers";

    private static Predicate<String> modLoaded = id -> false;
    private static BiPredicate<ServerLevel, Entity> mobGriefing = (level, entity) -> false;
    @Nullable
    private static ClientBridge clientBridge;

    private LibertyVillagers() {
    }

    public static void init(Path configDir, Predicate<String> isModLoaded, BiPredicate<ServerLevel, Entity> canMobGrief) {
        modLoaded = isModLoaded;
        mobGriefing = canMobGrief;
        LibertyVillagersConfig.load(configDir);
        VillagerStaticData.apply();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean isModLoaded(String id) {
        return modLoaded.test(id);
    }

    public static boolean canMobGrief(ServerLevel level, Entity entity) {
        return mobGriefing.test(level, entity);
    }

    @Nullable
    public static ClientBridge clientBridge() {
        return clientBridge;
    }

    public static void setClientBridge(ClientBridge bridge) {
        clientBridge = bridge;
    }
}
