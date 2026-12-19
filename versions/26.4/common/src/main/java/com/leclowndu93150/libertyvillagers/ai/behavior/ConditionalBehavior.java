package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

import java.util.Set;
import java.util.function.Predicate;

public class ConditionalBehavior<E extends LivingEntity> implements BehaviorControl<E> {
    private final BehaviorControl<? super E> delegate;
    private final Predicate<E> condition;

    public ConditionalBehavior(BehaviorControl<? super E> delegate, Predicate<E> condition) {
        this.delegate = delegate;
        this.condition = condition;
    }

    public static <E extends LivingEntity> ConditionalBehavior<E> unlessFishing(BehaviorControl<? super E> delegate) {
        return new ConditionalBehavior<>(delegate, entity -> !VillagerConditions.isFishing(entity));
    }

    @Override
    public Behavior.Status getStatus() {
        return delegate.getStatus();
    }

    @Override
    public Set<MemoryModuleType<?>> getRequiredMemories() {
        return delegate.getRequiredMemories();
    }

    @Override
    public boolean tryStart(ServerLevel level, E entity, long time) {
        return condition.test(entity) && delegate.tryStart(level, entity, time);
    }

    @Override
    public void tickOrStop(ServerLevel level, E entity, long time) {
        delegate.tickOrStop(level, entity, time);
    }

    @Override
    public void doStop(ServerLevel level, E entity, long time) {
        delegate.doStop(level, entity, time);
    }

    @Override
    public String debugString() {
        return delegate.debugString();
    }
}
