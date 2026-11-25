package carpet29Addition.commands;

import carpet29Addition.utils.commandRegistrar;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class explainPermissionLevel implements commandRegistrar //注册解释命令
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register
                (
                        Commands.literal("explainPermissionLevel")//指令：/explainPermissionLevel
                                .requires(explainPermissionLevel::canUse)
                                .executes(context ->
                                {
                                    context.getSource().sendSuccess(() -> Component.translatable("carpet29Addition.command.explainPermissionLevel.success"),//打印翻译键"carpet29Addition.command.explainPermissionLevel.success"对应的文本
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