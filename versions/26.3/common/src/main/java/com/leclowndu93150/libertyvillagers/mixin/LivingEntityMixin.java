package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyReturnValue(method = "onClimbable", at = @At("RETURN"))
    private boolean libertyvillagers$onClimbable(boolean original) {
        if (!original) {
            return false;
        }
        Entity entity = (Entity) (Object) this;
        EntityType<?> type = entity.getType();
        if (entity instanceof Villager) return !LibertyVillagersConfig.pathfinding().villagersDontClimb;
        if (type == EntityTypes.IRON_GOLEM) return !LibertyVillagersConfig.golems().golemsDontClimb;
        if (type == EntityTypes.CAT) return !LibertyVillagersConfig.cats().catsDontClimb;
        return true;
    }
}
