package ru.bedwarstraining;

import net.minecraft.util.ResourceLocation;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.ai.attributes.GlobalEntityTypeAttributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

@Mod(BedWarsTraining.MOD_ID)
public class BedWarsTraining {
    public static final String MOD_ID = "bedwarstraining";
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, MOD_ID);
    public static final RegistryObject<EntityType<TrainingBotEntity>> TRAINING_BOT =
            ENTITY_TYPES.register("training_bot", () -> EntityType.Builder
                    .of(TrainingBotEntity::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.8F).clientTrackingRange(10).build(MOD_ID + ":training_bot"));
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public BedWarsTraining() {
        IEventBus modBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        ENTITY_TYPES.register(modBus);
        modBus.addListener(this::registerEntityAttributes);
        CHANNEL.registerMessage(0, OpenMenuPacket.class,
                OpenMenuPacket::encode, OpenMenuPacket::decode, OpenMenuPacket::handle);
        CHANNEL.registerMessage(1, StartModePacket.class,
                StartModePacket::encode, StartModePacket::decode, StartModePacket::handle);
        CHANNEL.registerMessage(2, OpenShopPacket.class,
                OpenShopPacket::encode, OpenShopPacket::decode, OpenShopPacket::handle);
        CHANNEL.registerMessage(3, BuyItemPacket.class,
                BuyItemPacket::encode, BuyItemPacket::decode, BuyItemPacket::handle);
        CHANNEL.registerMessage(4, StopTrainingPacket.class,
                StopTrainingPacket::encode, StopTrainingPacket::decode, StopTrainingPacket::handle);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(TRAINING_BOT.get(), TrainingBotEntity.createAttributes().build());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("start")
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrException();
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenMenuPacket());
                    return 1;
                }));
    }
}