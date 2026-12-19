package com.leclowndu93150.libertyvillagers.command;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class StatsBookMenu extends LecternMenu {
    private static final int BUTTON_TAKE_BOOK = 3;

    public StatsBookMenu(int containerId, ItemStack book) {
        super(containerId, new SimpleContainer(book), new SimpleContainerData(1));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id != BUTTON_TAKE_BOOK && super.clickMenuButton(player, id);
    }
}
