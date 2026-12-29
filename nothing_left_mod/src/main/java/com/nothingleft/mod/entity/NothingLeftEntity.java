package com.nothingleft.mod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

public class NothingLeftEntity extends MobEntity {
    private int followUpdateTick;

    public NothingLeftEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
        this.setInvulnerable(true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D)
            .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() { }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide || this.isRemoved() || ++followUpdateTick < 10) {
            return;
        }
        followUpdateTick = 0;

        List<PlayerEntity> players = this.level.getEntitiesOfClass(
            PlayerEntity.class, this.getBoundingBox().inflate(64.0D),
            player -> player.isAlive() && !player.isSpectator()
        );
        if (players.isEmpty()) {
            this.getNavigation().stop();
            return;
        }

        PlayerEntity target = players.stream()
            .min(Comparator.comparingDouble(this::distanceToSqr))
            .orElse(null);
        if (target == null) {
            return;
        }

        double distance = this.distanceToSqr(target);
        if (distance > 400.0D) {
            Vector3d look = target.getLookAngle();
            double x = target.getX() - look.x * 2.5D;
            double z = target.getZ() - look.z * 2.5D;
            this.teleportTo(x, target.getY(), z);
            this.getNavigation().stop();
        } else if (distance > 3.0D) {
            this.getNavigation().moveTo(target, 1.05D);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}