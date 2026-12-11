package Carpet29Addition.commands.validators;

import net.minecraft.commands.CommandSourceStack;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public class Requires
{
    //检查玩家能否使用作弊命令且为创造模式
    public static boolean opCanUse(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        return player != null //为玩家
                && player.isCreative() //为创造模式
                && source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);//权限等级 >= 2
    }

    //玩家要求创造模式；命令方块、控制台等非玩家来源没有玩家实体，只校验权限等级 >= 2
    public static boolean canUse(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();       //Commands.LEVEL_GAMEMASTERS.check(source.permissions())这样的权限判断在26.4已无法使用
        if(player != null) return player.isCreative() && source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    //要求不能是玩家，这个写法只能把玩家排除在外，控制台仍然能停止测量
    public static boolean notPlayer(CommandSourceStack source)
    {
        return source.getPlayer() == null;
    }
}