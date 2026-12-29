package com.nothingleft.mod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.world.World;

public class NothingLeftEntity extends MobEntity {
    public NothingLeftEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setNoAi(true);
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() { }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
