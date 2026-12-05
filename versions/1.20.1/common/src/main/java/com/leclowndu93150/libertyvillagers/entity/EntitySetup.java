package com.leclowndu93150.libertyvillagers.entity;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.config.AnimalsConfig;
import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagerPathfindingConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import java.util.UUID;

public final class EntitySetup {
    private static final UUID FOLLOW_RANGE_MODIFIER = UUID.fromString("c0da3b32-9fa6-4545-b4b7-a521afb50d42");
    private static final String FOLLOW_RANGE_MODIFIER_NAME = LibertyVillagers.id("follow_range").toString();

    private EntitySetup() {
    }

    public static void onLoad(Entity entity, ServerLevel level) {
        EntityType<?> type = entity.getType();
        if (entity instanceof Villager villager) {
            setupVillager(villager);
        } else if (type == EntityType.IRON_GOLEM) {
            setupGolem((Mob) entity);
        } else if (type == EntityType.BEE) {
            setupBee((Mob) entity);
        }
    }

    private static void setupVillager(Mob villager) {
        VillagerPathfindingConfig config = LibertyVillagersConfig.pathfinding();
        if (config.villagersAvoidCactus) {
            villager.setPathfindingMalus(BlockPathTypes.DANGER_OTHER, 16);
        }
        if (config.villagersAvoidWater) {
            villager.setPathfindingMalus(BlockPathTypes.WATER, -1);
            villager.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 16);
        }
        if (config.villagersAvoidRail) {
            villager.setPathfindingMalus(BlockPathTypes.RAIL, -1);
        }
        if (config.villagersAvoidTrapdoor) {
            villager.setPathfindingMalus(BlockPathTypes.TRAPDOOR, -1);
        }
        if (config.villagersAvoidPowderedSnow) {
            villager.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, -1);
            villager.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, 16);
        }
        if (villager.getType() == EntityType.VILLAGER && villager.getMainHandItem().is(Items.FISHING_ROD)) {
            villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        applyFollowRange(villager);
    }

    private static void setupGolem(Mob golem) {
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (config.golemsAvoidCactus) {
            golem.setPathfindingMalus(BlockPathTypes.DANGER_OTHER, -1);
        }
        if (config.golemsAvoidWater) {
            golem.setPathfindingMalus(BlockPathTypes.WATER, 16);
            golem.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 8);
        }
        if (config.golemsAvoidRail) {
            golem.setPathfindingMalus(BlockPathTypes.RAIL, -1);
        }
        if (config.golemsAvoidTrapdoor) {
            golem.setPathfindingMalus(BlockPathTypes.TRAPDOOR, -1);
        }
        if (config.golemsAvoidPowderedSnow) {
            golem.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, -1);
            golem.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, 16);
        }
        applyFollowRange(golem);
    }

    private static void setupBee(Mob bee) {
        AnimalsConfig config = LibertyVillagersConfig.animals();
        if (config.beesAvoidTrapdoors) {
            bee.setPathfindingMalus(BlockPathTypes.TRAPDOOR, -1);
        }
    }

    private static void applyFollowRange(Mob mob) {
        AttributeInstance followRange = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange == null) return;
        double bonus = LibertyVillagersConfig.pathfinding().findPOIRange - followRange.getBaseValue();
        followRange.removeModifier(FOLLOW_RANGE_MODIFIER);
        followRange.addTransientModifier(new AttributeModifier(FOLLOW_RANGE_MODIFIER, FOLLOW_RANGE_MODIFIER_NAME, bonus, AttributeModifier.Operation.ADDITION));
    }
}
