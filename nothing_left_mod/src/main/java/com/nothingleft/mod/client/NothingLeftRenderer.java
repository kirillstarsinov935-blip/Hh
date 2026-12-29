package com.nothingleft.mod.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;

public class NothingLeftRenderer extends EntityRenderer<NothingLeftEntity> {
    private static final ResourceLocation TEXTURE =
        new ResourceLocation(NothingLeftMod.MODID, "textures/entity/nothing_left.png");

    public NothingLeftRenderer(EntityRendererManager manager) {
        super(manager);
        this.shadowRadius = 0.18F;
    }

    @Override
    public ResourceLocation getTextureLocation(NothingLeftEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(NothingLeftEntity entity, float entityYaw, float partialTicks,
                       MatrixStack stack, IRenderTypeBuffer buffers, int packedLight) {
        if (ClientKeyHandler.isOnShoulder(entity)) return;
        // Face the local player instead of leaving the flat companion sprite fixed in world space.
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            double dx = mc.player.getX() - entity.getX();
            double dz = mc.player.getZ() - entity.getZ();
            float faceYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            stack.pushPose();
            stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - faceYaw));
            drawSprite(stack, buffers, packedLight, 0.39F, 1.8F);
            stack.popPose();
        } else {
            drawSprite(stack, buffers, packedLight, 0.39F, 1.8F);
        }
        super.render(entity, entityYaw, partialTicks, stack, buffers, packedLight);
    }

    public static void renderOnShoulder(MatrixStack stack, IRenderTypeBuffer buffers, int packedLight) {
        stack.pushPose();
        // Slightly to the player's right and above the shoulder; keep the sprite upright.
        stack.translate(0.30D, 1.22D, 0.02D);
        net.minecraft.entity.Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera != null) stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - camera.yRot));
        drawSprite(stack, buffers, packedLight, 0.22F, 0.62F);
        stack.popPose();
    }

    private static void drawSprite(MatrixStack stack, IRenderTypeBuffer buffers, int packedLight,
                                   float halfWidth, float height) {
        stack.pushPose();
        IVertexBuilder builder = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        Matrix4f matrix = stack.last().pose();
        vertex(builder, matrix, -halfWidth, 0, 0, 0, 1, packedLight);
        vertex(builder, matrix, halfWidth, 0, 0, 1, 1, packedLight);
        vertex(builder, matrix, halfWidth, height, 0, 1, 0, packedLight);
        vertex(builder, matrix, -halfWidth, height, 0, 0, 0, packedLight);
        stack.popPose();
    }

    private static void vertex(IVertexBuilder builder, Matrix4f matrix, float x, float y,
                               float z, float u, float v, int light) {
        builder.vertex(matrix, x, y, z).color(255, 255, 255, 255).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
            .normal(0.0F, 0.0F, 1.0F).endVertex();
    }
}