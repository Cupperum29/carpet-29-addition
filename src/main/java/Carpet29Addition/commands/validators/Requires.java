package Carpet29Addition.commands.validators;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.server.level.ServerPlayer;

public class Requires
{
    //检查玩家能否使用作弊命令且为创造模式
    public static boolean opCanUse(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        return player != null //为玩家
                && player.isCreative() //为创造模式
                && Commands.LEVEL_GAMEMASTERS.check(source.permissions()) ;//权限等级 >= 2
    }

    //玩家要求创造模式；命令方块、控制台等非玩家来源没有玩家实体，只校验权限等级 >= 2
    public static boolean canUse(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        if(player != null) return player.isCreative() && Commands.LEVEL_GAMEMASTERS.check(source.permissions());
        return Commands.LEVEL_GAMEMASTERS.check(source.permissions());
    }

    //要求不能是玩家，这个写法只能把玩家排除在外，控制台仍然能停止测量
    public static boolean notPlayer(CommandSourceStack source)
    {
        return source.getPlayer() == null;
    }
}