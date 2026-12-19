package com.leclowndu93150.libertyvillagers.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class LibertyVillagersConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = "LibertyVillagers.json";

    private static LibertyVillagersConfig instance = new LibertyVillagersConfig();
    private static Path file;
    private static int revision;

    public VillagersGeneralConfig villagersGeneralConfig = new VillagersGeneralConfig();
    public VillagerPathfindingConfig villagerPathfindingConfig = new VillagerPathfindingConfig();
    public VillagersProfessionConfig villagersProfessionConfig = new VillagersProfessionConfig();
    public GolemsConfig golemsConfig = new GolemsConfig();
    public CatsConfig catsConfig = new CatsConfig();
    public AnimalsConfig animalsConfig = new AnimalsConfig();
    public DebugConfig debugConfig = new DebugConfig();

    public static LibertyVillagersConfig get() {
        return instance;
    }

    public static int revision() {
        return revision;
    }

    public static void invalidate() {
        revision++;
    }

    public static VillagersGeneralConfig general() {
        return instance.villagersGeneralConfig;
    }

    public static VillagerPathfindingConfig pathfinding() {
        return instance.villagerPathfindingConfig;
    }

    public static VillagersProfessionConfig professions() {
        return instance.villagersProfessionConfig;
    }

    public static GolemsConfig golems() {
        return instance.golemsConfig;
    }

    public static CatsConfig cats() {
        return instance.catsConfig;
    }

    public static AnimalsConfig animals() {
        return instance.animalsConfig;
    }

    public static DebugConfig debug() {
        return instance.debugConfig;
    }

    public static void load(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        revision++;
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                LibertyVillagersConfig loaded = GSON.fromJson(reader, LibertyVillagersConfig.class);
                if (loaded != null) {
                    loaded.fillMissingCategories();
                    instance = loaded;
                }
            } catch (IOException | JsonParseException ignored) {
                return;
            }
        }
        save();
    }

    public static void save() {
        revision++;
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException ignored) {
        }
    }

    private void fillMissingCategories() {
        if (villagersGeneralConfig == null) villagersGeneralConfig = new VillagersGeneralConfig();
        if (villagerPathfindingConfig == null) villagerPathfindingConfig = new VillagerPathfindingConfig();
        if (villagersProfessionConfig == null) villagersProfessionConfig = new VillagersProfessionConfig();
        if (golemsConfig == null) golemsConfig = new GolemsConfig();
        if (catsConfig == null) catsConfig = new CatsConfig();
        if (animalsConfig == null) animalsConfig = new AnimalsConfig();
        if (debugConfig == null) debugConfig = new DebugConfig();
        villagersGeneralConfig.extraFoodsHelp = VillagersGeneralConfig.EXTRA_FOODS_HELP;
        villagersProfessionConfig.farmerExtraSeedsHelp = VillagersProfessionConfig.FARMER_EXTRA_SEEDS_HELP;
    }
}
