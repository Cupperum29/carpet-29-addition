package Carpet29Addition.commands.validators;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;

//? if >=26.4{
/*import carpet.utils.CommandHelper;
*///?}elif >= 1.21.11{

import net.minecraft.server.permissions.Permissions;
//? }
public class Requires
{
    //单boolean规则+权限判断
    public static Predicate<CommandSourceStack> booleanRulesAndOps(BooleanSupplier rule)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements
                (
                        CommandHelper.requireCondition(rule),
                        CommandHelper.commandPermission(() -> "ops")
                );
        *///?}else{
        return c -> rule.getAsBoolean() &&
                //? if >= 1.21.11
                c.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
                //? else
                //c.hasPermission(2);
        //?}
    }
    //双boolean规则+权限判断
    public static Predicate<CommandSourceStack> booleanRulesAndOps(BooleanSupplier rule1, BooleanSupplier rule2)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements(CommandHelper.requireCondition(rule1),CommandHelper.andRequirements(CommandHelper.requireCondition(rule2), CommandHelper.commandPermission(() -> "ops")));
        *///?}else{
        return c -> rule1.getAsBoolean() && rule2.getAsBoolean() &&
                //? if >= 1.21.11
                 c.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
                //? else
                 //c.hasPermission(2);
        //?}
    }
    //单boolean规则
    public static Predicate<CommandSourceStack> booleanRules(BooleanSupplier rule)
    {
        //? if >= 26.4{
        /*return CommandHelper.requireCondition(rule);
        *///?}else{
        return c -> rule.getAsBoolean();
        //?}
    }
    //双boolean规则
    public static Predicate<CommandSourceStack> booleanRules(BooleanSupplier rule1, BooleanSupplier rule2)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements
                (
                        CommandHelper.requireCondition(rule1),
                        CommandHelper.requireCondition(rule2)
                );
        *///?}else{
        return c -> rule1.getAsBoolean() && rule2.getAsBoolean();
        //?}
    }
    //纯权限>=2（无规则），用于子节点
    public static Predicate<CommandSourceStack> ops()
    {
        //? if >= 26.4{
        /*return CommandHelper.commandPermission(() -> "ops");
        *///?}else{
        return c ->
                //? if >= 1.21.11
                c.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
                //? else
                //c.hasPermission(2);
        //?}
    }
    /**
     * 创造模式判断（执行体用）：玩家需创造模式，命令方块/控制台等非玩家来源放行。
     * 对应原 canUse 里 player.isCreative() 的部分。权限已在 requires 里检查过，这里只补创造模式。
     */
    public static final SimpleCommandExceptionType notCreativeException
            = new SimpleCommandExceptionType(get29StyledTranslationComponent("NOT_CREATIVE"));//仅创造模式可用！
    public static void commandCheckCreative(CommandSourceStack source) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if(player == null || !player.isCreative())throw notCreativeException.create();
    }
    /**
     * 创造模式判断（执行体用）：必须是玩家且为创造模式。
     * 对应原 opCanUse 里 player != null && player.isCreative() 的部分。
     */
    public static boolean requireCreativePlayer(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        return player != null && player.isCreative();
    }
}