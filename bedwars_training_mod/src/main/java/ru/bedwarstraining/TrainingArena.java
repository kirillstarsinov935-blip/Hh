package ru.bedwarstraining;

import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

import net.minecraft.block.Blocks;
import net.minecraft.block.BedBlock;
import net.minecraft.block.enums.BedPart;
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

        // Build a self-contained practice map away from the player's current position.
        platform(world, origin.offset(-5, 0, -5), 11, 11, Blocks.OAK_PLANKS);
        platform(world, origin.offset(25, 0, -5), 11, 11, Blocks.OAK_PLANKS);
        platform(world, origin.offset(5, -1, -2), 11, 1, Blocks.WHITE_WOOL);
        platform(world, origin.offset(10, -1, -2), 1, 5, Blocks.WHITE_WOOL);
        platform(world, origin.offset(15, -1, -2), 11, 1, Blocks.WHITE_WOOL);
        platform(world, origin.offset(0, -1, 0), 3, 3, Blocks.WHITE_WOOL);
        platform(world, origin.offset(30, -1, 0), 3, 3, Blocks.RED_WOOL);

        placeBed(world, origin.offset(0, 1, 2), Direction.NORTH, Blocks.BLUE_BED);
        placeBed(world, origin.offset(30, 1, 2), Direction.SOUTH, Blocks.RED_BED);

        player.teleportTo(origin.getX() + 1.5, origin.getY() + 1, origin.getZ() + 1.5);
        player.getInventory().add(new ItemStack(Items.WOODEN_SWORD));
        player.getInventory().add(new ItemStack(Items.WHITE_WOOL, 64));
        player.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
        player.getInventory().add(new ItemStack(Items.STONE_AXE));

        ZombieEntity bot = EntityType.ZOMBIE.create(world);
        if (bot != null) {
            bot.moveTo(origin.getX() + 31.5, origin.getY() + 1, origin.getZ() + 1.5, 180, 0);
            bot.setCustomNameVisible(true);
            bot.setCustomName(net.minecraft.util.text.StringTextComponent.literal("BedWars Bot"));
            bot.setItemSlot(net.minecraft.inventory.EquipmentSlotType.MAINHAND, new ItemStack(Items.IRON_SWORD));
            bot.setTarget(player);
            world.addFreshEntity(bot);
        }
        SESSIONS.put(player.getUUID(), new Session(world, origin, bot, 0));
        player.sendMessage(net.minecraft.util.text.StringTextComponent.literal("BedWars тренировка запущена: сломай кровать противника и победи бота."), player.getUUID());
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
            if (s.ticks % 100 == 0) {
                ServerPlayerEntity player = world.getServer().getPlayerList().getPlayer(entry.getKey());
                if (player != null && player.isAlive()) {
                    player.spawnAtLocation(new ItemStack(Items.IRON_INGOT, 2));
                    if (s.ticks % 300 == 0) player.spawnAtLocation(new ItemStack(Items.GOLD_INGOT));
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