package com.leclowndu93150.libertyvillagers.ai.behavior;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.config.VillagersProfessionConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.TradeWithVillager;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public class LibertyTradeWithVillager extends TradeWithVillager {
    private static final double TRADE_DISTANCE_SQR = 5.0;
    private static final Set<Item> CHICKEN_FEED = Set.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS);

    @Override
    protected void tick(ServerLevel level, Villager villager, long time) {
        villager.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).ifPresent(target -> {
            if (target instanceof Villager other && villager.distanceToSqr(other) <= TRADE_DISTANCE_SQR) {
                shareWorkItems(villager, other);
            }
        });
        super.tick(level, villager, time);
    }

    private static void shareWorkItems(Villager villager, Villager other) {
        VillagersProfessionConfig config = LibertyVillagersConfig.professions();
        Holder<VillagerProfession> profession = other.getVillagerData().profession();
        boolean butcher = profession.is(VillagerProfession.BUTCHER);
        if (config.farmersHarvestPumpkins && profession.is(VillagerProfession.FARMER)) {
            throwHalfStack(villager, Set.of(Items.PUMPKIN), other);
        }
        if ((config.leatherworkersFeedCows && profession.is(VillagerProfession.LEATHERWORKER))
                || (config.butchersFeedCows && butcher)
                || (config.butchersFeedSheep && butcher)
                || (config.shepherdsFeedSheep && profession.is(VillagerProfession.SHEPHERD))) {
            throwHalfStack(villager, Set.of(Items.WHEAT), other);
        }
        if (config.butchersFeedPigs && butcher) {
            throwHalfStack(villager, Set.of(Items.CARROT, Items.POTATO), other);
        }
        if ((config.butchersFeedChickens && butcher) || (config.fletchersFeedChickens && profession.is(VillagerProfession.FLETCHER))) {
            throwHalfStack(villager, CHICKEN_FEED, other);
        }
        if (config.butchersFeedRabbits && butcher) {
            throwHalfStack(villager, Set.of(Items.CARROT), other);
        }
    }

    private static void throwHalfStack(Villager villager, Set<Item> items, LivingEntity target) {
        SimpleContainer inventory = villager.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty() || !items.contains(stack.getItem())) continue;
            int amount;
            if (stack.getCount() > stack.getMaxStackSize() / 2) {
                amount = stack.getCount() / 2;
            } else if (stack.getCount() > 24) {
                amount = stack.getCount() - 24;
            } else {
                continue;
            }
            stack.shrink(amount);
            BehaviorUtils.throwItem(villager, new ItemStack(stack.getItem(), amount), target.position());
            return;
        }
    }
}
