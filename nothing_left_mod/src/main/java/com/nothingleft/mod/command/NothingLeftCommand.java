package com.nothingleft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

public final class NothingLeftCommand {
    private NothingLeftCommand() { }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("nothing_left")
            .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource()))));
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
}
