package com.leclowndu93150.libertyvillagers.command;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class VillagerReset {
    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        for (Villager villager : context.getSource().getLevel().getEntitiesOfClass(Villager.class,
                player.getBoundingBox().inflate(LibertyVillagersConfig.debug().villagerStatRange))) {
            villager.releasePoi(MemoryModuleType.JOB_SITE);
            villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
            villager.releasePoi(MemoryModuleType.MEETING_POINT);
            villager.getBrain().eraseMemory(MemoryModuleType.MEETING_POINT);
            villager.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
            villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        }
        player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerreset"));
        return 1;
    }
}
