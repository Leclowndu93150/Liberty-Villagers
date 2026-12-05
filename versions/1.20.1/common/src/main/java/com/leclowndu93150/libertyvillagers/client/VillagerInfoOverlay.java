package com.leclowndu93150.libertyvillagers.client;

import com.leclowndu93150.libertyvillagers.command.VillagerInfo;
import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.UUID;

public final class VillagerInfoOverlay {
    private static final int WHITE = 0xFFFFFF;
    private static final int TEXT_PADDING = 2;
    private static final int BACKGROUND_PADDING = 2;

    private static volatile List<Component> lines = List.of();

    private VillagerInfoOverlay() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        HitResult hit = minecraft.hitResult;
        if (!LibertyVillagersConfig.debug().enableVillagerInfoOverlay || minecraft.level == null || hit == null) {
            lines = List.of();
            return;
        }

        IntegratedServer server = minecraft.getSingleplayerServer();
        ResourceKey<Level> dimension = minecraft.level.dimension();
        switch (hit.getType()) {
            case MISS -> lines = List.of();
            case BLOCK -> {
                BlockPos pos = ((BlockHitResult) hit).getBlockPos();
                if (server == null) {
                    lines = VillagerInfo.getBlockInfo(null, pos, minecraft.level.getBlockState(pos));
                } else {
                    server.execute(() -> {
                        ServerLevel level = server.getLevel(dimension);
                        if (level != null) lines = VillagerInfo.getBlockInfo(level, pos, level.getBlockState(pos));
                    });
                }
            }
            case ENTITY -> {
                Entity entity = ((EntityHitResult) hit).getEntity();
                if (server == null) {
                    lines = VillagerInfo.getEntityInfo(null, entity);
                } else {
                    UUID uuid = entity.getUUID();
                    server.execute(() -> {
                        ServerLevel level = server.getLevel(dimension);
                        Entity serverEntity = level == null ? null : level.getEntity(uuid);
                        if (serverEntity != null) lines = VillagerInfo.getEntityInfo(level, serverEntity);
                    });
                }
            }
        }
    }

    public static void render(GuiGraphics graphics) {
        List<Component> current = lines;
        if (current.isEmpty() || !LibertyVillagersConfig.debug().enableVillagerInfoOverlay) return;
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        int textWidth = current.stream().mapToInt(font::width).max().orElse(0) + TEXT_PADDING;
        int x = minecraft.getWindow().getGuiScaledWidth() - textWidth;
        int backdropWidth = x + textWidth / 2 - BACKGROUND_PADDING / 2;
        int y = TEXT_PADDING;
        int background = minecraft.options.getBackgroundColor(0.0F);
        for (Component line : current) {
            if (background != 0) {
                graphics.fill(x - BACKGROUND_PADDING, y - BACKGROUND_PADDING, x + backdropWidth + BACKGROUND_PADDING,
                        y + font.lineHeight + BACKGROUND_PADDING, FastColor.ARGB32.multiply(background, WHITE));
            }
            graphics.drawString(font, line, x, y, WHITE, true);
            y += font.lineHeight;
        }
    }
}
