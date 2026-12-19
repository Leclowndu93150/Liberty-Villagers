package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.ai.goal.GolemMeleeAttackGoal;
import com.leclowndu93150.libertyvillagers.ai.goal.GolemMoveTowardsTargetGoal;
import com.leclowndu93150.libertyvillagers.ai.goal.GolemStrollInVillageGoal;
import com.leclowndu93150.libertyvillagers.ai.goal.GolemTargetGoal;
import com.leclowndu93150.libertyvillagers.ai.goal.ReturnToShoreGoal;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(IronGolem.class)
public abstract class IronGolemMixin extends AbstractGolem {
    protected IronGolemMixin(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("HEAD"))
    private void libertyvillagers$returnToShore(CallbackInfo ci) {
        goalSelector.addGoal(1, new ReturnToShoreGoal(this, 1.0));
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/PathfinderMob;DZ)Lnet/minecraft/world/entity/ai/goal/MeleeAttackGoal;"))
    private MeleeAttackGoal libertyvillagers$meleeAttack(PathfinderMob mob, double speed, boolean followUnseen, Operation<MeleeAttackGoal> original) {
        return new GolemMeleeAttackGoal(mob, speed, followUnseen);
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/PathfinderMob;DF)Lnet/minecraft/world/entity/ai/goal/MoveTowardsTargetGoal;"))
    private MoveTowardsTargetGoal libertyvillagers$moveTowardsTarget(PathfinderMob mob, double speed, float within, Operation<MoveTowardsTargetGoal> original) {
        return new GolemMoveTowardsTargetGoal(mob, speed, within);
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/PathfinderMob;D)Lnet/minecraft/world/entity/ai/goal/GolemRandomStrollInVillageGoal;"))
    private GolemRandomStrollInVillageGoal libertyvillagers$stroll(PathfinderMob mob, double speed, Operation<GolemRandomStrollInVillageGoal> original) {
        return new GolemStrollInVillageGoal(mob, speed);
    }

    @WrapOperation(method = "registerGoals", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/Mob;Ljava/lang/Class;IZZLnet/minecraft/world/entity/ai/targeting/TargetingConditions$Selector;)Lnet/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal;"))
    private <T extends LivingEntity> NearestAttackableTargetGoal<T> libertyvillagers$target(Mob mob, Class<T> targetType, int interval, boolean mustSee,
                                                                                         boolean mustReach, TargetingConditions.Selector selector,
                                                                                         Operation<NearestAttackableTargetGoal<T>> original) {
        return new GolemTargetGoal<>(mob, targetType, interval, mustSee, mustReach, selector);
    }

    @ModifyReturnValue(method = "canAttack", at = @At("RETURN"))
    private boolean libertyvillagers$canAttack(boolean original, LivingEntity target) {
        return original && !(target.is(EntityTypes.PLAYER) && LibertyVillagersConfig.golems().golemsDontAttackPlayer);
    }
}
