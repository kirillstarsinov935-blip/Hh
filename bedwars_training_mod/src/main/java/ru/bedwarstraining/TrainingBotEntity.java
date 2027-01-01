package ru.bedwarstraining;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.util.DamageSource;

/** Dedicated BedWars NPC. It is not a zombie and has no sunlight or undead behaviour. */
public class TrainingBotEntity extends CreatureEntity {
    public TrainingBotEntity(EntityType<? extends TrainingBotEntity> type, World world) {
        super(type, world);
        this.xpReward = 0;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public void tick() {
        super.tick();
        // Training opponents must not survive falling into the void.
        if (!this.level.isClientSide && this.isAlive() && this.getY() < -64.0D) {
            this.hurt(DamageSource.OUT_OF_WORLD, 1000.0F);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance <= 3.0F) return false;
        float fallDamage = (distance - 3.0F) * damageMultiplier;
        return this.hurt(DamageSource.FALL, fallDamage);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        // A training opponent must stay in the arena on Peaceful difficulty too.
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new LegacyMeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    /** Faster melee cadence for legacy-style combat. */
    private static final class LegacyMeleeAttackGoal extends MeleeAttackGoal {
        LegacyMeleeAttackGoal(TrainingBotEntity bot, double speed, boolean longMemory) {
            super(bot, speed, longMemory);
        }

        @Override
        protected int getAttackInterval() {
            return 6;
        }
    }
}
