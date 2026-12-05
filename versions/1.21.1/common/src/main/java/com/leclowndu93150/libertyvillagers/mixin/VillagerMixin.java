package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersGeneralConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerLifecycle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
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

    @Inject(method = "registerBrainGoals", at = @At("HEAD"))
    private void libertyvillagers$adjustProfession(Brain<Villager> brain, CallbackInfo ci) {
        if (level() instanceof ServerLevel level) {
            VillagerLifecycle.adjustProfession((Villager) (Object) this, brain, level);
        }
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
