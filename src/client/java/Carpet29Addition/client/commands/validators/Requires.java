package Carpet29Addition.client.commands.validators;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public class Requires
{
    //仿照服务端注册指令的requires类写一个客户端指令的requires类

    //单boolean规则
    public static Predicate<FabricClientCommandSource> booleanRules(BooleanSupplier rule)
    {
        return c -> rule.getAsBoolean();
    }
    //双boolean规则
    public static Predicate<FabricClientCommandSource> booleanRules(BooleanSupplier rule1, BooleanSupplier rule2)
    {
        return c -> rule1.getAsBoolean() && rule2.getAsBoolean();
    }
}
