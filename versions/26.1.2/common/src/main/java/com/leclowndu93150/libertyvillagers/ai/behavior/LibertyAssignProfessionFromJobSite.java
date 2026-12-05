package com.leclowndu93150.libertyvillagers.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.Optional;

public final class LibertyAssignProfessionFromJobSite {
    private LibertyAssignProfessionFromJobSite() {
    }

    public static BehaviorControl<Villager> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.POTENTIAL_JOB_SITE), instance.registered(MemoryModuleType.JOB_SITE))
                .apply(instance, (potentialJobSite, jobSite) -> (level, villager, time) -> {
                    GlobalPos pos = instance.get(potentialJobSite);
                    double maxDistance = Math.max(2.0, VillagerConditions.minimumPoiDistance() + 1);
                    if (!pos.pos().closerToCenterThan(villager.position(), maxDistance) && !villager.assignProfessionWhenSpawned()) {
                        return false;
                    }
                    potentialJobSite.erase();
                    jobSite.set(pos);
                    level.broadcastEntityEvent(villager, (byte) 14);
                    if (!villager.getVillagerData().profession().is(VillagerProfession.NONE)) {
                        return true;
                    }
                    Optional.ofNullable(level.getServer().getLevel(pos.dimension()))
                            .flatMap(poiLevel -> poiLevel.getPoiManager().getType(pos.pos()))
                            .flatMap(poiType -> BuiltInRegistries.VILLAGER_PROFESSION.listElements()
                                    .filter(profession -> profession.value().heldJobSite().test(poiType))
                                    .findFirst())
                            .ifPresent(profession -> {
                                villager.setVillagerData(villager.getVillagerData().withProfession(profession));
                                villager.refreshBrain(level);
                            });
                    return true;
                }));
    }
}
