package Carpet29Addition.loggers;

import Carpet29Addition.utils.LoggerRegistrar;

import carpet.logging.HUDLogger;
import carpet.logging.Logger;
import carpet.utils.Messenger;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.DyeColor;

import java.lang.reflect.Field;
import java.util.Arrays;

import static Carpet29Addition.RegistrationRules.hopperCounterParseBoxType;
import static Carpet29Addition.commands.HopperCounterParseBoxTypeCommands.boxTypeOf;

public class HopperCounterParseBoxTypeLoggers implements LoggerRegistrar
{
    public static boolean ACCELERATOR;
    private final String[] boxTypeNames = {"总数", "空盒", "不满盒", "满盒", "纯盒", "杂盒"};
    @Override
    public Logger createLogger(Field accelerator)
    {
        return new HUDLogger
                (
                        accelerator,//就是上面的参数
                        "counterBox",//log的第一个字段
                        "white",//没有第二个字段时的默认第二字段
                        Arrays.stream(DyeColor.values()).map(Object::toString).toArray(String[]::new),//建议（选择）项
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
                            DyeColor color = Arrays.stream(DyeColor.values())
                                    .filter(c -> c.getName().equals(option))
                                    .findFirst().orElse(DyeColor.WHITE);
                            int[] boxType = boxTypeOf(color);
                            MutableComponent msg = Component.literal(color.getName()+"——");
                            for(int i = 0;i<boxTypeNames.length;i++)
                            {                         //都是白色跟漏斗计数器统一格式
                                msg.append(Messenger.c("w " + boxTypeNames[i] + ": " + boxType[i] + " "));
                            }
                            return new Component[] {msg};//数组Component，不同下标就是tab栏的不同行
                        }
                );
    }
}
