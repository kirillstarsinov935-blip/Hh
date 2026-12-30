package com.nothingleft.mod.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;

public class NothingLeftModel extends net.minecraft.client.renderer.entity.model.EntityModel<NothingLeftEntity> {
    // The supplied 135x360 artwork is one complete front-facing character,
    // not a cuboid UV atlas. Draw it as one correctly proportioned transparent quad.
    private static final float HALF_WIDTH = 0.3375F;
    private static final float HEIGHT = 1.8F;
    private float bob;
    private float sway;
    private float tilt;
    private float squashX = 1.0F;
    private float squashY = 1.0F;

    @Override
    public void setupAnim(NothingLeftEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // While sleeping the sprite must stay perfectly still; the renderer lays it flat on the bed.
        if (entity.isSleeping()) {
            bob = 0.0F;
            sway = 0.0F;
            tilt = 0.0F;
            return;
        }

        float walk = MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float phase = limbSwing * 0.3331F;
        bob = Math.abs(MathHelper.cos(phase * 2.0F)) * 0.035F * walk;
        sway = MathHelper.sin(phase) * 0.018F * walk;
        tilt = MathHelper.sin(phase) * 0.035F * walk;

        if (walk < 0.02F) {
            bob += MathHelper.sin(ageInTicks * 0.055F) * 0.006F;
            sway += MathHelper.sin(ageInTicks * 0.04F) * 0.003F;
        }

        // A clearly separate 67 animation: a short bounce and side-to-side tilt.
        if (entity.isSixSevenAnimation()) {
            float beat = MathHelper.sin(ageInTicks * 0.75F);
            bob += 0.055F + Math.max(0.0F, beat) * 0.035F;
            sway += MathHelper.sin(ageInTicks * 0.75F) * 0.025F;
            tilt += beat * 0.11F;
        }

        squashX = 1.0F;
        squashY = 1.0F;
        if (entity.isPettingStrokeActive()) {
            float petPhase = ageInTicks * 0.72F;
            sway += MathHelper.sin(petPhase) * 0.010F;
            tilt += MathHelper.sin(petPhase) * 0.012F;
            squashX = 1.012F;
            squashY = 0.988F;
        }

        if (entity.isAggressive()) {
            tilt += 0.035F;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder builder,
                               int light, int overlay,
                               float red, float green, float blue, float alpha) {
        stack.pushPose();
        stack.translate(sway, bob, 0.0D);
        stack.translate(0.0D, HEIGHT * 0.5D, 0.0D);
        stack.scale(squashX, squashY, 1.0F);
        stack.translate(0.0D, -HEIGHT * 0.5D, 0.0D);
        // Rotate around the middle so the feet do not swing around a distant pivot.
        stack.translate(0.0D, HEIGHT * 0.5D, 0.0D);
        stack.mulPose(Vector3f.ZP.rotationDegrees(tilt * 57.29578F));
        stack.translate(0.0D, -HEIGHT * 0.5D, 0.0D);

        Matrix4f matrix = stack.last().pose();
        int r = MathHelper.clamp((int)(red * 255.0F), 0, 255);
        int g = MathHelper.clamp((int)(green * 255.0F), 0, 255);
        int b = MathHelper.clamp((int)(blue * 255.0F), 0, 255);
        int a = MathHelper.clamp((int)(alpha * 255.0F), 0, 255);

        // Winding and normal face local -Z; the renderer turns that side toward the player.
        vertex(builder, matrix,  HALF_WIDTH, 0.0F, 0.0F, 1.0F, 1.0F, light, overlay, r, g, b, a);
        vertex(builder, matrix, -HALF_WIDTH, 0.0F, 0.0F, 0.0F, 1.0F, light, overlay, r, g, b, a);
        vertex(builder, matrix, -HALF_WIDTH, HEIGHT, 0.0F, 0.0F, 0.0F, light, overlay, r, g, b, a);
        vertex(builder, matrix,  HALF_WIDTH, HEIGHT, 0.0F, 1.0F, 0.0F, light, overlay, r, g, b, a);
        stack.popPose();
    }

    private static void vertex(IVertexBuilder builder, Matrix4f matrix,
                               float x, float y, float z, float u, float v,
                               int light, int overlay, int red, int green, int blue, int alpha) {
        builder.vertex(matrix, x, y, z)
            .color(red, green, blue, alpha)
            .uv(u, v)
            .overlayCoords(overlay)
            .uv2(light)
            .normal(0.0F, 0.0F, -1.0F)
            .endVertex();
    }
}
