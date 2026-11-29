package Carpet29Addition.utils.rules;

import net.minecraft.commands.CommandSourceStack;

public interface InputIntervalIteratorInterface
{
    void carpet_29_addition$startIntervalLoop(int n, int m, int p, int t, CommandSourceStack starter, String fakePlayerName);
    void carpet_29_addition$stopIterator(CommandSourceStack viewer);
    void broadcast_29_addition$progress(CommandSourceStack viewer, boolean broadcast);
}