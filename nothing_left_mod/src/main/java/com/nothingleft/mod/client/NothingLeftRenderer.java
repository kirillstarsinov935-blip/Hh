package com.nothingleft.mod.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

public class NothingLeftRenderer extends EntityRenderer<NothingLeftEntity> {
    private static final ResourceLocation TEXTURE =
        new ResourceLocation(NothingLeftMod.MODID, "textures/entity/nothing_left.png");
    private final NothingLeftModel model = new NothingLeftModel();

    public NothingLeftRenderer(EntityRendererManager manager) {
        super(manager);
        this.shadowRadius = 0.18F;
    }

    @Override
    public ResourceLocation getTextureLocation(NothingLeftEntity entity) {
        String[] skins = {"nothing_left.png", "skin_mini.png", "skin_furry.png", "skin_billy.png", "skin_tyan.png"};
        return new ResourceLocation(NothingLeftMod.MODID, "textures/entity/" + skins[entity.getSkinId()]);
    }

    @Override
    public void render(NothingLeftEntity entity, float entityYaw, float partialTicks,
                       MatrixStack stack, IRenderTypeBuffer buffers, int packedLight) {
        if (ClientKeyHandler.isOnShoulder(entity)) return;
        stack.pushPose();
        // The fourth skin is intentionally a small toy-sized companion.
        if (entity.getSkinId() == 1) stack.scale(0.48F, 0.48F, 0.48F);
        // While asleep, align the sprite with the bed instead of facing the camera.
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        float faceYaw = entity.yRot;
        if (!entity.isSleeping() && mc.player != null) {
            double dx = mc.player.getX() - entity.getX();
            double dz = mc.player.getZ() - entity.getZ();
            faceYaw = (float)(Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        } else if (entity.isSleeping()) {
            net.minecraft.block.BlockState bedState = entity.level.getBlockState(entity.blockPosition());
            if (bedState.getBlock() instanceof net.minecraft.block.BedBlock
                    && bedState.hasProperty(net.minecraft.block.BedBlock.FACING)) {
                faceYaw = bedState.getValue(net.minecraft.block.BedBlock.FACING).toYRot();
            }
        }
        // For a sleeping sprite, its top edge is the head. Point that edge
        // toward the BED HEAD direction (the previous 180-degree offset put
        // the feet at the pillow).
        stack.mulPose(Vector3f.YP.rotationDegrees(entity.isSleeping() ? -faceYaw : 180.0F - faceYaw));

        if (entity.isSleeping()) {
            // Keep the full character close to its normal size. The old 0.52
            // scale reduced a 1.8-block sprite to less than one block.
            // Rotate around the feet edge and place the whole sprite directly
            // on the mattress surface instead of floating above it.
            stack.translate(0.0D, 0.5625D, 0.0D);
            stack.scale(0.90F, 0.90F, 0.90F);
            stack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
        }
        float movement = entity.isSleeping() ? 0.0F
            : (float)Math.min(1.0D, Math.sqrt(entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().z * entity.getDeltaMovement().z) * 8.0D);
        model.setupAnim(entity, entity.tickCount * 0.6F, movement,
            entity.tickCount + partialTicks, 0.0F, 0.0F);
        model.renderToBuffer(stack, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(getTextureLocation(entity))),
            packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        renderWorkTool(entity, stack, buffers, packedLight);
        stack.popPose();
        super.render(entity, entityYaw, partialTicks, stack, buffers, packedLight);
    }

    private static void renderWorkTool(NothingLeftEntity entity, MatrixStack stack,
                                       IRenderTypeBuffer buffers, int packedLight) {
        int mode = entity.getHeldToolMode();
        net.minecraft.item.ItemStack tool = mode == 2
                ? new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_PICKAXE)
                : mode == 1 ? new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_AXE)
                : net.minecraft.item.ItemStack.EMPTY;
        if (tool.isEmpty()) return;
        stack.pushPose();
        // The character is a flat sprite, so render the tool in the same front
        // plane as the hand. GUI transform keeps the item facing the viewer
        // instead of turning it edge-on with a 3D player-arm transform.
        float itemPhase = entity.tickCount * 0.28F;
        float itemBob = (float)Math.sin(itemPhase) * 0.008F;
        // Anchor the handle lower and farther toward the character's right palm.
        // Keep the item sprite flat, but reduce its size so the grip does not cover the hand.
        stack.translate(0.225D, 0.675D + itemBob, -0.045D);
        stack.mulPose(Vector3f.ZP.rotationDegrees(-38.0F));
        stack.mulPose(Vector3f.XP.rotationDegrees(5.0F));
        stack.scale(0.36F, 0.36F, 0.36F);
        net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(
                tool,
                net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType.GUI,
                packedLight, OverlayTexture.NO_OVERLAY, stack, buffers);
        stack.popPose();
    }

    public static void renderOnShoulder(MatrixStack stack, IRenderTypeBuffer buffers, int packedLight) {
        stack.pushPose();
        stack.translate(0.0D, 1.72D, 0.0D);
        net.minecraft.entity.Entity camera = net.minecraft.client.Minecraft.getInstance().getCameraEntity();
        if (camera != null) stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - camera.yRot));
        drawShoulderSprite(stack, buffers, packedLight);
        stack.popPose();
    }

    private static void drawShoulderSprite(MatrixStack stack, IRenderTypeBuffer buffers, int packedLight) {
        IVertexBuilder builder = buffers.getBuffer(
            net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE));
        net.minecraft.util.math.vector.Matrix4f matrix = stack.last().pose();
        vertex(builder, matrix, -0.07125F, 0.0F, 0.0F, 0.0F, 1.0F, packedLight);
        vertex(builder, matrix, 0.07125F, 0.0F, 0.0F, 1.0F, 1.0F, packedLight);
        vertex(builder, matrix, 0.07125F, 0.38F, 0.0F, 1.0F, 0.0F, packedLight);
        vertex(builder, matrix, -0.07125F, 0.38F, 0.0F, 0.0F, 0.0F, packedLight);
    }

    private static void vertex(com.mojang.blaze3d.vertex.IVertexBuilder builder,
            net.minecraft.util.math.vector.Matrix4f matrix, float x, float y, float z,
            float u, float v, int light) {
        builder.vertex(matrix, x, y, z).color(255, 255, 255, 255).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
            .normal(0.0F, 0.0F, 1.0F).endVertex();
    }
}
