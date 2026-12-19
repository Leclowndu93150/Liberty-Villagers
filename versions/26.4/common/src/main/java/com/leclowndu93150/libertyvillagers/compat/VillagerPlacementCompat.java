package com.leclowndu93150.libertyvillagers.compat;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.npc.villager.Villager;
import org.jetbrains.annotations.Nullable;

public final class VillagerPlacementCompat {
    private static final String MOD_ID = "villager_placement";
    private static final String API_CLASS = "com.leclowndu93150.villager_placement.api.VillagerPlacementAPI";

    private VillagerPlacementCompat() {
    }

    @Nullable
    public static BehaviorControl<Villager> stayAtIdle() {
        return create("createStayAtIdleBehavior");
    }

    @Nullable
    public static BehaviorControl<Villager> returnToIdle() {
        return create("createReturnToIdleBehavior");
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static BehaviorControl<Villager> create(String factory) {
        if (!LibertyVillagers.isModLoaded(MOD_ID)) {
            return null;
        }
        try {
            return (BehaviorControl<Villager>) Class.forName(API_CLASS).getMethod(factory).invoke(null);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }
}
