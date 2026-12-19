package com.leclowndu93150.libertyvillagers.mixin;

import com.google.common.collect.ImmutableList;
import com.leclowndu93150.libertyvillagers.ai.VillagerPackages;
import com.leclowndu93150.libertyvillagers.ai.behavior.FishermanLookAndFollowTradingPlayerSink;
import com.leclowndu93150.libertyvillagers.ai.behavior.FishermanShowTradesToPlayer;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyAcquirePoi;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyAssignProfessionFromJobSite;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyGoToPotentialJobSite;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertySetClosestHomeAsWalkTarget;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertySleepInBed;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyTradeWithVillager;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyValidateNearbyPoi;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyVillagerMakeLove;
import com.leclowndu93150.libertyvillagers.ai.behavior.LibertyYieldJobSite;
import com.leclowndu93150.libertyvillagers.ai.behavior.VillagerConditions;
import com.leclowndu93150.libertyvillagers.ai.behavior.VillagerMoveToTargetSink;
import com.leclowndu93150.libertyvillagers.compat.VillagerPlacementCompat;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagerPathfindingConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.GoToPotentialJobSite;
import net.minecraft.world.entity.ai.behavior.GoToWantedItem;
import net.minecraft.world.entity.ai.behavior.LookAndFollowTradingPlayerSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.behavior.TradeWithVillager;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Mixin(VillagerGoalPackages.class)
public abstract class VillagerGoalPackagesMixin {
    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/AcquirePoi;create(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;ZLjava/util/Optional;Ljava/util/function/BiPredicate;)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<PathfinderMob> libertyvillagers$acquireJobSite(Predicate<Holder<PoiType>> pois, MemoryModuleType<GlobalPos> existing,
                                                                                 MemoryModuleType<GlobalPos> acquiring, boolean onlyIfAdult, Optional<Byte> event,
                                                                                 BiPredicate<ServerLevel, BlockPos> validPoi,
                                                                                 Operation<BehaviorControl<PathfinderMob>> original) {
        return LibertyAcquirePoi.create(pois, existing, acquiring, onlyIfAdult, event, validPoi);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/AcquirePoi;create(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;ZLjava/util/Optional;Ljava/util/function/BiPredicate;)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<PathfinderMob> libertyvillagers$acquireValidatedPoi(Predicate<Holder<PoiType>> pois, MemoryModuleType<GlobalPos> memory,
                                                                                      boolean onlyIfAdult, Optional<Byte> event, BiPredicate<ServerLevel, BlockPos> validPoi,
                                                                                      Operation<BehaviorControl<PathfinderMob>> original) {
        return LibertyAcquirePoi.create(pois, memory, onlyIfAdult, event, validPoi);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/AcquirePoi;create(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;ZLjava/util/Optional;)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<PathfinderMob> libertyvillagers$acquirePoi(Predicate<Holder<PoiType>> pois, MemoryModuleType<GlobalPos> memory,
                                                                             boolean onlyIfAdult, Optional<Byte> event,
                                                                             Operation<BehaviorControl<PathfinderMob>> original) {
        return LibertyAcquirePoi.create(pois, memory, onlyIfAdult, event);
    }

    @WrapOperation(method = {"getCorePackage", "getRestPackage", "getMeetPackage"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/ValidateNearbyPoi;create(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<LivingEntity> libertyvillagers$validatePoi(Predicate<Holder<PoiType>> pois, MemoryModuleType<GlobalPos> memory,
                                                                            Operation<BehaviorControl<LivingEntity>> original) {
        return LibertyValidateNearbyPoi.create(pois, memory);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/AssignProfessionFromJobSite;create()Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<Villager> libertyvillagers$assignProfession(Operation<BehaviorControl<Villager>> original) {
        return LibertyAssignProfessionFromJobSite.create();
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/YieldJobSite;create(F)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<Villager> libertyvillagers$yieldJobSite(float speed, Operation<BehaviorControl<Villager>> original) {
        return LibertyYieldJobSite.create(speed);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/GoToWantedItem;create(FZI)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<LivingEntity> libertyvillagers$goToWantedItem(float speed, boolean interrupt, int maxDistance,
                                                                               Operation<BehaviorControl<LivingEntity>> original) {
        return GoToWantedItem.create(VillagerConditions::canWalkToWantedItem, speed, interrupt, maxDistance);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "NEW", target = "(F)Lnet/minecraft/world/entity/ai/behavior/GoToPotentialJobSite;"))
    private static GoToPotentialJobSite libertyvillagers$goToPotentialJobSite(float speed, Operation<GoToPotentialJobSite> original) {
        return new LibertyGoToPotentialJobSite(speed);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "NEW", target = "(F)Lnet/minecraft/world/entity/ai/behavior/LookAndFollowTradingPlayerSink;"))
    private static LookAndFollowTradingPlayerSink libertyvillagers$followTradingPlayer(float speed, Operation<LookAndFollowTradingPlayerSink> original) {
        return new FishermanLookAndFollowTradingPlayerSink(speed);
    }

    @WrapOperation(method = "getCorePackage", at = @At(value = "NEW", target = "()Lnet/minecraft/world/entity/ai/behavior/MoveToTargetSink;"))
    private static MoveToTargetSink libertyvillagers$moveToTarget(Operation<MoveToTargetSink> original) {
        return new VillagerMoveToTargetSink();
    }

    @WrapOperation(method = "getPlayPackage", at = @At(value = "NEW", target = "(II)Lnet/minecraft/world/entity/ai/behavior/MoveToTargetSink;"))
    private static MoveToTargetSink libertyvillagers$playMoveToTarget(int minDuration, int maxDuration, Operation<MoveToTargetSink> original) {
        return new VillagerMoveToTargetSink(minDuration, maxDuration);
    }

    @WrapOperation(method = "getRestPackage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/SetClosestHomeAsWalkTarget;create(F)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"))
    private static BehaviorControl<PathfinderMob> libertyvillagers$walkHome(float speed, Operation<BehaviorControl<PathfinderMob>> original) {
        return LibertySetClosestHomeAsWalkTarget.create(speed);
    }

    @WrapOperation(method = "getRestPackage", at = @At(value = "NEW", target = "()Lnet/minecraft/world/entity/ai/behavior/SleepInBed;"))
    private static SleepInBed libertyvillagers$sleepInBed(Operation<SleepInBed> original) {
        return new LibertySleepInBed();
    }

    @WrapOperation(method = {"getWorkPackage", "getRestPackage", "getMeetPackage", "getPreRaidPackage"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/SetWalkTargetFromBlockMemory;create(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;FIII)Lnet/minecraft/world/entity/ai/behavior/OneShot;"))
    private static OneShot<Villager> libertyvillagers$walkToMemory(MemoryModuleType<GlobalPos> memory, float speed, int closeEnough, int tooFar, int tooLong,
                                                                   Operation<OneShot<Villager>> original) {
        VillagerPathfindingConfig config = LibertyVillagersConfig.pathfinding();
        return original.call(memory, speed, config.minimumPOISearchDistance, config.pathfindingMaxRange, config.walkTowardsTaskMaxRunTime);
    }

    @WrapOperation(method = "getWorkPackage", at = @At(value = "NEW", target = "(Ljava/util/List;)Lnet/minecraft/world/entity/ai/behavior/RunOne;"))
    private static RunOne<Villager> libertyvillagers$workTasks(List<?> tasks, Operation<RunOne<Villager>> original,
                                                              @Local(argsOnly = true) Holder<VillagerProfession> profession, @Local(argsOnly = true) float speed) {
        return VillagerPackages.workTasks(profession, speed);
    }

    @WrapOperation(method = {"getWorkPackage", "getMeetPackage", "getIdlePackage"}, at = @At(value = "NEW", target = "(II)Lnet/minecraft/world/entity/ai/behavior/ShowTradesToPlayer;"))
    private static ShowTradesToPlayer libertyvillagers$showTrades(int minDuration, int maxDuration, Operation<ShowTradesToPlayer> original) {
        return new FishermanShowTradesToPlayer(minDuration, maxDuration);
    }

    @WrapOperation(method = {"getMeetPackage", "getIdlePackage"}, at = @At(value = "NEW", target = "()Lnet/minecraft/world/entity/ai/behavior/TradeWithVillager;"))
    private static TradeWithVillager libertyvillagers$tradeWithVillager(Operation<TradeWithVillager> original) {
        return new LibertyTradeWithVillager();
    }

    @WrapOperation(method = "getIdlePackage", at = @At(value = "NEW", target = "()Lnet/minecraft/world/entity/ai/behavior/VillagerMakeLove;"))
    private static VillagerMakeLove libertyvillagers$makeLove(Operation<VillagerMakeLove> original) {
        return new LibertyVillagerMakeLove();
    }

    @ModifyReturnValue(method = {"getWorkPackage", "getMeetPackage"}, at = @At("RETURN"))
    private static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> libertyvillagers$returnToIdle(
            ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> tasks) {
        return VillagerPackages.prepend(tasks, 1, VillagerPlacementCompat.returnToIdle());
    }

    @ModifyReturnValue(method = "getIdlePackage", at = @At("RETURN"))
    private static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> libertyvillagers$stayAtIdle(
            ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> tasks) {
        return VillagerPackages.prepend(tasks, 0, VillagerPlacementCompat.stayAtIdle());
    }
}
