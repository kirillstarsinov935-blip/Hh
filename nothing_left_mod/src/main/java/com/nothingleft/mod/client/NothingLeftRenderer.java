package com.nothingleft.mod.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.Minecraft;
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
        stack.pushPose();
        // Face the camera/player horizontally only; ignore camera pitch so the sprite stays upright.
        net.minecraft.entity.Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity != null) {
            stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - cameraEntity.getYRot()));
        } else {
            stack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            stack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        }

        float half = 0.39F;
        float height = 1.8F;
        Matrix4f matrix = stack.last().pose();
        IVertexBuilder vertexBuilder = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        vertex(vertexBuilder, matrix, -half, 0, 0, 0, 1, packedLight);
        vertex(vertexBuilder, matrix, half, 0, 0, 1, 1, packedLight);
        vertex(vertexBuilder, matrix, half, height, 0, 1, 0, packedLight);
        vertex(vertexBuilder, matrix, -half, height, 0, 0, 0, packedLight);

        stack.popPose();
        super.render(entity, entityYaw, partialTicks, stack, buffers, packedLight);
    }

    private static void vertex(IVertexBuilder builder, Matrix4f matrix, float x, float y,
                               float z, float u, float v, int light) {
        builder.vertex(matrix, x, y, z)
            .color(255, 255, 255, 255)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(0.0F, 0.0F, 1.0F)
            .endVertex();
    }
}
