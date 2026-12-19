package com.leclowndu93150.libertyvillagers.entity;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.config.AnimalsConfig;
import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagerPathfindingConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.pathfinder.PathType;

public final class EntitySetup {
    private static final Identifier FOLLOW_RANGE_MODIFIER = LibertyVillagers.id("follow_range");

    private EntitySetup() {
    }

    public static void onLoad(Entity entity, ServerLevel level) {
        EntityType<?> type = entity.getType();
        if (entity instanceof Villager villager) {
            setupVillager(villager);
        } else if (type == EntityTypes.IRON_GOLEM) {
            setupGolem((Mob) entity);
        } else if (type == EntityTypes.BEE) {
            setupBee((Mob) entity);
        }
    }

    private static void setupVillager(Mob villager) {
        VillagerPathfindingConfig config = LibertyVillagersConfig.pathfinding();
        if (config.villagersAvoidCactus) {
            villager.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, 16);
        }
        if (config.villagersAvoidWater) {
            villager.setPathfindingMalus(PathType.WATER, -1);
            villager.setPathfindingMalus(PathType.WATER_BORDER, 16);
        }
        if (config.villagersAvoidRail) {
            villager.setPathfindingMalus(PathType.RAIL, -1);
        }
        if (config.villagersAvoidTrapdoor) {
            villager.setPathfindingMalus(PathType.DROP_DOWN, -1);
        }
        if (config.villagersAvoidPowderedSnow) {
            villager.setPathfindingMalus(PathType.POWDER_SNOW, -1);
            villager.setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, 16);
        }
        if (villager.getType() == EntityTypes.VILLAGER && villager.getMainHandItem().is(Items.FISHING_ROD)) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        applyFollowRange(villager);
    }

    private static void setupGolem(Mob golem) {
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (config.golemsAvoidCactus) {
            golem.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, -1);
        }
        if (config.golemsAvoidWater) {
            golem.setPathfindingMalus(PathType.WATER, 16);
            golem.setPathfindingMalus(PathType.WATER_BORDER, 8);
        }
        if (config.golemsAvoidRail) {
            golem.setPathfindingMalus(PathType.RAIL, -1);
        }
        if (config.golemsAvoidTrapdoor) {
            golem.setPathfindingMalus(PathType.DROP_DOWN, -1);
        }
        if (config.golemsAvoidPowderedSnow) {
            golem.setPathfindingMalus(PathType.POWDER_SNOW, -1);
            golem.setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, 16);
        }
        applyFollowRange(golem);
    }

    private static void setupBee(Mob bee) {
        AnimalsConfig config = LibertyVillagersConfig.animals();
        if (config.beesAvoidTrapdoors) {
            bee.setPathfindingMalus(PathType.DROP_DOWN, -1);
        }
    }

    private static void applyFollowRange(Mob mob) {
        AttributeInstance followRange = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange == null) return;
        double bonus = LibertyVillagersConfig.pathfinding().findPOIRange - followRange.getBaseValue();
        followRange.addOrUpdateTransientModifier(new AttributeModifier(FOLLOW_RANGE_MODIFIER, bonus, AttributeModifier.Operation.ADD_VALUE));
    }
}
