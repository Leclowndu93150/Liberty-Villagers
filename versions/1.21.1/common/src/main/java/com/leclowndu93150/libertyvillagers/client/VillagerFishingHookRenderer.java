package com.leclowndu93150.libertyvillagers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.FishingHook;

public class VillagerFishingHookRenderer extends FishingHookRenderer {
    private static final RenderType HOOK_RENDER_TYPE = RenderType.entityCutout(ResourceLocation.withDefaultNamespace("textures/entity/fishing_hook.png"));
    private static final int LINE_SEGMENTS = 16;

    public VillagerFishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FishingHook hook, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (!(hook.getOwner() instanceof Villager villager)) {
            super.render(hook, yaw, partialTicks, poseStack, buffers, light);
            return;
        }

        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        PoseStack.Pose hookPose = poseStack.last();
        VertexConsumer hookBuffer = buffers.getBuffer(HOOK_RENDER_TYPE);
        hookVertex(hookBuffer, hookPose, light, 0.0F, 0, 0, 1);
        hookVertex(hookBuffer, hookPose, light, 1.0F, 0, 1, 1);
        hookVertex(hookBuffer, hookPose, light, 1.0F, 1, 1, 0);
        hookVertex(hookBuffer, hookPose, light, 0.0F, 1, 0, 0);
        poseStack.popPose();

        float bodyYaw = Mth.lerp(partialTicks, villager.yBodyRotO, villager.yBodyRot) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(bodyYaw);
        double cos = Mth.cos(bodyYaw);
        double handX = Mth.lerp(partialTicks, villager.xo, villager.getX()) - sin * 0.4;
        double handY = villager.yo + villager.getEyeHeight() + (villager.getY() - villager.yo) * partialTicks - 0.45;
        double handZ = Mth.lerp(partialTicks, villager.zo, villager.getZ()) + cos * 0.4;
        double hookX = Mth.lerp(partialTicks, hook.xo, hook.getX());
        double hookY = Mth.lerp(partialTicks, hook.yo, hook.getY()) + 0.25;
        double hookZ = Mth.lerp(partialTicks, hook.zo, hook.getZ());
        float dx = (float) (handX - hookX);
        float dy = (float) (handY - hookY);
        float dz = (float) (handZ - hookZ);

        VertexConsumer lineBuffer = buffers.getBuffer(RenderType.lines());
        PoseStack.Pose linePose = poseStack.last();
        for (int segment = 0; segment <= LINE_SEGMENTS; segment++) {
            lineSegment(dx, dy, dz, lineBuffer, linePose, (float) segment / LINE_SEGMENTS, (float) (segment + 1) / LINE_SEGMENTS);
        }
        poseStack.popPose();
    }

    private static void lineSegment(float x, float y, float z, VertexConsumer buffer, PoseStack.Pose pose, float start, float end) {
        float startX = x * start;
        float startY = y * (start * start + start) * 0.5F + 0.25F;
        float startZ = z * start;
        float deltaX = x * end - startX;
        float deltaY = y * (end * end + end) * 0.5F + 0.25F - startY;
        float deltaZ = z * end - startZ;
        float length = Mth.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
        deltaX /= length;
        deltaY /= length;
        deltaZ /= length;
        buffer.addVertex(pose.pose(), startX, startY, startZ).setColor(0, 0, 0, 255).setNormal(pose, deltaX, deltaY, deltaZ);
        if (start != 0.0F && start != 1.0F) {
            buffer.addVertex(pose.pose(), startX, startY, startZ).setColor(0, 0, 0, 255).setNormal(pose, deltaX, deltaY, deltaZ);
        }
    }

    private static void hookVertex(VertexConsumer buffer, PoseStack.Pose pose, int light, float x, int y, int u, int v) {
        buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
