package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.util.Arrays;

import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;
import static Carpet29Addition.RegistrationRules.hopperSpeedSpeedometer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.ChatFormatting.*;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
*///?}

// 漏斗速测速器
// 测量一个机器的平均漏斗速
// 指令：
//    /hopperSpeed start <capacity> ?<offset> -> 开始测量。<capacity>为测试的物品的数量，单位：个；<offset>为偏移量，单位：gt，无<offset>则默认0
//    /hopperSpeed finish -> 完成测量，并根据前面给的<capacity>和<offset>计算出平均漏斗速并播报
//    /hopperSpeed stop -> 强制停止测量，不计算平均漏斗速
//    公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间

// 这个东西一般也没好几个机器同时测吧，我就直接全服共用了一个数据了
// 真有需求就到时候再说嘿嘿
public class HopperSpeedSpeedometerCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> hopperSpeedSpeedometerCommands = literal("hopperSpeed")
                .requires(Requires.booleanRulesAndOps(() -> hopperSpeedSpeedometer));//开启规则并且是op或者命令方块

        // /hopperSpeed start ~
        hopperSpeedSpeedometerCommands
                .then(literal("start")
                        .then(argument("capacity", integer(1, 10000000))//限制物品数量为[1，1kw]，太多就要测太久
                                .executes(c ->
                                        start(c.getSource(), getInteger(c, "capacity"), 0))
                                .then(argument("offset", integer())
                                        .executes(c ->
                                                start(c.getSource(), getInteger(c, "capacity"), getInteger(c, "offset"))))));
        // /hopperSpeed finish
        hopperSpeedSpeedometerCommands
                .then(literal("finish")
                        .executes(c -> finish(c.getSource())));
        // /hopperSpeed stop
        hopperSpeedSpeedometerCommands
                .then(literal("stop")
                        .executes(c -> stop(c.getSource())));
        dispatcher.register(hopperSpeedSpeedometerCommands);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    public static final SimpleCommandExceptionType occupiedException
            = new SimpleCommandExceptionType(get29StyledTranslationComponent("OCCUPIED"));//当前有正在进行的测量，请询问管理员！
    public static final SimpleCommandExceptionType noTaskException
            = new SimpleCommandExceptionType(get29StyledTranslationComponent("NO_TASK"));//当前无正在进行中的测量！
    public static final SimpleCommandExceptionType finishInAdvanceException
            = new SimpleCommandExceptionType(get29StyledTranslationComponent("FINISH_IN_ADVANCE"));//测量时间不足，无法计算平均漏斗倍速！
    //用数组中分别存储{capacity,startTick,finishTick,offset}
    final long[] measurement ={0,0,0,0};
    //开启测量
    public int start(CommandSourceStack c, int capacity, int offset) throws CommandSyntaxException
    {
        if(Arrays.stream(measurement).anyMatch(v -> v != 0))throw occupiedException.create();//数组中任意一个数字不为0，说明有测量在进行
        measurement[0] = capacity;
        measurement[3] = offset;
        measurement[1] = c.getLevel().getGameTime();
                                        //容量为<capacity>、偏移量为<offset>的测量已开启
        c.sendSuccess(() -> get29StyledTranslationComponent("start", AQUA, capacity, offset), false);//start
        return 1;
    }
    //完成测量
    public int finish(CommandSourceStack c) throws CommandSyntaxException
    {
        if(measurement[0] == 0 || measurement[1] == 0)throw noTaskException.create();//当前无正在进行中的测量！
        measurement[2] = c.getLevel().getGameTime();
        long duration = measurement[2] - measurement[1];//获取经过的游戏刻数
        if(duration < measurement[3])throw finishInAdvanceException.create();
        //计算平均漏斗倍速。公式：平均漏斗倍速 = 物品数量 / （开始到停止经历的游戏刻数 - offset） * 漏斗冷却时间
        String hopperSpeedRate = String.format("%.2f", (double) measurement[0] / (duration - measurement[3]) * HopperBlockEntity.MOVE_ITEM_SPEED);
        c.sendSuccess(() -> get29StyledTranslationComponent("output.head",GREEN), false);
        c.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("output.body",WHITE),"g :","c " + hopperSpeedRate), false);
        Arrays.fill(measurement, 0);//将数组中所有元素设为0，表示测量已完成
        return 1;
    }
    //强制停止测量
    public int stop(CommandSourceStack c) throws CommandSyntaxException
    {
        if(measurement[0] == 0 || measurement[1] == 0)throw noTaskException.create();
        c.sendSuccess(() -> get29StyledTranslationComponent("stop",YELLOW), false);
        Arrays.fill(measurement, 0);//将数组中所有元素设为0，表示测量已停止
        return 1;
    }
}
