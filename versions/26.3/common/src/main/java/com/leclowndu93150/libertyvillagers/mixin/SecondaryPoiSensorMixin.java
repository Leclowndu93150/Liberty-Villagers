package com.leclowndu93150.libertyvillagers.mixin;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SecondaryPoiSensor.class)
public abstract class SecondaryPoiSensorMixin {
    @ModifyExpressionValue(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V", at = @At(value = "CONSTANT", args = "intValue=4"))
    private int libertyvillagers$horizontalMax(int original, @Local(argsOnly = true) Villager villager) {
        return horizontalRange(villager, original);
    }

    @ModifyExpressionValue(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V", at = @At(value = "CONSTANT", args = "intValue=-4"))
    private int libertyvillagers$horizontalMin(int original, @Local(argsOnly = true) Villager villager) {
        return -horizontalRange(villager, -original);
    }

    @ModifyExpressionValue(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V", at = @At(value = "CONSTANT", args = "intValue=2"))
    private int libertyvillagers$verticalMax(int original, @Local(argsOnly = true) Villager villager) {
        return verticalRange(villager, original);
    }

    @ModifyExpressionValue(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V", at = @At(value = "CONSTANT", args = "intValue=-2"))
    private int libertyvillagers$verticalMin(int original, @Local(argsOnly = true) Villager villager) {
        return -verticalRange(villager, -original);
    }

    @Unique
    private static int horizontalRange(Villager villager, int original) {
        Holder<VillagerProfession> profession = villager.getVillagerData().profession();
        if (profession.is(VillagerProfession.FARMER)) return LibertyVillagersConfig.professions().findCropRangeHorizontal;
        if (profession.is(VillagerProfession.FISHERMAN)) return LibertyVillagersConfig.professions().fishermanFindWaterRange;
        return original;
    }

    @Unique
    private static int verticalRange(Villager villager, int original) {
        return villager.getVillagerData().profession().is(VillagerProfession.FARMER)
                ? LibertyVillagersConfig.professions().findCropRangeVertical
                : original;
    }
}
