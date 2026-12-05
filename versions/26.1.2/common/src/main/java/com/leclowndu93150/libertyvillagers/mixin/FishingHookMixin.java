package com.leclowndu93150.libertyvillagers.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @WrapWithCondition(method = "recreateFromPacket", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", remap = false))
    private boolean libertyvillagers$silenceVillagerOwner(Logger logger, String message, Object owner, Object id) {
        return !(((FishingHook) (Object) this).getOwner() instanceof Villager);
    }

    @WrapWithCondition(method = "recreateFromPacket", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/FishingHook;discard()V"))
    private boolean libertyvillagers$keepVillagerHook(FishingHook hook) {
        return !(hook.getOwner() instanceof Villager);
    }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/FishingHook;discard()V", ordinal = 0))
    private boolean libertyvillagers$keepTickingVillagerHook(FishingHook hook) {
        return !(hook.level().isClientSide() && hook.getOwner() instanceof Villager);
    }
}
