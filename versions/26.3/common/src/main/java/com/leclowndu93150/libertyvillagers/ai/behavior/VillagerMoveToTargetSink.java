package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagerPathfindingConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class VillagerMoveToTargetSink extends MoveToTargetSink {
    private static final int MAX_COOLDOWN_BEFORE_RETRYING = 40;
    private static final int MIN_RUN_TIME = 20 * 60 - 100;
    private static final int MAX_RUN_TIME = 20 * 60;
    private static final long STUCK_TIME = 20 * 3;
    private static final int MAX_FUZZY_TRIES = 3;

    private int remainingCooldown;
    @Nullable
    private Path path;
    @Nullable
    private BlockPos lastTargetPos;
    private float speedModifier;
    @Nullable
    private WalkTarget walkTarget;
    @Nullable
    private BlockPos previousEntityPos;
    private long previousEntityPosTime;
    private int fuzzyTries;

    public VillagerMoveToTargetSink() {
        this(150, 250);
    }

    public VillagerMoveToTargetSink(int minDuration, int maxDuration) {
        super(Math.max(minDuration, MIN_RUN_TIME), Math.max(maxDuration, MAX_RUN_TIME));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Mob mob) {
        trackMovement(level, mob, level.getGameTime());
        if (remainingCooldown > 0) {
            remainingCooldown--;
            return false;
        }
        Brain<?> brain = mob.getBrain();
        WalkTarget target = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
        boolean reached = reachedTarget(mob, target);
        if (!reached && tryComputePath(mob, target, level.getGameTime())) {
            lastTargetPos = target.getTarget().currentBlockPosition();
            return true;
        }
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        if (reached) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Mob mob, long time) {
        if (path == null || lastTargetPos == null) {
            return false;
        }
        Optional<WalkTarget> target = mob.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
        boolean spectator = target.map(VillagerMoveToTargetSink::isWalkTargetSpectator).orElse(false);
        PathNavigation navigation = mob.getNavigation();
        return !navigation.isDone() && target.isPresent() && !reachedTarget(mob, target.get()) && !spectator;
    }

    @Override
    protected void stop(ServerLevel level, Mob mob, long time) {
        if (mob.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                && !reachedTarget(mob, mob.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get())
                && mob.getNavigation().isStuck()) {
            remainingCooldown = level.getRandom().nextInt(MAX_COOLDOWN_BEFORE_RETRYING);
        }
        mob.getNavigation().stop();
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getBrain().eraseMemory(MemoryModuleType.PATH);
        path = null;
    }

    @Override
    protected void start(ServerLevel level, Mob mob, long time) {
        mob.getBrain().setMemory(MemoryModuleType.PATH, path);
        mob.getNavigation().moveTo(path, speedModifier);
    }

    @Override
    protected void tick(ServerLevel level, Mob mob, long time) {
        trackMovement(level, mob, time);
        Path currentPath = mob.getNavigation().getPath();
        Brain<?> brain = mob.getBrain();
        if (path != currentPath) {
            path = currentPath;
            brain.setMemory(MemoryModuleType.PATH, currentPath);
        }
        if (currentPath != null && lastTargetPos != null) {
            WalkTarget target = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
            if (target.getTarget().currentBlockPosition().distSqr(lastTargetPos) > 4.0 && tryComputePath(mob, target, level.getGameTime())) {
                lastTargetPos = target.getTarget().currentBlockPosition();
                start(level, mob, time);
            }
        }
        if (walkTarget == null) {
            walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).orElse(null);
        }
        if (walkTarget != null) {
            lastDitchAttemptToFindPath(mob, time);
        }
    }

    private boolean tryComputePath(Mob mob, WalkTarget target, long time) {
        walkTarget = target;
        BlockPos targetPos = target.getTarget().currentBlockPosition();
        path = mob.getNavigation().createPath(targetPos, target.getTarget() instanceof BlockPosTracker ? 1 : 0);
        speedModifier = target.getSpeedModifier();
        Brain<?> brain = mob.getBrain();
        boolean computed = false;
        if (reachedTarget(mob, target)) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        } else {
            if (path != null && path.canReach()) {
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            } else if (!brain.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
                brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, time);
            }
            if (path != null) {
                computed = true;
            } else {
                Vec3 towards = DefaultRandomPos.getPosTowards((PathfinderMob) mob, 10, 7, Vec3.atBottomCenterOf(targetPos), (float) (Math.PI / 2));
                if (towards != null) {
                    path = mob.getNavigation().createPath(towards.x, towards.y, towards.z, 0);
                    computed = path != null;
                }
            }
        }
        return lastDitchAttemptToFindPath(mob, time) || computed;
    }

    private void trackMovement(ServerLevel level, Mob mob, long time) {
        BlockPos pos = new BlockPos(mob.getBlockX(), (int) WalkNodeEvaluator.getFloorLevel(level, mob.blockPosition()), mob.getBlockZ());
        if (previousEntityPos == null || !previousEntityPos.closerThan(pos, 1)) {
            previousEntityPos = pos;
            previousEntityPosTime = time;
            fuzzyTries = 0;
        }
    }

    private boolean lastDitchAttemptToFindPath(Mob mob, long time) {
        VillagerPathfindingConfig config = LibertyVillagersConfig.pathfinding();
        if (!config.villagerWanderingFix || mob.getType() != EntityTypes.VILLAGER || walkTarget == null
                || previousEntityPosTime <= 0 || time - previousEntityPosTime <= STUCK_TIME) {
            return false;
        }

        if (fuzzyTries > MAX_FUZZY_TRIES && config.allowVillagerTeleporting) {
            boolean followingPath = path != null;
            BlockPos destination = followingPath ? path.getNextNodePos() : walkTarget.getTarget().currentBlockPosition();
            Vec3 desired = new Vec3(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5);
            if (mob.position().distanceTo(desired) <= config.maxTeleportDistance) {
                mob.randomTeleport(desired.x, desired.y, desired.z, true, state -> false);
                previousEntityPosTime = 0;
                return followingPath;
            }
            fuzzyTries = 0;
            previousEntityPosTime = time;
            return false;
        }

        BlockPos targetPos = walkTarget.getTarget().currentBlockPosition();
        Vec3 towards = DefaultRandomPos.getPosTowards((PathfinderMob) mob, 10, 7, Vec3.atBottomCenterOf(targetPos), (float) (Math.PI / 2));
        if (towards != null) {
            path = mob.getNavigation().createPath(towards.x, towards.y, towards.z, 0);
        }
        fuzzyTries++;
        previousEntityPosTime = time;
        return path != null;
    }

    private static boolean reachedTarget(Mob mob, WalkTarget target) {
        return target.getTarget().currentBlockPosition().distManhattan(mob.blockPosition()) <= target.getCloseEnoughDist();
    }

    private static boolean isWalkTargetSpectator(WalkTarget target) {
        return target.getTarget() instanceof EntityTracker tracker && tracker.getEntity().isSpectator();
    }
}
