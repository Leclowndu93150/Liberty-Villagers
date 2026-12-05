package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class FeedTargetTask extends HealTargetTask {
    private static final int COMPLETION_RANGE = 3;

    private final Class<? extends Animal> animalClass;
    private final Set<Item> foods;

    public FeedTargetTask(Class<? extends Animal> animalClass, Set<Item> foods) {
        super(COMPLETION_RANGE);
        this.animalClass = animalClass;
        this.foods = foods;
    }

    @Override
    protected List<? extends LivingEntity> getPossiblePatients(ServerLevel level, Villager villager) {
        if (!villager.getInventory().hasAnyOf(foods)) {
            return List.of();
        }
        List<? extends Animal> animals = level.getEntitiesOfClass(animalClass,
                villager.getBoundingBox().inflate(LibertyVillagersConfig.professions().feedAnimalsRange));
        return animals.size() >= LibertyVillagersConfig.professions().feedMaxAnimals ? List.of() : animals;
    }

    @Override
    protected void healTarget(ServerLevel level, Villager villager, LivingEntity patient) {
        if (!(patient instanceof Animal animal) || !animal.canFallInLove()) {
            return;
        }
        SimpleContainer inventory = villager.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && foods.contains(stack.getItem())) {
                animal.setInLove(null);
                stack.shrink(1);
                return;
            }
        }
    }

    @Override
    protected boolean isValidPatient(@Nullable LivingEntity entity) {
        return entity instanceof Animal animal && animal.isAlive() && !animal.isInvisible() && !animal.isInvulnerable()
                && animal.canFallInLove() && !animal.isBaby();
    }
}
