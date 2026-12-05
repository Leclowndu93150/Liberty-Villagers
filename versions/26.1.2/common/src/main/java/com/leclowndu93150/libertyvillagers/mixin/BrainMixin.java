package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.util.BrainDebug;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
public abstract class BrainMixin<E extends LivingEntity> {
    @Unique
    private LivingEntity libertyvillagers$owner;

    @Inject(method = "tick", at = @At("HEAD"))
    private void libertyvillagers$captureOwner(ServerLevel level, E entity, CallbackInfo ci) {
        libertyvillagers$owner = entity;
    }

    @Inject(method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V", at = @At("HEAD"))
    private <U> void libertyvillagers$logMemory(MemoryModuleType<U> type, @Nullable U value, CallbackInfo ci) {
        if (LibertyVillagersConfig.debug().enableVillagerBrainDebug) {
            BrainDebug.log(libertyvillagers$owner, type, value);
        }
    }

    @Inject(method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;J)V", at = @At("HEAD"))
    private <U> void libertyvillagers$logExpiringMemory(MemoryModuleType<U> type, U value, long timeToLive, CallbackInfo ci) {
        if (LibertyVillagersConfig.debug().enableVillagerBrainDebug) {
            BrainDebug.log(libertyvillagers$owner, type, value);
        }
    }
}
