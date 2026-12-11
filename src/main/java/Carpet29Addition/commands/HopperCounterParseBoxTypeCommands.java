package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;
import Carpet29Addition.utils.rules.HopperCounterParseBoxTypeInterface;

import carpet.CarpetSettings;
import carpet.helpers.HopperCounter;
import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;

import static Carpet29Addition.RegistrationRules.hopperCounterParseBoxType;
import static carpet.CarpetSettings.hopperCounters;
import static net.minecraft.commands.Commands.literal;

//
//  /counterBox -> 列出所有颜色的漏斗计数器里的盒子类型以及数量
//  /counterBox <color>  -> 列出指定颜色的漏斗计数器里的盒子类型以及数量
//  /counterBox reset -> 重置所有漏斗计数器的盒子类型数量
//  /counterBox reset <color> -> 重置指定颜色的漏斗计数器的盒子类型数量
public class HopperCounterParseBoxTypeCommands implements CommandRegistrar
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> parseBoxTypeCommand = literal("counterBox")
                .requires(Requires.booleanRulesAndOps(() -> hopperCounterParseBoxType, () -> hopperCounters))//需要规则和漏斗计数器启用
                .executes(c-> listAll(c.getSource()));
        for(DyeColor color : DyeColor.values())
        {
            parseBoxTypeCommand.then(literal(color.getName()).executes(c-> listColor(c.getSource(), color, false)));
            parseBoxTypeCommand.then(literal("reset").then(literal(color.getName()).executes(c-> resetColor(c.getSource(), color))));
        }
        parseBoxTypeCommand.then(literal("reset").executes(c-> resetAll(c.getSource())));
        dispatcher.register(parseBoxTypeCommand);
    }

    public final String[] boxTypeNames = {"总数", "空盒", "不满盒", "满盒", "纯盒", "杂盒"};
    //从接口获取每种颜色的盒子类型数量数组
    public static int[] boxTypeOf(DyeColor color)
    {
        HopperCounter counter = HopperCounter.getCounter(color);
        return ((HopperCounterParseBoxTypeInterface) counter).Carpet29Addition$boxType();
    }

    //  /counterBox
    public int listAll(CommandSourceStack sourceStack)
    {
        int i = 0;
        for (DyeColor color : DyeColor.values())
        {
           i += listColor(sourceStack, color, true);
        }
        if(i == 0)
        {
            sourceStack.sendSuccess(() -> Messenger.c("y 所有漏斗计数器都没有物品！"), false);
        }
        return 1;
    }
    //  /counterBox <color>
    public int listColor(CommandSourceStack sourceStack, DyeColor color,boolean all)
    {
        //空一行
        //第二行：Boxes for <color>,total:<total> [x] 清空按钮
        //后面五行：- <boxType>:<count>
        int[] boxType = boxTypeOf(color);
        //source.sendSuccess(supplier, false)
        if(boxType[0] == 0)
        {
            if(!all) sourceStack.sendSuccess(() -> Messenger.c("y 当前计数器没有物品！"), false);
            return 0;
        }
        sourceStack.sendSuccess(() -> Messenger.c("n"), false);
        sourceStack.sendSuccess(() -> Messenger.c("w Boxes for " + color.getName() + " , total: " + boxType[0], "nb [x]","^g reset","!/counterBox reset " + color.getName()), false);
        for(var ref = new Object() {int i = 1;}; ref.i < boxType.length; ref.i++)
        {
            sourceStack.sendSuccess(() -> Messenger.c("g - ","w " + boxTypeNames[ref.i] , "g : ","w " + boxType[ref.i]), false);
        }
        return 1;
    }

    //  /counterBox reset
    public int resetAll(CommandSourceStack sourceStack)
    {
        for (DyeColor color : DyeColor.values())
        {
            Arrays.fill(boxTypeOf(color), 0);
        }
        sourceStack.sendSuccess(() -> Messenger.c("y 所有漏斗计数器中的盒子解析都已重置！"), false);
        return 1;
    }

    //  /counterBox reset <color>
    public int resetColor(CommandSourceStack sourceStack, DyeColor color)
    {
        Arrays.fill(boxTypeOf(color), 0);
        sourceStack.sendSuccess(() -> Messenger.c("y 当前漏斗计数器中的盒子解析已重置！"), false);
        return 1;
    }
}
