package com.nothingleft.mod;

import com.nothingleft.mod.command.NothingLeftCommand;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(NothingLeftMod.MODID)
public class NothingLeftMod {
    public static final String MODID = "nothingleft";
    public static EntityType<NothingLeftEntity> NOTHING_LEFT;

    public NothingLeftMod() {
        FMLJavaModLoadingContext.get().getModEventBus().register(this);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarting);
    }

    @SubscribeEvent
    public void registerEntities(RegistryEvent.Register<EntityType<?>> event) {
        NOTHING_LEFT = EntityType.Builder.<NothingLeftEntity>of(NothingLeftEntity::new, EntityClassification.MISC)
            .size(0.75F, 1.8F).trackingRange(64).updateInterval(2).setShouldReceiveVelocityUpdates(true)
            .build(new ResourceLocation(MODID, "nothing_left").toString());
        NOTHING_LEFT.setRegistryName(new ResourceLocation(MODID, "nothing_left"));
        event.getRegistry().register(NOTHING_LEFT);
    }

    private void onServerStarting(FMLServerStartingEvent event) {
        NothingLeftCommand.register(event.getCommandDispatcher());
    }
}
