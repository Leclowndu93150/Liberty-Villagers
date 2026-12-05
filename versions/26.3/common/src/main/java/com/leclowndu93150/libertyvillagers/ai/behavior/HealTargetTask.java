package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class HealTargetTask extends Behavior<Villager> {
    public static final float WALK_SPEED = 0.7F;
    private static final int MAX_RUN_TIME = 1000;

    private final int completionRange;
    @Nullable
    private LivingEntity currentPatient;
    private long nextResponseTime;
    private int ticksRan;

    protected HealTargetTask(int completionRange) {
        super(ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT), MAX_RUN_TIME);
        this.completionRange = completionRange;
    }

    protected abstract List<? extends LivingEntity> getPossiblePatients(ServerLevel level, Villager villager);

    protected abstract void healTarget(ServerLevel level, Villager villager, LivingEntity patient);

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        List<? extends LivingEntity> patients = getPossiblePatients(level, villager).stream().filter(this::isValidPatient).toList();
        if (patients.isEmpty()) {
            return false;
        }
        currentPatient = patients.get(level.getRandom().nextInt(patients.size()));
        return true;
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long time) {
        if (time > nextResponseTime && currentPatient != null) {
            villager.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(currentPatient, true));
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(currentPatient, WALK_SPEED, completionRange));
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long time) {
        villager.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        ticksRan = 0;
        nextResponseTime = time + 40L;
    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        if (!isValidPatient(currentPatient)) {
            return;
        }
        if (currentPatient.distanceTo(villager) <= completionRange) {
            healTarget(level, villager, currentPatient);
            currentPatient = null;
            ticksRan++;
        }
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long time) {
        return isValidPatient(currentPatient) && ticksRan < MAX_RUN_TIME;
    }

    protected boolean isValidPatient(@Nullable LivingEntity entity) {
        return entity != null && entity.getHealth() < entity.getMaxHealth() && entity.isAlive()
                && !entity.isInvisible() && !entity.isInvulnerable() && !entity.hasEffect(MobEffects.REGENERATION);
    }
}
