package com.leclowndu93150.libertyvillagers.command;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VillagerInfo {
    private static final String BLANK_COORDS = "                 ";
    private static final float MAX_DISTANCE = 50;

    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerLevel level = context.getSource().getLevel();

        Vec3 start = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
        Vec3 end = start.add(view.scale(MAX_DISTANCE));
        HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            end = hit.getLocation();
        }

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                player.getBoundingBox().expandTowards(player.getDeltaMovement()).inflate(MAX_DISTANCE), Entity::isAlive);
        if (entityHit != null) {
            hit = entityHit;
        }

        List<Component> lines = switch (hit.getType()) {
            case BLOCK -> {
                BlockPos pos = ((BlockHitResult) hit).getBlockPos();
                yield getBlockInfo(level, pos, level.getBlockState(pos));
            }
            case ENTITY -> getEntityInfo(level, ((EntityHitResult) hit).getEntity());
            case MISS -> List.of();
        };
        lines.forEach(player::sendSystemMessage);
        return 1;
    }

    public static List<Component> getEntityInfo(@Nullable ServerLevel level, Entity entity) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.title"));
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.name", entity.getDisplayName()));
        if (!(entity instanceof Villager villager)) {
            return lines;
        }

        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.occupation",
                VillagerStats.translatedProfession(villager.getVillagerData().getProfession())));

        if (level == null) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.needsServer"));
            return lines;
        }

        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.home", coords(villager, MemoryModuleType.HOME)));
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.jobSite", coords(villager, MemoryModuleType.JOB_SITE)));
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.potentialJobSite", coords(villager, MemoryModuleType.POTENTIAL_JOB_SITE)));
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.meetingPoint", coords(villager, MemoryModuleType.MEETING_POINT)));

        Optional<WalkTarget> walkTarget = villager.getBrain().getMemoryInternal(MemoryModuleType.WALK_TARGET);
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.walkTarget",
                walkTarget.map(target -> target.getTarget().currentBlockPosition().toShortString()).orElse(BLANK_COORDS),
                walkTarget.map(WalkTarget::getCloseEnoughDist).orElse(0)));

        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.inventory"));
        SimpleContainer inventory = villager.getInventory();
        if (inventory.isEmpty()) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.empty"));
        } else {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.inventoryLine", stack.getCount(), stack.getHoverName()));
                }
            }
        }

        Path path = villager.getNavigation().getPath();
        if (path != null && LibertyVillagersConfig.debug().villagerInfoShowsPath) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.path"));
            for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
                lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.pathnode", i, path.getNode(i).asBlockPos().toShortString()));
            }
        }
        return lines;
    }

    @SuppressWarnings("deprecation")
    public static List<Component> getBlockInfo(@Nullable ServerLevel level, BlockPos pos, BlockState state) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.title"));
        Block block = state.getBlock();
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.name", block.getName()));

        if (level == null) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.needsServer"));
            return lines;
        }

        if (block instanceof BeehiveBlock) {
            if (level.getBlockEntity(pos) instanceof BeehiveBlockEntity beehive) {
                lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.numBees", beehive.getOccupantCount()));
            }
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.numHoney", state.getAnalogOutputSignal(level, pos)));
        }

        Optional<ResourceKey<PoiType>> key = PoiTypes.forState(state).flatMap(Holder::unwrapKey);
        if (key.isEmpty()) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.poiType",
                    Component.translatable("text.LibertyVillagers.villagerInfo.none")));
            return lines;
        }
        PoiType poiType = PoiTypes.forState(state).get().value();
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.poiType", key.get().location().toString()));

        PoiManager poiManager = level.getPoiManager();
        if (!poiManager.existsAtPosition(key.get(), pos)) {
            lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.notAPOI"));
            return lines;
        }

        int freeTickets = poiManager.getFreeTickets(pos);
        Component occupied = Component.translatable(freeTickets < poiType.maxTickets()
                ? "text.LibertyVillagers.villagerInfo.true"
                : "text.LibertyVillagers.villagerInfo.false");
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.isOccupied", occupied));
        lines.add(Component.translatable("text.LibertyVillagers.villagerInfo.freeTickets", freeTickets, poiType.maxTickets()));
        return lines;
    }

    private static String coords(Villager villager, MemoryModuleType<GlobalPos> memory) {
        return villager.getBrain().getMemoryInternal(memory).map(pos -> pos.pos().toShortString()).orElse(BLANK_COORDS);
    }
}
