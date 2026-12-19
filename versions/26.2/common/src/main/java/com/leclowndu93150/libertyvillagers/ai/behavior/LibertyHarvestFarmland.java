package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;
import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LibertyHarvestFarmland extends Behavior<Villager> {
    private static final TagKey<Block> VILLAGER_FARMLANDS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "villager_farmlands"));
    private static final int MAX_RUN_TIME = 20 * 60;

    @Nullable
    private BlockPos aboveFarmlandPos;
    private long nextOkStartTime;
    private int timeWorkedSoFar;
    private final List<BlockPos> validFarmlandAroundVillager = new ArrayList<>();

    public LibertyHarvestFarmland() {
        super(ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.SECONDARY_JOB_SITE, MemoryStatus.VALUE_PRESENT));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        if (!LibertyVillagers.canMobGrief(level, villager) || !villager.getVillagerData().profession().is(VillagerProfession.FARMER)) {
            return false;
        }
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        int horizontal = config.findCropRangeHorizontal;
        int vertical = config.findCropRangeVertical;
        BlockPos.MutableBlockPos pos = villager.blockPosition().mutable();
        validFarmlandAroundVillager.clear();
        for (int x = -horizontal; x <= horizontal; x++) {
            for (int y = -vertical; y <= vertical; y++) {
                for (int z = -horizontal; z <= horizontal; z++) {
                    pos.set(villager.getX() + x, villager.getY() + y, villager.getZ() + z);
                    if (isSuitableTarget(pos, level, villager)) {
                        validFarmlandAroundVillager.add(pos.immutable());
                    }
                }
            }
        }
        aboveFarmlandPos = getValidFarmland(level);
        return aboveFarmlandPos != null;
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long time) {
        if (time > nextOkStartTime && aboveFarmlandPos != null) {
            villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(aboveFarmlandPos));
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(aboveFarmlandPos), 0.5F, 1));
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long time) {
        villager.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        timeWorkedSoFar = 0;
        nextOkStartTime = time + 40L;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long time) {
        if (aboveFarmlandPos == null) {
            aboveFarmlandPos = getValidFarmland(level);
        }
        return aboveFarmlandPos != null && timeWorkedSoFar < MAX_RUN_TIME;
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        if (config.preferPlantSameCrop || config.farmersHarvestPumpkins || config.farmersHarvestMelons) {
            libertyTick(level, villager, time, config);
        } else {
            vanillaTick(level, villager, time);
        }
    }

    private void vanillaTick(ServerLevel level, Villager villager, long time) {
        if (aboveFarmlandPos != null && !aboveFarmlandPos.closerToCenterThan(villager.position(), 1.0)) {
            return;
        }
        if (aboveFarmlandPos != null && time > nextOkStartTime) {
            BlockState state = level.getBlockState(aboveFarmlandPos);
            Block block = state.getBlock();
            if (block instanceof CropBlock crop && crop.isMaxAge(state)) {
                level.destroyBlock(aboveFarmlandPos, true, villager);
            }
            if (state.isAir() && isFarmland(level, aboveFarmlandPos.below()) && hasSeeds(villager)) {
                SimpleContainer inventory = villager.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (!stack.isEmpty() && VillagerStaticData.isFarmerSeed(stack) && stack.getItem() instanceof BlockItem blockItem
                            && canPlant(stack, blockItem.getBlock().defaultBlockState(), level, aboveFarmlandPos)) {
                        place(level, villager, aboveFarmlandPos, blockItem.getBlock().defaultBlockState(), stack, i);
                        break;
                    }
                }
            }
            if (block instanceof CropBlock crop && !crop.isMaxAge(state)) {
                validFarmlandAroundVillager.remove(aboveFarmlandPos);
                aboveFarmlandPos = getValidFarmland(level);
                if (aboveFarmlandPos != null) {
                    nextOkStartTime = time + 20L;
                    setTargets(villager, aboveFarmlandPos, 1);
                }
            }
        }
        timeWorkedSoFar++;
    }

    private void libertyTick(ServerLevel level, Villager villager, long time, VillagersProfessionConfig config) {
        if (villager.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            return;
        }

        BlockPos target = aboveFarmlandPos;
        if (target != null && target.closerToCenterThan(villager.position(), 2)) {
            BlockState state = level.getBlockState(target);
            Block block = state.getBlock();
            Item preferredSeeds = null;
            boolean harvest = false;
            if (config.preferPlantSameCrop && block instanceof CropBlock crop && crop.isMaxAge(state)) {
                harvest = true;
                preferredSeeds = preferredSeeds(level, target, state, config);
            }
            if ((config.farmersHarvestMelons && isMelon(block)) || (config.farmersHarvestPumpkins && block instanceof PumpkinBlock)) {
                harvest = true;
            }
            if (harvest) {
                level.destroyBlock(target, true, villager);
                state = level.getBlockState(target);
            }

            if (state.isAir() && isFarmland(level, target.below()) && hasSeeds(villager)) {
                if (config.preferPlantSameCrop && preferredSeeds == null) {
                    preferredSeeds = nearbyPreferredSeeds(level, target, config);
                }
                SimpleContainer inventory = villager.getInventory();
                boolean planted = false;
                if (preferredSeeds != null) {
                    for (int i = 0; i < inventory.getContainerSize() && !planted; i++) {
                        ItemStack stack = inventory.getItem(i);
                        if (!stack.isEmpty() && stack.is(preferredSeeds)) {
                            planted = plantSeed(stack, i, level, villager, target);
                        }
                    }
                }
                if (!planted && (!config.preferPlantSameCrop || preferredSeeds == null)) {
                    for (int i = 0; i < inventory.getContainerSize(); i++) {
                        ItemStack stack = inventory.getItem(i);
                        if (config.farmersHarvestPumpkins && stack.is(Items.PUMPKIN) && inventory.hasAnyOf(Set.of(Items.PUMPKIN_SEEDS))) continue;
                        if (config.farmersHarvestMelons && stack.is(Items.MELON_SLICE) && inventory.hasAnyOf(Set.of(Items.MELON_SEEDS))) continue;
                        if (!stack.isEmpty() && plantSeed(stack, i, level, villager, target)) break;
                    }
                }
            }

            validFarmlandAroundVillager.remove(target);
            aboveFarmlandPos = null;
        }

        if (aboveFarmlandPos == null) {
            aboveFarmlandPos = getValidFarmland(level);
        }
        if (aboveFarmlandPos != null) {
            nextOkStartTime = time + 20L;
            setTargets(villager, aboveFarmlandPos, isGourd(level.getBlockState(aboveFarmlandPos).getBlock()) ? 2 : 0);
        }
        timeWorkedSoFar++;
    }

    private static void setTargets(Villager villager, BlockPos pos, int completionRange) {
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(pos), 0.5F, completionRange));
        villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(pos));
    }

    @Nullable
    private BlockPos getValidFarmland(ServerLevel level) {
        return validFarmlandAroundVillager.isEmpty() ? null
                : validFarmlandAroundVillager.get(level.getRandom().nextInt(validFarmlandAroundVillager.size()));
    }

    private boolean isSuitableTarget(BlockPos pos, ServerLevel level, Villager villager) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if ((config.farmersHarvestMelons && isMelon(block)) || (config.farmersHarvestPumpkins && block instanceof PumpkinBlock)) {
            return true;
        }
        return (block instanceof CropBlock crop && crop.isMaxAge(state))
                || (state.isAir() && isFarmland(level, pos.below()) && hasSeeds(villager));
    }

    private static boolean isFarmland(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof FarmlandBlock || state.is(VILLAGER_FARMLANDS);
    }

    private static boolean hasSeeds(Villager villager) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        return villager.getInventory().hasAnyMatching(stack -> VillagerStaticData.isFarmerSeed(stack)
                || (config.farmersHarvestMelons && (stack.is(Items.MELON_SLICE) || stack.is(Items.MELON_SEEDS)))
                || (config.farmersHarvestPumpkins && (stack.is(Items.PUMPKIN) || stack.is(Items.PUMPKIN_SEEDS))));
    }

    private static boolean isMelon(Block block) {
        return block == Blocks.MELON;
    }

    private static boolean isGourd(Block block) {
        return block instanceof PumpkinBlock || isMelon(block);
    }

    @Nullable
    private static Item nearbyPreferredSeeds(ServerLevel level, BlockPos center, VillagersProfessionConfig config) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, 0, -4), center.offset(4, 1, 4))) {
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            if (block instanceof CropBlock || isGourd(block) || block instanceof StemBlock || isAttachedStem(block)) {
                Item seeds = preferredSeeds(level, pos, state, config);
                if (seeds != null) return seeds;
            }
        }
        return null;
    }

    @Nullable
    private static Item preferredSeeds(ServerLevel level, BlockPos pos, BlockState state, VillagersProfessionConfig config) {
        Block block = state.getBlock();
        if (block == Blocks.MELON_STEM || block == Blocks.ATTACHED_MELON_STEM || isMelon(block)) {
            return config.farmersHarvestMelons ? Items.MELON_SEEDS : null;
        }
        if (block == Blocks.PUMPKIN_STEM || block == Blocks.ATTACHED_PUMPKIN_STEM || block instanceof PumpkinBlock) {
            return config.farmersHarvestPumpkins ? Items.PUMPKIN_SEEDS : null;
        }
        if (block instanceof CropBlock) {
            Item seeds = state.getCloneItemStack(level, pos, false).getItem();
            return seeds == Items.AIR ? null : seeds;
        }
        return null;
    }

    private static boolean isAttachedStem(Block block) {
        return block == Blocks.ATTACHED_MELON_STEM || block == Blocks.ATTACHED_PUMPKIN_STEM;
    }

    private static boolean plantSeed(ItemStack stack, int slot, ServerLevel level, Villager villager, BlockPos pos) {
        BlockState plant;
        if (stack.is(Items.MELON_SLICE)) {
            plant = Blocks.MELON_STEM.defaultBlockState();
        } else if (stack.is(Items.PUMPKIN)) {
            villager.getInventory().addItem(new ItemStack(Items.PUMPKIN_SEEDS, 3));
            plant = Blocks.PUMPKIN_STEM.defaultBlockState();
        } else if ((VillagerStaticData.isFarmerSeed(stack) || stack.is(Items.MELON_SEEDS) || stack.is(Items.PUMPKIN_SEEDS))
                && stack.getItem() instanceof BlockItem blockItem) {
            plant = blockItem.getBlock().defaultBlockState();
        } else {
            return false;
        }
        if (!canPlant(stack, plant, level, pos)) {
            return false;
        }
        place(level, villager, pos, plant, stack, slot);
        return true;
    }

    private static boolean canPlant(ItemStack stack, BlockState plant, ServerLevel level, BlockPos pos) {
        return !VillagerStaticData.farmerSeeds().contains(stack.getItem()) || plant.canSurvive(level, pos);
    }

    private static void place(ServerLevel level, Villager villager, BlockPos pos, BlockState plant, ItemStack stack, int slot) {
        level.setBlockAndUpdate(pos, plant);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(villager, plant));
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
        stack.shrink(1);
        if (stack.isEmpty()) {
            villager.getInventory().setItem(slot, ItemStack.EMPTY);
        }
    }
}
