package ru.bedwarstraining;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(BedWarsTraining.MOD_ID)
public class BedWarsTraining {
    public static final String MOD_ID = "bedwarstraining";

    @Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientCommands {
        @SubscribeEvent
        public static void onClientChat(ClientChatEvent event) {
            if ("/start".equalsIgnoreCase(event.getMessage().trim())) {
                event.setCanceled(true);
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.screen == null) {
                    minecraft.setScreen(new TrainingScreen());
                }
            }
        }
    }
}
