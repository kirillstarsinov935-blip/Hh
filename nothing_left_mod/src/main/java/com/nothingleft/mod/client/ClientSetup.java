package com.nothingleft.mod.client;

import com.nothingleft.mod.NothingLeftMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.glfw.GLFW;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = NothingLeftMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyBinding MOUNT_KEY = new KeyBinding(
        "key.nothingleft.mount", GLFW.GLFW_KEY_G, "key.categories.zzz_nothingleft");
    public static final KeyBinding MENU_KEY = new KeyBinding(
        "key.nothingleft.menu", GLFW.GLFW_KEY_R, "key.categories.zzz_nothingleft");
    public static final KeyBinding PET_KEY = new KeyBinding(
        "key.nothingleft.pet", GLFW.GLFW_KEY_H, "key.categories.zzz_nothingleft");
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RenderingRegistry.registerEntityRenderingHandler(
                NothingLeftMod.NOTHING_LEFT, NothingLeftRenderer::new);
            ClientRegistry.registerKeyBinding(MOUNT_KEY);
            ClientRegistry.registerKeyBinding(MENU_KEY);
            ClientRegistry.registerKeyBinding(PET_KEY);
        });
    }
}
