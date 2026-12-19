package com.leclowndu93150.libertyvillagers.mixin;

import com.google.common.collect.ImmutableSet;
import com.leclowndu93150.libertyvillagers.entity.ProfessionOverrides;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VillagerProfession.class)
public abstract class VillagerProfessionMixin {
    @ModifyReturnValue(method = "secondaryPoi", at = @At("RETURN"))
    private ImmutableSet<Block> libertyvillagers$secondaryPoi(ImmutableSet<Block> original) {
        return ProfessionOverrides.secondaryPoi(libertyvillagers$name(), original);
    }

    @ModifyReturnValue(method = "requestedItems", at = @At("RETURN"))
    private ImmutableSet<Item> libertyvillagers$requestedItems(ImmutableSet<Item> original) {
        return ProfessionOverrides.requestedItems(libertyvillagers$name(), original);
    }

    @Unique
    private String libertyvillagers$name() {
        Identifier id = BuiltInRegistries.VILLAGER_PROFESSION.getKey((VillagerProfession) (Object) this);
        return id == null ? "" : id.getPath();
    }
}
