package com.nothingleft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.Comparator;
import java.util.List;

public final class NothingLeftCommand {
    private NothingLeftCommand() { }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("nothing_left")
            .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource())))
            .then(Commands.literal("how_are_you").executes(ctx -> say(ctx.getSource(),
                "Я в порядке. Я наблюдаю.")))
            .then(Commands.literal("follow").executes(ctx -> {
                NothingLeftEntity entity = find(ctx.getSource());
                if (entity == null) return 0;
                entity.setFollowing(true);
                return say(ctx.getSource(), "Я следую за тобой.");
            }))
            .then(Commands.literal("stay").executes(ctx -> {
                NothingLeftEntity entity = find(ctx.getSource());
                if (entity == null) return 0;
                entity.setFollowing(false);
                return say(ctx.getSource(), "Я останусь здесь.");
            }))
            .then(Commands.literal("help").executes(ctx -> {
                NothingLeftEntity entity = find(ctx.getSource());
                if (entity == null) return 0;
                entity.setGuardEnabled(true);
                return say(ctx.getSource(), "Я защищу тебя от монстров.");
            }))
            .then(Commands.literal("guard_off").executes(ctx -> {
                NothingLeftEntity entity = find(ctx.getSource());
                if (entity == null) return 0;
                entity.setGuardEnabled(false);
                return say(ctx.getSource(), "Режим защиты выключен.");
            }))
            .then(Commands.literal("bread").executes(ctx -> feed(ctx.getSource())))
            .then(Commands.literal("request")
                .then(Commands.argument("item", StringArgumentType.greedyString())
                    .executes(ctx -> say(ctx.getSource(), "Ты попросил у меня: "
                        + StringArgumentType.getString(ctx, "item")
                        + ". Пока я не умею создавать предметы."))))
        );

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
        if (entity == null) {
            player.sendMessage(new StringTextComponent("Nothing_left не найден рядом."), player.getUUID());
        }
        return entity;
    }

    private static int feed(CommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        NothingLeftEntity entity = find(source);
        if (entity == null) return 0;
        if (!player.getMainHandItem().is(Items.BREAD)) {
            player.sendMessage(new StringTextComponent("Возьми хлеб в руку и повтори /nothing_left bread."), player.getUUID());
            return 0;
        }
        entity.feedBread(player);
        return say(source, "...");
    }

    private static int say(CommandSource source, String line) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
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
        player.sendMessage(new StringTextComponent("Вы → Nothing_left: " + message), player.getUUID());
        return say(source, "Я услышал.");
    }
}