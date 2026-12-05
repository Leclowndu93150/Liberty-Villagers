package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.ai.goal.CatStrollGoal;
import com.leclowndu93150.libertyvillagers.config.CatsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cat.class)
public abstract class CatMixin extends TamableAnimal {
    protected CatMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/PathfinderMob;DF)Lnet/minecraft/world/entity/ai/goal/WaterAvoidingRandomStrollGoal;"))
    private WaterAvoidingRandomStrollGoal libertyvillagers$stroll(PathfinderMob mob, double speed, float probability, Operation<WaterAvoidingRandomStrollGoal> original) {
        return new CatStrollGoal(mob, speed, probability);
    }

    @ModifyExpressionValue(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerLevelAccessor;getMoonBrightness()F"))
    private float libertyvillagers$moonBrightness(float original) {
        return LibertyVillagersConfig.cats().blackCatsAtAnyTime ? 1.0F : original;
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void libertyvillagers$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                                SpawnGroupData spawnData, CompoundTag tag, CallbackInfoReturnable<SpawnGroupData> cir) {
        CatsConfig config = LibertyVillagersConfig.cats();
        if (config.villageCatsDontDespawn) {
            setPersistenceRequired();
        }
        if (config.allBlackCats) {
            BuiltInRegistries.CAT_VARIANT.getOptional(CatVariant.ALL_BLACK).ifPresent(((Cat) (Object) this)::setVariant);
        }
    }
}
