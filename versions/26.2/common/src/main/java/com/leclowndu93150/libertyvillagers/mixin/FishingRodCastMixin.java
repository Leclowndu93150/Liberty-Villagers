package com.leclowndu93150.libertyvillagers.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.FishingRodCast;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingRodCast.class)
public abstract class FishingRodCastMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private boolean libertyvillagers$villagerCast(boolean original, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
                                                  int seed, ItemDisplayContext context) {
        return original || (owner != null && owner.getType() == EntityTypes.VILLAGER);
    }
}
