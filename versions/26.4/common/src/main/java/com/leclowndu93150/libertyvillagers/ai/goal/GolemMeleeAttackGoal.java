package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class GolemMeleeAttackGoal extends MeleeAttackGoal {
    public GolemMeleeAttackGoal(PathfinderMob golem, double speed, boolean followEvenIfNotSeen) {
        super(golem, speed, followEvenIfNotSeen);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (LibertyVillagersConfig.golems().golemsAvoidWater && target != null && target.isInWater()) {
            return false;
        }
        return super.canUse();
    }
}
