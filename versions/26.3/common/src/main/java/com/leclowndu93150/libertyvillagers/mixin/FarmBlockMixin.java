package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FarmlandBlock.class)
public abstract class FarmBlockMixin {
    @WrapWithCondition(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean libertyvillagers$trample(FarmlandBlock farmland, @Nullable Entity entity, BlockState state, Level level, BlockPos pos) {
        if (entity instanceof Villager) return !LibertyVillagersConfig.general().villagersDontTrampleCrops;
        if (entity instanceof AbstractGolem) return !LibertyVillagersConfig.golems().golemsDontTrampleCrops;
        return true;
    }
}
