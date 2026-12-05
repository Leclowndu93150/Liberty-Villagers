package com.leclowndu93150.libertyvillagers.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;

public class VillagerSetPoi {
    private static final float MAX_DISTANCE = 50;

    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        HitResult hit = player.pick(MAX_DISTANCE, 0, false);
        switch (hit.getType()) {
            case MISS -> player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerSetPOI.miss"));
            case BLOCK -> toggle(player, context.getSource().getLevel(), ((BlockHitResult) hit).getBlockPos());
            case ENTITY -> player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerSetPOI.entity"));
        }
        return 1;
    }

    private static void toggle(ServerPlayer player, ServerLevel level, BlockPos pos) {
        Component name = level.getBlockState(pos).getBlock().getName();
        Optional<Holder<PoiType>> poiType = PoiTypes.forState(level.getBlockState(pos));
        Optional<ResourceKey<PoiType>> key = poiType.flatMap(Holder::unwrapKey);
        if (key.isEmpty()) {
            player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerSetPOI.notPOIType", name));
            return;
        }

        String poiTypeName = key.get().location().toString();
        PoiManager poiManager = level.getPoiManager();
        if (!poiManager.existsAtPosition(key.get(), pos)) {
            poiManager.add(pos, poiType.get());
            DebugPackets.sendPoiAddedPacket(level, pos);
            player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerSetPOI.enable", name, poiTypeName));
        } else {
            poiManager.remove(pos);
            DebugPackets.sendPoiRemovedPacket(level, pos);
            player.sendSystemMessage(Component.translatable("text.LibertyVillagers.villagerSetPOI.disable", name, poiTypeName));
        }
    }
}
