package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerFishingHook;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GoFishingTask extends Behavior<Villager> {
    private static final int MAX_RUN_TIME = 40 * 20;
    private static final int TURN_TIME = 3 * 20;

    private long bobberCountdown;
    private boolean hasThrownBobber;
    @Nullable
    private BlockPos targetBlockPos;
    @Nullable
    private VillagerFishingHook bobber;

    public GoFishingTask() {
        super(ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT), MAX_RUN_TIME);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        if (villager.isInWater()) {
            return false;
        }
        int range = LibertyVillagersConfig.professions().fishermanFishingWaterRange;
        BlockPos villagerPos = villager.blockPosition();
        for (BlockPos pos : BlockPos.withinManhattan(villagerPos, range, range, range)) {
            if (pos.getY() > villagerPos.getY() || pos.closerThan(villagerPos, 1)) continue;
            if (!level.getBlockState(pos).getFluidState().isSource() || !level.getBlockState(pos.above()).is(Blocks.AIR)) continue;

            Vec3 start = bobberStartPosition(villager, pos);
            if (level.getBlockState(BlockPos.containing(start)).canOcclude()) continue;

            Vec3 center = Vec3.atCenterOf(pos);
            AABB box = EntityTypes.FISHING_BOBBER.getDimensions().makeBoundingBox(start);
            if (missesWater(start, new Vec3(0, -box.getYsize() / 2, 0), center, villager, level)) continue;
            if (ProjectileUtil.getEntityHitResult(villager, start, center, box, Entity::isAlive, Double.MAX_VALUE) != null) continue;
            if (missesWater(start, new Vec3(-box.getYsize() / 2, -box.getYsize() / 2, 0), center, villager, level)) continue;
            if (missesWater(start, new Vec3(box.getXsize() / 2, -box.getXsize() / 2, 0), center, villager, level)) continue;

            targetBlockPos = pos.immutable();
            return true;
        }
        return false;
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long time) {
        villager.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
        villager.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(targetBlockPos.above()));
        bobberCountdown = time + TURN_TIME;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long time) {
        if (!villager.getMainHandItem().is(Items.FISHING_ROD)) {
            return false;
        }
        if (!hasThrownBobber) {
            return true;
        }
        if (bobber == null || bobber.isRemoved() || (bobber.onGround() && !bobber.getInBlockState().is(Blocks.WATER))) {
            return false;
        }
        return !bobber.hasBite();
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        if (!hasThrownBobber && time > bobberCountdown) {
            throwBobber(villager, level);
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long time) {
        villager.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (bobber != null) {
            bobber.retrieve(ItemStack.EMPTY);
            bobber = null;
        }
        villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        hasThrownBobber = false;
        bobberCountdown = 0;
    }

    private static Vec3 bobberStartPosition(Villager thrower, BlockPos target) {
        Vec3 targetPos = Vec3.atCenterOf(target);
        return new Vec3(thrower.getX() + (targetPos.x - thrower.getX()) * 0.3, thrower.getEyeY(),
                thrower.getZ() + (targetPos.z - thrower.getZ()) * 0.3);
    }

    private void throwBobber(Villager thrower, ServerLevel level) {
        VillagerFishingHook hook = new VillagerFishingHook(level, thrower);
        Vec3 start = bobberStartPosition(thrower, targetBlockPos);
        hook.snapTo(start.x, start.y, start.z, thrower.getYRot(), thrower.getXRot());

        Vec3 target = Vec3.atCenterOf(targetBlockPos);
        Vec3 velocity = target.subtract(start).scale(0.1);
        hook.setDeltaMovement(velocity);
        hook.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * Mth.RAD_TO_DEG));
        hook.setXRot((float) (Mth.atan2(velocity.y, velocity.horizontalDistance()) * Mth.RAD_TO_DEG));
        hook.yRotO = hook.getYRot();
        hook.xRotO = hook.getXRot();

        level.addFreshEntity(hook);
        level.playSound(null, thrower.getX(), thrower.getY(), thrower.getZ(), SoundEvents.FISHING_BOBBER_THROW,
                SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        bobber = hook;
        hasThrownBobber = true;
    }

    private static boolean missesWater(Vec3 start, Vec3 edge, Vec3 center, Villager villager, ServerLevel level) {
        BlockHitResult hit = level.clip(new ClipContext(start.add(edge), center, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, villager));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return true;
        }
        BlockState state = level.getBlockState(hit.getBlockPos());
        return !state.is(Blocks.WATER) || !state.getFluidState().isSource();
    }
}
