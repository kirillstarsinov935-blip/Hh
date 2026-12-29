package com.nothingleft.mod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.entity.player.ServerPlayerEntity;
import java.util.UUID;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;

import java.util.Comparator;
import java.util.List;

public class NothingLeftEntity extends MobEntity {
    private int followUpdateTick;
    private boolean followEnabled = true;
    private boolean guardEnabled = false;
    private UUID itemRequestPlayer;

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

    public void setFollowing(boolean enabled) {
        this.followEnabled = enabled;
        if (!enabled) this.getNavigation().stop();
    }

    public boolean isFollowing() {
        return followEnabled;
    }

    public void setGuardEnabled(boolean enabled) {
        this.guardEnabled = enabled;
    }

    public boolean isGuardEnabled() {
        return guardEnabled;
    }

    public void feedBread(PlayerEntity player) {
        if (player.getAbilities().instabuild) return;
        player.getMainHandItem().shrink(1);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide || this.isRemoved() || ++followUpdateTick < 10) {
            return;
        }
        followUpdateTick = 0;

        PlayerEntity owner = this.level.getNearestPlayer(this, 64.0D);
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            this.getNavigation().stop();
            return;
        }

        if (guardEnabled) {
            List<MobEntity> threats = this.level.getEntitiesOfClass(
                MobEntity.class, this.getBoundingBox().inflate(12.0D),
                mob -> mob.isAlive() && mob instanceof IMob
            );
            MobEntity threat = threats.stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
            if (threat != null) {
                this.getNavigation().stop();
                threat.setLastHurtByMob(this);
                threat.setHealth(0.0F);
                this.swing(net.minecraft.util.Hand.MAIN_HAND);
                return;
            }
        }

        if (!followEnabled) {
            this.getNavigation().stop();
            return;
        }

        double distance = this.distanceToSqr(owner);
        if (distance > 400.0D) {
            Vector3d look = owner.getLookAngle();
            double x = owner.getX() - look.x * 2.5D;
            double z = owner.getZ() - look.z * 2.5D;
            this.teleportTo(x, owner.getY(), z);
            this.getNavigation().stop();
        } else if (distance > 3.0D) {
            this.getNavigation().moveTo(owner, 1.05D);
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