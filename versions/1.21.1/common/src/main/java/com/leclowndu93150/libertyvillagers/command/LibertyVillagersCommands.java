package com.leclowndu93150.libertyvillagers.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;
import java.util.function.Predicate;

public final class LibertyVillagersCommands {
    private static final int OP_LEVEL = 2;

    private LibertyVillagersCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        register(dispatcher, List.of("villagerinfo", "vi", "villagerInfo"), source -> true, VillagerInfo::run);
        register(dispatcher, List.of("villagerreset", "vr", "villagerReset"), source -> source.hasPermission(OP_LEVEL), VillagerReset::run);
        register(dispatcher, List.of("villagersetpoi", "vsp", "villagerSetPOI"), source -> source.hasPermission(OP_LEVEL), VillagerSetPoi::run);
        register(dispatcher, List.of("villagerstats", "vs", "villagerStats"), source -> true, VillagerStats::run);
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher, List<String> names,
                                 Predicate<CommandSourceStack> requirement, Command<CommandSourceStack> command) {
        for (String name : names) {
            dispatcher.register(Commands.literal(name).requires(requirement).executes(command));
        }
    }
}
