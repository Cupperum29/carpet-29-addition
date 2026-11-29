package Carpet29Addition.commands.helpers;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public class RequiresHelpers
{
    public static boolean opCanUse(CommandSourceStack source) //检查玩家能否使用作弊命令且为创造模式
    {
        ServerPlayer player = source.getPlayer();
        return player != null //为玩家
                && player.isCreative() //为创造模式
                && Commands.LEVEL_GAMEMASTERS.check(source.permissions()) ;//权限等级 >= 2
    }
}
