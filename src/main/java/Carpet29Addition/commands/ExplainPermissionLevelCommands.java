package Carpet29Addition.commands;

import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import static Carpet29Addition.utils.Translator.get29StyledTranslationKey;

public class ExplainPermissionLevelCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register
                (
                        Commands.literal("explainPermissionLevel").executes(context ->
                                {
                                    context.getSource().sendSuccess(() -> Component.translatable(get29StyledTranslationKey("success")), false);
                                    return 1;
                                }
                                )
                );
    }
    @Override public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}
}