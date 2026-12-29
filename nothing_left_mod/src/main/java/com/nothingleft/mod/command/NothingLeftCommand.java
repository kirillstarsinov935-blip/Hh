package com.nothingleft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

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
        player.sendMessage(new StringTextComponent("Nothing_left услышал тебя. Пока он ещё не умеет отвечать."), player.getUUID());
        return 1;
    }
}