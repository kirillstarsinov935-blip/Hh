package com.nothingleft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.util.RegistryKey;

public final class NothingLeftCommand {
    private NothingLeftCommand() { }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("nothing_left")
            .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource()))));

        dispatcher.register(Commands.literal("text")
            .then(Commands.argument("message", StringArgumentType.greedyString())
                .executes(ctx -> sendText(ctx.getSource(),
                    StringArgumentType.getString(ctx, "message")))));
    }

    private static NothingLeftEntity find(CommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        List<NothingLeftEntity> nearby = player.getLevel().getEntitiesOfClass(
            NothingLeftEntity.class, player.getBoundingBox().inflate(64.0D));
        NothingLeftEntity entity = nearby.stream()
            .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (entity == null) player.sendMessage(new StringTextComponent("Nothing_left не найден рядом."), player.getUUID());
        return entity;
    }

    private static int say(ServerPlayerEntity player, String line) {
        player.sendMessage(new StringTextComponent("Nothing_left: " + line), player.getUUID());
        return 1;
    }

    private static int spawn(CommandSource source) throws CommandSyntaxException {
        ServerWorld world = source.getLevel();
        BlockPos pos = new BlockPos(source.getPosition());
        for (NothingLeftEntity existing : world.getEntitiesOfClass(
                NothingLeftEntity.class, new AxisAlignedBB(pos).inflate(3.0D))) {
            source.sendFailure(new StringTextComponent("Nothing_left уже находится рядом."));
            return 0;
        }
        NothingLeftEntity entity = NothingLeftMod.NOTHING_LEFT.create(world);
        if (entity == null) {
            source.sendFailure(new StringTextComponent("Не удалось создать Nothing_left."));
            return 0;
        }
        entity.moveTo(source.getPosition().x, source.getPosition().y, source.getPosition().z,
            source.getRotation().y, 0.0F);
        world.addFreshEntity(entity);
        source.sendSuccess(new StringTextComponent("Nothing_left появился рядом."), false);
        return 1;
    }

    private static int sendText(CommandSource source, String message) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        NothingLeftEntity entity = find(source);
        if (entity == null) return 0;

        String command = message.trim().toLowerCase(Locale.ROOT).replace('ё', 'е')
            .replaceAll("[!?.]+$", "").trim();
        player.sendMessage(new StringTextComponent("Вы → Nothing_left: " + message), player.getUUID());

        if (entity.isWaitingForItem(player)) {
            Item item = findItem(command);
            if (item == null) return say(player, "Я не нашёл такой предмет. Попробуй название по-русски или ID, например minecraft:diamond.");
            ItemStack stack = new ItemStack(item, 1);
            if (!player.addItem(stack)) player.drop(stack, false);
            entity.finishItemRequest();
            return say(player, "Держи.");
        }

        if (command.equals("иди за мной") || command.equals("следуй за мной") || command.equals("пойдем") || command.equals("пошли за мной")) {
            entity.setFollowing(true); return say(player, "Иду за тобой.");
        }
        if (command.equals("остановись") || command.equals("стой") || command.equals("останься здесь") || command.equals("жди здесь")) {
            entity.setFollowing(false); return say(player, "Остановился.");
        }
        if (command.equals("помоги мне") || command.equals("защищай меня") || command.equals("защити меня") || command.equals("убей мобов")) {
            entity.setGuardEnabled(true); return say(player, "Я защищу тебя.");
        }
        if (command.equals("хватит защищать") || command.equals("не нападай") || command.equals("выключи защиту")) {
            entity.setGuardEnabled(false); return say(player, "Хорошо. Не буду нападать.");
        }
        if (command.equals("как дела") || command.equals("как ты") || command.equals("ты как")) {
            return say(player, "Я в порядке. Я наблюдаю за тобой.");
        }
        return say(player, "Я услышал тебя.");
    }

    private static Item findItem(String requested) {
        ResourceLocation id = ResourceLocation.tryParse(requested);
        if (id != null) {
            Item byId = ForgeRegistries.ITEMS.getValue(id);
            if (byId != null && byId != net.minecraft.item.Items.AIR) return byId;
        }
        for (Map.Entry<RegistryKey<Item>, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
            Item item = entry.getValue();
            String englishId = entry.getKey().location().getPath().replace('_', ' ');
            String russianName = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            if (englishId.equalsIgnoreCase(requested) || russianName.equalsIgnoreCase(requested)) return item;
        }
        return null;
    }
}