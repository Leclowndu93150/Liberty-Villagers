package com.leclowndu93150.libertyvillagers.command;

import com.leclowndu93150.libertyvillagers.ClientBridge;
import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.util.Texts;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

public class VillagerStats {
    private static final int LINES_PER_PAGE = 14;
    private static final int SERVER_LINE_LENGTH = 22;

    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerLevel level = context.getSource().getLevel();
        int range = LibertyVillagersConfig.debug().villagerStatRange;
        AABB area = player.getBoundingBox().inflate(range);
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class, area);
        List<IronGolem> golems = level.getEntitiesOfClass(IronGolem.class, area);
        List<Cat> cats = level.getEntitiesOfClass(Cat.class, area);

        ClientBridge bridge = LibertyVillagers.clientBridge();
        boolean local = bridge != null && player.server.isSingleplayerOwner(player.getGameProfile());
        Function<String, List<String>> wrapper = local ? bridge::wrapText : VillagerStats::wrapServerText;

        List<String> pages = new ArrayList<>();
        pages.addAll(paginate(titlePage(villagers, golems, cats), wrapper));
        pages.addAll(paginate(professionPage(villagers), wrapper));
        pages.addAll(paginate(jobSitePage(player, level, range, "professionsHeldJobSites", PoiManager.Occupancy.IS_OCCUPIED, true), wrapper));
        pages.addAll(paginate(jobSitePage(player, level, range, "professionsAvailableJobSites", PoiManager.Occupancy.HAS_SPACE, false), wrapper));
        pages.addAll(paginate(homelessPage(villagers), wrapper));
        pages.addAll(paginate(availableBedsPage(player, level, range), wrapper));
        pages.addAll(paginate(golemsPage(golems), wrapper));
        pages.addAll(paginate(catsPage(cats), wrapper));

        String title = Texts.get("text.LibertyVillagers.villagerStats.title");
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString(WrittenBookItem.TAG_TITLE, title);
        tag.putString(WrittenBookItem.TAG_AUTHOR, player.getName().getString());
        tag.putInt(WrittenBookItem.TAG_GENERATION, 0);
        ListTag pageTags = new ListTag();
        pages.forEach(page -> pageTags.add(StringTag.valueOf(page)));
        tag.put(WrittenBookItem.TAG_PAGES, pageTags);
        tag.putBoolean(WrittenBookItem.TAG_RESOLVED, true);

        if (local) {
            bridge.openBook(book);
        } else {
            player.openMenu(new SimpleMenuProvider((id, inventory, menuPlayer) -> new StatsBookMenu(id, book), Component.literal(title)));
        }
        return 1;
    }

    public static String translatedProfession(VillagerProfession profession) {
        return Texts.get(EntityType.VILLAGER.getDescriptionId() + "." + BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).getPath());
    }

    private static List<String> paginate(String text, Function<String, List<String>> wrapper) {
        List<String> pages = new ArrayList<>();
        StringBuilder page = new StringBuilder();
        int lines = 0;
        for (String line : wrapper.apply(text)) {
            page.append(line);
            if (++lines >= LINES_PER_PAGE) {
                pages.add(Component.Serializer.toJson(Component.literal(page.toString())));
                page = new StringBuilder();
                lines = 0;
            }
        }
        if (!page.isEmpty()) {
            pages.add(Component.Serializer.toJson(Component.literal(page.toString())));
        }
        return pages;
    }

    private static List<String> wrapServerText(String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        boolean skipNext = false;
        int length = 0;
        for (char c : text.toCharArray()) {
            line.append(c);
            if (skipNext) {
                skipNext = false;
            } else if (c == '§') {
                skipNext = true;
            } else if (c == '\n' || length == SERVER_LINE_LENGTH) {
                lines.add(line.toString());
                line = new StringBuilder();
                length = 0;
            } else {
                length++;
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }


    private static String count(String labelKey, long count) {
        return Texts.get("text.LibertyVillagers.villagerStats.format", Texts.get("text.LibertyVillagers.villagerStats." + labelKey), count) + "\n";
    }

    private static String titlePage(List<Villager> villagers, List<IronGolem> golems, List<Cat> cats) {
        int babies = 0;
        int nitwits = 0;
        int unemployed = 0;
        int homeless = 0;
        for (Villager villager : villagers) {
            VillagerProfession profession = villager.getVillagerData().getProfession();
            if (profession == VillagerProfession.NITWIT) nitwits++;
            if (profession == VillagerProfession.NONE) unemployed++;
            if (villager.isBaby()) babies++;
            if (!villager.getBrain().hasMemoryValue(MemoryModuleType.HOME)) homeless++;
        }
        return Texts.get("text.LibertyVillagers.villagerStats.title") + "\n\n"
                + count("numberOfVillagers", villagers.size())
                + count("numberOfNitwits", nitwits)
                + count("numberOfUnemployed", unemployed)
                + count("numberOfBabies", babies)
                + count("numberOfHomeless", homeless)
                + count("numberOfGolems", golems.size())
                + count("numberOfCats", cats.size());
    }

    private static TreeMap<String, ProfessionCount> professionMap() {
        TreeMap<String, ProfessionCount> map = new TreeMap<>();
        for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            map.put(translatedProfession(profession), new ProfessionCount(profession, 0));
        }
        return map;
    }

    private static String countLines(Map<String, ? extends Number> counts) {
        StringBuilder builder = new StringBuilder();
        counts.forEach((name, count) -> builder
                .append(Texts.get("text.LibertyVillagers.villagerStats.professionsCountFormat", name, count.longValue()))
                .append("\n"));
        return builder.toString();
    }

    private static String professionPage(List<Villager> villagers) {
        TreeMap<String, ProfessionCount> map = professionMap();
        for (Villager villager : villagers) {
            VillagerProfession profession = villager.getVillagerData().getProfession();
            String name = villager.isBaby() ? Texts.get("text.LibertyVillagers.villagerStats.baby") : translatedProfession(profession);
            map.merge(name, new ProfessionCount(profession, 1), ProfessionCount::plus);
        }
        TreeMap<String, Integer> counts = new TreeMap<>();
        map.forEach((name, info) -> counts.put(name, info.count()));
        return Texts.get("text.LibertyVillagers.villagerStats.professions") + "\n\n" + countLines(counts) + "\n\n";
    }

    private static String jobSitePage(ServerPlayer player, ServerLevel level, int range, String titleKey, PoiManager.Occupancy occupancy, boolean held) {
        TreeMap<String, Long> counts = new TreeMap<>();
        professionMap().forEach((name, info) -> counts.put(name, level.getPoiManager().getCountInRange(
                held ? info.profession().heldJobSite() : info.profession().acquirableJobSite(),
                player.blockPosition(), range, occupancy)));
        return Texts.get("text.LibertyVillagers.villagerStats." + titleKey) + "\n\n" + countLines(counts) + "\n\n";
    }

    private static String homelessPage(List<Villager> villagers) {
        StringBuilder entries = new StringBuilder();
        int homeless = 0;
        for (Villager villager : villagers) {
            if (!villager.getBrain().hasMemoryValue(MemoryModuleType.HOME)) {
                homeless++;
                entries.append(Texts.get("text.LibertyVillagers.villagerStats.homeless", villager.getDisplayName(), villager.blockPosition().toShortString())).append("\n");
            }
        }
        return count("numberOfHomeless", homeless) + "\n" + entries;
    }

    private static String availableBedsPage(ServerPlayer player, ServerLevel level, int range) {
        List<PoiRecord> beds = level.getPoiManager()
                .getInRange(holder -> holder.is(PoiTypes.HOME), player.blockPosition(), range, PoiManager.Occupancy.HAS_SPACE)
                .toList();
        StringBuilder page = new StringBuilder(count("numberOfAvailableBeds", beds.size())).append("\n");
        if (!beds.isEmpty()) {
            page.append(Texts.get("text.LibertyVillagers.villagerStats.bedsAt")).append("\n");
            beds.forEach(bed -> page.append(bed.getPos().toShortString()).append("\n"));
        }
        return page.toString();
    }

    private static String golemsPage(List<IronGolem> golems) {
        StringBuilder page = new StringBuilder(count("numberOfGolems", golems.size())).append("\n");
        if (!golems.isEmpty()) {
            page.append(Texts.get("text.LibertyVillagers.villagerStats.golemsAt")).append("\n");
            golems.forEach(golem -> page.append(Texts.get("text.LibertyVillagers.villagerStats.homeless",
                    golem.getDisplayName(), golem.blockPosition().toShortString())).append("\n"));
        }
        return page.toString();
    }

    private static String catsPage(List<Cat> cats) {
        StringBuilder page = new StringBuilder(count("numberOfCats", cats.size())).append("\n");
        if (cats.isEmpty()) return page.toString();
        TreeMap<String, Integer> variants = new TreeMap<>();
        BuiltInRegistries.CAT_VARIANT.keySet().forEach(key -> variants.put(translatedCatVariant(key.toShortLanguageKey()), 0));
        for (Cat cat : cats) {
            BuiltInRegistries.CAT_VARIANT.getResourceKey(cat.getVariant()).ifPresent(key -> variants.merge(translatedCatVariant(key.location().toShortLanguageKey()), 1, Integer::sum));
        }
        return page.append(Texts.get("text.LibertyVillagers.villagerStats.catTypes")).append("\n").append(countLines(variants)).toString();
    }

    private static String translatedCatVariant(String variant) {
        return Texts.get("text.LibertyVillagers.villagerStats." + variant);
    }

    private record ProfessionCount(VillagerProfession profession, int count) {
        private ProfessionCount plus(ProfessionCount other) {
            return new ProfessionCount(profession, count + other.count);
        }
    }
}
