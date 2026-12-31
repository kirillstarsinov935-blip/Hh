package ru.ultraboost;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.client.event.PlaySoundEvent;
import net.minecraft.util.SoundCategory;

@Mod(UltraBoost.MOD_ID)
public final class UltraBoost {
    public static final String MOD_ID = "ultraboost";
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue MUTE_MUSIC;
    public static final ForgeConfigSpec.BooleanValue EXTREME_PARTICLE_REDUCTION;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("performance");
        MUTE_MUSIC = builder.comment("Cancel background music sounds.")
                .define("muteMusic", true);
        EXTREME_PARTICLE_REDUCTION = builder.comment("Reserved for the particle optimization module; does not alter gameplay.")
                .define("extremeParticleReduction", false);
        builder.pop();
        CLIENT_SPEC = builder.build();
    }

    public UltraBoost() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        if (MUTE_MUSIC.get() && event.getSound() != null
                && event.getSound().getSource() == SoundCategory.MUSIC) {
            event.setResultSound(null);
        }
    }
}
