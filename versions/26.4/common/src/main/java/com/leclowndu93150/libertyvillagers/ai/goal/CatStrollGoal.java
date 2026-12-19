package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.CatsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CatStrollGoal extends WaterAvoidingRandomStrollGoal {
    private final BellTracker bells = new BellTracker();

    public CatStrollGoal(PathfinderMob cat, double speed, float probability) {
        super(cat, speed, probability);
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        Vec3 destination = super.getPosition();
        CatsConfig config = LibertyVillagersConfig.cats();
        if (destination == null || !config.catsStayNearBell) {
            return destination;
        }
        Optional<BlockPos> bell = bells.nearestBell(mob, config.catsMaxBellRange);
        if (bell.isPresent() && !bell.get().closerToCenterThan(destination, config.catsMaxBellRange)) {
            return LandRandomPos.getPosTowards(mob, 10, 7, Vec3.atLowerCornerOf(bell.get()));
        }
        return destination;
    }
}
