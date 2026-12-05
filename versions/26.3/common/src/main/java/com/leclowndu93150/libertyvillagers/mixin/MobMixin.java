package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.ai.navigation.LibertyGroundPathNavigation;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public abstract class MobMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;createNavigation(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/ai/navigation/PathNavigation;"))
    private PathNavigation libertyvillagers$createNavigation(Mob mob, Level level, Operation<PathNavigation> original) {
        PathNavigation navigation = original.call(mob, level);
        EntityType<?> type = mob.getType();
        if (navigation.getClass() == GroundPathNavigation.class && (type == EntityTypes.VILLAGER || type == EntityTypes.IRON_GOLEM)) {
            return new LibertyGroundPathNavigation(mob, level);
        }
        return navigation;
    }

    @ModifyReturnValue(method = "getMaxFallDistance", at = @At("RETURN"))
    private int libertyvillagers$maxFallDistance(int original) {
        return ((Entity) (Object) this).getType() == EntityTypes.VILLAGER
                ? LibertyVillagersConfig.pathfinding().villagerSafeFallDistance
                : original;
    }
}
