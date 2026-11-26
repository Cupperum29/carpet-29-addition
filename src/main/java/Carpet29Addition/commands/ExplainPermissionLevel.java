package Carpet29Addition.commands;

import Carpet29Addition.utils.CommandRegistrar;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ExplainPermissionLevel implements CommandRegistrar //注册解释命令
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register
                (
                        Commands.literal("ExplainPermissionLevel")//指令：/ExplainPermissionLevel
                                .requires(ExplainPermissionLevel::canUse)
                                .executes(context ->
                                {
                                    context.getSource().sendSuccess(() -> Component.translatable("Carpet29Addition.command.ExplainPermissionLevel.success"),//打印翻译键"carpet29Addition.command.explainPermissionLevel.success"对应的文本
                                            false);
                                    return 1;
                                })
                );
    }

    private static boolean canUse(CommandSourceStack source) //检查玩家是否为创造模式并且权限等级 >= 2
    {
        ServerPlayer player = source.getPlayer();
        return player != null //为玩家
                && player.isCreative() //为创造模式
                && Commands.LEVEL_GAMEMASTERS.check(source.permissions()) ;//权限等级 >= 2
    }
}