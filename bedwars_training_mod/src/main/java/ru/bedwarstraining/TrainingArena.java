package ru.bedwarstraining;

import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

import net.minecraft.block.Blocks;
import net.minecraft.block.BedBlock;
import net.minecraft.state.properties.BedPart;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BedWarsTraining.MOD_ID)
public final class TrainingArena {
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private TrainingArena() {}

    public static void start(ServerPlayerEntity player, String mode) {
        ServerWorld world = player.getLevel();
        BlockPos origin = player.blockPosition().offset(40, 12, 0);
        Session old = SESSIONS.remove(player.getUUID());
        if (old != null && old.bot != null && old.bot.isAlive()) old.bot.remove();

        if ("BedWars".equals(mode)) {
            startBedWars(player, world, origin);
        } else if (mode.contains("Bridge") || "Bridging".equals(mode) || "Breezily".equals(mode) || "God Bridge".equals(mode)) {
            startBridge(player, world, origin, mode);
        } else if ("Aim".equals(mode)) {
            startAim(player, world, origin);
        } else {
            startCombat(player, world, origin, mode);
        }
    }

    private static void startBedWars(ServerPlayerEntity player, ServerWorld world, BlockPos origin) {
        platform(world, origin.offset(-5, 0, -5), 11, 11, Blocks.OAK_PLANKS);
        platform(world, origin.offset(25, 0, -5), 11, 11, Blocks.OAK_PLANKS);
        platform(world, origin.offset(5, -1, -2), 11, 1, Blocks.WHITE_WOOL);
        platform(world, origin.offset(15, -1, -2), 11, 1, Blocks.WHITE_WOOL);
        platform(world, origin.offset(0, -1, 0), 3, 3, Blocks.WHITE_WOOL);
        platform(world, origin.offset(30, -1, 0), 3, 3, Blocks.RED_WOOL);
        placeBed(world, origin.offset(0, 1, 2), Direction.NORTH, Blocks.BLUE_BED);
        placeBed(world, origin.offset(30, 1, 2), Direction.SOUTH, Blocks.RED_BED);

        player.teleportTo(origin.getX() + 1.5, origin.getY() + 1, origin.getZ() + 1.5);
        giveCombatKit(player, true);
        ZombieEntity bot = createBot(world, player, origin.getX() + 31.5, origin.getY() + 1, origin.getZ() + 1.5, false);
        SESSIONS.put(player.getUUID(), new Session(world, origin, bot, 0));
        tell(player, "BedWars: построй мост, сломай красную кровать и победи защитника.");
    }

    private static void startCombat(ServerPlayerEntity player, ServerWorld world, BlockPos origin, String mode) {
        platform(world, origin.offset(-7, 0, -7), 15, 15, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY() + 1, origin.getZ() + 1.5);
        giveCombatKit(player, false);
        boolean stationary = "Тест комбы".equals(mode);
        double bx = "Knockback".equals(mode) ? origin.getX() + 5.5 : origin.getX() + 9.5;
        ZombieEntity bot = createBot(world, player, bx, origin.getY() + 1, origin.getZ() + 1.5, stationary);
        SESSIONS.put(player.getUUID(), new Session(world, origin, bot, 0));
        if ("Knockback".equals(mode)) {
            tell(player, "Knockback: выталкивай бота с платформы.");
        } else if (stationary) {
            tell(player, "Тест комбы: бей неподвижную цель и держи серию попаданий.");
        } else {
            tell(player, "PvP / Дуэль: победи бота на тренировочной арене.");
        }
    }

    private static void startAim(ServerPlayerEntity player, ServerWorld world, BlockPos origin) {
        platform(world, origin.offset(-3, 0, -3), 7, 7, Blocks.STONE);
        platform(world, origin.offset(7, 0, -2), 1, 5, Blocks.STONE);
        platform(world, origin.offset(13, 0, -2), 1, 5, Blocks.STONE);
        platform(world, origin.offset(19, 0, -2), 1, 5, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY() + 1, origin.getZ() + 1.5);
        giveCombatKit(player, false);
        spawnTarget(world, origin.getX() + 7.5, origin.getY() + 1, origin.getZ() + 0.5);
        spawnTarget(world, origin.getX() + 13.5, origin.getY() + 1, origin.getZ() + 0.5);
        spawnTarget(world, origin.getX() + 19.5, origin.getY() + 1, origin.getZ() + 0.5);
        SESSIONS.put(player.getUUID(), new Session(world, origin, null, 0));
        tell(player, "Aim: тренируй точность по трём неподвижным целям на разной дистанции.");
    }

