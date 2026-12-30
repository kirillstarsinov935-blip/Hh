package com.nothingleft.mod.client;

import com.nothingleft.mod.entity.NothingLeftEntity;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class NothingLeftModel extends EntityModel<NothingLeftEntity> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftLeg;
    private final ModelRenderer rightLeg;

    public NothingLeftModel() {
        texWidth = 135;
        texHeight = 360;

        body = new ModelRenderer(this);
        body.setPos(0.0F, 10.0F, 0.0F);
        body.texOffs(0, 105).addBox(-5.0F, -1.0F, -2.0F, 10.0F, 12.0F, 4.0F);

        head = new ModelRenderer(this);
        head.setPos(0.0F, 8.0F, 0.0F);
        head.texOffs(0, 0).addBox(-5.0F, -9.0F, -3.0F, 10.0F, 9.0F, 6.0F);

        rightArm = new ModelRenderer(this);
        rightArm.setPos(-5.0F, 10.0F, 0.0F);
        rightArm.texOffs(0, 120).addBox(-3.0F, -1.0F, -2.0F, 3.0F, 11.0F, 4.0F);

        leftArm = new ModelRenderer(this);
        leftArm.setPos(5.0F, 10.0F, 0.0F);
        leftArm.texOffs(15, 120).addBox(0.0F, -1.0F, -2.0F, 3.0F, 11.0F, 4.0F);

        rightLeg = new ModelRenderer(this);
        rightLeg.setPos(-2.2F, 21.0F, 0.0F);
        rightLeg.texOffs(0, 245).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 11.0F, 4.0F);

        leftLeg = new ModelRenderer(this);
        leftLeg.setPos(2.2F, 21.0F, 0.0F);
        leftLeg.texOffs(15, 245).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 11.0F, 4.0F);
    }

    @Override
    public void setupAnim(NothingLeftEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float walk = Math.min(1.0F, limbSwingAmount);
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 0.55F * walk;
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        rightArm.xRot = -swing * 0.55F;
        leftArm.xRot = swing * 0.55F;

        // Calm idle motion: almost still, with a tiny head lift and arm sway.
        float idle = MathHelper.sin(ageInTicks * 0.055F);
        head.xRot = headPitch * ((float)Math.PI / 180.0F) - 0.025F + idle * 0.018F;
        head.yRot = netHeadYaw * ((float)Math.PI / 180.0F);
        body.xRot = idle * 0.012F;
        leftArm.zRot = 0.025F + idle * 0.018F;
        rightArm.zRot = -0.025F - idle * 0.018F;

        // A distinct short "67" bounce and arm raise, triggered by the entity's talk animation.
        float beat = Math.max(0.0F, MathHelper.sin(ageInTicks * 0.9F));
        if (entity.isSixSevenAnimation()) {
            float sixSevenBeat = MathHelper.sin(ageInTicks * 0.75F);
            body.xRot = -0.10F + sixSevenBeat * 0.12F;
            head.xRot -= 0.10F;
            leftArm.xRot = -1.05F - Math.max(0.0F, sixSevenBeat) * 0.35F;
            rightArm.xRot = -1.05F - Math.max(0.0F, sixSevenBeat) * 0.35F;
            leftArm.zRot = 0.18F;
            rightArm.zRot = -0.18F;
            leftLeg.xRot = 0.10F;
            rightLeg.xRot = -0.10F;
        }

        if (entity.isAggressive()) {
            leftArm.xRot = -0.9F - beat * 0.18F;
            rightArm.xRot = -0.9F - beat * 0.18F;
            head.xRot -= 0.08F;
        }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.matrix.MatrixStack stack,
                               IVertexBuilder builder,
                               int light, int overlay, float red, float green, float blue, float alpha) {
        body.render(stack, builder, light, overlay, red, green, blue, alpha);
        head.render(stack, builder, light, overlay, red, green, blue, alpha);
        leftArm.render(stack, builder, light, overlay, red, green, blue, alpha);
        rightArm.render(stack, builder, light, overlay, red, green, blue, alpha);
        leftLeg.render(stack, builder, light, overlay, red, green, blue, alpha);
        rightLeg.render(stack, builder, light, overlay, red, green, blue, alpha);
    }
}
