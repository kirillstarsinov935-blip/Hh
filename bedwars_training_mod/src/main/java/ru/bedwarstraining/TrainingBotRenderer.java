package ru.bedwarstraining;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.util.ResourceLocation;

public class TrainingBotRenderer extends MobRenderer<TrainingBotEntity, PlayerModel<TrainingBotEntity>> {
    private static final ResourceLocation STEVE_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/steve.png");

    public TrainingBotRenderer(EntityRendererManager manager) {
        super(manager, new PlayerModel<>(0.0F, false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TrainingBotEntity entity) {
        return STEVE_TEXTURE;
    }
}
