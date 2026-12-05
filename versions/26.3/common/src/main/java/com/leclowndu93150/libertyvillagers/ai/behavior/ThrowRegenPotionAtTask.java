package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ThrowRegenPotionAtTask extends HealTargetTask {
    private static final int COMPLETION_RANGE = 5;

    public ThrowRegenPotionAtTask() {
        super(COMPLETION_RANGE);
    }

    @Override
    protected List<? extends LivingEntity> getPossiblePatients(ServerLevel level, Villager villager) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        AABB area = villager.getBoundingBox().inflate(config.clericThrowsPotionsAtRange);
        List<LivingEntity> patients = new ArrayList<>();
        if (config.clericThrowsPotionsAtVillagers) {
            patients.addAll(level.getEntitiesOfClass(Villager.class, area));
        }
        if (config.clericThrowsPotionsAtPlayers) {
            patients.addAll(level.getEntitiesOfClass(Player.class, area));
        }
        return patients;
    }

    @Override
    protected void healTarget(ServerLevel level, Villager villager, LivingEntity patient) {
        Vec3 movement = patient.getDeltaMovement();
        double dx = patient.getX() + movement.x - villager.getX();
        double dy = patient.getEyeY() - 1.1F - villager.getY();
        double dz = patient.getZ() + movement.z - villager.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        Projectile.spawnProjectileUsingShoot(ThrownSplashPotion::new, level, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.REGENERATION),
                villager, dx, dy + horizontal * 0.2, dz, 0.75F, 8.0F);
        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.LINGERING_POTION_THROW,
                villager.getSoundSource(), 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
    }
}
