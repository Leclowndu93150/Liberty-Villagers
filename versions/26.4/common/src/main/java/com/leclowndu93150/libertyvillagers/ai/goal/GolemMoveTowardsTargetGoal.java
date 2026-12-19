package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;

public class GolemMoveTowardsTargetGoal extends MoveTowardsTargetGoal {
    private final PathfinderMob golem;
    private final BellTracker bells = new BellTracker();

    public GolemMoveTowardsTargetGoal(PathfinderMob golem, double speed, float within) {
        super(golem, speed, within);
        this.golem = golem;
    }

    @Override
    public boolean canUse() {
        return isValidTarget() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return isValidTarget() && super.canContinueToUse();
    }

    private boolean isValidTarget() {
        LivingEntity target = golem.getTarget();
        if (target == null) {
            return true;
        }
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (config.golemStayNearBell && bells.isOutOfRange(golem, target.position(), config.golemMaxBellRange)) {
            return false;
        }
        return !config.golemsAvoidWater || !target.isInWater();
    }
}
