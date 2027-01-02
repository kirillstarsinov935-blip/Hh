package com.nothingleft.mod;

import com.nothingleft.mod.command.NothingLeftCommand;
import com.nothingleft.mod.entity.NothingLeftEntity;
import com.nothingleft.mod.network.ShoulderReleasePacket;
import com.nothingleft.mod.network.PettingPacket;
import com.nothingleft.mod.network.PettingStrokePacket;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import java.util.Optional;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.GlobalEntityTypeAttributes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraft.util.math.vector.Vector3d;

@Mod(NothingLeftMod.MODID)
public class NothingLeftMod {
    public static final String MODID = "nothingleft";
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(MODID, "main"), () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
    public static EntityType<NothingLeftEntity> NOTHING_LEFT;
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
    public static final RegistryObject<SoundEvent> SOUND_TELEPORT = registerSound("teleport");
    public static final RegistryObject<SoundEvent> SOUND_TYPING = registerSound("typing");
    public static final RegistryObject<SoundEvent> SOUND_TALK = registerSound("talk");
    public static final RegistryObject<SoundEvent> SOUND_ANGRY = registerSound("angry");
    public static final RegistryObject<SoundEvent> SOUND_HAPPY = registerSound("happy");
    public static final RegistryObject<SoundEvent> SOUND_RECONCILE = registerSound("reconcile");
    public static final RegistryObject<SoundEvent> SOUND_GLITCH = registerSound("glitch_ambient");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation id = new ResourceLocation(MODID, name);
        return SOUND_EVENTS.register(name, () -> new SoundEvent(id));
    }

    public NothingLeftMod() {
        FMLJavaModLoadingContext.get().getModEventBus().register(this);
        SOUND_EVENTS.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStopped);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerHurt);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingDeath);
    }

    @SubscribeEvent
    public void registerEntities(RegistryEvent.Register<EntityType<?>> event) {
        NOTHING_LEFT = EntityType.Builder.<NothingLeftEntity>of(NothingLeftEntity::new, EntityClassification.CREATURE)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(32)
            .updateInterval(10)
            .setShouldReceiveVelocityUpdates(true)
            .build(new ResourceLocation(MODID, "nothing_left").toString());
        NOTHING_LEFT.setRegistryName(new ResourceLocation(MODID, "nothing_left"));
        event.getRegistry().register(NOTHING_LEFT);
    }

    @SubscribeEvent
    public void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            GlobalEntityTypeAttributes.put(NOTHING_LEFT, NothingLeftEntity.createAttributes().build());
            NETWORK.registerMessage(0, ShoulderReleasePacket.class, ShoulderReleasePacket::encode,
                ShoulderReleasePacket::decode, ShoulderReleasePacket::handle);
            NETWORK.registerMessage(1, PettingPacket.class, PettingPacket::encode,
                PettingPacket::decode, PettingPacket::handle);
            NETWORK.registerMessage(2, PettingStrokePacket.class, PettingStrokePacket::encode,
                PettingStrokePacket::decode, PettingStrokePacket::handle);
        });
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        NothingLeftCommand.register(event.getDispatcher());
    }

    private static boolean spawnedThisSession = false;

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (player.getPersistentData().getBoolean("NothingLeft_Welcomed")) return;
        ServerWorld world = player.getLevel();

        // One companion per multiplayer server, shared by every player and dimension.
        // Check loaded entities in every dimension before creating a new one.
        boolean companionAlreadyExists = spawnedThisSession;
        if (!companionAlreadyExists && player.getServer() != null) {
            for (ServerWorld serverWorld : player.getServer().getAllLevels()) {
                if (serverWorld.getEntities()
                        .anyMatch(existing -> existing instanceof NothingLeftEntity && existing.isAlive())) {
                    companionAlreadyExists = true;
                    break;
                }
            }
        }
        if (companionAlreadyExists) {
            spawnedThisSession = true;
            player.getPersistentData().putBoolean("NothingLeft_Welcomed", true);
            return;
        }

        NothingLeftEntity entity = NOTHING_LEFT.create(world);
        if (entity == null) {
            return;
        }

        Vector3d look = player.getLookAngle();
        double x = player.getX() - look.x * 3.0D;
        double z = player.getZ() - look.z * 3.0D;
        BlockPos safePos = new BlockPos(x, player.getY(), z);
        entity.moveTo(safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D,
            player.yRot, 0.0F);
        entity.setOwner(player);
        if (world.addFreshEntity(entity)) {
            spawnedThisSession = true;
            player.getPersistentData().putBoolean("NothingLeft_Welcomed", true);
            entity.showSubtitle("Привет!");

        }
    }

    private void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntity();
        ServerWorld world = player.getLevel();
        // Protection is shared: any nearby Nothing_left reacts when any player is hurt.
        for (NothingLeftEntity entity : world.getEntitiesOfClass(NothingLeftEntity.class,
                player.getBoundingBox().inflate(32.0D))) {
            entity.startProtecting();
        }
    }

    private void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity killer = (ServerPlayerEntity) event.getSource().getEntity();
        if (killer.getServer() == null) return;
        ServerWorld world = killer.getLevel();
        for (NothingLeftEntity companion : world.getEntitiesOfClass(NothingLeftEntity.class,
                killer.getBoundingBox().inflate(64.0D),
                entity -> entity.isAlive() && entity.isOwner(killer))) {
            companion.reactToPlayerKill(event.getEntityLiving());
        }
    }

    private void onServerStopped(FMLServerStoppedEvent event) {
        spawnedThisSession = false;
    }
}