    private static void startBridge(ServerPlayerEntity player, ServerWorld world, BlockPos origin, String mode) {
        int gap = "God Bridge".equals(mode) ? 28 : ("Breezily".equals(mode) ? 22 : 16);
        platform(world, origin.offset(-3, 0, -3), 7, 7, Blocks.STONE);
        platform(world, origin.offset(gap + 1, 0, -3), 7, 7, Blocks.STONE);
        player.teleportTo(origin.getX() + 1.5, origin.getY() + 1, origin.getZ() + 1.5);
        player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 64));
        SESSIONS.put(player.getUUID(), new Session(world, origin, null, 0));
        tell(player, mode + ": доберись до дальней платформы. Промахи и поставленные блоки будут учитываться.");
    }

    private static void giveCombatKit(ServerPlayerEntity player, boolean bedWars) {
        player.getInventory().add(new ItemStack(Items.WOODEN_SWORD));
        player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 64));
        player.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
        if (bedWars) player.getInventory().add(new ItemStack(Items.STONE_AXE));
    }

    private static ZombieEntity createBot(ServerWorld world, ServerPlayerEntity player,
                                           double x, double y, double z, boolean stationary) {
        ZombieEntity bot = EntityType.ZOMBIE.create(world);
        if (bot != null) {
            bot.moveTo(x, y, z, 180, 0);
            bot.setCustomNameVisible(true);
            bot.setCustomName(new net.minecraft.util.text.StringTextComponent(stationary ? "Combo Target" : "BedWars Bot"));
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new ItemStack(Items.IRON_SWORD));
            if (stationary) bot.setNoAi(true);
            else bot.setTarget(player);
            bot.setPersistenceRequired();
            world.addFreshEntity(bot);
        }
        return bot;
    }

    private static void spawnTarget(ServerWorld world, double x, double y, double z) {
        ZombieEntity target = EntityType.ZOMBIE.create(world);
        if (target != null) {
            target.moveTo(x, y, z, 180, 0);
            target.setNoAi(true);
            target.setPersistenceRequired();
            target.setCustomNameVisible(true);
            target.setCustomName(new net.minecraft.util.text.StringTextComponent("Aim Target"));
            world.addFreshEntity(target);
        }
    }

    private static void tell(ServerPlayerEntity player, String message) {
        player.sendMessage(new net.minecraft.util.text.StringTextComponent(message), player.getUUID());
    }

    private static void platform(ServerWorld world, BlockPos start, int width, int depth, net.minecraft.block.Block block) {
        for (int x = 0; x < width; x++) for (int z = 0; z < depth; z++)
            world.setBlock(start.offset(x, 0, z), block.defaultBlockState(), 3);
    }

    private static void placeBed(ServerWorld world, BlockPos foot, Direction facing, net.minecraft.block.Block bed) {
        BlockPos head = foot.relative(facing);
        world.setBlock(foot, bed.defaultBlockState().setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, BedPart.FOOT), 3);
        world.setBlock(head, bed.defaultBlockState().setValue(BedBlock.FACING, facing).setValue(BedBlock.PART, BedPart.HEAD), 3);
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) event.world;
        for (Map.Entry<UUID, Session> entry : SESSIONS.entrySet()) {
            Session s = entry.getValue();
            if (s.world != world) continue;
            s.ticks++;
            if (s.ticks % 100 == 0 && s.bot != null) {
                ServerPlayerEntity player = world.getServer().getPlayerList().getPlayer(entry.getKey());
                if (player != null && player.isAlive() && s.bot.isAlive()) {
                    // Keep the opponent focused on the player during combat drills.
                    s.bot.setTarget(player);
                }
            }
            if (s.ticks % 100 == 0 && s.bot != null && s.bot.isAlive()) {
                ServerPlayerEntity player = world.getServer().getPlayerList().getPlayer(entry.getKey());
                if (player != null && player.isAlive() && s.origin.distToCenterSqr(player.position()) > 3600.0D) {
                    s.bot.setTarget(null);
                }
            }
        }
    }

    private static final class Session {
        final ServerWorld world;
        final BlockPos origin;
        final ZombieEntity bot;
        int ticks;
        Session(ServerWorld world, BlockPos origin, ZombieEntity bot, int ticks) {
            this.world = world; this.origin = origin; this.bot = bot; this.ticks = ticks;
        }
    }
}