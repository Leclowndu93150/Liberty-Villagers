package com.leclowndu93150.libertyvillagers.util;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class BrainDebug {
    private static final Set<MemoryModuleType<?>> TRACKED = Set.of(MemoryModuleType.WALK_TARGET, MemoryModuleType.HOME,
            MemoryModuleType.POTENTIAL_JOB_SITE, MemoryModuleType.JOB_SITE, MemoryModuleType.PATH);

    private BrainDebug() {
    }

    public static void log(@Nullable LivingEntity owner, MemoryModuleType<?> type, Optional<? extends ExpirableValue<?>> memory) {
        if (owner == null || owner.getType() != EntityType.VILLAGER || !TRACKED.contains(type)) {
            return;
        }
        String memoryName = type.toString();
        System.out.printf("===== %s at %s memoryType %s set by %s to %s%n", owner.getName().getString(),
                owner.blockPosition().toShortString(), memoryName.substring(memoryName.lastIndexOf(':') + 1),
                caller(), describe(type, memory));
    }

    private static String caller() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            String className = element.getClassName();
            if (className.contains("BehaviorUtils") || className.contains("BrainDebug") || className.contains("Brain") || className.contains("declarative")) continue;
            if (className.contains("ai.behavior") || className.contains("ai.sensing") || className.contains("libertyvillagers.ai")) {
                return className.substring(className.lastIndexOf('.') + 1) + ":" + element.getMethodName() + ":" + element.getLineNumber();
            }
        }
        return "";
    }

    @SuppressWarnings("unchecked")
    private static String describe(MemoryModuleType<?> type, Optional<? extends ExpirableValue<?>> memory) {
        if (memory.isEmpty()) {
            return "null";
        }
        Object value = memory.get().getValue();
        if (type == MemoryModuleType.WALK_TARGET) {
            WalkTarget target = (WalkTarget) value;
            return String.format("Walk Target set to position %s with range %d",
                    target.getTarget().currentBlockPosition().toShortString(), target.getCloseEnoughDist());
        }
        if (type == MemoryModuleType.PATH) {
            Path path = (Path) value;
            StringBuilder nodes = new StringBuilder();
            for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
                nodes.append("{ ").append(path.getNode(i).asBlockPos().toShortString()).append(" } ");
            }
            return nodes.toString();
        }
        if (value instanceof GlobalPos pos) {
            return String.format("Position set to %s", pos.pos().toShortString());
        }
        if (value instanceof List<?> list) {
            StringBuilder positions = new StringBuilder();
            for (GlobalPos pos : (List<GlobalPos>) list) {
                positions.append("{ ").append(pos.pos().toShortString()).append(" } ");
            }
            return positions.toString();
        }
        return String.valueOf(value);
    }
}
