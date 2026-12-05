package com.leclowndu93150.libertyvillagers.mixin;

import com.google.common.collect.ImmutableSet;
import com.leclowndu93150.libertyvillagers.entity.ProfessionOverrides;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VillagerProfession.class)
public abstract class VillagerProfessionMixin {
    @ModifyReturnValue(method = "secondaryPoi", at = @At("RETURN"))
    private ImmutableSet<Block> libertyvillagers$secondaryPoi(ImmutableSet<Block> original) {
        return ProfessionOverrides.secondaryPoi(((VillagerProfession) (Object) this).name(), original);
    }

    @ModifyReturnValue(method = "requestedItems", at = @At("RETURN"))
    private ImmutableSet<Item> libertyvillagers$requestedItems(ImmutableSet<Item> original) {
        return ProfessionOverrides.requestedItems(((VillagerProfession) (Object) this).name(), original);
    }
}
