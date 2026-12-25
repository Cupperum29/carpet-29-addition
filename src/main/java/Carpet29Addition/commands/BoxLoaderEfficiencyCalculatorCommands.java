package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import static Carpet29Addition.RegistrationRules.boxLoaderEfficiencyCalculator;
//? if < 26.4
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//?else
//import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static Carpet29Addition.utils.Translator.sendSuccessTranslatableKey;
/*
 * 打包机效率计算器命令
 * /boxLoaderEfficiency <speed_rate> -> 计算对应倍速的打包机的效率
*/
public class BoxLoaderEfficiencyCalculatorCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher){}
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        LiteralArgumentBuilder<CommandSourceStack> boxLoaderEfficiencyCalculatorCommands = literal("boxLoaderEfficiency")
                .requires(Requires.booleanRulesAndOps(() -> boxLoaderEfficiencyCalculator));
        // /boxLoaderEfficiency <speedRate> -> 计算对应倍速的打包机的效率
        boxLoaderEfficiencyCalculatorCommands
                .then(argument("speedRate", integer(1))
                        .executes(c ->
                                fullSpeedBoxLoader(c.getSource(), c.getArgument("speedRate", Integer.class))));
        dispatcher.register(boxLoaderEfficiencyCalculatorCommands);
    }
    private final static int singleSpeedRate = 60 * 60 * 20 / HopperBlockEntity.MOVE_ITEM_SPEED;
    public int fullSpeedBoxLoader(CommandSourceStack source, int speedRate)
    {
        sendSuccessTranslatableKey(source, "efficiency", ChatFormatting.WHITE, speedRate, singleSpeedRate * speedRate);
        return 1;
    }
}
