package com.nothingleft.mod.entity;

import com.nothingleft.mod.NothingLeftMod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.nbt.ListNBT;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

public class NothingLeftEntity extends MobEntity {
    private static final DataParameter<String> SUBTITLE = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.STRING);
    private static final DataParameter<Integer> MOOD = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> FATIGUE = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> SIX_SEVEN = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> PETTING = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> PETTING_STROKE = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> HELD_TOOL_MODE = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> SKIN_ID = EntityDataManager.defineId(NothingLeftEntity.class, DataSerializers.INT);
    private UUID pettingPlayer;
    private int mood = 50;
    private int sixSevenTicks;
    private int followUpdateTick;
    private int idleActionCooldown;
    private int wanderTicks;
    private boolean wandering;
    private UUID wanderPermissionPlayer;
    private boolean wanderPermissionPending;
    private boolean wanderPermissionGranted;
    private double wanderX;
    private double wanderY;
    private double wanderZ;
    private int angerAttackCooldown;
    private UUID angryPlayer;
    private UUID ownerPlayer;
    private int protectionTicks;
    private int protectionScanTick;
    private int guardScanTick;
    private MobEntity guardTarget;
    private int guardAttackCooldown;
    private Vector3d guardLastPosition;
    private int guardStuckTicks;
    private int forcedChunkX = Integer.MIN_VALUE;
    private int forcedChunkZ = Integer.MIN_VALUE;
    private boolean followEnabled = true;
    private boolean guardEnabled = false;
    private UUID itemRequestPlayer;
    private String subtitleText = "";
    private int subtitleIndex;
    private int subtitleTicks;
    private int subtitleHold;
    private int environmentScanTick;
    private int nextEnvironmentScanTicks = 600;
    private int ambientDialogueTick;
    private int nextAmbientDialogueTicks = 600;
    private int environmentCooldown;
    private BlockPos lastBuildReactionPos;
    private int buildReactionCooldown;
    private String lastEnvironment = "";
    private boolean houseHelpOffered;
    private final NonNullList<ItemStack> companionInventory = NonNullList.withSize(27, ItemStack.EMPTY);
    private boolean woodGathering;
    private int woodGatherTick;
    private BlockPos woodTarget;
    private int woodBreakProgress;
    private int woodBlocksBroken;
    private int woodTravelTicks;
    private final Set<Long> unreachableWoodTargets = new HashSet<>();
    private boolean woodNoTreeNoticeShown;
    private int tiredTicks;
    private long tiredMillis;
    private long lastFatigueMillis;
    private int nightWalkTicks;
    private double lastOwnerWalkX = Double.NaN;
    private double lastOwnerWalkZ = Double.NaN;
    private int ownerStillTicks;
    private int nextHomeWalkTicks = -1;
    private boolean autonomousHomeWalk;
    private int homeWalkStayTicks;
    private BlockPos nightWalkTarget;
    private BlockPos nightWalkOrigin;
    private boolean nightWalkReturning;
    private int sleepTicks;
    private int sleepWakeCooldown;
    private boolean companionSleeping;
    private boolean sleepRequested;
    private BlockPos sleepingBedPos;
    private boolean sleepingWithOwner;
    private int repairScanTick;
    private boolean miningEnabled;
    private BlockPos miningTarget;
    private int miningProgress;
    private int miningTravelTicks;
    private int miningSearchTick;
    private boolean oreScanActive;
    private int oreScanCursor;
    private int oreScanCenterChunkX;
    private int oreScanCenterChunkZ;
    private BlockPos oreScanBestTarget;
    private double oreScanBestDistance = Double.MAX_VALUE;
    private int miningNoOreNoticeCooldown;
    private BlockPos miningCaveTarget;
    private int miningCaveTravelTicks;
    private int miningCaveCooldown;
    private final Set<Long> visitedCavePositions = new HashSet<>();
    private final Set<Long> unreachableMiningTargets = new HashSet<>();
    private int workPauseTicks;
    private int workMoodCheckTick;
    private int helpOfferTimer = 12000;
    private UUID helpOfferPlayer;
    private boolean helpOfferPending;
    private int helpOfferPendingTicks;
    private boolean resumeWoodAfterPause;
    private boolean resumeMiningAfterPause;
    private int starGazeCooldown;
    private int starGazeTicks;
    private boolean nightWalking;
    private boolean manualWalk;
    private int woodDialogueCooldown;
    private BlockPos trackedOpenDoor;
    private int doorCloseDelay;
    private int navigationRefreshTick;
    private Vector3d lastStuckCheckPosition;
    private int stuckCheckTicks;
    private int stuckTicks;
    private int itemPickupTick;
    private final Map<Item, Integer> itemReactionCooldowns = new HashMap<>();
    private int hostileKillsSinceComment;
    private int peacefulKillsSinceComment;
    private boolean creativeStateKnown;
    private boolean lastCreativeMode;
    private int pettingStrokeCooldown;
    private int pettingStrokeActiveTicks;
    private int pettingSoundCooldown;
    private int glitchSoundCooldown = 600;

    public NothingLeftEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
        this.setInvulnerable(true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.48D)
            .add(Attributes.FOLLOW_RANGE, 64.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override protected void registerGoals() { }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SUBTITLE, "");
        this.entityData.define(MOOD, 50);
        this.entityData.define(FATIGUE, 0);
        this.entityData.define(SIX_SEVEN, false);
        this.entityData.define(PETTING, false);
        this.entityData.define(PETTING_STROKE, false);
        this.entityData.define(HELD_TOOL_MODE, 0);
        this.entityData.define(SKIN_ID, 0);
    }

    public String getSubtitleText() { return this.entityData.get(SUBTITLE); }
    public int getMood() { return this.entityData.get(MOOD); }
    public int getFatiguePercent() { return this.entityData.get(FATIGUE); }
    public boolean isMiningTaskActive() { return miningEnabled; }
    public boolean isWoodTaskActive() { return woodGathering; }
    public int getHeldToolMode() { return this.entityData.get(HELD_TOOL_MODE); }
    public int getSkinId() { return this.entityData.get(SKIN_ID); }
    public void setSkinId(int skinId) { this.entityData.set(SKIN_ID, Math.max(0, Math.min(4, skinId))); }
    public int getInventoryUsedSlots() {
        int used = 0;
        for (ItemStack stack : companionInventory) if (!stack.isEmpty()) used++;
        return used;
    }
    public String getCurrentActivityText() {
        if (companionSleeping) return "Спит";
        if (angryPlayer != null) return "Обижен, преследует игрока";
        if (workPauseTicks > 0) return "Отдыхает от работы";
        if (miningEnabled) return miningCaveTarget != null ? "Идёт к пещере" : "Добывает руду";
        if (woodGathering) return "Собирает древесину";
        if (guardEnabled || protectionTicks > 0) return "Защищает игрока";
        if (nightWalking) return "Гуляет";
        if (followEnabled) return "Следует за игроком";
        return "Ожидает";
    }
    public String getRelationshipText() {
        if (mood < 20) return "Сильно обижен";
        if (mood < 40) return "Недоволен";
        if (mood < 60) return "Нейтрально";
        if (mood < 80) return "Дружелюбно";
        return "Очень дружелюбно";
    }
    public boolean isSixSevenAnimation() { return this.entityData.get(SIX_SEVEN); }
    public boolean isBeingPetted() { return this.entityData.get(PETTING); }
    public boolean isPettingStrokeActive() { return this.entityData.get(PETTING_STROKE); }
    public boolean startPetting(PlayerEntity player) {
        if (this.level.isClientSide || !this.isAlive() || player == null
                || this.distanceToSqr(player) > 20.25D
                || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()
                || (pettingPlayer != null && !pettingPlayer.equals(player.getUUID()))) return false;
        pettingPlayer = player.getUUID();
        this.entityData.set(PETTING, true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setDeltaMovement(Vector3d.ZERO);
        this.hasImpulse = true;
        return true;
    }
    public void stopPetting(PlayerEntity player) {
        if (this.level.isClientSide || player == null || pettingPlayer == null
                || !pettingPlayer.equals(player.getUUID())) return;
        pettingPlayer = null;
        this.entityData.set(PETTING, false);
    }

    /** Validates a real cursor drag and reacts without swinging the player's arm. */
    public boolean handlePettingStroke(PlayerEntity player) {
        if (this.level.isClientSide || player == null
                || pettingPlayer == null || !pettingPlayer.equals(player.getUUID())
                || !player.isAlive() || player.isSpectator()
                || this.distanceToSqr(player) > 25.0D
                || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()
                || pettingStrokeCooldown > 0) return false;
        pettingStrokeCooldown = 8;
        pettingStrokeActiveTicks = 12;
        this.entityData.set(PETTING_STROKE, true);
        changeMood(1);
        if (pettingSoundCooldown <= 0) {
            playHappySound();
            pettingSoundCooldown = 24;
        }
        if (this.random.nextInt(5) == 0) {
            String[] reactions = {"Хех... приятно!", "Ой, щекотно!", "Мне нравится :)", "Ещё немного!", "Хи-хи!"};
            showSubtitle(reactions[this.random.nextInt(reactions.length)]);
        }
        if (this.random.nextInt(4) == 0) spawnHappyHearts();
        return true;
    }
    private void triggerSixSevenAnimation() { sixSevenTicks = 40; this.entityData.set(SIX_SEVEN, true); }
    public void changeMood(int amount) {
        this.mood = Math.max(0, Math.min(100, this.mood + amount));
        this.entityData.set(MOOD, this.mood);
    }

    public void setOwner(PlayerEntity player) { this.ownerPlayer = player.getUUID(); }

    public boolean isOwner(PlayerEntity player) {
        return ownerPlayer != null && ownerPlayer.equals(player.getUUID());
    }

    public void startProtecting() {
        this.protectionTicks = 200;
        // Damage-triggered protection is temporary; do not turn permanent guard mode on.
        if (!guardEnabled) {
            // Preserve a previously paused job when several hits extend protection.
            if (woodGathering || miningEnabled) {
                resumeWoodAfterPause = woodGathering;
                resumeMiningAfterPause = miningEnabled;
            }
            woodGathering = false;
            miningEnabled = false;
            woodTarget = null;
            miningTarget = null;
            miningCaveTarget = null;
            woodBreakProgress = 0;
            miningProgress = 0;
            woodTravelTicks = 0;
            miningTravelTicks = 0;
            this.getNavigation().stop();
        }
    }

    private void keepCurrentChunkLoaded() {
        if (!(this.level instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) this.level;
        int chunkX = this.blockPosition().getX() >> 4;
        int chunkZ = this.blockPosition().getZ() >> 4;
        if (chunkX == forcedChunkX && chunkZ == forcedChunkZ) return;
        if (forcedChunkX != Integer.MIN_VALUE) {
            ForgeChunkManager.forceChunk(world, NothingLeftMod.MODID, this.getUUID(), forcedChunkX, forcedChunkZ, false, true);
        }
        ForgeChunkManager.forceChunk(world, NothingLeftMod.MODID, this.getUUID(), chunkX, chunkZ, true, true);
        forcedChunkX = chunkX;
        forcedChunkZ = chunkZ;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (ownerPlayer != null) tag.putUUID("OwnerPlayer", ownerPlayer);
        tag.putInt("SkinId", getSkinId());
        tag.putInt("Mood", mood);
        tag.putBoolean("WoodGathering", woodGathering);
        tag.putBoolean("MiningEnabled", miningEnabled);
        tag.putInt("TiredTicks", tiredTicks);
        tag.putLong("TiredMillis", tiredMillis);
        tag.putBoolean("SleepRequested", sleepRequested);
        tag.putBoolean("HouseHelpOffered", houseHelpOffered);
        long[] visitedCaves = new long[visitedCavePositions.size()];
        int visitedIndex = 0;
        for (Long packed : visitedCavePositions) visitedCaves[visitedIndex++] = packed;
        tag.putLongArray("VisitedCavePositions", visitedCaves);
        long[] unreachableTargets = new long[unreachableMiningTargets.size()];
        int unreachableIndex = 0;
        for (Long packed : unreachableMiningTargets) unreachableTargets[unreachableIndex++] = packed;
        tag.putLongArray("UnreachableMiningTargets", unreachableTargets);
        long[] unreachableWood = new long[unreachableWoodTargets.size()];
        int unreachableWoodIndex = 0;
        for (Long packed : unreachableWoodTargets) unreachableWood[unreachableWoodIndex++] = packed;
        tag.putLongArray("UnreachableWoodTargets", unreachableWood);
        ListNBT storedItems = new ListNBT();
        for (int slot = 0; slot < companionInventory.size(); slot++) {
            ItemStack stack = companionInventory.get(slot);
            if (!stack.isEmpty()) {
                CompoundNBT itemTag = new CompoundNBT();
                itemTag.putInt("Slot", slot);
                stack.save(itemTag);
                storedItems.add(itemTag);
            }
        }
        tag.put("CompanionInventory", storedItems);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerPlayer")) ownerPlayer = tag.getUUID("OwnerPlayer");
        setSkinId(tag.contains("SkinId") ? tag.getInt("SkinId") : 0);
        mood = tag.contains("Mood") ? Math.max(0, Math.min(100, tag.getInt("Mood"))) : 50;
        this.entityData.set(MOOD, mood);
        woodGathering = tag.getBoolean("WoodGathering");
        miningEnabled = tag.getBoolean("MiningEnabled");
        miningTarget = null;
        miningProgress = 0;
        miningSearchTick = 0;
        tiredTicks = tag.contains("TiredTicks") ? Math.max(0, tag.getInt("TiredTicks")) : 0;
        tiredMillis = tag.contains("TiredMillis") ? Math.max(0L, tag.getLong("TiredMillis")) : tiredTicks * 50L;
        sleepRequested = tag.getBoolean("SleepRequested");
        houseHelpOffered = tag.getBoolean("HouseHelpOffered");
        lastFatigueMillis = System.currentTimeMillis();
        visitedCavePositions.clear();
        for (long packed : tag.getLongArray("VisitedCavePositions")) visitedCavePositions.add(packed);
        unreachableMiningTargets.clear();
        for (long packed : tag.getLongArray("UnreachableMiningTargets")) unreachableMiningTargets.add(packed);
        unreachableWoodTargets.clear();
        for (long packed : tag.getLongArray("UnreachableWoodTargets")) unreachableWoodTargets.add(packed);
        for (int slot = 0; slot < companionInventory.size(); slot++) companionInventory.set(slot, ItemStack.EMPTY);
        ListNBT storedItems = tag.getList("CompanionInventory", 10);
        for (int i = 0; i < storedItems.size(); i++) {
            CompoundNBT itemTag = storedItems.getCompound(i);
            int slot = itemTag.getInt("Slot");
            if (slot >= 0 && slot < companionInventory.size()) companionInventory.set(slot, ItemStack.of(itemTag));
        }
    }

    public void setAngryAt(PlayerEntity player) {
        this.angryPlayer = player.getUUID();
        this.stopAllWork();
        this.followEnabled = false;
        this.setTarget(null);
        this.getNavigation().stop();
        this.playSound(NothingLeftMod.SOUND_ANGRY.get(), 0.72F, 0.72F);
        this.playSound(NothingLeftMod.SOUND_TALK.get(), 0.38F, 0.55F);
    }

    public void forgivePlayer(PlayerEntity player) {
        if (angryPlayer != null && angryPlayer.equals(player.getUUID())) angryPlayer = null;
        this.setTarget(null);
        this.setFollowing(true);
        this.playSound(NothingLeftMod.SOUND_RECONCILE.get(), 0.55F, 1.0F);
    }

    public boolean isAngryAt(PlayerEntity player) {
        return angryPlayer != null && angryPlayer.equals(player.getUUID());
    }

    public void playHappySound() {
        if (!this.level.isClientSide) this.playSound(NothingLeftMod.SOUND_HAPPY.get(), 0.45F, 1.0F);
    }

    // Quiet, occasional digital chirps. Pause them while Nothing_left is talking,
    // being petted, sleeping, or farther than 16 blocks from the owner.
    private void tickGlitchAmbient(PlayerEntity owner) {
        if (owner == null || !owner.isAlive() || this.distanceToSqr(owner) > 256.0D
                || companionSleeping || pettingPlayer != null || !subtitleText.isEmpty()) return;
        if (glitchSoundCooldown > 0) {
            glitchSoundCooldown--;
            return;
        }
        float pitch = 0.88F + this.random.nextFloat() * 0.32F;
        this.playSound(NothingLeftMod.SOUND_GLITCH.get(), 0.16F, pitch);
        // 25–35 seconds at 20 ticks per second: roughly one sound every 30 seconds.
        glitchSoundCooldown = 500 + this.random.nextInt(201);
    }

    public boolean mountPlayer(PlayerEntity player) {
        this.setFollowing(false);
        return this.startRiding(player, true);
    }

    @Override public boolean isInvulnerableTo(DamageSource source) { return true; }

    public void setFollowing(boolean enabled) {
        this.followEnabled = enabled;
        if (enabled) {
            // Following the owner takes priority over every gathering/mining task.
            stopAllWork();
            this.getNavigation().stop();
        } else {
            this.getNavigation().stop();
            this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
        }
    }
    public boolean isFollowing() { return followEnabled; }
    public void setGuardEnabled(boolean enabled) {
        this.guardEnabled = enabled;
        if (enabled) {
            // Combat takes priority over gathering so the companion does not keep
            // mining or chopping while the player is asking for protection.
            woodGathering = false;
            miningEnabled = false;
            woodTarget = null;
            miningTarget = null;
            miningCaveTarget = null;
            woodBreakProgress = 0;
            miningProgress = 0;
            woodTravelTicks = 0;
            miningTravelTicks = 0;
            workPauseTicks = 0;
            resumeWoodAfterPause = false;
            resumeMiningAfterPause = false;
        } else {
            guardTarget = null;
            guardAttackCooldown = 0;
            protectionTicks = 0;
            this.setTarget(null);
            this.getNavigation().stop();
        }
    }
    public boolean isGuardEnabled() { return guardEnabled; }

    public void setWoodGathering(boolean enabled) {
        woodGathering = enabled;
        woodGatherTick = 0;
        woodTarget = null;
        woodBreakProgress = 0;
        woodTravelTicks = 0;
        woodNoTreeNoticeShown = false;
        if (enabled) unreachableWoodTargets.clear();
    }

    private void prepareHouseSupplies(PlayerEntity owner) {
        if (!(owner instanceof ServerPlayerEntity)) return;
        ItemStack[] supplies = {
            new ItemStack(Blocks.GLASS, 64), new ItemStack(Blocks.GLASS, 64),
            new ItemStack(Blocks.OAK_PLANKS, 64), new ItemStack(Blocks.OAK_PLANKS, 64),
            new ItemStack(Blocks.COBBLESTONE, 64), new ItemStack(Blocks.COBBLESTONE, 64)
        };
        ServerPlayerEntity player = (ServerPlayerEntity) owner;
        for (ItemStack supply : supplies) {
            ItemStack offered = supply.copy();
            if (!player.addItem(offered) && !offered.isEmpty()) player.drop(offered, false);
        }
        showSubtitle("Я принёс тебе стекло, доски и булыжник. По две стака каждого!");
    }

    private BlockPos findMiningApproach(BlockPos target) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int[][] offsets = {{1,0,0},{-1,0,0},{0,0,1},{0,0,-1},{0,1,0}};
        for (int[] offset : offsets) {
            BlockPos feet = target.offset(offset[0], offset[1], offset[2]);
            BlockPos head = feet.above();
            BlockPos floor = feet.below();
            if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(head) || !this.level.hasChunkAt(floor)) continue;
            if (!this.level.getFluidState(feet).isEmpty() || !this.level.getFluidState(head).isEmpty()) continue;
            if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()
                    || !this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()
                    || this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;
            double dx = feet.getX() + 0.5D - this.getX();
            double dy = feet.getY() - this.getY();
            double dz = feet.getZ() + 0.5D - this.getZ();
            if (!this.level.noCollision(this, this.getBoundingBox().move(dx, dy, dz))) continue;
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < bestDistance) { bestDistance = distance; best = feet.immutable(); }
        }
        return best;
    }

    private boolean tickMining(PlayerEntity owner) {
        if (!miningEnabled) return false;
        if (!(this.level instanceof ServerWorld)) return true;
        // Mining must not swallow the normal follow behavior when the owner
        // walks away. Keep the mining target/progress so the companion resumes
        // the same job after catching up.
        if (this.distanceToSqr(owner) > 400.0D) {
            this.getNavigation().stop();
            return false;
        }
        net.minecraft.block.Block targetBlock = miningTarget == null ? Blocks.AIR
                : this.level.getBlockState(miningTarget).getBlock();
        if (miningTarget == null || !isMiningResource(targetBlock)) {
            if (!oreScanActive) {
                if (++miningSearchTick < 100) return true;
                miningSearchTick = 0;
                oreScanActive = true;
                oreScanCursor = 0;
                oreScanCenterChunkX = this.blockPosition().getX() >> 4;
                oreScanCenterChunkZ = this.blockPosition().getZ() >> 4;
                oreScanBestTarget = null;
                oreScanBestDistance = Double.MAX_VALUE;
            }
            // Scan loaded chunks only, in small batches. This covers a 1000-block
            // horizontal radius without loading distant chunks or freezing one tick.
            int checkedChunks = 0;
            boolean scannedLoadedChunk = false;
            while (oreScanCursor < 127 * 127 && checkedChunks < 128 && !scannedLoadedChunk) {
                int cursor = oreScanCursor++;
                checkedChunks++;
                int chunkX = oreScanCenterChunkX - 63 + cursor % 127;
                int chunkZ = oreScanCenterChunkZ - 63 + cursor / 127;
                int centerX = (chunkX << 4) + 8;
                int centerZ = (chunkZ << 4) + 8;
                int dx = centerX - this.blockPosition().getX();
                int dz = centerZ - this.blockPosition().getZ();
                if (dx * dx + dz * dz > 1000000) continue;
                if (!this.level.hasChunkAt(new BlockPos(centerX, 64, centerZ))) continue;
                scannedLoadedChunk = true;
                for (int localX = 0; localX < 16; localX++) {
                    for (int localZ = 0; localZ < 16; localZ++) {
                        int x = (chunkX << 4) + localX;
                        int z = (chunkZ << 4) + localZ;
                        int ox = x - this.blockPosition().getX();
                        int oz = z - this.blockPosition().getZ();
                        if (ox * ox + oz * oz > 1000000) continue;
                        for (int y = 0; y <= 128; y++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            if (unreachableMiningTargets.contains(pos.asLong())) continue;
                            net.minecraft.block.Block block = this.level.getBlockState(pos).getBlock();
                            net.minecraft.util.ResourceLocation key = block.getRegistryName();
                            if (key == null || !key.getPath().endsWith("_ore")
                                    || findMiningApproach(pos) == null) continue;
                            double distance = this.distanceToSqr(x + 0.5D, y + 0.5D, z + 0.5D);
                            if (distance < oreScanBestDistance) {
                                oreScanBestDistance = distance;
                                oreScanBestTarget = pos.immutable();
                            }
                        }
                    }
                }
            }
            if (oreScanCursor >= 127 * 127) {
                miningTarget = oreScanBestTarget;
                oreScanActive = false;
                oreScanCursor = 0;
                miningProgress = 0;
                miningTravelTicks = 0;
            } else {
                return true;
            }
            if (miningTarget == null && miningCaveCooldown <= 0) {
                // Score real nearby underground spaces: ore/stone density, connected tunnel
                // length and descending passages. No fixed route is generated or assumed.
                double bestCaveScore = Double.NEGATIVE_INFINITY;
                BlockPos cave = null;
                for (int dx = -32; dx <= 32; dx += 2) {
                    for (int dy = -16; dy <= 2; dy += 2) {
                        for (int dz = -32; dz <= 32; dz += 2) {
                            BlockPos feet = center.offset(dx, dy, dz);
                            BlockPos head = feet.above();
                            BlockPos floor = feet.below();
                            if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(head)
                                    || !this.level.hasChunkAt(floor)) continue;
                            if (this.level.canSeeSky(feet)) continue;
                            boolean recentlyVisited = false;
                            for (long packed : visitedCavePositions) {
                                if (BlockPos.of(packed).distSqr(feet) < 64.0D) {
                                    recentlyVisited = true;
                                    break;
                                }
                            }
                            if (recentlyVisited) continue;
                            if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()
                                    || !this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()
                                    || this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;

                            int oreNearby = 0;
                            int stoneNearby = 0;
                            for (int sx = -2; sx <= 2; sx += 2) {
                                for (int sy = -1; sy <= 1; sy++) {
                                    for (int sz = -2; sz <= 2; sz += 2) {
                                        BlockPos sample = feet.offset(sx, sy, sz);
                                        if (!this.level.hasChunkAt(sample)) continue;
                                        net.minecraft.block.Block sampleBlock = this.level.getBlockState(sample).getBlock();
                                        net.minecraft.util.ResourceLocation sampleKey = sampleBlock.getRegistryName();
                                        if (sampleKey != null && sampleKey.getPath().endsWith("_ore")) oreNearby++;
                                        else if (sampleBlock == Blocks.STONE || sampleBlock == Blocks.ANDESITE
                                                || sampleBlock == Blocks.DIORITE || sampleBlock == Blocks.GRANITE) stoneNearby++;
                                    }
                                }
                            }

                            int tunnelLength = 0;
                            int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                            for (int[] direction : directions) {
                                for (int step = 1; step <= 4; step++) {
                                    BlockPos corridor = feet.offset(direction[0] * step, 0, direction[1] * step);
                                    BlockPos corridorHead = corridor.above();
                                    BlockPos corridorFloor = corridor.below();
                                    if (!this.level.hasChunkAt(corridor) || !this.level.hasChunkAt(corridorHead)
                                            || !this.level.hasChunkAt(corridorFloor)
                                            || !this.level.getBlockState(corridor).getCollisionShape(this.level, corridor).isEmpty()
                                            || !this.level.getBlockState(corridorHead).getCollisionShape(this.level, corridorHead).isEmpty()
                                            || this.level.getBlockState(corridorFloor).getCollisionShape(this.level, corridorFloor).isEmpty()) break;
                                    tunnelLength++;
                                }
                            }

                            int descending = 0;
                            for (int step = 1; step <= 3; step++) {
                                BlockPos lower = feet.offset(0, -step, 0);
                                BlockPos lowerFloor = lower.below();
                                if (!this.level.hasChunkAt(lower) || !this.level.hasChunkAt(lowerFloor)
                                        || this.level.canSeeSky(lower)
                                        || !this.level.getBlockState(lower).getCollisionShape(this.level, lower).isEmpty()
                                        || this.level.getBlockState(lowerFloor).getCollisionShape(this.level, lowerFloor).isEmpty()) break;
                                descending++;
                            }
                            double distance = this.distanceToSqr(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
                            double score = oreNearby * 9.0D + stoneNearby * 0.12D
                                    + tunnelLength * 1.8D + descending * 2.5D - distance * 0.035D;
                            if (distance > 16.0D && score > bestCaveScore) {
                                bestCaveScore = score;
                                cave = feet;
                            }
                        }
                    }
                }
                if (cave != null) {
                    double moveX = cave.getX() + 0.5D - this.getX();
                    double moveY = cave.getY() - this.getY();
                    double moveZ = cave.getZ() + 0.5D - this.getZ();
                    boolean safeLanding = this.level.getFluidState(cave).isEmpty()
                            && this.level.getFluidState(cave.above()).isEmpty()
                            && this.level.noCollision(this, this.getBoundingBox().move(moveX, moveY, moveZ));
                    if (safeLanding) {
                        this.getNavigation().stop();
                        this.teleportTo(cave.getX() + 0.5D, cave.getY(), cave.getZ() + 0.5D);
                        this.setDeltaMovement(Vector3d.ZERO);
                        this.hasImpulse = true;
                        this.playSound(NothingLeftMod.SOUND_TELEPORT.get(), 0.5F, 1.0F);
                        visitedCavePositions.add(cave.asLong());
                        while (visitedCavePositions.size() > 128) {
                            visitedCavePositions.remove(visitedCavePositions.iterator().next());
                        }
                        miningCaveCooldown = 0;
                        miningSearchTick = 99;
                        return true;
                    }
                    miningCaveCooldown = 100;
                }
            }
            if (miningTarget == null && miningCaveTarget != null) {
                double caveDistance = this.distanceToSqr(miningCaveTarget.getX() + 0.5D,
                        miningCaveTarget.getY(), miningCaveTarget.getZ() + 0.5D);
                if (caveDistance <= 4.0D) {
                    visitedCavePositions.add(miningCaveTarget.asLong());
                    while (visitedCavePositions.size() > 128) {
                        visitedCavePositions.remove(visitedCavePositions.iterator().next());
                    }
                    miningCaveTarget = null;
                    miningCaveTravelTicks = 0;
                    miningCaveCooldown = 0;
                    this.getNavigation().stop();
                    miningSearchTick = 39;
                } else if (++miningCaveTravelTicks >= 200) {
                    visitedCavePositions.add(miningCaveTarget.asLong());
                    while (visitedCavePositions.size() > 128) {
                        visitedCavePositions.remove(visitedCavePositions.iterator().next());
                    }
                    miningCaveTarget = null;
                    miningCaveTravelTicks = 0;
                    miningCaveCooldown = 600;
                    this.getNavigation().stop();
                    miningSearchTick = 39;
                } else {
                    this.getNavigation().moveTo(miningCaveTarget.getX() + 0.5D,
                            miningCaveTarget.getY(), miningCaveTarget.getZ() + 0.5D, 0.8D);
                }
                return true;
            }
            if (miningTarget == null && miningCaveTarget == null) {
                // No ore or reachable cave found: gather nearby stone as a fallback.
                double nearestStone = Double.MAX_VALUE;
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dz = -4; dz <= 4; dz++) {
                            BlockPos pos = center.offset(dx, dy, dz);
                            // Do not mine the floor directly beneath the companion.
                            if (pos.getY() < center.getY() || !this.level.hasChunkAt(pos)) continue;
                            net.minecraft.block.Block block = this.level.getBlockState(pos).getBlock();
                            if (block != Blocks.STONE && block != Blocks.ANDESITE
                                    && block != Blocks.DIORITE && block != Blocks.GRANITE) continue;
                            double distance = this.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
                            if (distance < nearestStone) { nearestStone = distance; miningTarget = pos; }
                        }
                    }
                }
            }
            if (miningTarget == null) {
                if (miningNoOreNoticeCooldown <= 0) {
                    miningNoOreNoticeCooldown = 200;
                }
                return true;
            }
        }
        BlockPos approach = findMiningApproach(miningTarget);
        if (approach == null) {
            unreachableMiningTargets.add(miningTarget.asLong());
            miningTarget = null;
            miningProgress = 0;
            miningTravelTicks = 0;
            this.getNavigation().stop();
            return true;
        }
        double distance = this.distanceToSqr(approach.getX() + 0.5D, approach.getY(),
                approach.getZ() + 0.5D);
        if (distance > 2.25D) {
            if (++miningTravelTicks >= 200) {
                unreachableMiningTargets.add(miningTarget.asLong());
                while (unreachableMiningTargets.size() > 128) {
                    unreachableMiningTargets.remove(unreachableMiningTargets.iterator().next());
                }
                miningTarget = null;
                miningProgress = 0;
                miningTravelTicks = 0;
                this.getNavigation().stop();
            } else {
                this.getNavigation().moveTo(approach.getX() + 0.5D, approach.getY(),
                        approach.getZ() + 0.5D, 0.85D);
            }
            return true;
        }
        miningTravelTicks = 0;
        this.getNavigation().stop();
        this.getLookControl().setLookAt(miningTarget.getX() + 0.5D, miningTarget.getY() + 0.5D,
                miningTarget.getZ() + 0.5D, 20.0F, 20.0F);
        net.minecraft.block.BlockState state = this.level.getBlockState(miningTarget);
        int requiredTicks = getWorkBreakDuration(state, miningTarget, new ItemStack(Items.DIAMOND_PICKAXE));
        miningProgress++;
        if (miningProgress % 4 == 0) this.swing(Hand.MAIN_HAND);
        this.level.destroyBlockProgress(this.getId(), miningTarget,
                Math.min(9, miningProgress * 10 / requiredTicks));
        if (miningProgress < requiredTicks) return true;
        BlockPos target = miningTarget;
        TileEntity tile = this.level.getBlockEntity(target);
        // The companion uses an effectively unbreakable creative-grade diamond pickaxe.
        // It is a virtual tool: it is never consumed or damaged.
        List<ItemStack> drops = net.minecraft.block.Block.getDrops(state, (ServerWorld) this.level, target, tile, this, new ItemStack(Items.DIAMOND_PICKAXE));
        boolean storedAll = storeItemsAtomically(drops.toArray(new ItemStack[0]));
        if (!storedAll) {
            this.level.destroyBlockProgress(this.getId(), target, -1);
            handleFullInventory(owner);
            return true;
        }
        this.level.destroyBlockProgress(this.getId(), target, -1);
        this.level.destroyBlock(target, false);
        miningTarget = null;
        miningProgress = 0;
        return true;
    }

    // When the 27-slot inventory is full, stop both jobs and bring the companion
    // back to the owner so the player can choose to receive the items or use a chest.
    private void handleFullInventory(PlayerEntity owner) {
        woodGathering = false;
        miningEnabled = false;
        woodTarget = null;
        miningTarget = null;
        woodBreakProgress = 0;
        miningProgress = 0;
        woodTravelTicks = 0;
        miningTravelTicks = 0;
        this.getNavigation().stop();
        if (owner != null && owner.isAlive()) {
            navigateAroundObstacles(owner.getX(), owner.getY(), owner.getZ(), 1.2D);
        }
        String line = "Инвентарь забит. Тебе отдать или в сундук сложить?";
        showSubtitle(line);
    }

    // Match vanilla's block-breaking formula using the companion's virtual diamond tool.
    // The tool is never consumed or damaged; hardness and harvest speed determine duration.
    private int getWorkBreakDuration(net.minecraft.block.BlockState state, BlockPos pos, ItemStack tool) {
        float hardness = state.getDestroySpeed(this.level, pos);
        if (hardness < 0.0F) return 1200;
        float speed = tool.getDestroySpeed(state);
        boolean harvestable = tool.getItem().isCorrectToolForDrops(state);
        float divisor = harvestable ? 30.0F : 100.0F;
        return Math.max(1, Math.min(1200, (int)Math.ceil(hardness * divisor / Math.max(1.0F, speed))));
    }

    private boolean isMiningResource(net.minecraft.block.Block block) {
        net.minecraft.util.ResourceLocation key = block.getRegistryName();
        return (key != null && key.getPath().endsWith("_ore"))
                || block == Blocks.STONE || block == Blocks.ANDESITE
                || block == Blocks.DIORITE || block == Blocks.GRANITE;
    }

    public void stopAllWork() {
        woodGathering = false;
        miningEnabled = false;
        woodTarget = null;
        miningTarget = null;
        miningCaveTarget = null;
        woodBreakProgress = 0;
        woodTravelTicks = 0;
        miningCaveTravelTicks = 0;
        miningProgress = 0;
        miningTravelTicks = 0;
        miningSearchTick = 0;
        oreScanActive = false;
        oreScanCursor = 0;
        oreScanBestTarget = null;
        oreScanBestDistance = Double.MAX_VALUE;
        workPauseTicks = 0;
        resumeWoodAfterPause = false;
        resumeMiningAfterPause = false;
        guardEnabled = false;
        guardTarget = null;
        guardAttackCooldown = 0;
        protectionTicks = 0;
        this.getNavigation().stop();
    }

    public void setMiningEnabled(boolean enabled) {
        miningEnabled = enabled;
        miningTarget = null;
        miningCaveTarget = null;
        miningCaveTravelTicks = 0;
        miningProgress = 0;
        miningTravelTicks = 0;
        miningSearchTick = 0;
        oreScanActive = false;
        oreScanCursor = 0;
        oreScanBestTarget = null;
        oreScanBestDistance = Double.MAX_VALUE;
        if (!enabled) this.getNavigation().stop();
    }

    public int repairAllEquipmentNow(ServerPlayerEntity player) {
        int repairedCount = 0;
        for (int slot = 0; slot < player.inventory.items.size(); slot++) {
            ItemStack current = player.inventory.items.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.items.set(slot, repaired);
                repairedCount++;
            }
        }
        for (int slot = 0; slot < player.inventory.armor.size(); slot++) {
            ItemStack current = player.inventory.armor.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.armor.set(slot, repaired);
                repairedCount++;
            }
        }
        for (int slot = 0; slot < player.inventory.offhand.size(); slot++) {
            ItemStack current = player.inventory.offhand.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.offhand.set(slot, repaired);
                repairedCount++;
            }
        }
        if (repairedCount > 0) player.inventory.setChanged();
        return repairedCount;
    }

    private void tickRepairEquipment(PlayerEntity owner) {
        if (!(owner instanceof ServerPlayerEntity) || ++repairScanTick < 100) return;
        repairScanTick = 0;
        ServerPlayerEntity player = (ServerPlayerEntity) owner;
        for (int slot = 0; slot < player.inventory.items.size(); slot++) {
            ItemStack current = player.inventory.items.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.items.set(slot, repaired);
                showSubtitle("Твой предмет почти сломался. Я его починил!");
                return;
            }
        }
        for (int slot = 0; slot < player.inventory.armor.size(); slot++) {
            ItemStack current = player.inventory.armor.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.armor.set(slot, repaired);
                showSubtitle("Я починил твою броню!");
                return;
            }
        }
        for (int slot = 0; slot < player.inventory.offhand.size(); slot++) {
            ItemStack current = player.inventory.offhand.get(slot);
            if (!current.isEmpty() && current.isDamageableItem()
                    && current.getMaxDamage() - current.getDamageValue() <= 5) {
                ItemStack repaired = current.copy();
                repaired.setDamageValue(0);
                player.inventory.offhand.set(slot, repaired);
                showSubtitle("Починил предмет у тебя во второй руке!");
                return;
            }
        }
    }

    public void requestSleep() { sleepRequested = true; }

    private void tickCompanionSleep(PlayerEntity owner) {
        long now = System.currentTimeMillis();
        if (lastFatigueMillis <= 0L) lastFatigueMillis = now;
        long elapsed = Math.max(0L, Math.min(5000L, now - lastFatigueMillis));
        lastFatigueMillis = now;
        if (!companionSleeping) tiredMillis += elapsed;
        if (sleepWakeCooldown > 0) sleepWakeCooldown--;
        tiredTicks = (int)Math.min(Integer.MAX_VALUE, tiredMillis / 50L);
        this.entityData.set(FATIGUE, (int)Math.max(0L, Math.min(100L, tiredMillis * 100L / 1800000L)));
        long time = this.level.getDayTime() % 24000L;
        boolean night = time >= 12500L && time < 23500L;
        if (companionSleeping) {
            sleepTicks++;
            this.getNavigation().stop();
            this.setTarget(null);
            this.setDeltaMovement(Vector3d.ZERO);
            clearSubtitleSilently();
            boolean bedStillExists = sleepingBedPos != null
                    && this.level.getBlockState(sleepingBedPos).is(BlockTags.BEDS);
            boolean ownerWokeUp = sleepingWithOwner && !owner.isSleeping();
            if (!night || sleepTicks >= 8000 || !bedStillExists || ownerWokeUp) {
                this.stopSleeping();
                companionSleeping = false;
                sleepingWithOwner = false;
                sleepingBedPos = null;
                sleepTicks = 0;
                this.getNavigation().stop();
                this.setTarget(null);
                this.setDeltaMovement(Vector3d.ZERO);
                this.setNoAi(false);
                this.setPose(net.minecraft.entity.Pose.STANDING);
                this.sleepRequested = false;
                this.sleepWakeCooldown = 100;
                this.hasImpulse = true;
                this.navigationRefreshTick = 0;
                BlockPos safeExit = findSafeSurfacePositionNear(this.blockPosition(), 2);
                if (safeExit != null) {
                    this.teleportTo(safeExit.getX() + 0.5D, safeExit.getY(), safeExit.getZ() + 0.5D);
                    this.getNavigation().stop();
                }
            }
            return;
        }
        if (owner.isSleeping() && sleepWakeCooldown <= 0) {
            // Never share the owner's bed: choose a different nearby bed so the
            // companion cannot lie on top of the sleeping player.
            BlockPos ownerBed = owner.getSleepingPos().orElse(owner.blockPosition());
            BlockPos bed = findNearbyBedExcept(owner.blockPosition(), 5, ownerBed);
            if (bed != null && this.distanceToSqr(owner) <= 64.0D) {
                sleepingBedPos = bed.immutable();
                sleepingWithOwner = true;
                stopAllWork();
                nightWalking = false;
                manualWalk = false;
                starGazeTicks = 0;
                this.startSleeping(bed);
                // Vanilla startSleeping() moves the entity to the bed head; place it at the foot afterwards.
                moveToBedFoot(bed);
                companionSleeping = true;
                sleepRequested = false;
                sleepTicks = 0;
                tiredTicks = 0;
                tiredMillis = 0L;
                clearSubtitleSilently();
                showSubtitle("Я тоже пойду спать. Спокойной ночи!");
            }
            return;
        }
        boolean earlyRest = night && tiredMillis >= 300000L && this.random.nextInt(18000) == 0;
        if (sleepWakeCooldown <= 0 && night && (sleepRequested || tiredMillis >= 1800000L || earlyRest)
                && this.distanceToSqr(owner) <= 64.0D) {
            BlockPos bed = findNearbyBed(this.blockPosition(), 8);
            if (bed != null) {
                sleepingBedPos = bed.immutable();
                sleepingWithOwner = false;
                stopAllWork();
                nightWalking = false;
                manualWalk = false;
                starGazeTicks = 0;
                this.startSleeping(bed);
                // Vanilla startSleeping() moves the entity to the bed head; place it at the foot afterwards.
                moveToBedFoot(bed);
                companionSleeping = true;
                sleepRequested = false;
                sleepTicks = 0;
                tiredTicks = 0;
                tiredMillis = 0L;
                clearSubtitleSilently();
            }
        }
    }

    private BlockPos findNearbyBed(BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    net.minecraft.block.BlockState state = this.level.getBlockState(pos);
                    if (state.is(BlockTags.BEDS) && state.getBlock() instanceof net.minecraft.block.BedBlock) {
                        net.minecraft.block.BedBlock bed = (net.minecraft.block.BedBlock) state.getBlock();
                        BlockPos head = state.getValue(net.minecraft.block.BedBlock.PART)
                                == net.minecraft.state.properties.BedPart.FOOT
                            ? pos.relative(state.getValue(net.minecraft.block.BedBlock.FACING))
                            : pos;
                        if (this.level.hasChunkAt(head)
                                && this.level.getBlockState(head).is(BlockTags.BEDS)) return head;
                    }
                }
            }
        }
        return null;
    }


    private BlockPos findNearbyBedExcept(BlockPos center, int radius, BlockPos excludedBedPos) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    net.minecraft.block.BlockState state = this.level.getBlockState(pos);
                    if (!state.is(BlockTags.BEDS)
                            || !(state.getBlock() instanceof net.minecraft.block.BedBlock)) continue;
                    net.minecraft.block.BedBlock bed = (net.minecraft.block.BedBlock) state.getBlock();
                    BlockPos head = state.getValue(net.minecraft.block.BedBlock.PART)
                            == net.minecraft.state.properties.BedPart.FOOT
                        ? pos.relative(state.getValue(net.minecraft.block.BedBlock.FACING)) : pos;
                    BlockPos foot = head.relative(this.level.getBlockState(head)
                            .getValue(net.minecraft.block.BedBlock.FACING).getOpposite());
                    if (head.equals(excludedBedPos) || foot.equals(excludedBedPos)) continue;
                    if (this.level.hasChunkAt(head) && this.level.getBlockState(head).is(BlockTags.BEDS)) {
                        return head;
                    }
                }
            }
        }
        return null;
    }

    private void moveToBedFoot(BlockPos headPos) {
        net.minecraft.block.BlockState headState = this.level.getBlockState(headPos);
        net.minecraft.util.Direction facing = headState.getValue(net.minecraft.block.BedBlock.FACING);
        BlockPos footPos = headPos.relative(facing.getOpposite());
        this.teleportTo(footPos.getX() + 0.5D, footPos.getY() + 0.5625D, footPos.getZ() + 0.5D);
        this.getNavigation().stop();
        this.setDeltaMovement(Vector3d.ZERO);
        this.hasImpulse = true;
    }

    public void startBuildingToOwner() {
        if (this.level.isClientSide) return;
        PlayerEntity owner = this.level.getPlayerByUUID(ownerPlayer);
        if (owner == null || !owner.isAlive()) return;
        stopAllWork();
        nightWalking = false;
        manualWalk = false;
        this.getNavigation().stop();
        BlockPos landing = findSafeSurfacePositionNear(owner.blockPosition(), 4);
        if (landing != null) {
            this.teleportTo(landing.getX() + 0.5D, landing.getY(), landing.getZ() + 0.5D);
            this.setDeltaMovement(Vector3d.ZERO);
            this.hasImpulse = true;
            this.playSound(NothingLeftMod.SOUND_TELEPORT.get(), 0.45F, 1.0F);
        }
    }

    public boolean isBuildingToOwner() { return false; }



    public String getInventorySummary() {
        StringBuilder out = new StringBuilder();
        for (ItemStack stack : companionInventory) if (!stack.isEmpty()) {
            if (out.length() > 0) out.append(", ");
            out.append(stack.getCount()).append("x ").append(stack.getHoverName().getString());
        }
        return out.length() == 0 ? "пусто" : out.toString();
    }

    public boolean depositStoredItemsToNearestChest(PlayerEntity owner) {
        return depositStoredItemsToNearestChest(owner, null);
    }

    public boolean depositStoredItemsToNearestChest(PlayerEntity owner, Item requestedItem) {
        BlockPos origin = owner.blockPosition();
        TileEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    net.minecraft.block.Block block = this.level.getBlockState(pos).getBlock();
                    if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST) continue;
                    TileEntity tile = this.level.getBlockEntity(pos);
                    if (tile == null) continue;
                    double chestX = pos.getX() + 0.5D;
                    double chestY = pos.getY() + 0.5D;
                    double chestZ = pos.getZ() + 0.5D;
                    double distance = (chestX - owner.getX()) * (chestX - owner.getX())
                            + (chestY - owner.getY()) * (chestY - owner.getY())
                            + (chestZ - owner.getZ()) * (chestZ - owner.getZ());
                    if (distance < best) { best = distance; nearest = tile; }
                }
            }
        }
        if (nearest == null) return false;
        IItemHandler handler = nearest.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY).orElse(null);
        if (handler == null) return false;
        boolean moved = false;
        for (int i = 0; i < companionInventory.size(); i++) {
            ItemStack stored = companionInventory.get(i);
            if (stored.isEmpty() || (requestedItem != null && stored.getItem() != requestedItem)) continue;
            ItemStack remaining = stored.copy();
            for (int j = 0; j < handler.getSlots() && !remaining.isEmpty(); j++) {
                remaining = handler.insertItem(j, remaining, false);
            }
            if (remaining.getCount() < stored.getCount()) moved = true;
            companionInventory.set(i, remaining);
        }
        return moved;
    }

    private void stopGatheringAfterDelivery() {
        woodGathering = false;
        miningEnabled = false;
        woodTarget = null;
        miningTarget = null;
        miningCaveTarget = null;
        woodBreakProgress = 0;
        miningProgress = 0;
        woodTravelTicks = 0;
        miningTravelTicks = 0;
        miningCaveTravelTicks = 0;
        this.getNavigation().stop();
    }

    public int giveStoredItem(ServerPlayerEntity player, Item requestedItem) {
        int given = 0;
        for (int slot = 0; slot < companionInventory.size(); slot++) {
            ItemStack stored = companionInventory.get(slot);
            if (stored.isEmpty() || stored.getItem() != requestedItem) continue;
            ItemStack offered = stored.copy();
            given += offered.getCount();
            if (!player.addItem(offered)) player.drop(offered, false);
            companionInventory.set(slot, ItemStack.EMPTY);
        }
        if (given > 0) stopGatheringAfterDelivery();
        return given;
    }

    public void giveStoredItems(ServerPlayerEntity player) {
        boolean delivered = false;
        for (int slot = 0; slot < companionInventory.size(); slot++) {
            ItemStack stack = companionInventory.get(slot);
            if (!stack.isEmpty()) {
                ItemStack offered = stack.copy();
                if (!player.addItem(offered)) player.drop(offered, false);
                companionInventory.set(slot, ItemStack.EMPTY);
                delivered = true;
            }
        }
        if (delivered) stopGatheringAfterDelivery();
    }

    private void pickUpOwnerItems() {
        if (this.level.isClientSide || ownerPlayer == null || !(this.level instanceof ServerWorld)) return;
        // Pick up nearby dropped items regardless of whether Minecraft recorded a thrower UUID.
        // Player-dropped stacks do not always expose getThrower() consistently in Forge 1.16.5.
        List<ItemEntity> nearbyItems = this.level.getEntitiesOfClass(ItemEntity.class,
                this.getBoundingBox().inflate(3.0D), item -> item.isAlive() && !item.getItem().isEmpty());
        ItemStack reactionStack = ItemStack.EMPTY;
        for (ItemEntity item : nearbyItems) {
            ItemStack stack = item.getItem();
            if (stack.isEmpty()) continue;
            // Store atomically; if the companion inventory is full, leave the item on the ground.
            if (storeItem(stack)) {
                if (reactionStack.isEmpty()) reactionStack = stack.copy();
                item.remove();
            }
        }
        // One reaction for the whole pickup batch, never one line per individual stack.
        if (!reactionStack.isEmpty()) reactToOfferedItem(reactionStack);
    }

    private void reactToOfferedItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        Item item = stack.getItem();
        if (itemReactionCooldowns.getOrDefault(item, 0) > 0) return;
        String[] lines;
        if (item == Items.SPIDER_EYE || item == Items.FERMENTED_SPIDER_EYE
                || item == Items.SLIME_BALL || item == Items.ROTTEN_FLESH
                || item == Items.POISONOUS_POTATO || item == Items.MAGMA_CREAM
                || item == Items.PUFFERFISH) {
            lines = new String[] {"Фу, это лучше не трогать...", "Эм... надеюсь, это не для еды.", "Странная штука. Мне она не нравится."};
        } else if (item == Items.DIAMOND || item == Items.EMERALD || item == Items.DIAMOND_BLOCK
                || item == Items.EMERALD_BLOCK) {
            lines = new String[] {"Вот это находка! Спасибо!", "Ого, настоящая драгоценность!", "Ничего себе, это очень ценно!"};
        } else if (item.isEdible()) {
            lines = new String[] {"О, перекус! Как раз проголодался.", "Спасибо, оставлю на потом.", "Выглядит аппетитно!", "Запас еды никогда не помешает."};
        } else if (item instanceof net.minecraft.item.ArmorItem) {
            lines = new String[] {"Новая броня? Надо будет примерить.", "Отличная защита, пригодится!", "Теперь я буду лучше защищён."};
        } else if (item instanceof net.minecraft.item.BlockItem) {
            lines = new String[] {"Строительные блоки! Пойдут в дело.", "Хороший запас материалов.", "О, из этого можно что-нибудь построить!"};
        } else if (item instanceof net.minecraft.item.SwordItem
                || item instanceof net.minecraft.item.ToolItem
                || item instanceof net.minecraft.item.BowItem
                || item instanceof net.minecraft.item.ShieldItem) {
            lines = new String[] {"Полезное снаряжение, пригодится в пути.", "С этим я смогу лучше защищаться.", "Хорошая вещь для приключений!"};
        } else if (item == Items.POPPY || item == Items.DANDELION
                || item == Items.BLUE_ORCHID || item == Items.ALLIUM
                || item == Items.AZURE_BLUET || item == Items.RED_TULIP
                || item == Items.ORANGE_TULIP || item == Items.WHITE_TULIP
                || item == Items.PINK_TULIP || item == Items.OXEYE_DAISY
                || item == Items.CORNFLOWER || item == Items.LILY_OF_THE_VALLEY) {
            lines = new String[] {"Ой, какой красивый цветок!", "Спасибо, поставлю его в укромное место.", "Какой приятный подарок!"};
        } else if (item instanceof net.minecraft.item.ToolItem) {
            lines = new String[] {"Инструменты всегда пригодятся.", "О, теперь будет проще работать.", "Хороший инструмент, спасибо!"};
        } else {
            lines = new String[] {"О, полезная вещь!", "Спасибо, положу это в запас.", "Пригодится в наших приключениях."};
        }
        showSubtitle(lines[this.random.nextInt(lines.length)]);
        itemReactionCooldowns.put(item, 1200);
    }

    public void reactToPlayerKill(net.minecraft.entity.LivingEntity victim) {
        if (this.level.isClientSide || victim == null || victim instanceof NothingLeftEntity) return;
        if (victim instanceof IMob) {
            hostileKillsSinceComment++;
            if (hostileKillsSinceComment >= 15) {
                hostileKillsSinceComment = 0;
                showSubtitle("Туда его!");
            }
            return;
        }

        peacefulKillsSinceComment++;
        if (peacefulKillsSinceComment < 15) return;
        peacefulKillsSinceComment = 0;

        String line;
        if (victim.getType() == EntityType.VILLAGER) {
            line = "И зачем ты его убил?..";
        } else if (victim.getType() == EntityType.IRON_GOLEM) {
            line = "Эх, он ведь просто защищал деревню...";
        } else if (victim.getType() == EntityType.SHEEP) {
            line = "Эх, жалко барашка...";
        } else if (victim.getType() == EntityType.COW) {
            line = "Бедная коровка...";
        } else if (victim.getType() == EntityType.PIG) {
            line = "Эх, поросёнка жалко...";
        } else if (victim.getType() == EntityType.CHICKEN) {
            line = "Бедная курочка...";
        } else if (victim.getType() == EntityType.HORSE || victim.getType() == EntityType.DONKEY
                || victim.getType() == EntityType.MULE) {
            line = "Эх, жалко лошадку...";
        } else if (victim.getType() == EntityType.RABBIT) {
            line = "Бедный кролик...";
        } else if (victim.getType() == EntityType.TURTLE) {
            line = "Эх, жалко черепашку...";
        } else {
            line = "И зачем ты его убил?..";
        }
        showSubtitle(line);
    }

    private boolean storeItem(ItemStack incoming) {
        return storeItemsAtomically(new ItemStack[] { incoming });
    }

    // Work on a copy first: either every stack fits, or the real inventory stays untouched.
    private boolean storeItemsAtomically(ItemStack[] incomingItems) {
        NonNullList<ItemStack> working = NonNullList.withSize(companionInventory.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < companionInventory.size(); slot++) {
            working.set(slot, companionInventory.get(slot).copy());
        }
        for (ItemStack incoming : incomingItems) {
            if (incoming == null || incoming.isEmpty()) continue;
            int maxStack = incoming.getMaxStackSize();
            ItemStack remaining = incoming.copy();

            for (ItemStack stored : working) {
                if (remaining.isEmpty()) break;
                if (!stored.isEmpty() && ItemStack.isSame(stored, remaining) && ItemStack.tagMatches(stored, remaining)) {
                    int moved = Math.min(remaining.getCount(), stored.getMaxStackSize() - stored.getCount());
                    if (moved > 0) {
                        stored.grow(moved);
                        remaining.shrink(moved);
                    }
                }
            }
            for (int slot = 0; slot < working.size() && !remaining.isEmpty(); slot++) {
                if (working.get(slot).isEmpty()) {
                    int moved = Math.min(remaining.getCount(), maxStack);
                    ItemStack placed = remaining.copy();
                    placed.setCount(moved);
                    working.set(slot, placed);
                    remaining.shrink(moved);
                }
            }
            if (!remaining.isEmpty()) return false;
        }
        for (int slot = 0; slot < companionInventory.size(); slot++) {
            companionInventory.set(slot, working.get(slot));
        }
        return true;
    }

    // Search a 1000-block radius without loading chunks: unloaded chunk columns are skipped.
    private BlockPos findNearestTreeBase(BlockPos origin) {
        BlockPos bestBase = null;
        double bestScore = Double.MAX_VALUE;
        int centerChunkX = origin.getX() >> 4;
        int centerChunkZ = origin.getZ() >> 4;
        for (int chunkX = centerChunkX - 63; chunkX <= centerChunkX + 63; chunkX++) {
            for (int chunkZ = centerChunkZ - 63; chunkZ <= centerChunkZ + 63; chunkZ++) {
                int chunkCenterX = (chunkX << 4) + 8;
                int chunkCenterZ = (chunkZ << 4) + 8;
                int chunkDx = chunkCenterX - origin.getX();
                int chunkDz = chunkCenterZ - origin.getZ();
                if (chunkDx * chunkDx + chunkDz * chunkDz > 1000000) continue;
                BlockPos chunkProbe = new BlockPos(chunkCenterX, origin.getY(), chunkCenterZ);
                if (!this.level.hasChunkAt(chunkProbe)) continue;
                for (int localX = 0; localX < 16; localX++) {
                    for (int localZ = 0; localZ < 16; localZ++) {
                        int x = (chunkX << 4) + localX;
                        int z = (chunkZ << 4) + localZ;
                        int dx = x - origin.getX();
                        int dz = z - origin.getZ();
                        if (dx * dx + dz * dz > 1000000) continue;
                        int surfaceY = this.level.getHeight(
                                net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                        for (int y = Math.max(1, surfaceY - 12); y <= Math.min(255, surfaceY + 8); y++) {
                            BlockPos candidate = new BlockPos(x, y, z);
                            if (!this.level.getBlockState(candidate).is(BlockTags.LOGS)) continue;
                            BlockPos base = candidate;
                            for (int down = 1; down < 8; down++) {
                                BlockPos below = base.below();
                                if (!this.level.getBlockState(below).is(BlockTags.LOGS)) break;
                                base = below;
                            }
                            if (unreachableWoodTargets.contains(base.asLong())) break;
                            int height = 0;
                            for (int up = 0; up < 8; up++) {
                                if (!this.level.getBlockState(base.above(up)).is(BlockTags.LOGS)) break;
                                height++;
                            }
                            if (height == 0) break;
                            double score = base.distSqr(this.blockPosition());
                            if (score < bestScore) {
                                bestScore = score;
                                bestBase = base.immutable();
                            }
                            break;
                        }
                    }
                }
            }
        }
        return bestBase;
    }

    private void tickWoodGathering(PlayerEntity owner) {
        if (!woodGathering || this.distanceToSqr(owner) > 12100.0D) return;
        if (woodTarget == null || !this.level.getBlockState(woodTarget).is(BlockTags.LOGS)) {
            if (++woodGatherTick < 40) return;
            woodGatherTick = 0;
            BlockPos origin = owner.blockPosition();
            BlockPos found = findNearestTreeBase(origin);
            woodTarget = found;
            woodBreakProgress = 0;
            woodBlocksBroken = 0;
            woodTravelTicks = 0;
            if (woodTarget == null) {
                woodNoTreeNoticeShown = true;
                return;
            }
            woodNoTreeNoticeShown = false;
            woodDialogueCooldown = 1200;
        }
        if (woodDialogueCooldown > 0) woodDialogueCooldown--;
        // Approach the trunk horizontally. Do not ask pathfinding to climb to
        // the upper log that is currently being chopped.
        double dx = woodTarget.getX() + 0.5D - this.getX();
        double dz = woodTarget.getZ() + 0.5D - this.getZ();
        double horizontalDistanceSqr = dx * dx + dz * dz;
        if (horizontalDistanceSqr > 4.0D) {
            if (++woodTravelTicks >= 200) {
                unreachableWoodTargets.add(woodTarget.asLong());
                while (unreachableWoodTargets.size() > 128) {
                    unreachableWoodTargets.remove(unreachableWoodTargets.iterator().next());
                }
                woodTarget = null;
                woodBreakProgress = 0;
                woodTravelTicks = 0;
                this.getNavigation().stop();
                woodNoTreeNoticeShown = true;
            } else {
                BlockPos approach = findMiningApproach(woodTarget);
                if (approach != null) {
                    this.getNavigation().moveTo(approach.getX() + 0.5D, approach.getY(),
                            approach.getZ() + 0.5D, 0.8D);
                } else {
                    unreachableWoodTargets.add(woodTarget.asLong());
                    woodTarget = null;
                    woodBreakProgress = 0;
                    woodTravelTicks = 0;
                    this.getNavigation().stop();
                }
            }
            return;
        }
        woodTravelTicks = 0;
        this.getNavigation().stop();
        this.getLookControl().setLookAt(woodTarget.getX() + 0.5D, woodTarget.getY() + 0.5D,
                woodTarget.getZ() + 0.5D, 20.0F, 20.0F);
        net.minecraft.block.BlockState logState = this.level.getBlockState(woodTarget);
        int requiredTicks = getWorkBreakDuration(logState, woodTarget, new ItemStack(Items.DIAMOND_AXE));
        if (woodBreakProgress % 4 == 0) this.swing(Hand.MAIN_HAND);
        woodBreakProgress++;
        this.level.destroyBlockProgress(this.getId(), woodTarget,
                Math.min(9, woodBreakProgress * 10 / requiredTicks));
        if (woodBreakProgress < requiredTicks) return;

        BlockPos broken = woodTarget;
        TileEntity logTile = this.level.getBlockEntity(broken);
        // Use the actual loot table with a virtual diamond axe, matching normal
        // axe harvesting. The tool has infinite durability because it is never
        // placed in a real inventory slot or damaged.
        List<ItemStack> logDrops = net.minecraft.block.Block.getDrops(
                logState, (ServerWorld) this.level, broken, logTile, this, new ItemStack(Items.DIAMOND_AXE));
        if (logDrops.isEmpty() || !storeItemsAtomically(logDrops.toArray(new ItemStack[0]))) {
            this.level.destroyBlockProgress(this.getId(), broken, -1);
            handleFullInventory(owner);
            return;
        }
        this.level.destroyBlockProgress(this.getId(), broken, -1);
        this.level.destroyBlock(broken, false);
        woodBlocksBroken++;
        BlockPos nextLog = broken.above();
        // Continue up the same trunk, but never climb higher than eight blocks
        // from the original base. The next log is selected only after the
        // previous one has actually been collected and removed.
        if (woodBlocksBroken < 8 && this.level.hasChunkAt(nextLog)
                && this.level.getBlockState(nextLog).is(BlockTags.LOGS)) {
            woodTarget = nextLog;
        } else {
            woodDialogueCooldown = 1200;
            woodTarget = null;
        }
        woodBreakProgress = 0;
    }

    public void requestItem(PlayerEntity player) {
        itemRequestPlayer = player.getUUID();
    }

    public boolean isWaitingForItem(PlayerEntity player) {
        return itemRequestPlayer != null && itemRequestPlayer.equals(player.getUUID());
    }
    public void finishItemRequest() { itemRequestPlayer = null; }

    private void clearSubtitleSilently() {
        subtitleText = "";
        subtitleIndex = 0;
        subtitleTicks = 0;
        subtitleHold = 0;
        this.entityData.set(SUBTITLE, "");
    }


    public void spawnHappyHearts() {
        if (this.level.isClientSide || !(this.level instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) this.level;
        world.sendParticles(net.minecraft.particles.ParticleTypes.HEART,
                this.getX(), this.getY() + this.getBbHeight() + 0.30D, this.getZ(),
                6, 0.28D, 0.18D, 0.28D, 0.02D);
    }

    public void showSubtitle(String text) {
        if (companionSleeping || text == null || text.isEmpty()) return;
        this.subtitleText = text;
        this.entityData.set(SUBTITLE, "");
        this.subtitleIndex = 0;
        this.subtitleTicks = 0;
        this.subtitleHold = 0;
        if (!this.level.isClientSide) this.playSound(NothingLeftMod.SOUND_TALK.get(), 0.34F, 1.0F);
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        // Bread keeps its item-request interaction; other right-clicks toggle shoulder riding.
        if (player.getItemInHand(hand).getItem() == Items.BREAD) {
            if (!this.level.isClientSide && player instanceof ServerPlayerEntity) {
                if (!player.abilities.instabuild) player.getItemInHand(hand).shrink(1);
                itemRequestPlayer = player.getUUID();
                showSubtitle("Выбери предмет!");
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }

        // Shoulder mounting is client-only visual state; never mount on the server.
        return ActionResultType.sidedSuccess(this.level.isClientSide);
    }

    private void tickHelpOffer(PlayerEntity owner) {
        boolean working = woodGathering || miningEnabled || workPauseTicks > 0 || guardEnabled;
        if (working) {
            // After any work session, wait 20 minutes before offering help again.
            helpOfferTimer = 24000;
            helpOfferPending = false;
            helpOfferPendingTicks = 0;
            helpOfferPlayer = null;
            return;
        }
        if (helpOfferPending && ++helpOfferPendingTicks >= 1200) {
            helpOfferPending = false;
            helpOfferPendingTicks = 0;
            helpOfferPlayer = null;
        }
        if (helpOfferTimer > 0) {
            helpOfferTimer--;
            return;
        }
        if (helpOfferPending || companionSleeping || guardEnabled || protectionTicks > 0
                || this.distanceToSqr(owner) > 144.0D) return;
        helpOfferPending = true;
        helpOfferPendingTicks = 0;
        helpOfferPlayer = owner.getUUID();
        showSubtitle("Тебе чем-нибудь помочь?");
        helpOfferTimer = 12000;
    }

    public boolean hasPendingHelpOffer(PlayerEntity player) {
        return helpOfferPending && helpOfferPlayer != null
                && helpOfferPlayer.equals(player.getUUID());
    }

    public boolean answerHelpOffer(PlayerEntity player, boolean accept) {
        if (this.level.isClientSide || !hasPendingHelpOffer(player)) return false;
        helpOfferPending = false;
        helpOfferPendingTicks = 0;
        helpOfferPlayer = null;
        showSubtitle(accept ? "Конечно! Что мне сделать?" : "Хорошо. Если что — просто позови.");
        return true;
    }

    public void tick() {
        super.tick();
        if (this.level.isClientSide) return;
        keepCurrentChunkLoaded();
        if (pettingStrokeCooldown > 0) pettingStrokeCooldown--;
        if (pettingSoundCooldown > 0) pettingSoundCooldown--;
        if (pettingStrokeActiveTicks > 0) {
            pettingStrokeActiveTicks--;
            if (pettingStrokeActiveTicks == 0) this.entityData.set(PETTING_STROKE, false);
        }
        this.entityData.set(HELD_TOOL_MODE, miningEnabled ? 2 : (woodGathering ? 1 : 0));
        tickDoorCloseBehind();
        if (sixSevenTicks > 0 && --sixSevenTicks == 0) this.entityData.set(SIX_SEVEN, false);
        if (miningNoOreNoticeCooldown > 0) miningNoOreNoticeCooldown--;
        itemReactionCooldowns.replaceAll((item, ticks) -> ticks - 1);
        itemReactionCooldowns.values().removeIf(ticks -> ticks <= 0);
        if (miningCaveCooldown > 0) miningCaveCooldown--;
        tryJumpOverObstacle();
        if (navigationRefreshTick > 0) navigationRefreshTick--;
        if (!subtitleText.isEmpty()) {
            subtitleTicks++;
            if (subtitleIndex < subtitleText.length() && subtitleTicks % 2 == 0) {
                subtitleIndex++;
                this.entityData.set(SUBTITLE, subtitleText.substring(0, subtitleIndex));
            } else if (subtitleIndex >= subtitleText.length() && ++subtitleHold >= 60) {
                this.entityData.set(SUBTITLE, "");
                subtitleText = "";
            }
        }
        if (pettingPlayer != null) {
            PlayerEntity petter = this.level.getPlayerByUUID(pettingPlayer);
            if (petter == null || !petter.isAlive() || petter.isSpectator()
                    || this.distanceToSqr(petter) > 25.0D
                    || !petter.getMainHandItem().isEmpty() || !petter.getOffhandItem().isEmpty()) {
                pettingPlayer = null;
                this.entityData.set(PETTING, false);
            } else {
                this.getNavigation().stop();
                this.setTarget(null);
                this.setDeltaMovement(Vector3d.ZERO);
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
                return;
            }
        }
        if (this.isPassenger()) return;
        if (angryPlayer != null) {
            PlayerEntity angry = this.level.getPlayerByUUID(angryPlayer);
            if (angry == null || !angry.isAlive()) {
                angryPlayer = null;
            } else {
                // Chase only. The player is kicked when the bounding boxes touch; no damage is dealt.
                if (this.getBoundingBox().inflate(0.08D).intersects(angry.getBoundingBox())) {
                    angryPlayer = null;
                    this.getNavigation().stop();
                    if (angry instanceof ServerPlayerEntity) {
                        ((ServerPlayerEntity) angry).connection.disconnect(
                                new StringTextComponent("Nothing_left выгнал тебя за оскорбление."));
                    }
                } else {
                    navigateAroundObstacles(angry.getX(), angry.getY(), angry.getZ(), 1.8D);
                }
                return;
            }
        }
        followUpdateTick++;
        PlayerEntity owner = ownerPlayer == null ? null : this.level.getPlayerByUUID(ownerPlayer);
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            owner = this.level.getNearestPlayer(this, 4096.0D);
        }
        if (owner != null && owner.isAlive() && !owner.isSpectator()
                && this.getNavigation().isDone()) {
            // Keep the entity's real yaw/head/body rotation aligned with the player.
            double dx = owner.getX() - this.getX();
            double dz = owner.getZ() - this.getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.yRot = yaw;
            this.yRotO = yaw;
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            this.getNavigation().stop();
            return;
        }
        boolean creativeNow = owner.abilities.instabuild;
        if (creativeStateKnown && creativeNow && !lastCreativeMode) {
            showSubtitle("Ах ты читер грёбаный!");
        }
        creativeStateKnown = true;
        lastCreativeMode = creativeNow;
        // Only collect items explicitly thrown by the owner. Natural drops and other players' drops are ignored.
        if (++itemPickupTick >= 10) {
            itemPickupTick = 0;
            pickUpOwnerItems();
        }
        // Update fatigue and sleep state exactly once per server tick.
        tickCompanionSleep(owner);
        if (companionSleeping) return;
        tickStuckRecovery(owner);
        observeEnvironment(owner);
        tickAmbientDialogue(owner);
        tickGlitchAmbient(owner);
        tickHelpOffer(owner);
        if (tickAutonomousHomeWalk(owner)) return;
        if (tickNightStargazing(owner)) return;
        // Resume interrupted gathering after short, damage-triggered protection ends.
        if (!guardEnabled && protectionTicks <= 0
                && (resumeWoodAfterPause || resumeMiningAfterPause)) {
            woodGathering = resumeWoodAfterPause;
            miningEnabled = resumeMiningAfterPause;
            resumeWoodAfterPause = false;
            resumeMiningAfterPause = false;
            showSubtitle("Опасность миновала. Продолжаю работу.");
        }
        if (workPauseTicks > 0) {
            workPauseTicks--;
            if (workPauseTicks == 0) {
                woodGathering = resumeWoodAfterPause;
                miningEnabled = resumeMiningAfterPause;
                resumeWoodAfterPause = false;
                resumeMiningAfterPause = false;
                showSubtitle("Ладно, передохнул. Продолжим.");
            }
        } else {
            tickWoodGathering(owner);
        }
        if (++workMoodCheckTick >= 1200) {
            workMoodCheckTick = 0;
            boolean working = woodGathering || miningEnabled;
            boolean irritated = (mood <= 20 && this.random.nextInt(4) == 0)
                    || this.random.nextInt(40) == 0;
            if (working && irritated) {
                workPauseTicks = 1200;
                resumeWoodAfterPause = woodGathering;
                resumeMiningAfterPause = miningEnabled;
                woodGathering = false;
                miningEnabled = false;
                this.getNavigation().stop();
                changeMood(-2);
                showSubtitle("Заебал ты меня уже заставлять... Прости. Дай минутку.");
            }
        }
        tickRepairEquipment(owner);
        if (workPauseTicks > 0) return;
        if (tickMining(owner)) return;
        // Stay at the work site while either gathering job is active.
        // Follow/return behavior resumes only after the work has ended.
        if (woodGathering || miningEnabled) return;
        if (guardEnabled || protectionTicks > 0) {
            if (protectionTicks > 0) protectionTicks--;
            // Fight hostile mobs around the owner with ordinary pathfinding and melee
            // attacks. Never apply instant damage to every mob in a large radius.
            if (guardAttackCooldown > 0) guardAttackCooldown--;
            if (++guardScanTick >= 5 || guardTarget == null || !guardTarget.isAlive()
                    || !(guardTarget.getTarget() instanceof PlayerEntity)
                    || !guardTarget.getTarget().isAlive()) {
                guardScanTick = 0;
                MobEntity previousGuardTarget = guardTarget;
                List<MobEntity> threats = this.level.getEntitiesOfClass(MobEntity.class,
                    this.getBoundingBox().inflate(48.0D),
                    mob -> mob.isAlive() && mob instanceof IMob
                            && mob.getTarget() instanceof PlayerEntity && mob.getTarget().isAlive());
                guardTarget = threats.stream()
                    .min(Comparator.comparingDouble(mob -> this.distanceToSqr(mob)))
                    .orElse(null);
                if (guardTarget != previousGuardTarget) {
                    guardLastPosition = this.position();
                    guardStuckTicks = 0;
                }
            }
            if (guardTarget != null && guardTarget.isAlive()) {
                if (!guardEnabled) protectionTicks = Math.max(protectionTicks, 20);
                this.setTarget(guardTarget);
                guardTarget.setLastHurtByMob(this);
                double threatDistance = this.distanceToSqr(guardTarget);
                if (threatDistance <= 4.0D) {
                    this.getNavigation().stop();
                    if (guardAttackCooldown <= 0) {
                        this.swing(Hand.MAIN_HAND);
                        // NTL is intentionally overpowered against hostile mobs: one hit kills.
                        // Use the normal mob damage source so kill credit and loot attribution remain intact.
                        guardTarget.hurt(DamageSource.mobAttack(this),
                                Math.max(100.0F, guardTarget.getMaxHealth() * 100.0F));
                        guardAttackCooldown = 20;
                    }
                } else {
                    navigateAroundObstacles(guardTarget.getX(), guardTarget.getY(), guardTarget.getZ(), 1.75D);
                    if (guardLastPosition == null || this.position().distanceToSqr(guardLastPosition) >= 0.04D) {
                        guardLastPosition = this.position();
                        guardStuckTicks = 0;
                    } else if (++guardStuckTicks >= 24) {
                        BlockPos landing = findSafeCombatPosition(guardTarget.blockPosition(), 3);
                        if (landing != null) {
                            this.getNavigation().stop();
                            this.teleportTo(landing.getX() + 0.5D, landing.getY(), landing.getZ() + 0.5D);
                            this.setDeltaMovement(Vector3d.ZERO);
                            this.hasImpulse = true;
                            this.playSound(NothingLeftMod.SOUND_TELEPORT.get(), 0.45F, 1.0F);
                        }
                        guardLastPosition = this.position();
                        guardStuckTicks = 0;
                    }
                }
            } else {
                guardLastPosition = null;
                guardStuckTicks = 0;
                this.setTarget(null);
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
            }
            return;
        }
        if (!followEnabled) {
            this.wandering = false;
            this.getNavigation().stop();
            this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
            return;
        }
        double distance = this.distanceToSqr(owner);
        // If the player walks away, stop the idle routine and catch up.
        if (distance > 36.0D) {
            this.wandering = false;
            if (distance > 2304.0D) {
                Vector3d look = owner.getLookAngle();
                this.teleportTo(owner.getX() - look.x * 2.5D, owner.getY(), owner.getZ() - look.z * 2.5D);
                this.playSound(NothingLeftMod.SOUND_TELEPORT.get(), 0.55F, 1.0F);
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
            } else {
                navigateAroundObstacles(owner.getX(), owner.getY(), owner.getZ(), 1.6D);
            }
            return;
        }

        // Small idle wandering is disabled; longer outdoor walks are scheduled only while the owner stays home and still.
        if (wanderPermissionGranted && !wandering) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.0D + this.random.nextDouble() * 3.0D;
            wanderX = owner.getX() + Math.cos(angle) * radius;
            wanderY = owner.getY();
            wanderZ = owner.getZ() + Math.sin(angle) * radius;
            wandering = true;
            wanderPermissionGranted = false;
            wanderTicks = 0;
        }

        if (wandering) {
            double wanderDistance = this.distanceToSqr(wanderX, wanderY, wanderZ);
            if (wanderDistance < 1.0D || ++wanderTicks > 100) {
                wandering = false;
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
            } else {
                navigateAroundObstacles(wanderX, wanderY, wanderZ, 0.65D);
            }
        } else if (distance > 2.25D) {
            navigateAroundObstacles(owner.getX(), owner.getY(), owner.getZ(), owner.isSprinting() ? 1.9D : 1.55D);
        } else {
            this.getNavigation().stop();
            this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
        }
    }



    // Recover from a pit only after six seconds without meaningful movement,
    // while following an owner who is clearly above the companion.
    private void tickStuckRecovery(PlayerEntity owner) {
        if (!followEnabled || woodGathering || miningEnabled || guardEnabled || companionSleeping
                || nightWalking || this.isPassenger() || this.distanceToSqr(owner) <= 9.0D
                || this.distanceToSqr(owner) > 2304.0D) {
            lastStuckCheckPosition = this.position();
            stuckCheckTicks = 0;
            stuckTicks = 0;
            return;
        }
        if (++stuckCheckTicks < 20) return;
        stuckCheckTicks = 0;
        Vector3d current = this.position();
        if (lastStuckCheckPosition == null
                || current.distanceToSqr(lastStuckCheckPosition) >= 0.04D) {
            lastStuckCheckPosition = current;
            stuckTicks = 0;
            return;
        }
        lastStuckCheckPosition = current;
        stuckTicks += 20;
        if (stuckTicks < 120) return;

        BlockPos landing = findSafeSurfacePositionNear(owner.blockPosition(), 4);
        if (landing == null) {
            stuckTicks = 80;
            return;
        }
        stuckTicks = 0;
        this.getNavigation().stop();
        this.teleportTo(landing.getX() + 0.5D, landing.getY(), landing.getZ() + 0.5D);
        this.setDeltaMovement(Vector3d.ZERO);
        this.hasImpulse = true;
        this.playSound(NothingLeftMod.SOUND_TELEPORT.get(), 0.45F, 1.0F);
    }







    private BlockPos findSafeSurfacePositionNear(BlockPos center, int radius) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            int x = center.getX() + dx;
            int z = center.getZ() + dz;
            int y = this.level.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos floor = feet.below();
            if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(floor)) continue;
            if (!this.level.getFluidState(feet).isEmpty() || !this.level.getFluidState(feet.above()).isEmpty()) continue;
            if (this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;
            if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()
                    || !this.level.getBlockState(feet.above()).getCollisionShape(this.level, feet.above()).isEmpty()) continue;
            double d = dx * dx + dz * dz;
            if (d < bestDistance) { bestDistance = d; best = feet.immutable(); }
        }
        return best;
    }

    private BlockPos findSafeSurfacePosition(BlockPos center) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                BlockPos column = new BlockPos(x, center.getY(), z);
                if (!this.level.hasChunkAt(column)) continue;
                int surfaceY = this.level.getHeight(
                        net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos feet = new BlockPos(x, surfaceY, z);
                BlockPos head = feet.above();
                BlockPos floor = feet.below();
                if (!this.level.hasChunkAt(head) || !this.level.hasChunkAt(floor)) continue;
                if (this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;
                if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()
                        || !this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()) continue;
                if (!this.level.getFluidState(feet).isEmpty() || !this.level.getFluidState(head).isEmpty()) continue;
                net.minecraft.block.Block feetBlock = this.level.getBlockState(feet).getBlock();
                net.minecraft.block.Block floorBlock = this.level.getBlockState(floor).getBlock();
                if (feetBlock == Blocks.FIRE || feetBlock == Blocks.SOUL_FIRE
                        || feetBlock == Blocks.CACTUS || feetBlock == Blocks.SWEET_BERRY_BUSH
                        || floorBlock == Blocks.MAGMA_BLOCK || floorBlock == Blocks.CAMPFIRE
                        || floorBlock == Blocks.SOUL_CAMPFIRE) continue;
                double distance = dx * dx + dz * dz;
                if (distance >= bestDistance) continue;
                double moveX = x + 0.5D - this.getX();
                double moveY = surfaceY - this.getY();
                double moveZ = z + 0.5D - this.getZ();
                if (!this.level.noCollision(this, this.getBoundingBox().move(moveX, moveY, moveZ))) continue;
                bestDistance = distance;
                best = feet.immutable();
            }
        }
        return best;
    }

    // Use the entity's ground navigator for following, wandering and chasing.
    // Direct MoveControl targets steer in a straight line and make the companion
    // walk into walls; navigation computes a route around solid blocks instead.
    private void navigateAroundObstacles(double x, double y, double z, double speed) {
        if (this.getNavigation().isDone() || navigationRefreshTick <= 0) {
            this.getNavigation().moveTo(x, y, z, speed);
            navigationRefreshTick = 5;
        }
    }

    // Close a door the companion passed through, but only if it was already open nearby.
    private void tickDoorCloseBehind() {
        BlockPos here = this.blockPosition();
        if (trackedOpenDoor == null) {
            // Open a closed door only while actively navigating into it; this avoids
            // opening nearby doors while the companion is standing idle.
            if (!this.getNavigation().isDone()) {
                for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                    BlockPos candidate = here.offset(dx, dy, dz);
                    net.minecraft.block.BlockState state = this.level.getBlockState(candidate);
                    if (!(state.getBlock() instanceof net.minecraft.block.DoorBlock)
                            || !state.hasProperty(net.minecraft.block.DoorBlock.OPEN)) continue;
                    if (state.hasProperty(net.minecraft.block.DoorBlock.HALF)
                            && state.getValue(net.minecraft.block.DoorBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
                        candidate = candidate.below();
                        state = this.level.getBlockState(candidate);
                    }
                    if (state.getValue(net.minecraft.block.DoorBlock.OPEN)) {
                        trackedOpenDoor = candidate.immutable();
                        doorCloseDelay = 0;
                        return;
                    }
                    if (this.distanceToSqr(candidate.getX() + 0.5D, candidate.getY(), candidate.getZ() + 0.5D) <= 2.25D) {
                        this.level.setBlock(candidate, state.setValue(net.minecraft.block.DoorBlock.OPEN, true), 10);
                        BlockPos upperPos = candidate.above();
                        net.minecraft.block.BlockState upper = this.level.getBlockState(upperPos);
                        if (upper.getBlock() instanceof net.minecraft.block.DoorBlock
                                && upper.hasProperty(net.minecraft.block.DoorBlock.OPEN)) {
                            this.level.setBlock(upperPos, upper.setValue(net.minecraft.block.DoorBlock.OPEN, true), 10);
                        }
                        trackedOpenDoor = candidate.immutable();
                        doorCloseDelay = 0;
                        return;
                    }
                }
            }
            return;
        }
        if (this.distanceToSqr(trackedOpenDoor.getX() + 0.5D, trackedOpenDoor.getY() + 0.5D,
                trackedOpenDoor.getZ() + 0.5D) > 9.0D) {
            if (++doorCloseDelay >= 10) {
                net.minecraft.block.BlockState state = this.level.getBlockState(trackedOpenDoor);
                if (state.getBlock() instanceof net.minecraft.block.DoorBlock
                        && state.hasProperty(net.minecraft.block.DoorBlock.OPEN)
                        && state.getValue(net.minecraft.block.DoorBlock.OPEN)) {
                    this.level.setBlock(trackedOpenDoor, state.setValue(net.minecraft.block.DoorBlock.OPEN, false), 10);
                    BlockPos otherHalf = trackedOpenDoor.above();
                    net.minecraft.block.BlockState upper = this.level.getBlockState(otherHalf);
                    if (upper.getBlock() instanceof net.minecraft.block.DoorBlock
                            && upper.hasProperty(net.minecraft.block.DoorBlock.OPEN)) {
                        this.level.setBlock(otherHalf, upper.setValue(net.minecraft.block.DoorBlock.OPEN, false), 10);
                    }
                }
                trackedOpenDoor = null;
                doorCloseDelay = 0;
            }
        } else {
            doorCloseDelay = 0;
        }
    }

    // If the owner spends time mostly stationary inside their house, take a short outdoor walk and return.
    private boolean tickAutonomousHomeWalk(PlayerEntity owner) {
        if (owner == null || this.level.isClientSide) return false;
        double moved = Double.isNaN(lastOwnerWalkX) ? 0.0D
                : owner.distanceToSqr(lastOwnerWalkX, owner.getY(), lastOwnerWalkZ);
        lastOwnerWalkX = owner.getX();
        lastOwnerWalkZ = owner.getZ();
        boolean eligible = isInsideHouse(owner.blockPosition()) && followEnabled && !guardEnabled
                && !woodGathering && !miningEnabled && workPauseTicks <= 0 && !companionSleeping
                && !nightWalking && this.distanceToSqr(owner) <= 64.0D;
        if (!eligible || moved > 0.04D) {
            ownerStillTicks = 0;
            return false;
        }
        ownerStillTicks++;
        if (nextHomeWalkTicks < 0) nextHomeWalkTicks = 6000 + this.random.nextInt(30001);
        if (ownerStillTicks < 600 || --nextHomeWalkTicks > 0) return false;
        ownerStillTicks = 0;
        nextHomeWalkTicks = 6000 + this.random.nextInt(30001);
        autonomousHomeWalk = true;
        homeWalkStayTicks = 1200;
        if (!requestWalk(owner)) {
            autonomousHomeWalk = false;
            homeWalkStayTicks = 0;
            return false;
        }
        showSubtitle("Я ненадолго выйду прогуляться, потом вернусь.");
        return true;
    }

    // At night the companion may take a short, safe walk nearby, then return to following.
    private boolean tickNightStargazing(PlayerEntity owner) {
        long currentTime = this.level.getDayTime() % 24000L;
        boolean nightNow = currentTime >= 13000L && currentTime < 23000L;
        if (nightWalking) {
            if ((!manualWalk && !nightNow) || !followEnabled || guardEnabled || woodGathering || miningEnabled
                    || workPauseTicks > 0 || this.distanceToSqr(owner) > 1600.0D
                    || nightWalkTarget == null) {
                nightWalking = false;
                manualWalk = false;
                nightWalkReturning = false;
                nightWalkTarget = null;
                nightWalkOrigin = null;
                nightWalkTicks = 0;
                this.getNavigation().stop();
                return false;
            }
            double targetDistance = this.distanceToSqr(nightWalkTarget.getX() + 0.5D,
                    nightWalkTarget.getY(), nightWalkTarget.getZ() + 0.5D);
            // An autonomous home walk includes a full one-minute pause outdoors before returning.
            if (autonomousHomeWalk && !nightWalkReturning && targetDistance <= 2.25D) {
                this.getNavigation().stop();
                if (homeWalkStayTicks > 0) {
                    homeWalkStayTicks--;
                    return true;
                }
                nightWalkReturning = true;
                nightWalkTarget = nightWalkOrigin;
                nightWalkTicks = 0;
                showSubtitle("Погулял, пора домой.");
                targetDistance = this.distanceToSqr(nightWalkTarget.getX() + 0.5D,
                        nightWalkTarget.getY(), nightWalkTarget.getZ() + 0.5D);
            }
            if (!nightWalkReturning && ++nightWalkTicks > 1200) {
                nightWalkReturning = true;
                nightWalkTarget = nightWalkOrigin;
                nightWalkTicks = 0;
                if (nightWalkTarget == null) {
                    nightWalking = false;
                    manualWalk = false;
                    this.getNavigation().stop();
                    showSubtitle("Прогулялся немного. Я вернулся.");
                    return false;
                }
                showSubtitle("Пора возвращаться.");
                targetDistance = this.distanceToSqr(nightWalkTarget.getX() + 0.5D,
                        nightWalkTarget.getY(), nightWalkTarget.getZ() + 0.5D);
            }
            if (nightWalkReturning && (targetDistance <= 2.25D || ++nightWalkTicks > 800)) {
                nightWalking = false;
                manualWalk = false;
                nightWalkReturning = false;
                nightWalkTarget = null;
                nightWalkOrigin = null;
                nightWalkTicks = 0;
                autonomousHomeWalk = false;
                homeWalkStayTicks = 0;
                this.getNavigation().stop();
                showSubtitle("Прогулялся немного. Я вернулся.");
                return false;
            }
            if (targetDistance > 2.25D) {
                this.getNavigation().moveTo(nightWalkTarget.getX() + 0.5D, nightWalkTarget.getY(),
                        nightWalkTarget.getZ() + 0.5D, 0.65D);
            } else {
                this.getNavigation().stop();
            }
            return true;
        }
        if (starGazeTicks > 0) {
            starGazeTicks--;
            this.getNavigation().stop();
            this.getLookControl().setLookAt(this.getX(), this.getY() + 12.0D, this.getZ(), 8.0F, 8.0F);
            if (starGazeTicks == 0) {
                showSubtitle("Ладно, пойдём дальше.");
                starGazeCooldown = 1200;
            }
            return true;
        }
        if (starGazeCooldown > 0) {
            starGazeCooldown--;
            return false;
        }
        long dayTime = this.level.getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        if (!nightNow || this.distanceToSqr(owner) > 64.0D || !followEnabled || guardEnabled
                || woodGathering || miningEnabled || workPauseTicks > 0) return false;
        // Autonomous night walks are disabled: all wandering requires explicit player approval.
        if (!wanderPermissionPending && !wanderPermissionGranted && this.random.nextInt(1800) == 0) {
            askWanderPermission(owner);
            return true;
        }
        if (wanderPermissionGranted && this.random.nextInt(1) == 0) {
            BlockPos origin = this.blockPosition();
            for (int attempt = 0; attempt < 36; attempt++) {
                int dx = this.random.nextInt(29) - 14;
                int dz = this.random.nextInt(29) - 14;
                if (Math.abs(dx) + Math.abs(dz) < 10) continue;
                BlockPos feet = origin.offset(dx, this.random.nextInt(3) - 1, dz);
                BlockPos head = feet.above();
                BlockPos floor = feet.below();
                if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(head)) continue;
                if (!this.level.canSeeSky(feet)) continue;
                if (this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;
                if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()) continue;
                if (!this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()) continue;
                nightWalkOrigin = this.blockPosition().immutable();
                nightWalkTarget = feet.immutable();
                nightWalkTicks = 0;
                nightWalkReturning = false;
                nightWalking = true;
                manualWalk = false;
                wanderPermissionGranted = false;
                showSubtitle("Пойду немного осмотрюсь. Не теряй меня!");
                this.getNavigation().moveTo(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D, 0.65D);
                return true;
            }
        }
        if (!this.level.canSeeSky(this.blockPosition().above())) return false;
        if (this.random.nextInt(2400) != 0) return false;
        starGazeTicks = 80;
        this.getNavigation().stop();
        showSubtitle("Ночь сегодня ясная... Красиво звёзды выглядят.");
        return true;
    }


    public boolean hasPendingWanderPermission(PlayerEntity player) {
        return wanderPermissionPending && player != null
                && player.getUUID().equals(wanderPermissionPlayer);
    }

    public boolean answerWanderPermission(PlayerEntity player, boolean allow) {
        if (this.level.isClientSide || !hasPendingWanderPermission(player)) return false;
        wanderPermissionPending = false;
        wanderPermissionPlayer = null;
        wanderPermissionGranted = allow;
        if (!allow) {
            wandering = false;
            nightWalking = false;
            nightWalkTarget = null;
            this.getNavigation().stop();
            showSubtitle("Хорошо, останусь рядом.");
        } else {
            showSubtitle("Ура! Немного осмотрюсь и вернусь.");
        }
        return true;
    }

    private void askWanderPermission(PlayerEntity owner) {
        if (owner == null || this.level.isClientSide || wanderPermissionPending) return;
        wanderPermissionPlayer = owner.getUUID();
        wanderPermissionPending = true;
        wanderPermissionGranted = false;
        showSubtitle("Можно я немного осмотрюсь и прогуляюсь рядом? Ответь «да» или «нет».");
    }

    /** Starts a walk to a safe point well away from the owner, then returns. */
    public boolean requestWalk(PlayerEntity owner) {
        if (this.level.isClientSide || owner == null || !owner.isAlive() || companionSleeping
                || guardEnabled || woodGathering || miningEnabled || workPauseTicks > 0) return false;
        BlockPos origin = this.blockPosition();
        for (int attempt = 0; attempt < 64; attempt++) {
            int dx = this.random.nextInt(33) - 16;
            int dz = this.random.nextInt(33) - 16;
            if (Math.abs(dx) + Math.abs(dz) < 18) continue;
            BlockPos feet = owner.blockPosition().offset(dx, 0, dz);
            BlockPos head = feet.above();
            BlockPos floor = feet.below();
            if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(head) || !this.level.hasChunkAt(floor)) continue;
            if (this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()) continue;
            if (!this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()) continue;
            if (!this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()) continue;
            if (!this.level.getFluidState(feet).isEmpty() || !this.level.getFluidState(head).isEmpty()) continue;
            if (!this.level.canSeeSky(feet)) continue;
            if (feet.distSqr(owner.blockPosition()) < 196.0D) continue;
            nightWalkOrigin = origin.immutable();
            nightWalkTarget = feet.immutable();
            nightWalkTicks = 0;
            nightWalkReturning = false;
            nightWalking = true;
            manualWalk = true;
            this.getNavigation().moveTo(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D, 0.75D);
            showSubtitle("Я пошёл прогуляться. Скоро вернусь!");
            return true;
        }
        return false;
    }

    // Periodically inspect the owner's surroundings and react only when the detected
    // environment changes. This keeps dialogue from repeating every few seconds.
    private void observeEnvironment(PlayerEntity owner) {
        if (environmentCooldown > 0) environmentCooldown--;
        if (++environmentScanTick < nextEnvironmentScanTicks) return;
        environmentScanTick = 0;
        nextEnvironmentScanTicks = 600 + this.random.nextInt(601);

        BlockPos pos = owner.blockPosition();
        boolean house = isInsideHouse(pos);

        // House assistance is independent from ambient weather/dialogue cooldowns:
        // detecting a new home must not be blocked by rain, thunder, or a repeated remark.
        if (house && !houseHelpOffered) {
            houseHelpOffered = true;
            String[] firstHouseLines = {
                "Ого, какой красивый дом!",
                "Ох еба, у нас дом, конечно!",
                "Ничего себе, какой уютный дом!",
                "Мне нравится наш дом!"
            };
            prepareHouseSupplies(owner);
            this.showSubtitle(firstHouseLines[this.random.nextInt(firstHouseLines.length)]);
            return;
        }
        // Once the home supplies have been offered, keep the flag for this companion.
        // Leaving the house, dying, or returning must not grant a second bundle.

        if (buildReactionCooldown > 0) buildReactionCooldown--;
        BlockPos strangeBuild = findStrangeBuildNear(pos);
        if (strangeBuild != null && buildReactionCooldown <= 0
                && (lastBuildReactionPos == null || lastBuildReactionPos.distSqr(strangeBuild) > 25.0D)) {
            lastBuildReactionPos = strangeBuild.immutable();
            buildReactionCooldown = 1200;
            String[] buildLines = {
                "Это чё такое? Блин...",
                "Эм... а это что за постройка?",
                "Ты это сам построил? Необычно выглядит.",
                "Это башня или я чего-то не понимаю?"
            };
            this.showSubtitle(buildLines[this.random.nextInt(buildLines.length)]);
            return;
        }

        String environment = "";
        if (this.level.isThundering()) {
            environment = "thunder";
        } else if (this.level.isRaining()) {
            environment = "rain";
        } else if (house) {
            environment = "house";
        } else if (isActuallyInsideCave(pos)) {
            environment = "cave";
        } else if (!canSeeSkyThroughNearbyOpening(pos)) {
            environment = "house";
        } else if (this.level.getFluidState(pos).getType().is(net.minecraft.tags.FluidTags.WATER)) {
            environment = "water";
        } else if (hasNearbyLeaves(pos)) {
            environment = "forest";
        } else {
            long time = this.level.getDayTime() % 24000L;
            environment = (time >= 13000L && time < 23000L) ? "night" : "outdoors";
        }

        if (environment.equals(lastEnvironment) || environmentCooldown > 0) return;
        lastEnvironment = environment;
        environmentCooldown = 600;

        String remark;
        switch (environment) {
            case "thunder": remark = "Гроза начинается... Лучше переждать её в укрытии."; break;
            case "rain": remark = "Дождь пошёл. Может, найдём место под крышей?"; break;
            case "house": remark = "О, похоже, это чей-то дом! Тут есть крыша и стены. Уютно."; break;
            case "cave": remark = "Мы в пещере. Тут темно, давай будем осторожны."; break;
            case "water": remark = "Вода! Надеюсь, здесь не слишком глубоко."; break;
            case "forest": remark = "Смотри, вокруг деревья. Похоже, мы в лесу."; break;
            case "night": remark = "Уже ночь. В темноте могут появиться опасные мобы."; break;
            default: remark = "Мы на открытом месте. Интересно, что найдём дальше?";
        }
        this.showSubtitle(remark);
    }

    // Detect a simple player-made shape: three blocks in a row at the bottom,
    // with two blocks stacked above the middle one. Material does not matter.
    private BlockPos findStrangeBuildNear(BlockPos center) {
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int dy = -1; dy <= 5; dy++) {
                    BlockPos base = center.offset(dx, dy, dz);
                    if (!isSolidBuildBlock(base)) continue;

                    boolean eastWest = isSolidBuildBlock(base.west())
                            && isSolidBuildBlock(base.east());
                    boolean northSouth = isSolidBuildBlock(base.north())
                            && isSolidBuildBlock(base.south());
                    if (!eastWest && !northSouth) continue;

                    if (isSolidBuildBlock(base.above())
                            && isSolidBuildBlock(base.above(2))) {
                        return base.immutable();
                    }
                }
            }
        }
        return null;
    }

    private boolean isSolidBuildBlock(BlockPos pos) {
        return this.level.hasChunkAt(pos)
                && !this.level.getBlockState(pos).getCollisionShape(this.level, pos).isEmpty();
    }

    // Require a genuinely underground, roofed and enclosed space before calling it a cave.
    private boolean isActuallyInsideCave(BlockPos origin) {
        if (!this.level.hasChunkAt(origin)) return false;
        int surfaceY = this.level.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, origin.getX(), origin.getZ());
        if (origin.getY() > surfaceY - 4) return false;
        int roofBlocks = 0;
        for (int dy = 1; dy <= 5; dy++) {
            BlockPos above = origin.above(dy);
            if (!this.level.hasChunkAt(above)) return false;
            if (!this.level.getBlockState(above).getCollisionShape(this.level, above).isEmpty()) roofBlocks++;
        }
        if (roofBlocks < 3) return false;
        int openCells = 0;
        int solidSides = 0;
        int[][] sides = {{1,0,0},{-1,0,0},{0,0,1},{0,0,-1}};
        for (int[] side : sides) {
            BlockPos adjacent = origin.offset(side[0], side[1], side[2]);
            if (!this.level.hasChunkAt(adjacent)) continue;
            if (this.level.getBlockState(adjacent).getCollisionShape(this.level, adjacent).isEmpty()) openCells++;
            else solidSides++;
        }
        BlockPos head = origin.above();
        if (!this.level.hasChunkAt(head) || !this.level.getBlockState(origin).getCollisionShape(this.level, origin).isEmpty() || !this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()) return false;
        return openCells >= 1 && solidSides >= 2;
    }
    // Detect actual outside sight through open doors and transparent windows.
    // The test only considers loaded blocks and ray-traces from the companion's eyes,
    // so a nearby opening hidden behind a solid wall is not mistaken for a view.
    private boolean canSeeSkyThroughNearbyOpening(BlockPos origin) {
        if (this.level.canSeeSky(origin.above())) return true;
        Vector3d eye = this.getEyePosition(1.0F);
        int[][] directions = {
            {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}
        };
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 4) continue;
                    BlockPos candidate = origin.offset(dx, dy, dz);
                    if (!this.level.hasChunkAt(candidate)) continue;
                    net.minecraft.block.BlockState candidateState = this.level.getBlockState(candidate);
                    boolean openCell = candidateState.getCollisionShape(this.level, candidate).isEmpty();
                    boolean transparent = !candidateState.isSolidRender(this.level, candidate);
                    if (!openCell && !transparent) continue;

                    for (int[] direction : directions) {
                        BlockPos outside = candidate.offset(direction[0], direction[1], direction[2]);
                        if (!this.level.hasChunkAt(outside)
                                || !this.level.getBlockState(outside).getCollisionShape(this.level, outside).isEmpty()
                                || !this.level.canSeeSky(outside)) continue;

                        Vector3d target = new Vector3d(outside.getX() + 0.5D,
                                outside.getY() + 0.5D, outside.getZ() + 0.5D);
                        net.minecraft.util.math.RayTraceResult sight = this.level.clip(
                                new net.minecraft.util.math.RayTraceContext(eye, target,
                                        net.minecraft.util.math.RayTraceContext.BlockMode.COLLIDER,
                                        net.minecraft.util.math.RayTraceContext.FluidMode.NONE, this));
                        if (sight.getType() == net.minecraft.util.math.RayTraceResult.Type.MISS) return true;
                        if (!openCell && sight.getType() == net.minecraft.util.math.RayTraceResult.Type.BLOCK
                                && sight instanceof net.minecraft.util.math.BlockRayTraceResult
                                && ((net.minecraft.util.math.BlockRayTraceResult) sight).getBlockPos().equals(candidate)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // Ambient inspection/dialogue is deliberately irregular: one roll every 5–30 in-game minutes.
    // The 67 catchphrase has a 15% chance on each ambient roll.
    private void tickAmbientDialogue(PlayerEntity owner) {
        // Stay silent throughout resource-gathering jobs; no ambient or progress chatter.
        if (woodGathering || miningEnabled) return;
        if (++ambientDialogueTick < nextAmbientDialogueTicks) return;
        ambientDialogueTick = 0;
        nextAmbientDialogueTicks = 600 + this.random.nextInt(601);
        if (this.random.nextFloat() < 0.15F) {
            String line = "67";
            triggerSixSevenAnimation();
            this.showSubtitle(line);
            return;
        }

        BlockPos pos = this.blockPosition();
        String line;
        if (guardEnabled || protectionTicks > 0) {
            String[] lines = {"Я рядом, слежу за мобами.", "Пока охраняю тебя. Не расслабляйся.", "Если кто-то полезет — разберусь."};
            line = lines[this.random.nextInt(lines.length)];
            this.showSubtitle(line);
            return;
        }
        boolean skyVisibleNearby = canSeeSkyThroughNearbyOpening(pos);
        if (!skyVisibleNearby && isActuallyInsideCave(pos)) {
            String[] lines = {"Тут под землёй совсем не видно неба.", "Интересно, что мы найдём глубже?", "В шахте время как будто теряется.", "Смотри под ноги, тут легко заблудиться."};
            line = lines[this.random.nextInt(lines.length)];
        } else if (!skyVisibleNearby) {
            // A nearby open doorway or window counts as a real view outside; otherwise
            // keep indoor remarks and never talk about visible sky from a sealed room.
            String[] lines = {"Тут уютно.", "Неплохо бы немного осмотреться.", "Интересно, что снаружи происходит.", "Я пока побуду здесь."};
            line = lines[this.random.nextInt(lines.length)];
        } else if (this.level.isRaining()) {
            String[] lines = {"Дождь всё ещё идёт.", "Пахнет дождём. Хорошо, что мы не под грозой.", "Надеюсь, скоро распогодится."};
            line = lines[this.random.nextInt(lines.length)];
        } else if (this.level.getDayTime() % 24000L >= 13000L && this.level.getDayTime() % 24000L < 23000L) {
            String[] lines = {"На улице уже темнеет.", "Ночь сегодня тихая.", "Надо бы не забыть про факелы."};
            line = lines[this.random.nextInt(lines.length)];
        } else {
            String[] lines = {"Интересно, что будет дальше.", "Хорошо бы немного осмотреться.", "Сегодня неплохой день.", "Куда теперь направимся?"};
            line = lines[this.random.nextInt(lines.length)];
        }
        this.showSubtitle(line);
    }

    // Recognize a player's home site: a contiguous 5x5 floor with a bed and chest
    // placed on or immediately beside that same platform. This only detects/offers help;
    // the companion never places or builds blocks here.
    private boolean isInsideHouse(BlockPos pos) {
        for (int yOffset = -1; yOffset <= 1; yOffset++) {
            BlockPos floor = pos.offset(0, yOffset, 0);
            for (int startX = -4; startX <= 0; startX++) {
                for (int startZ = -4; startZ <= 0; startZ++) {
                    boolean completeFloor = true;
                    for (int dx = 0; dx < 5 && completeFloor; dx++) {
                        for (int dz = 0; dz < 5; dz++) {
                            BlockPos check = floor.offset(startX + dx, 0, startZ + dz);
                            if (this.level.getBlockState(check).getCollisionShape(this.level, check).isEmpty()) {
                                completeFloor = false;
                                break;
                            }
                        }
                    }
                    if (!completeFloor) continue;

                    boolean bed = false;
                    boolean chest = false;
                    // Keep the bed and chest tied to this platform, not unrelated blocks nearby.
                    for (int dx = -1; dx <= 5; dx++) {
                        for (int dz = -1; dz <= 5; dz++) {
                            BlockPos placed = floor.offset(startX + dx, 1, startZ + dz);
                            net.minecraft.block.Block block = this.level.getBlockState(placed).getBlock();
                            if (this.level.getBlockState(placed).is(BlockTags.BEDS)) bed = true;
                            if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) chest = true;
                        }
                    }
                    if (bed && chest) return true;
                }
            }
        }
        return false;
    }

    private boolean hasNearbyLeaves(BlockPos center) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -2; dy <= 5; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (this.level.getBlockState(center.offset(dx, dy, dz)).is(net.minecraft.tags.BlockTags.LEAVES)) return true;
                }
            }
        }
        return false;
    }

    private void tryJumpOverObstacle() {
        if (!this.isOnGround() || this.isPassenger()) return;
        Vector3d motion = this.getDeltaMovement();
        double horizontalSpeed = motion.x * motion.x + motion.z * motion.z;
        if (horizontalSpeed < 0.0016D) return;
        double length = Math.sqrt(horizontalSpeed);
        double dirX = motion.x / length;
        double dirZ = motion.z / length;
        double probeDistance = Math.max(0.42D, this.getBbWidth() * 0.5D + 0.16D);
        BlockPos feetAhead = new BlockPos(this.getX() + dirX * probeDistance,
                this.getY() + 0.05D, this.getZ() + dirZ * probeDistance);
        BlockPos headAhead = feetAhead.above();
        BlockPos aboveHead = headAhead.above();
        boolean obstacle = !this.level.getBlockState(feetAhead).getCollisionShape(this.level, feetAhead).isEmpty();
        boolean headClear = this.level.getBlockState(headAhead).getCollisionShape(this.level, headAhead).isEmpty();
        boolean upperClear = this.level.getBlockState(aboveHead).getCollisionShape(this.level, aboveHead).isEmpty();
        if (obstacle && headClear && upperClear) {
            this.setDeltaMovement(motion.x, 0.48D, motion.z);
            this.hasImpulse = true;
        }
    }

    private BlockPos findSafeCombatPosition(BlockPos target, int radius) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos feet = target.offset(dx, dy, dz);
                    BlockPos head = feet.above();
                    BlockPos floor = feet.below();
                    if (!this.level.hasChunkAt(feet) || !this.level.hasChunkAt(head)
                            || !this.level.hasChunkAt(floor)) continue;
                    if (!this.level.getFluidState(feet).isEmpty()
                            || !this.level.getFluidState(head).isEmpty()) continue;
                    if (this.level.getBlockState(floor).getCollisionShape(this.level, floor).isEmpty()
                            || !this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()
                            || !this.level.getBlockState(head).getCollisionShape(this.level, head).isEmpty()) continue;
                    double d = dx * dx + dy * dy + dz * dz;
                    if (d >= bestDistance) continue;
                    double mx = feet.getX() + 0.5D - this.getX();
                    double my = feet.getY() - this.getY();
                    double mz = feet.getZ() + 0.5D - this.getZ();
                    if (!this.level.noCollision(this, this.getBoundingBox().move(mx, my, mz))) continue;
                    best = feet.immutable();
                    bestDistance = d;
                }
            }
        }
        return best;
    }

    @Override public boolean canBreatheUnderwater() { return true; }
    @Override public boolean removeWhenFarAway(double distanceToClosestPlayer) { return false; }
}