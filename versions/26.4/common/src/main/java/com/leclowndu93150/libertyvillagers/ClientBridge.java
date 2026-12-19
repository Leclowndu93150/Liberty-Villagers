package com.leclowndu93150.libertyvillagers;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface ClientBridge {
    void openBook(ItemStack book);

    List<String> wrapText(String text);
}
