package Carpet29Addition.commands;

import Carpet29Addition.commands.helpers.RequiresHelpers;
import Carpet29Addition.utils.CommandRegistrar;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ExplainPermissionLevel implements CommandRegistrar //注册解释命令
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register
                (
                        Commands.literal("explainPermissionLevel")//指令：/explainPermissionLevel
                                .requires(RequiresHelpers::opCanUse)
                                .executes(context ->
                                {
                                    context.getSource().sendSuccess(() -> Component.translatable("Carpet29Addition.command.ExplainPermissionLevel.success"),//打印翻译键"carpet29Addition.command.explainPermissionLevel.success"对应的文本
                                            false);
                                    return 1;
                                })
                );
    }


}