package ru.bedwarstraining;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandSource;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod(BedWarsTraining.MOD_ID)
public class BedWarsTraining {
    public static final String MOD_ID = "bedwarstraining";

    @Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientCommands {
        @SubscribeEvent
        public static void registerClientCommands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(
                LiteralArgumentBuilder.<CommandSource>literal("start")
                    .executes(context -> {
                        Minecraft minecraft = Minecraft.getInstance();
                        if (minecraft.screen == null) {
                            minecraft.setScreen(new TrainingScreen());
                        }
                        return 1;
                    })
            );
        }
    }
}
