package ru.bedwarstraining;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import org.lwjgl.glfw.GLFW;

@Mod(BedWarsTraining.MOD_ID)
public class BedWarsTraining {
    public static final String MOD_ID = "bedwarstraining";
    public BedWarsTraining() { FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup); }
    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ClientRegistry.registerKeyBinding(Client.KEY));
    }
    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class Client {
        public static final KeyBinding KEY = new KeyBinding("key.bedwarstraining.open", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.misc");
        @SubscribeEvent public static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
            if (event.phase == net.minecraftforge.event.TickEvent.Phase.END && KEY.consumeClick() && net.minecraft.client.Minecraft.getInstance().screen == null) {
                net.minecraft.client.Minecraft.getInstance().setScreen(new TrainingScreen());
            }
        }
    }
}
