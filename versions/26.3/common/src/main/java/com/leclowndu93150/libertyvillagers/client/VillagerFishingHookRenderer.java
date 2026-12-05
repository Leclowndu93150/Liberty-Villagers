package com.leclowndu93150.libertyvillagers.client;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;

public class VillagerFishingHookRenderer extends FishingHookRenderer {
    public VillagerFishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(FishingHook hook, Frustum culler, double cameraX, double cameraY, double cameraZ, float partialTicks) {
        if (hook.getOwner() instanceof Villager) {
            return hook.shouldRender(cameraX, cameraY, cameraZ);
        }
        return super.shouldRender(hook, culler, cameraX, cameraY, cameraZ, partialTicks);
    }

    @Override
    public void extractRenderState(FishingHook hook, FishingHookRenderState state, float partialTicks) {
        super.extractRenderState(hook, state, partialTicks);
        if (hook.getOwner() instanceof Villager villager) {
            float bodyYaw = Mth.lerp(partialTicks, villager.yBodyRotO, villager.yBodyRot) * Mth.DEG_TO_RAD;
            Vec3 hand = new Vec3(
                    Mth.lerp(partialTicks, villager.xo, villager.getX()) - Mth.sin(bodyYaw) * 0.4,
                    villager.yo + villager.getEyeHeight() + (villager.getY() - villager.yo) * partialTicks - 0.45,
                    Mth.lerp(partialTicks, villager.zo, villager.getZ()) + Mth.cos(bodyYaw) * 0.4);
            state.lineOriginOffset = hand.subtract(hook.getPosition(partialTicks).add(0.0, 0.25, 0.0));
        }
    }
}
