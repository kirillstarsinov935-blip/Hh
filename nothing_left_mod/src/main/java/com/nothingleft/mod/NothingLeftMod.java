package com.nothingleft.mod;

import com.nothingleft.mod.command.NothingLeftCommand;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.GlobalEntityTypeAttributes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(NothingLeftMod.MODID)
public class NothingLeftMod {
    public static final String MODID = "nothingleft";
    public static EntityType<NothingLeftEntity> NOTHING_LEFT;

    public NothingLeftMod() {
        FMLJavaModLoadingContext.get().getModEventBus().register(this);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    @SubscribeEvent
    public void registerEntities(RegistryEvent.Register<EntityType<?>> event) {
        NOTHING_LEFT = EntityType.Builder.<NothingLeftEntity>of(NothingLeftEntity::new, EntityClassification.MISC)
            .sized(0.75F, 1.8F)
            .clientTrackingRange(64)
            .updateInterval(2)
            .setShouldReceiveVelocityUpdates(true)
            .build(new ResourceLocation(MODID, "nothing_left").toString());
        NOTHING_LEFT.setRegistryName(new ResourceLocation(MODID, "nothing_left"));
        event.getRegistry().register(NOTHING_LEFT);
    }

    @SubscribeEvent
    public void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() ->
            GlobalEntityTypeAttributes.put(NOTHING_LEFT, NothingLeftEntity.createAttributes().build()));
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        NothingLeftCommand.register(event.getDispatcher());
    }
}
