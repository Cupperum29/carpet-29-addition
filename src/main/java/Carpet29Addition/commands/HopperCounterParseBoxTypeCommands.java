package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.helpers.DyeColors;
import Carpet29Addition.utils.CommandRegistrar;
import Carpet29Addition.utils.rules.HopperCounterParseBoxTypeInterface;

import carpet.helpers.HopperCounter;
import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;

import static Carpet29Addition.RegistrationRules.hopperCounterParseBoxType;
import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;
import static Carpet29Addition.utils.Translator.get29StyledTranslationKey;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.ChatFormatting.*;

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
                .requires(Requires.booleanRulesAndOps(() -> hopperCounterParseBoxType))//需要规则和漏斗计数器启用
                .executes(c-> listAll(c.getSource()));
        for(DyeColor color : DyeColor.values())
        {
            //颜色名统一走 DyeColors（小写），和 /counter <颜色> 保持同一种写法
            parseBoxTypeCommand.then(literal(DyeColors.commandName(color)).executes(c-> listColor(c.getSource(), color, false)));
            parseBoxTypeCommand.then(literal("reset").then(literal(DyeColors.commandName(color)).executes(c-> resetColor(c.getSource(), color))));
        }
        parseBoxTypeCommand.then(literal("reset").executes(c-> resetAll(c.getSource())));
        dispatcher.register(parseBoxTypeCommand);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    private final static String TRANSLATE_KEY_HEAD = get29StyledTranslationKey("boxTypeNames");//仅复制用，用完后删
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
            sourceStack.sendSuccess(() -> get29StyledTranslationComponent("NO_ITEM_ALL", YELLOW), false);//所有漏斗计数器都没有物品
        }
        return 1;
    }
    //  /counterBox <color>
    public int listColor(CommandSourceStack source, DyeColor color, boolean all)
    {
        //空一行
        //第二行：Boxes for <color>,total:<total> [x] 清空按钮
        //后面五行：- <boxType>:<count>
        int[] boxType = boxTypeOf(color);
        //source.sendSuccess(supplier, false)
        if(boxType[0] == 0)
        {
            if(!all) source.sendSuccess(() -> get29StyledTranslationComponent("NO_ITEM_THIS", YELLOW), false);
            return 0;
        }
        source.sendSuccess(() -> Messenger.c("n"), false);//空一行
        String colorName = DyeColors.commandName(color);//显示名和点击执行的指令都用小写，保证点 [x] 一定能解析
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("output.head", WHITE, colorName, boxType[0]), "nb [x]","^g reset","!/counterBox reset " + colorName), false);//嘿嘿这个reset就不翻译了
        for(var ref = new Object(){int i = 1;}; ref.i < boxType.length; ref.i++)
        {
            source.sendSuccess(() -> Messenger.c("g - ", get29StyledTranslationComponent("boxTypeNames." + ref.i, WHITE), "g : ", "w " + boxType[ref.i]), false);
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
        sourceStack.sendSuccess(() -> get29StyledTranslationComponent("RESET_ALL", YELLOW), false);
        return 1;
    }

    //  /counterBox reset <color>
    public int resetColor(CommandSourceStack sourceStack, DyeColor color)
    {
        Arrays.fill(boxTypeOf(color), 0);
        sourceStack.sendSuccess(() -> get29StyledTranslationComponent("RESET_THIS", YELLOW), false);
        return 1;
    }
}
