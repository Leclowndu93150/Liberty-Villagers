package com.leclowndu93150.libertyvillagers.entity;

import com.google.common.collect.ImmutableSet;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfessionOverrides {
    private static final ImmutableSet<Block> BOOKSHELVES = ImmutableSet.of(Blocks.BOOKSHELF);
    private static final ImmutableSet<Block> WATER = ImmutableSet.of(Blocks.WATER);
    private static final Set<Item> CHICKEN_FEED = Set.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS);
    private static final Map<String, RequestedItems> REQUESTED_ITEMS = new ConcurrentHashMap<>();
    private static int cachedRevision = -1;

    private ProfessionOverrides() {
    }

    public static ImmutableSet<Block> secondaryPoi(String profession, ImmutableSet<Block> original) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        return switch (profession) {
            case "librarian" -> config.librariansLookAtBooks ? BOOKSHELVES : original;
            case "fisherman" -> config.fishermanFish ? WATER : original;
            default -> original;
        };
    }

    public static ImmutableSet<Item> requestedItems(String profession, ImmutableSet<Item> original) {
        int revision = LibertyVillagersConfig.revision();
        if (revision != cachedRevision) {
            REQUESTED_ITEMS.clear();
            cachedRevision = revision;
        }
        RequestedItems cached = REQUESTED_ITEMS.get(profession);
        if (cached == null || cached.original() != original) {
            cached = new RequestedItems(original, computeRequestedItems(profession, original));
            REQUESTED_ITEMS.put(profession, cached);
        }
        return cached.items();
    }

    private static ImmutableSet<Item> computeRequestedItems(String profession, ImmutableSet<Item> original) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        return switch (profession) {
            case "butcher" -> {
                ImmutableSet.Builder<Item> items = ImmutableSet.<Item>builder().addAll(original);
                if (config.butchersFeedChickens) items.addAll(CHICKEN_FEED);
                if (config.butchersFeedCows || config.butchersFeedSheep) items.add(Items.WHEAT);
                yield items.build();
            }
            case "farmer" -> {
                ImmutableSet.Builder<Item> items = ImmutableSet.<Item>builder().addAll(original);
                if (config.farmersHarvestPumpkins) items.add(Items.PUMPKIN_SEEDS, Items.PUMPKIN);
                items.addAll(VillagerStaticData.farmerSeeds());
                yield items.build();
            }
            case "fisherman" -> config.fishermanFish ? with(original, Items.COD, Items.SALMON) : original;
            case "fletcher" -> config.fletchersFeedChickens ? with(original, CHICKEN_FEED.toArray(Item[]::new)) : original;
            case "leatherworker" -> config.leatherworkersFeedCows ? with(original, Items.WHEAT) : original;
            case "shepherd" -> config.shepherdsFeedSheep ? with(original, Items.WHEAT) : original;
            default -> original;
        };
    }

    private static ImmutableSet<Item> with(ImmutableSet<Item> original, Item... extra) {
        return ImmutableSet.<Item>builder().addAll(original).add(extra).build();
    }

    private record RequestedItems(ImmutableSet<Item> original, ImmutableSet<Item> items) {
    }
}
