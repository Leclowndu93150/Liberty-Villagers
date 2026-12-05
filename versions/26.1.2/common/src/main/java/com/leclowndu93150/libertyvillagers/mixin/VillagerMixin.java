package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerLifecycle;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerMixin extends AbstractVillager {
    protected VillagerMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void libertyvillagers$allBabies(EntityType<? extends Villager> type, Level level, CallbackInfo ci) {
        if (LibertyVillagersConfig.general().allBabyVillagers) {
            setBaby(true);
        }
    }

    @WrapOperation(method = {"makeBrain", "refreshBrain"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/Brain$Provider;makeBrain(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/Brain$Packed;)Lnet/minecraft/world/entity/ai/Brain;"))
    private Brain<Villager> libertyvillagers$adjustProfession(Brain.Provider<Villager> provider, LivingEntity body, Brain.Packed packed,
                                                             Operation<Brain<Villager>> original) {
        Brain<Villager> brain = original.call(provider, body, packed);
        if (level() instanceof ServerLevel level && VillagerLifecycle.adjustProfession((Villager) (Object) this, brain, level)) {
            return original.call(provider, body, brain.pack());
        }
        return brain;
    }

    @Inject(method = "ageBoundaryReached", at = @At("HEAD"), cancellable = true)
    private void libertyvillagers$stayYoung(CallbackInfo ci) {
        VillagersGeneralConfig config = LibertyVillagersConfig.general();
        if (config.allBabyVillagers || config.foreverYoung) {
            setBaby(true);
            ci.cancel();
        }
    }

    @Inject(method = "stopSleeping", at = @At("HEAD"))
    private void libertyvillagers$healOnWake(CallbackInfo ci) {
        if (LibertyVillagersConfig.general().healOnWake) {
            heal(getMaxHealth());
        }
    }

    @ModifyReturnValue(method = "canBreed", at = @At("RETURN"))
    private boolean libertyvillagers$canBreed(boolean original) {
        return original && !LibertyVillagersConfig.general().villagersDontBreed;
    }

    @ModifyReturnValue(method = "wantsToPickUp", at = @At("RETURN"))
    private boolean libertyvillagers$wantsToPickUp(boolean original, ServerLevel level, ItemStack stack) {
        return VillagerStaticData.wantsToPickUp((Villager) (Object) this, stack, original);
    }

    @ModifyReturnValue(method = "wantsToSpawnGolem", at = @At("RETURN"))
    private boolean libertyvillagers$wantsToSpawnGolem(boolean original) {
        if (!original) {
            return false;
        }
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (config.villagersDontSummonGolems) {
            return false;
        }
        return !config.golemSpawnLimit || level().getEntitiesOfClass(IronGolem.class,
                getBoundingBox().inflate(config.golemSpawnLimitRange)).size() < config.golemSpawnLimitCount;
    }
}
