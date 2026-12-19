package com.leclowndu93150.libertyvillagers.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;
import java.util.function.Predicate;

public final class LibertyVillagersCommands {
    private LibertyVillagersCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        register(dispatcher, List.of("villagerinfo", "vi", "villagerInfo"), Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL), VillagerInfo::run);
        register(dispatcher, List.of("villagerreset", "vr", "villagerReset"), Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS), VillagerReset::run);
        register(dispatcher, List.of("villagersetpoi", "vsp", "villagerSetPOI"), Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS), VillagerSetPoi::run);
        register(dispatcher, List.of("villagerstats", "vs", "villagerStats"), Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL), VillagerStats::run);
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher, List<String> names,
                                 Predicate<CommandSourceStack> requirement, Command<CommandSourceStack> command) {
        for (String name : names) {
            dispatcher.register(Commands.literal(name).requires(requirement).executes(command));
        }
    }
}
