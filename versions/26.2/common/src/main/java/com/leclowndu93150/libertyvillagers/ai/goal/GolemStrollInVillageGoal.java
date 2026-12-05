package com.leclowndu93150.libertyvillagers.ai.goal;

import com.leclowndu93150.libertyvillagers.config.GolemsConfig;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.util.AirRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class GolemStrollInVillageGoal extends GolemRandomStrollInVillageGoal {
    private static final int RANDOM_POS_XY_DISTANCE = 10;
    private static final int RANDOM_POS_Y_DISTANCE = 7;
    private static final double RETURN_ANGLE = (float) Math.PI / 10.0F;

    private final BellTracker bells = new BellTracker();

    public GolemStrollInVillageGoal(PathfinderMob golem, double speed) {
        super(golem, speed);
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        Vec3 destination = vanillaPosition();
        if (destination == null) {
            return null;
        }
        GolemsConfig config = LibertyVillagersConfig.golems();
        if (config.golemStayNearBell) {
            Optional<BlockPos> bell = bells.nearestBell(mob, config.golemMaxBellRange);
            if (bell.isPresent() && !bell.get().closerToCenterThan(destination, config.golemMaxBellRange)) {
                return AirRandomPos.getPosTowards(mob, RANDOM_POS_XY_DISTANCE, RANDOM_POS_Y_DISTANCE, 0, Vec3.atBottomCenterOf(bell.get()), RETURN_ANGLE);
            }
        }
        if (config.golemsAvoidWater && !mob.level().getFluidState(BlockPos.containing(destination)).isEmpty()) {
            return AirRandomPos.getPosTowards(mob, RANDOM_POS_XY_DISTANCE, RANDOM_POS_Y_DISTANCE, 0, destination, RETURN_ANGLE);
        }
        return destination;
    }

    @Nullable
    private Vec3 vanillaPosition() {
        float choice = mob.level().getRandom().nextFloat();
        if (mob.level().getRandom().nextFloat() < 0.3F) {
            return positionTowardsAnywhere();
        }
        Vec3 position;
        if (choice < 0.7F) {
            position = positionTowardsVillagerWhoWantsGolem();
            if (position == null) position = positionTowardsPoi();
        } else {
            position = positionTowardsPoi();
            if (position == null) position = positionTowardsVillagerWhoWantsGolem();
        }
        return position == null ? positionTowardsAnywhere() : position;
    }

    @Nullable
    private Vec3 positionTowardsAnywhere() {
        return LandRandomPos.getPos(mob, RANDOM_POS_XY_DISTANCE, RANDOM_POS_Y_DISTANCE);
    }

    @Nullable
    private Vec3 positionTowardsVillagerWhoWantsGolem() {
        ServerLevel level = (ServerLevel) mob.level();
        List<Villager> villagers = level.getEntities(EntityTypes.VILLAGER,
                mob.getBoundingBox().inflate(LibertyVillagersConfig.pathfinding().findPOIRange),
                villager -> villager.wantsToSpawnGolem(level.getGameTime()));
        if (villagers.isEmpty()) {
            return null;
        }
        Villager villager = villagers.get(level.getRandom().nextInt(villagers.size()));
        return LandRandomPos.getPosTowards(mob, RANDOM_POS_XY_DISTANCE, RANDOM_POS_Y_DISTANCE, villager.position());
    }

    @Nullable
    private Vec3 positionTowardsPoi() {
        ServerLevel level = (ServerLevel) mob.level();
        List<SectionPos> sections = SectionPos.cube(SectionPos.of(mob), 2).filter(section -> level.sectionsToVillage(section) == 0).toList();
        if (sections.isEmpty()) {
            return null;
        }
        SectionPos section = sections.get(level.getRandom().nextInt(sections.size()));
        List<BlockPos> pois = level.getPoiManager().getInRange(holder -> true, section.center(), 8, PoiManager.Occupancy.IS_OCCUPIED)
                .map(PoiRecord::getPos)
                .toList();
        if (pois.isEmpty()) {
            return null;
        }
        BlockPos poi = pois.get(level.getRandom().nextInt(pois.size()));
        return LandRandomPos.getPosTowards(mob, RANDOM_POS_XY_DISTANCE, RANDOM_POS_Y_DISTANCE, Vec3.atBottomCenterOf(poi));
    }
}
