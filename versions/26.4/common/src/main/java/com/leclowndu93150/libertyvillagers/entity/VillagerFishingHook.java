package com.leclowndu93150.libertyvillagers.entity;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class VillagerFishingHook extends FishingHook {
    private static final int MAX_LIFE_ON_GROUND = 1200;

    private boolean flying = true;
    private boolean bobbing;

    public VillagerFishingHook(Level level, Villager owner) {
        super(EntityTypes.FISHING_BOBBER, level);
        setOwner(owner);
    }

    public boolean hasBite() {
        return getEntityData().get(DATA_BITING);
    }

    @Override
    public void tick() {
        if (removeIfInvalidOwner()) {
            return;
        }

        if (onGround()) {
            if (++life >= MAX_LIFE_ON_GROUND) {
                discard();
                return;
            }
        } else {
            life = 0;
        }

        BlockPos pos = blockPosition();
        FluidState fluid = level().getFluidState(pos);
        float fluidHeight = fluid.is(FluidTags.WATER) ? fluid.getHeight(level(), pos) : 0.0F;
        boolean inWater = fluidHeight > 0.0F;
        if (flying) {
            if (inWater) {
                setDeltaMovement(getDeltaMovement().multiply(0.3, 0.3, 0.3));
                flying = false;
                bobbing = true;
                return;
            }
            checkCollision();
        } else if (bobbing) {
            Vec3 movement = getDeltaMovement();
            double offset = getY() + movement.y - pos.getY() - fluidHeight;
            if (Math.abs(offset) < 0.01) {
                offset += Math.signum(offset) * 0.1;
            }
            setDeltaMovement(movement.x * 0.9, movement.y - offset * random.nextFloat() * 0.2, movement.z * 0.9);
            openWater = nibble <= 0 && timeUntilHooked <= 0 || openWater && outOfWaterTime < 10 && calculateOpenWater(pos);
            if (inWater) {
                outOfWaterTime = Math.max(0, outOfWaterTime - 1);
                if (biting) {
                    setDeltaMovement(getDeltaMovement().add(0.0, -0.1 * synchronizedRandom.nextFloat() * synchronizedRandom.nextFloat(), 0.0));
                }
                catchingFish(pos);
            } else {
                outOfWaterTime = Math.min(10, outOfWaterTime + 1);
            }
        }

        move(MoverType.SELF, getDeltaMovement());
        updateRotation();
        if (flying && (onGround() || horizontalCollision)) {
            setDeltaMovement(Vec3.ZERO);
        }
        setDeltaMovement(getDeltaMovement().scale(0.92));
        reapplyPosition();
    }

    @Override
    public int retrieve(ItemStack stack) {
        int damage = 0;
        if (getOwner() instanceof Villager villager && nibble > 0) {
            Item fish = level().getRandom().nextBoolean() ? Items.COD : Items.SALMON;
            ItemStack remainder = storeInBarrel(villager, new ItemStack(fish));
            if (!remainder.isEmpty()) {
                ItemEntity item = new ItemEntity(level(), getX(), getY(), getZ(), remainder);
                double dx = villager.getX() - getX();
                double dy = villager.getY() - getY();
                double dz = villager.getZ() - getZ();
                item.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);
                level().addFreshEntity(item);
            }
            damage = 1;
        }
        if (onGround()) {
            damage = 2;
        }
        discard();
        return damage;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
    }

    private ItemStack storeInBarrel(Villager villager, ItemStack stack) {
        if (!LibertyVillagersConfig.professions().fishermanStoresCatchInBarrel) {
            return stack;
        }
        Optional<GlobalPos> jobSite = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (jobSite.isEmpty() || jobSite.get().dimension() != level().dimension() || !level().isLoaded(jobSite.get().pos())) {
            return stack;
        }
        if (level().getBlockEntity(jobSite.get().pos()) instanceof BarrelBlockEntity barrel) {
            return HopperBlockEntity.addItem(null, barrel, stack, null);
        }
        return stack;
    }

    private boolean removeIfInvalidOwner() {
        Entity owner = getOwner();
        int range = LibertyVillagersConfig.professions().fishermanFishingWaterRange;
        if (!(owner instanceof Villager villager) || !villager.isAlive()
                || !villager.getMainHandItem().is(Items.FISHING_ROD) || distanceToSqr(villager) > range * range) {
            discard();
            return true;
        }
        return false;
    }
}
