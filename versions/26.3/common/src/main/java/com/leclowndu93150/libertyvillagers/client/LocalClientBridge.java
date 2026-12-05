package com.leclowndu93150.libertyvillagers.client;

import com.leclowndu93150.libertyvillagers.ClientBridge;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class LocalClientBridge implements ClientBridge {
    private static final int BOOK_LINE_WIDTH = 114;

    @Override
    public void openBook(ItemStack book) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            BookViewScreen.BookAccess access = BookViewScreen.BookAccess.fromItem(book);
            if (access != null) minecraft.gui.setScreen(new BookViewScreen(access));
        });
    }

    @Override
    public List<String> wrapText(String text) {
        List<String> lines = new ArrayList<>();
        Minecraft.getInstance().font.getSplitter().splitLines(text, BOOK_LINE_WIDTH, Style.EMPTY, true,
                (style, start, end) -> lines.add(text.substring(start, end)));
        return lines;
    }
}
