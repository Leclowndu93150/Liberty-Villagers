package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.ai.goal.CatStrollGoal;
import com.leclowndu93150.libertyvillagers.config.CatsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.animal.feline.CatVariants;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Cat.class)
public abstract class CatMixin extends TamableAnimal {
    protected CatMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Shadow
    private void setVariant(Holder<CatVariant> variant) {
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/PathfinderMob;DF)Lnet/minecraft/world/entity/ai/goal/WaterAvoidingRandomStrollGoal;"))
    private WaterAvoidingRandomStrollGoal libertyvillagers$stroll(PathfinderMob mob, double speed, float probability, Operation<WaterAvoidingRandomStrollGoal> original) {
        return new CatStrollGoal(mob, speed, probability);
    }

    @ModifyExpressionValue(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/variant/VariantUtils;selectVariantToSpawn(Lnet/minecraft/world/entity/variant/SpawnContext;Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;"))
    private Optional<Holder.Reference<CatVariant>> libertyvillagers$blackCatsAtAnyTime(Optional<Holder.Reference<CatVariant>> original) {
        return LibertyVillagersConfig.cats().blackCatsAtAnyTime ? libertyvillagers$allBlack() : original;
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void libertyvillagers$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason,
                                                SpawnGroupData spawnData, CallbackInfoReturnable<SpawnGroupData> cir) {
        CatsConfig config = LibertyVillagersConfig.cats();
        if (config.villageCatsDontDespawn) {
            setPersistenceRequired();
        }
        if (config.allBlackCats) {
            libertyvillagers$allBlack().ifPresent(variant -> setVariant(variant));
        }
    }

    @Unique
    private Optional<Holder.Reference<CatVariant>> libertyvillagers$allBlack() {
        return registryAccess().lookupOrThrow(Registries.CAT_VARIANT).get(CatVariants.ALL_BLACK);
    }
}
