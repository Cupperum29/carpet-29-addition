package Carpet29Addition.loggers;

import Carpet29Addition.helpers.DyeColors;
import Carpet29Addition.utils.LoggerRegistrar;

import carpet.logging.HUDLogger;
import carpet.logging.Logger;
import carpet.utils.Messenger;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.DyeColor;

import java.lang.reflect.Field;

import static Carpet29Addition.RegistrationRules.hopperCounterParseBoxType;
import static Carpet29Addition.commands.HopperCounterParseBoxTypeCommands.boxTypeOf;
import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;
import static net.minecraft.ChatFormatting.*;

public class HopperCounterParseBoxTypeLoggers implements LoggerRegistrar
{
    public static boolean ACCELERATOR;
    //private final String[] boxTypeNames = {"总数", "空盒", "不满盒", "满盒", "纯盒", "杂盒"};
    @Override
    public Logger createLogger(Field accelerator)
    {
        return new HUDLogger
                (
                        accelerator,//就是上面的参数
                        "counterBox",//log的第一个字段
                        "white",//没有第二个字段时的默认第二字段
                        DyeColors.commandNames(),//建议（选择）项：和指令里的写法保持一致，全是小写
                        true//true时严格，前面那个是选项，false时是建议项
                );
    }

    @Override
    public void onTick(MinecraftServer server, Logger logger)
    {
        if (!ACCELERATOR) return;
        if(!hopperCounterParseBoxType) return;
        logger.log
                (
                        option ->
                        {
                            //选项是用 DyeColors.commandNames()（小写）生成的，解析也必须用小写名，两边才能对上
                            DyeColor color = DyeColors.fromCommandName(option);
                            int[] boxType = boxTypeOf(color);
                            MutableComponent msg = Component.literal(DyeColors.commandName(color)+"——");
                            for(int i = 0; i<6; i++)
                            {
                                msg.append(Messenger.c(get29StyledTranslationComponent("output", WHITE, get29StyledTranslationComponent("boxTypeNames." + i), boxType[i])));
                            }
                            return new Component[] {msg};//数组Component，不同索引就是tab栏的不同行
                        }
                );
    }
}
