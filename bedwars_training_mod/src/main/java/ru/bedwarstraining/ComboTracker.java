package ru.bedwarstraining;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BedWarsTraining.MOD_ID, value = Dist.CLIENT)
public final class ComboTracker {
    private ComboTracker() {}

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Entity target = event.getTarget();
        if (target instanceof LivingEntity && !target.isAlive()) {
            TrainingStats.recordMiss();
            return;
        }
        if (target instanceof LivingEntity) {
            TrainingStats.recordHit();
        }
    }
}
