package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.util.Arrays;

import static Carpet29Addition.RegistrationRules.hopperSpeedSpeedometer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

// 漏斗速测速器
// 测量一个机器的平均漏斗速
// 指令：
//    /hopperSpeed start <capacity> ?<offset> -> 开始测量。<capacity>为测试的物品的数量，单位：个；<offset>为偏移量，单位：gt，无<offset>则默认0
//    /hopperSpeed finish -> 完成测量，并根据前面给的<capacity>和<offset>计算出平均漏斗速并播报
//    /hopperSpeed stop -> 强制停止测量，不计算平均漏斗速
//    公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间

// 这个东西一般也没好几个机器同时测吧，我就直接全服共用了一个数据了
// 真有需求就到时候再说
public class HopperSpeedSpeedometerCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> hopperSpeedSpeedometerCommands = literal("hopperSpeed")
                .requires(Requires.booleanRulesAndOps(() -> hopperSpeedSpeedometer));
                                                                              //开启规则并且是op或者命令方块
        // /hopperSpeed start ~
        hopperSpeedSpeedometerCommands
                .then
                        (
                                literal("start")
                                        .then
                                                (                             //限制物品数量为[1，1kw]
                                                        argument("capacity", integer(1, 10000000))
                                                                .executes
                                                                        (c ->
                                                                                start
                                                                                        (
                                                                                                c.getSource(),
                                                                                                getInteger(c, "capacity"),
                                                                                                0
                                                                                        )
                                                                        )
                                                                .then
                                                                        (
                                                                                argument("offset", integer())
                                                                                        .executes(c ->
                                                                                                start
                                                                                                        (
                                                                                                                c.getSource(),
                                                                                                                getInteger(c, "capacity"),
                                                                                                                getInteger(c, "offset")
                                                                                                        )
                                                                                                 )
                                                                        )
                                                )
                        );
        // /hopperSpeed finish
        hopperSpeedSpeedometerCommands
                .then(literal("finish").executes(c -> finish(c.getSource())));
        // /hopperSpeed stop
        hopperSpeedSpeedometerCommands
                .then(literal("stop").executes(c -> stop(c.getSource())));
        dispatcher.register(hopperSpeedSpeedometerCommands);
    }
    //用数组中分别存储{capacity,startTick,finishTick,offset}
    final long[] measurement ={0,0,0,0};
    //开启测量
    public int start(CommandSourceStack c, int capacity, int offset)
    {
        if(Arrays.stream(measurement).anyMatch(v -> v != 0))//数组中任意一个数字不为0，说明有测量在进行
        {
            c.sendSuccess(() -> Messenger.c("y 当前有正在进行的测量，请询问管理员！"), false);
            return 0;
        }
        measurement[0] = capacity;
        measurement[3] = offset;
        measurement[1] = c.getLevel().getGameTime();
                                        //容量为<capacity>、偏移量为<offset>的测量已开启
        c.sendSuccess(() -> Messenger.c("y 物品数量为" + capacity + "、游戏刻偏移量为" + offset + "的测量已开启"), false);
        return 1;
    }
    //完成测量
    public int finish(CommandSourceStack c)
    {
        if(measurement[0] == 0 || measurement[1] == 0)
        {
            c.sendSuccess(() -> Messenger.c("r 当前无正在进行中的测量！"), false);
            return 0;
        }
        measurement[2] = c.getLevel().getGameTime();
        long duration = measurement[2] - measurement[1];//获取经过的游戏刻数
        if(duration < measurement[3])
        {
            c.sendSuccess(() -> Messenger.c("r 测量时间不足，无法计算平均漏斗倍速！"), false);
            return 0;
        }
        //计算平均漏斗倍速。公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间
        String hopperSpeedRate = String.format
                ("%.2f", (double) measurement[0] / (duration - measurement[3]) * HopperBlockEntity.MOVE_ITEM_SPEED);
        c.sendSuccess(() -> Messenger.c("y 测量已完成"), false);
        c.sendSuccess(() -> Messenger.c(" 当前机器的平均漏斗倍速","g :","c " + hopperSpeedRate), false);
        Arrays.fill(measurement, 0);//将数组中所有元素设为0，表示测量已完成
        return 1;
    }
    //强制停止测量
    public int stop(CommandSourceStack c)
    {
        if(measurement[0] == 0 || measurement[1] == 0)
        {
            c.sendSuccess(() -> Messenger.c("r 当前无正在进行中的测量！"), false);
            return 0;
        }
        Arrays.fill(measurement, 0);//将数组中所有元素设为0，表示测量已停止
        c.sendSuccess(() -> Messenger.c("y 测量已停止！"), false);
        return 1;
    }
}
