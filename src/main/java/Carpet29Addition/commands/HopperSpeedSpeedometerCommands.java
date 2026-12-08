package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

// 漏斗速测速器
// 测量一个机器的平均漏斗速
// 指令：
//    /hopperSpeed start <capacity> ?<offset> -> 开始测量。<capacity>为测试的物品的数量，单位：个；<offset>为偏移量，单位：gt，无<offset>则默认0
//    /hopperSpeed stop -> 停止测量，并根据前面给的<capacity>和<offset>计算出平均漏斗速并播报
//    公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间
public class HopperSpeedSpeedometerCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> hopperSpeedSpeedometerCommands = literal("hopperSpeed")
                .requires(c -> RegistrationRules.hopperSpeedSpeedometer && Requires.canUse(c));
                                                                              //开启规则并且是op或者命令方块
        hopperSpeedSpeedometerCommands
                .then
                        (
                                literal("start")
                                        .then
                                                (                             //限制物品数量为[1，1kw]
                                                        argument("capacity", IntegerArgumentType.integer(1, 10000000))
                                                                .executes(c -> 0)
                                                )
                        );
        dispatcher.register(hopperSpeedSpeedometerCommands);
    }
}
