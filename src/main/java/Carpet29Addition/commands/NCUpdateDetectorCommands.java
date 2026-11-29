package Carpet29Addition.commands;

import Carpet29Addition.commands.helpers.RequiresHelpers;
import Carpet29Addition.utils.CommandRegistrar;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;

import static Carpet29Addition.RegistrationRules.NCUpdateDetector;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/*
注册指令（未完成）
1.清除所有维度所有坐标的两个map的所有数据 /NCUpdateDetectorClear
2.清除当前维度所有坐标的两个map的所有数据 /NCUpdateDetectorClear dimension
3.清空指定维度的所有坐标的两个map的所有数据 /NCUpdateDetectorClear dimension <dimension>
4.清除当前维度指定坐标的两个map的所有数据 /NCUpdateDetectorClear dimension <pos>
*/
public class NCUpdateDetectorCommands implements CommandRegistrar
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> clearCommand = literal("NCUpdateDetectorClear");// /NCUpdateDetectorClear 开头
        clearCommand.
                requires(c -> NCUpdateDetector && RequiresHelpers.opCanUse(c)).
                executes(c -> clearAll(c.getSource())
                );
        clearCommand.
                then(
                literal("dimension").
                        executes(c -> clearDimension(c.getSource())) // /NCUpdateDetectorClear dimension
                    );
        clearCommand.
                then(
                argument("dimension", DimensionArgument.dimension()).
                        executes(c -> clearDimension(c.getSource())) // /NCUpdateDetectorClear dimension <dimension>
                    );

        dispatcher.register(clearCommand);
    }

    private int clearDimension(CommandSourceStack source)  //清除指定维度或当前维度的所有坐标的两个map的所有数据
    {
        return 0;
    }

    private int clearAll(CommandSourceStack source)  //清除所有维度所有坐标的两个map的所有数据
    {
        return 0;
    }
}