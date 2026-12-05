package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;


public class GolemTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final BellTracker bells = new BellTracker();

    public GolemTargetGoal(Mob mob, Class<T> targetType, int interval, boolean mustSee, boolean mustReach, TargetingConditions.@Nullable Selector selector) {
        super(mob, targetType, interval, mustSee, mustReach, selector);
        targetConditions.range(LibertyVillagersConfig.golems().golemAggroRange);
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }
        GolemsConfig config = LibertyVillagersConfig.golems();
        return !config.golemStayNearBell || bells.nearestBell(mob, config.golemMaxBellRange)
                .map(bell -> bell.closerThan(mob.blockPosition(), config.golemMaxBellRange))
                .orElse(true);
    }

    @Override
    protected AABB getTargetSearchArea(double distance) {
        return super.getTargetSearchArea(LibertyVillagersConfig.golems().golemAggroRange);
    }
}
