package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.CatsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.npc.CatSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CatSpawner.class)
public abstract class CatSpawnerMixin {
    @ModifyExpressionValue(method = "spawnInVillage", at = @At(value = "CONSTANT", args = "doubleValue=48.0"))
    private double libertyvillagers$horizontalRange(double original) {
        CatsConfig config = LibertyVillagersConfig.cats();
        return config.catsSpawnLimit ? config.catsSpawnLimitRange : original;
    }

    @ModifyExpressionValue(method = "spawnInVillage", at = @At(value = "CONSTANT", args = "doubleValue=8.0"))
    private double libertyvillagers$verticalRange(double original) {
        CatsConfig config = LibertyVillagersConfig.cats();
        return config.catsSpawnLimit ? config.catsSpawnLimitRange : original;
    }

    @ModifyExpressionValue(method = "spawnInVillage", at = @At(value = "CONSTANT", args = "intValue=5"))
    private int libertyvillagers$limit(int original) {
        CatsConfig config = LibertyVillagersConfig.cats();
        return config.catsSpawnLimit ? config.catsSpawnLimitCount : original;
    }
}
