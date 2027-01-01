package ru.bedwarstraining;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.Attributes;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BedWarsTraining.MOD_ID)
public final class TrainingArena {
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<UUID, Double> ORIGINAL_ATTACK_SPEED = new HashMap<>();

    private TrainingArena() {}

    public static void start(ServerPlayerEntity player, String mode) {
        ServerWorld world = player.getLevel();
        BlockPos origin = player.blockPosition().offset(40, 12, 0);
        Session old = SESSIONS.remove(player.getUUID());
        if (old != null) removeOldEntities(old);
        restoreAttackSpeed(player);
        enableLegacyAttackSpeed(player);

        if ("BedWars".equals(mode)) {
            startBedWars(player, world, origin);
        } else if (mode.contains("Bridge") || "Bridging".equals(mode)
                || "Breezily".equals(mode) || "God Bridge".equals(mode)) {
            startBridge(player, world, origin, mode);
        } else if ("Aim".equals(mode)) {
            startAim(player, world, origin);
        } else {
            startCombat(player, world, origin, mode);
        }
    }

    private static void enableLegacyAttackSpeed(ServerPlayerEntity player) {
        net.minecraft.entity.ai.attributes.ModifiableAttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed == null) return;
        ORIGINAL_ATTACK_SPEED.put(player.getUUID(), attackSpeed.getBaseValue());
        // 1.8 has no 1.9+ attack cooldown. A very high base value removes the cooldown gate.
        attackSpeed.setBaseValue(1024.0D);
    }

    private static void restoreAttackSpeed(ServerPlayerEntity player) {
        Double original = ORIGINAL_ATTACK_SPEED.remove(player.getUUID());
        if (original == null) return;
        net.minecraft.entity.ai.attributes.ModifiableAttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed != null) attackSpeed.setBaseValue(original);
    }

    private static void removeOldEntities(Session session) {
        if (session.bot != null && session.bot.isAlive()) session.bot.remove();
        if (session.shop != null && session.shop.isAlive()) session.shop.remove();
        if (session.enemyShop != null && session.enemyShop.isAlive()) session.enemyShop.remove();
    }

    private static void startBedWars(ServerPlayerEntity player, ServerWorld world, BlockPos origin) {
        // Expanded BedWars layout: two large bases and a broad middle island.
        // Bridges are intentionally left as buildable gaps for real bridging practice.
        platform(world, origin.offset(-8, -1, -8), 17, 17, Blocks.OAK_PLANKS);
        platform(world, origin.offset(20, -1, -7), 15, 15, Blocks.STONE);
        platform(world, origin.offset(48, -1, -8), 17, 17, Blocks.OAK_PLANKS);

        placeBed(world, origin.offset(0, 0, 3), Direction.NORTH, Blocks.BLUE_BED);
        placeBed(world, origin.offset(56, 0, 3), Direction.SOUTH, Blocks.RED_BED);

        player.inventory.clearContent();
        player.teleportTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 1.5);
        giveStartKit(player);

        VillagerEntity shop = spawnShop(world, origin.getX() + 5.0, origin.getY(), origin.getZ() - 5.0, "ТВОЙ МАГАЗИН");
        VillagerEntity enemyShop = spawnShop(world, origin.getX() + 60.0, origin.getY(), origin.getZ() - 5.0, "МАГАЗИН БОТА");

        TrainingBotEntity bot = createBot(world, player,
                origin.getX() + 60.5, origin.getY(), origin.getZ() + 3.5, true);
        Session session = new Session(world, origin, bot, shop);
        session.enemyShop = enemyShop;
        session.playerBedFoot = origin.offset(0, 0, 2);
        session.enemyBedFoot = origin.offset(56, 0, 3);
        SESSIONS.put(player.getUUID(), session);

        tell(player, "BEDWARS: сломай красную кровать и победи защитника. Свой магазин — житель с табличкой «Магазин».");
        tell(player, "У бота есть генератор и магазин. Он накопит 20 железа и 4 золота, купит снаряжение и построит мост к тебе.");
    }

    private static void startCombat(ServerPlayerEntity player, ServerWorld world, BlockPos origin, String mode) {
        platform(world, origin.offset(-7, -1, -7), 15, 15, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 1.5);
        giveStartKit(player);
        boolean stationary = "Тест комбы".equals(mode);
        double botX = "Knockback".equals(mode) ? origin.getX() + 5.5 : origin.getX() + 9.5;
        TrainingBotEntity bot = createBot(world, player, botX, origin.getY(), origin.getZ() + 1.5, stationary);
        SESSIONS.put(player.getUUID(), new Session(world, origin, bot, null));
        tell(player, "Тренировка запущена: " + mode);
    }

    private static void startAim(ServerPlayerEntity player, ServerWorld world, BlockPos origin) {
        platform(world, origin.offset(-3, -1, -3), 7, 7, Blocks.STONE);
        platform(world, origin.offset(7, -1, -2), 1, 5, Blocks.STONE);
        platform(world, origin.offset(13, -1, -2), 1, 5, Blocks.STONE);
        platform(world, origin.offset(19, -1, -2), 1, 5, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 1.5);
        giveStartKit(player);
        spawnTarget(world, origin.getX() + 7.5, origin.getY(), origin.getZ() + 0.5);
        spawnTarget(world, origin.getX() + 13.5, origin.getY(), origin.getZ() + 0.5);
        spawnTarget(world, origin.getX() + 19.5, origin.getY(), origin.getZ() + 0.5);
        SESSIONS.put(player.getUUID(), new Session(world, origin, null, null));
        tell(player, "Aim: тренируй точность по трём неподвижным целям на разной дистанции.");
    }

    private static void startBridge(ServerPlayerEntity player, ServerWorld world, BlockPos origin, String mode) {
        int gap = "God Bridge".equals(mode) ? 36 : ("Breezily".equals(mode) ? 28 : ("Speed Bridge".equals(mode) ? 22 : 16));
        platform(world, origin.offset(-4, -1, -4), 9, 9, Blocks.STONE);
        platform(world, origin.offset(gap, -1, -4), 9, 9, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY(), origin.getZ() + 1.5);
        player.inventory.clearContent();
        player.inventory.add(new ItemStack(Items.WHITE_WOOL, 64));
        Session session = new Session(world, origin, null, null);
        session.bridgeMode = mode;
        session.bridgeStart = origin;
        session.bridgeEnd = origin.offset(gap + 4, 0, 0);
        SESSIONS.put(player.getUUID(), session);
        tell(player, mode + ": доберись до дальней платформы. Таймер уже запущен — финиш сработает автоматически.");
    }

    private static VillagerEntity spawnShop(ServerWorld world, double x, double y, double z, String name) {
        VillagerEntity shop = EntityType.VILLAGER.create(world);
        if (shop != null) {
            shop.moveTo(x, y, z, 180.0F, 0.0F);
            shop.setCustomName(new net.minecraft.util.text.StringTextComponent(name));
            shop.setCustomNameVisible(true);
            shop.setNoAi(true);
            shop.setInvulnerable(true);
            world.addFreshEntity(shop);
        }
        return shop;
    }

    private static void giveStartKit(ServerPlayerEntity player) {
        player.inventory.add(new ItemStack(Items.WOODEN_SWORD));
        player.inventory.add(new ItemStack(Items.WHITE_WOOL, 64));
        player.inventory.add(new ItemStack(Items.WOODEN_PICKAXE));
        player.inventory.add(new ItemStack(Items.WOODEN_AXE));
        player.setItemSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, new ItemStack(Items.LEATHER_HELMET));
        player.setItemSlot(net.minecraft.inventory.EquipmentSlotType.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        player.setItemSlot(net.minecraft.inventory.EquipmentSlotType.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
        player.setItemSlot(net.minecraft.inventory.EquipmentSlotType.FEET, new ItemStack(Items.LEATHER_BOOTS));
    }

    private static TrainingBotEntity createBot(ServerWorld world, ServerPlayerEntity player,
                                           double x, double y, double z, boolean stationary) {
        TrainingBotEntity bot = BedWarsTraining.TRAINING_BOT.get().create(world);
        if (bot != null) {
            bot.moveTo(x, y, z, 180.0F, 0.0F);
            bot.setCustomName(new net.minecraft.util.text.StringTextComponent("BedWars Bot"));
            bot.setCustomNameVisible(true);
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new ItemStack(Items.WOODEN_SWORD));
            ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
            helmet.getOrCreateTag().putBoolean("Unbreakable", true);
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, helmet);
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.FEET, new ItemStack(Items.LEATHER_BOOTS));
            bot.setHealth(bot.getMaxHealth());
            if (stationary) {
                // BedWars defender must remain on its own island until the player approaches.
                // Activating pathfinding at spawn makes it walk into the void while trying to cross the gap.
                bot.setNoAi(true);
            } else {
                bot.setTarget(player);
            }
            bot.setPersistenceRequired();
            world.addFreshEntity(bot);
        }
        return bot;
    }

    private static void spawnTarget(ServerWorld world, double x, double y, double z) {
        ZombieEntity target = EntityType.ZOMBIE.create(world);
        if (target != null) {
            target.moveTo(x, y, z, 180.0F, 0.0F);
            target.setNoAi(true);
            target.setInvulnerable(false);
            target.setPersistenceRequired();
            target.setCustomNameVisible(true);
            target.setCustomName(new net.minecraft.util.text.StringTextComponent("Aim Target"));
            world.addFreshEntity(target);
        }
    }

    private static void platform(ServerWorld world, BlockPos start, int width, int depth,
                                 net.minecraft.block.Block block) {
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                world.setBlock(start.offset(x, 0, z), block.defaultBlockState(), 3);
            }
        }
    }

    private static void placeBed(ServerWorld world, BlockPos foot, Direction facing,
                                 net.minecraft.block.Block bed) {
        BlockPos head = foot.relative(facing);
        world.setBlock(foot, bed.defaultBlockState()
                .setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, net.minecraft.state.properties.BedPart.FOOT), 3);
        world.setBlock(head, bed.defaultBlockState()
                .setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, net.minecraft.state.properties.BedPart.HEAD), 3);
    }

    private static void tell(ServerPlayerEntity player, String message) {
        player.sendMessage(new net.minecraft.util.text.StringTextComponent(message), player.getUUID());
    }

    @SubscribeEvent
    public static void onShopInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        openShop(event.getPlayer(), event.getTarget(), event);
    }

    @SubscribeEvent
    public static void onShopInteract(PlayerInteractEvent.EntityInteract event) {
        openShop(event.getPlayer(), event.getTarget(), event);
    }

    private static void openShop(PlayerEntity interactingPlayer, Entity target,
                                 PlayerInteractEvent event) {
        if (!(interactingPlayer instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) interactingPlayer;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.shop == null || !session.shop.getUUID().equals(target.getUUID())) return;
        event.setCanceled(true);
        event.setCancellationResult(ActionResultType.SUCCESS);
        BedWarsTraining.CHANNEL.send(net.minecraftforge.fml.network.PacketDistributor.PLAYER
                .with(() -> player), new OpenShopPacket());
    }

    @SubscribeEvent
    public static void onBedBroken(BlockEvent.BreakEvent event) {
        PlayerEntity breaker = event.getPlayer();
        if (!(breaker instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) breaker;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.world != player.getLevel()) return;
        BlockPos pos = event.getPos();

        if (isBedPart(pos, session.enemyBedFoot)) {
            if (!session.enemyBedBroken) {
                session.enemyBedBroken = true;
                tell(player, "КРОВАТЬ ПРОТИВНИКА СЛОМАНА! Теперь у него нет респавна.");
            }
        } else if (isBedPart(pos, session.playerBedFoot)) {
            if (!session.playerBedBroken) {
                session.playerBedBroken = true;
                tell(player, "ТВОЯ КРОВАТЬ СЛОМАНА! Следующая смерть завершит матч.");
            }
        }
    }

    private static boolean isBedPart(BlockPos pos, BlockPos foot) {
        return pos.equals(foot) || pos.equals(foot.relative(Direction.NORTH))
                || pos.equals(foot.relative(Direction.SOUTH));
    }

    @SubscribeEvent
    public static void onPlayerRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || !session.isBedWars()) return;

        if (session.playerBedBroken) {
            tell(player, "ПОРАЖЕНИЕ: твоя кровать уничтожена.");
            SESSIONS.remove(player.getUUID());
            restoreAttackSpeed(player);
            return;
        }

        player.teleportTo(session.origin.getX() + 1.5, session.origin.getY(), session.origin.getZ() + 1.5);
        player.inventory.add(new ItemStack(Items.WOODEN_SWORD));
        player.inventory.add(new ItemStack(Items.WHITE_WOOL, 16));
        tell(player, "Респавн! Кровать ещё цела — продолжай матч.");
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) event.world;
        Iterator<Map.Entry<UUID, Session>> iterator = SESSIONS.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, Session> entry = iterator.next();
            Session session = entry.getValue();
            if (session.world != world) continue;

            ServerPlayerEntity player = world.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) continue;
            session.ticks++;

            if (session.bridgeMode != null) {
                if (session.bridgeCompletedTick == 0) {
                    double dx = player.getX() - (session.bridgeEnd.getX() + 0.5D);
                    double dz = player.getZ() - (session.bridgeEnd.getZ() + 0.5D);
                    if (dx * dx + dz * dz <= 36.0D
                            && Math.abs(player.getY() - session.bridgeEnd.getY()) <= 4.0D) {
                        session.bridgeCompletedTick = session.ticks;
                        tell(player, "ФИНИШ! " + session.bridgeMode + " завершён за " + (session.ticks / 20) + " сек. Карта перезапустится через 3 секунды.");
                    }
                } else if (session.ticks - session.bridgeCompletedTick >= 60) {
                    resetBridge(player, session);
                }
            }

            if (session.isBedWars() && session.ticks % 100 == 0) {
                dropGeneratorItem(world, session.origin.getX() - 3.0, session.origin.getY(),
                        session.origin.getZ() + 3.0, Items.IRON_INGOT, 2);
                dropGeneratorItem(world, session.origin.getX() + 60.0, session.origin.getY(),
                        session.origin.getZ() + 3.0, Items.IRON_INGOT, 2);
            }
            if (session.isBedWars() && session.ticks % 300 == 0) {
                dropGeneratorItem(world, session.origin.getX() - 3.0, session.origin.getY(),
                        session.origin.getZ() + 3.0, Items.GOLD_INGOT, 1);
                dropGeneratorItem(world, session.origin.getX() + 60.0, session.origin.getY(),
                        session.origin.getZ() + 3.0, Items.GOLD_INGOT, 1);
            }
            // The defender physically collects the iron and gold dropped at its generator.
            if (session.isBedWars() && session.bot != null && session.bot.isAlive() && !session.botReleased) {
                for (ItemEntity dropped : world.getEntitiesOfClass(ItemEntity.class,
                        session.bot.getBoundingBox().inflate(3.0D), item -> true)) {
                    ItemStack stack = dropped.getItem();
                    if (stack.getItem() == Items.IRON_INGOT) {
                        session.botIron += stack.getCount();
                        dropped.remove();
                    } else if (stack.getItem() == Items.GOLD_INGOT) {
                        session.botGold += stack.getCount();
                        dropped.remove();
                    }
                }
            }

            if (session.isBedWars() && !session.botReleased && session.botIron >= 20 && session.botGold >= 4
                    && session.bot != null && session.bot.isAlive()) {
                // 20 iron -> 80 wool (5 bundles), 4 gold -> 1 TNT.
                // The bot builds a one-block-wide wool bridge over time instead of spawning a plank runway.
                session.bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND,
                        new ItemStack(Items.WOODEN_SWORD));
                session.bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.OFFHAND,
                        new ItemStack(Items.TNT));
                session.botIron -= 20;
                session.botGold -= 4;
                session.botWool = 80;
                session.botHasTnt = true;
                session.botReleased = true;
                session.botBuilding = true;
                session.botBridgeNextX = session.origin.getX() + 47;
                session.bot.setNoAi(false);
                session.bot.setTarget(null);
                session.bot.getNavigation().moveTo(session.origin.getX() + 48.5,
                        session.origin.getY(), session.origin.getZ() + 3.5, 0.85D);
                tell(player, "Бот купил 80 шерсти и 1 TNT. Он идёт к краю и будет ставить блоки по одному!");
            }

            if (session.isBedWars() && session.botBuilding && session.bot != null && session.bot.isAlive()) {
                // The bot walks to the island edge and physically lays each wool block in front of itself.
                // No pre-generated bridge: each step depends on the bot's current position.
                if (session.ticks % 4 == 0 && session.botWool > 0) {
                    int nextX = (int) Math.floor(session.bot.getX()) - 1;
                    int bridgeY = session.origin.getY() - 1;
                    int bridgeZ = (int) Math.floor(session.bot.getZ());
                    BlockPos placePos = new BlockPos(nextX, bridgeY, bridgeZ);
                    BlockPos headroom = placePos.above();
                    if (nextX >= session.origin.getX() + 9 && world.getBlockState(placePos).isAir()
                            && world.getBlockState(headroom).isAir()) {
                        world.setBlock(placePos, Blocks.WHITE_WOOL.defaultBlockState(), 3);
                        session.botWool--;
                    } else if (nextX < session.origin.getX() + 9 || session.botWool <= 0) {
                        session.botBuilding = false;
                        session.bot.getNavigation().stop();
                        session.bot.setTarget(player);
                        tell(player, "Бот закончил мост и бросился в атаку!");
                    }
                }
                if (session.botBuilding) {
                    session.bot.setTarget(null);
                    session.bot.getNavigation().moveTo(session.origin.getX() + 8.5,
                            session.origin.getY(), session.origin.getZ() + 3.5, 0.85D);
                }
            }

            if (session.isBedWars() && (session.bot == null || !session.bot.isAlive())) {
                if (session.enemyBedBroken) {
                    tell(player, "ПОБЕДА! Кровать противника уничтожена, защитник побеждён.");
                    iterator.remove();
                    restoreAttackSpeed(player);
                    continue;
                }
                if (session.botDeathTick == 0) {
                    session.botDeathTick = session.ticks;
                    tell(player, "Защитник повержен, но кровать цела — он возродится через 5 секунд!");
                } else if (session.ticks - session.botDeathTick >= 100) {
                    session.bot = createBot(world, player, session.origin.getX() + 60.5,
                            session.origin.getY(), session.origin.getZ() + 3.5, true);
                    session.botDeathTick = 0;
                    tell(player, "Защитник возродился!");
                }
            } else if (session.isBedWars() && session.bot != null && session.bot.isAlive()) {
                if (session.botReleased && !session.botBuilding) {
                    session.bot.setNoAi(false);
                    session.bot.setTarget(player);
                } else if (!session.botBuilding) {
                    // Defend the base immediately if the player approaches, even before
                    // the resource goal is reached. Keep the defender on its island:
                    // only activate its melee AI inside the local defensive radius.
                    double defendDistance = session.bot.distanceTo(player);
                    boolean playerThreateningBase = defendDistance <= 9.0D
                            && Math.abs(session.bot.getY() - player.getY()) <= 4.0D;
                    if (playerThreateningBase) {
                        session.bot.setNoAi(false);
                        session.bot.setTarget(player);
                    } else {
                        session.bot.setTarget(null);
                        session.bot.getNavigation().stop();
                        session.bot.setNoAi(true);
                    }
                }
            } else if (session.bot != null && session.bot.isAlive()
                    && session.ticks % 40 == 0 && !session.bot.isNoAi()) {
                session.bot.setTarget(player);
            }
        }
    }

    private static void resetBridge(ServerPlayerEntity player, Session session) {
        ServerWorld world = session.world;
        int minX = Math.min(session.bridgeStart.getX(), session.bridgeEnd.getX()) + 5;
        int maxX = Math.max(session.bridgeStart.getX(), session.bridgeEnd.getX()) - 5;
        for (int x = minX; x <= maxX; x++) {
            for (int y = session.origin.getY() - 1; y <= session.origin.getY() + 3; y++) {
                for (int z = session.origin.getZ() - 5; z <= session.origin.getZ() + 5; z++) {
                    world.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        platform(world, session.bridgeStart.offset(-4, -1, -4), 9, 9, Blocks.STONE);
        platform(world, session.bridgeEnd.offset(-4, -1, -4), 9, 9, Blocks.STONE);
        player.teleportTo(session.bridgeStart.getX() + 1.5, session.bridgeStart.getY(),
                session.bridgeStart.getZ() + 1.5);
        player.inventory.clearContent();
        player.inventory.add(new ItemStack(Items.WHITE_WOOL, 64));
        session.ticks = 0;
        session.bridgeCompletedTick = 0;
        tell(player, "Карта сброшена. Новая попытка — таймер запущен.");
    }

    private static void dropGeneratorItem(ServerWorld world, double x, double y, double z, Item item, int count) {
        ItemEntity entity = new ItemEntity(world, x + 0.5, y + 0.2, z + 0.5, new ItemStack(item, count));
        entity.setDefaultPickUpDelay();
        world.addFreshEntity(entity);
    }

    public static void stop(ServerPlayerEntity player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session != null) {
            removeOldEntities(session);
            restoreAttackSpeed(player);
            tell(player, "Тренировка остановлена.");
        }
    }

    public static void purchase(ServerPlayerEntity player, String itemId) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || !session.isBedWars() || session.finished) {
            tell(player, "Магазин доступен только в матче BedWars.");
            return;
        }

        Item currency;
        int cost;
        ItemStack[] rewards;
        switch (itemId) {
            case "wool":
                currency = Items.IRON_INGOT; cost = 4;
                rewards = new ItemStack[]{new ItemStack(Items.WHITE_WOOL, 16)}; break;
            case "stone_sword":
                currency = Items.IRON_INGOT; cost = 10;
                rewards = new ItemStack[]{new ItemStack(Items.STONE_SWORD)}; break;
            case "iron_sword":
                currency = Items.GOLD_INGOT; cost = 7;
                rewards = new ItemStack[]{new ItemStack(Items.IRON_SWORD)}; break;
            case "pickaxe":
                currency = Items.IRON_INGOT; cost = 10;
                rewards = new ItemStack[]{new ItemStack(Items.STONE_PICKAXE)}; break;
            case "axe":
                currency = Items.IRON_INGOT; cost = 10;
                rewards = new ItemStack[]{new ItemStack(Items.STONE_AXE)}; break;
            case "apple":
                currency = Items.GOLD_INGOT; cost = 4;
                rewards = new ItemStack[]{new ItemStack(Items.GOLDEN_APPLE)}; break;
            case "tnt":
                currency = Items.GOLD_INGOT; cost = 4;
                rewards = new ItemStack[]{new ItemStack(Items.TNT)}; break;
            case "bow":
                currency = Items.GOLD_INGOT; cost = 12;
                rewards = new ItemStack[]{new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 8)}; break;
            case "armor":
                currency = Items.GOLD_INGOT; cost = 12;
                rewards = new ItemStack[]{new ItemStack(Items.IRON_CHESTPLATE)}; break;
            case "pearl":
                currency = Items.EMERALD; cost = 4;
                rewards = new ItemStack[]{new ItemStack(Items.ENDER_PEARL)}; break;
            default:
                tell(player, "Неизвестный товар.");
                return;
        }

        if (!consume(player, currency, cost)) {
            tell(player, "Недостаточно ресурсов для покупки.");
            return;
        }
        for (ItemStack reward : rewards) player.inventory.add(reward);
        tell(player, "Покупка выполнена.");
    }

    private static boolean consume(ServerPlayerEntity player, Item item, int amount) {
        int available = 0;
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == item) available += stack.getCount();
        }
        if (available < amount) return false;

        int left = amount;
        for (int i = 0; i < player.inventory.items.size() && left > 0; i++) {
            ItemStack stack = player.inventory.items.get(i);
            if (stack.getItem() != item) continue;
            int taken = Math.min(left, stack.getCount());
            stack.shrink(taken);
            left -= taken;
            if (stack.isEmpty()) player.inventory.items.set(i, ItemStack.EMPTY);
        }
        return true;
    }

    private static final class Session {
        final ServerWorld world;
        final BlockPos origin;
        TrainingBotEntity bot;
        VillagerEntity shop;
        VillagerEntity enemyShop;
        int botIron;
        int botGold;
        int botWool;
        int botBridgeNextX;
        boolean botHasTnt;
        boolean botReleased;
        boolean botBuilding;
        BlockPos playerBedFoot;
        BlockPos enemyBedFoot;
        int ticks;
        int botDeathTick;
        boolean playerBedBroken;
        boolean enemyBedBroken;
        boolean finished;
        String bridgeMode;
        BlockPos bridgeStart;
        BlockPos bridgeEnd;
        int bridgeCompletedTick;

        Session(ServerWorld world, BlockPos origin, TrainingBotEntity bot, VillagerEntity shop) {
            this.world = world;
            this.origin = origin;
            this.bot = bot;
            this.shop = shop;
        }

        boolean isBedWars() { return playerBedFoot != null && enemyBedFoot != null; }
    }
}