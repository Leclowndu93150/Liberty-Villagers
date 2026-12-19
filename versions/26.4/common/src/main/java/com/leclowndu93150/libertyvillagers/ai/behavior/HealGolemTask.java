package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;

import java.util.List;

public class HealGolemTask extends HealTargetTask {
    private static final int COMPLETION_RANGE = 3;

    public HealGolemTask() {
        super(COMPLETION_RANGE);
    }

    @Override
    protected List<? extends LivingEntity> getPossiblePatients(ServerLevel level, Villager villager) {
        if (!LibertyVillagersConfig.professions().armorerHealsGolems) {
            return List.of();
        }
        return level.getEntitiesOfClass(IronGolem.class, villager.getBoundingBox().inflate(LibertyVillagersConfig.professions().armorerHealsGolemsRange));
    }

    @Override
    protected void healTarget(ServerLevel level, Villager villager, LivingEntity patient) {
        float pitch = 1.0F + (patient.getRandom().nextFloat() - patient.getRandom().nextFloat()) * 0.2F;
        patient.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, pitch);
        patient.heal(patient.getMaxHealth());
    }
}
