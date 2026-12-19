package com.leclowndu93150.libertyvillagers.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHookRenderer.class)
public abstract class FishingHookRendererMixin {
    @Inject(method = "shouldRender(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z", at = @At("HEAD"), cancellable = true)
    private void libertyvillagers$renderVillagerHooks(FishingHook hook, Frustum culler, double cameraX, double cameraY, double cameraZ, float partialTicks, CallbackInfoReturnable<Boolean> cir) {
        if (hook.getOwner() instanceof Villager) {
            cir.setReturnValue(hook.shouldRender(cameraX, cameraY, cameraZ));
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;F)V", at = @At("RETURN"))
    private void libertyvillagers$villagerLineOrigin(FishingHook hook, FishingHookRenderState state, float partialTicks, CallbackInfo ci) {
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
